package com.novachat.controller;

import com.novachat.dto.ChatDtos.*;
import com.novachat.security.AppUserDetails;
import com.novachat.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping("/api/chat/{conversationId}")
@RequiredArgsConstructor
@Tag(name = "Chat")
public class ChatController {

    private final ChatService chatService;

    @GetMapping("/messages")
    public List<MessageResponse> messages(@AuthenticationPrincipal AppUserDetails user,
                                          @PathVariable Long conversationId) {
        return chatService.history(user.id(), conversationId);
    }

    @PostMapping
    @Operation(summary = "Send a message and wait for the full answer")
    public MessageResponse send(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long conversationId,
                                @Valid @RequestBody ChatRequest request) {
        return chatService.send(user.id(), conversationId, request.content());
    }

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "Send a message and stream the answer as Server-Sent Events (delta, done, error)")
    public Flux<ServerSentEvent<Object>> stream(@AuthenticationPrincipal AppUserDetails user,
                                                @PathVariable Long conversationId,
                                                @Valid @RequestBody ChatRequest request) {
        return chatService.stream(user.id(), conversationId, request.content());
    }
}
