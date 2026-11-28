package com.novachat.dto;

import com.novachat.entity.Message;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class ChatDtos {

    private ChatDtos() {
    }

    public record ChatRequest(@NotBlank @Size(max = 8000) String content) {
    }

    public record MessageResponse(Long id, Message.Role role, String content, String model, Instant createdAt) {

        public static MessageResponse from(Message m) {
            return new MessageResponse(m.getId(), m.getRole(), m.getContent(), m.getModel(), m.getCreatedAt());
        }
    }

    /** Payload of each streamed SSE event. */
    public record StreamChunk(String delta) {
    }

    /** Payload of the final "done" SSE event. */
    public record StreamDone(Long messageId, String title) {
    }
}
