package com.novachat.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "conversations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Conversation {

    public static final String DEFAULT_TITLE = "New chat";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Persona persona;

    /** Optional extra instructions appended to the persona's system prompt. */
    @Column(name = "custom_instructions", columnDefinition = "TEXT")
    private String customInstructions;

    /** When true, answers are grounded in the user's uploaded documents. */
    @Column(name = "use_documents", nullable = false)
    private boolean useDocuments;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        updatedAt = createdAt;
        if (title == null || title.isBlank()) {
            title = DEFAULT_TITLE;
        }
        if (persona == null) {
            persona = Persona.ASSISTANT;
        }
    }

    public void touch() {
        updatedAt = Instant.now();
    }
}
