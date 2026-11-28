package com.novachat.dto;

import com.novachat.entity.Conversation;
import com.novachat.entity.Persona;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class ConversationDtos {

    private ConversationDtos() {
    }

    public record CreateConversationRequest(
            @Size(max = 255) String title,
            Persona persona,
            @Size(max = 4000) String customInstructions,
            Boolean useDocuments) {
    }

    /** Every field is optional; only non-null fields are changed. */
    public record UpdateConversationRequest(
            @Size(max = 255) String title,
            Persona persona,
            @Size(max = 4000) String customInstructions,
            Boolean useDocuments) {
    }

    public record ConversationResponse(
            Long id,
            String title,
            Persona persona,
            String customInstructions,
            boolean useDocuments,
            Instant createdAt,
            Instant updatedAt) {

        public static ConversationResponse from(Conversation c) {
            return new ConversationResponse(c.getId(), c.getTitle(), c.getPersona(),
                    c.getCustomInstructions(), c.isUseDocuments(), c.getCreatedAt(), c.getUpdatedAt());
        }
    }

    public record PersonaResponse(Persona id, String label, String description) {

        public static PersonaResponse from(Persona p) {
            return new PersonaResponse(p, p.label(), p.description());
        }
    }
}
