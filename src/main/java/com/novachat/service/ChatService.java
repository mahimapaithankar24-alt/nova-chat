package com.novachat.service;

import com.novachat.dto.ChatDtos.*;
import com.novachat.entity.Conversation;
import com.novachat.entity.Message;
import com.novachat.repository.ConversationRepository;
import com.novachat.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    private final ConversationService conversationService;
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;

    @Value("${spring.ai.openai.chat.options.model}")
    private String modelName;

    @Value("${app.chat.history-window}")
    private int historyWindow;

    @Value("${app.chat.rag-top-k}")
    private int ragTopK;

    @Transactional(readOnly = true)
    public List<MessageResponse> history(Long userId, Long conversationId) {
        conversationService.require(userId, conversationId);
        return messageRepository.findByConversationIdOrderByCreatedAtAscIdAsc(conversationId).stream()
                .map(MessageResponse::from).toList();
    }

    /** Blocking variant: waits for the whole answer. */
    public MessageResponse send(Long userId, Long conversationId, String content) {
        Turn turn = startTurn(userId, conversationId, content);
        String answer = buildPrompt(turn).call().content();
        return MessageResponse.from(finishTurn(turn, answer));
    }

    /**
     * Streaming variant. Emits "delta" events with text chunks, then a single "done" event with the
     * saved message id and the (possibly new) conversation title, or an "error" event.
     */
    public Flux<ServerSentEvent<Object>> stream(Long userId, Long conversationId, String content) {
        Turn turn = startTurn(userId, conversationId, content);
        StringBuilder full = new StringBuilder();

        Flux<ServerSentEvent<Object>> deltas = buildPrompt(turn).stream().content()
                .filter(chunk -> chunk != null && !chunk.isEmpty())
                .doOnNext(full::append)
                .map(chunk -> ServerSentEvent.<Object>builder(new StreamChunk(chunk)).event("delta").build());

        Mono<ServerSentEvent<Object>> done = Mono
                .fromCallable(() -> finishTurn(turn, full.toString()))
                .subscribeOn(Schedulers.boundedElastic())
                .map(saved -> ServerSentEvent.<Object>builder(
                        new StreamDone(saved.getId(), turn.conversation().getTitle())).event("done").build());

        return deltas.concatWith(done)
                .onErrorResume(e -> {
                    log.error("Streaming failed for conversation {}", conversationId, e);
                    return Mono.just(ServerSentEvent.<Object>builder(
                            new StreamChunk("Sorry, the AI service failed to answer. Please try again."))
                            .event("error").build());
                });
    }

    private record Turn(Conversation conversation, List<org.springframework.ai.chat.messages.Message> history,
                        String userText) {
    }

    private Turn startTurn(Long userId, Long conversationId, String content) {
        Conversation conversation = conversationService.require(userId, conversationId);
        List<Message> recent = new ArrayList<>(
                messageRepository.findRecent(conversationId, PageRequest.of(0, historyWindow)));
        Collections.reverse(recent);

        if (recent.isEmpty() && Conversation.DEFAULT_TITLE.equals(conversation.getTitle())) {
            String title = TitleGenerator.fromFirstMessage(content);
            if (title != null) {
                conversation.setTitle(title);
            }
        }
        conversation.touch();
        conversationRepository.save(conversation);

        messageRepository.save(Message.builder()
                .conversation(conversation).role(Message.Role.USER).content(content).build());

        List<org.springframework.ai.chat.messages.Message> history = recent.stream()
                .<org.springframework.ai.chat.messages.Message>map(m -> m.getRole() == Message.Role.USER
                        ? new UserMessage(m.getContent())
                        : new AssistantMessage(m.getContent()))
                .toList();
        return new Turn(conversation, history, content);
    }

    private ChatClient.ChatClientRequestSpec buildPrompt(Turn turn) {
        Conversation c = turn.conversation();
        String system = c.getPersona().systemPrompt();
        if (c.getCustomInstructions() != null) {
            system += "\nAdditional instructions from the user:\n" + c.getCustomInstructions();
        }

        // System prompt goes first, then the recent history, then the new question.
        List<org.springframework.ai.chat.messages.Message> context = new ArrayList<>();
        context.add(new SystemMessage(system));
        context.addAll(turn.history());

        var spec = chatClient.prompt().messages(context).user(turn.userText());
        if (c.isUseDocuments()) {
            // Only search this user's own documents (the reference project searched everyone's).
            SearchRequest search = SearchRequest.builder()
                    .topK(ragTopK)
                    .similarityThreshold(0.4)
                    .filterExpression("userId == '" + c.getUser().getId() + "'")
                    .build();
            spec = spec.advisors(new QuestionAnswerAdvisor(vectorStore, search));
        }
        return spec;
    }

    private Message finishTurn(Turn turn, String answer) {
        Message saved = messageRepository.save(Message.builder()
                .conversation(turn.conversation())
                .role(Message.Role.ASSISTANT)
                .content(answer == null || answer.isBlank() ? "(no answer)" : answer)
                .model(modelName)
                .build());
        turn.conversation().touch();
        conversationRepository.save(turn.conversation());
        return saved;
    }
}
