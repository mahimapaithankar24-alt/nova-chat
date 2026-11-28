package com.novachat.service;

import com.novachat.entity.Conversation;
import com.novachat.entity.Message;
import com.novachat.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Exports a conversation as a Markdown transcript. */
@Service
@RequiredArgsConstructor
public class ExportService {

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm 'UTC'").withZone(ZoneOffset.UTC);

    private final ConversationService conversationService;
    private final MessageRepository messageRepository;

    @Transactional(readOnly = true)
    public String toMarkdown(Long userId, Long conversationId) {
        Conversation c = conversationService.require(userId, conversationId);
        List<Message> messages = messageRepository.findByConversationIdOrderByCreatedAtAscIdAsc(conversationId);
        return render(c, messages);
    }

    static String render(Conversation c, List<Message> messages) {
        StringBuilder md = new StringBuilder()
                .append("# ").append(c.getTitle()).append("\n\n")
                .append("_Persona: ").append(c.getPersona().label())
                .append(" · Exported from Nova Chat · ").append(FMT.format(java.time.Instant.now()))
                .append("_\n\n---\n\n");
        for (Message m : messages) {
            md.append(m.getRole() == Message.Role.USER ? "**You**" : "**Nova**")
                    .append(" · ").append(FMT.format(m.getCreatedAt())).append("\n\n")
                    .append(m.getContent().strip()).append("\n\n---\n\n");
        }
        return md.toString();
    }

    public static String fileNameFor(Conversation c) {
        String slug = c.getTitle().toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
        return (slug.isEmpty() ? "conversation" : slug) + ".md";
    }
}
