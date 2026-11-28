package com.novachat.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The system prompt is chosen per conversation (see {@link com.novachat.entity.Persona}), and chat
 * history is loaded from the database on each turn, so the client itself stays plain. This way
 * memory survives restarts, unlike an in-memory ChatMemory.
 */
@Configuration
public class AiConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }
}
