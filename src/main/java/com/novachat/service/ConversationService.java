package com.novachat.service;

import com.novachat.dto.ConversationDtos.*;
import com.novachat.entity.Conversation;
import com.novachat.entity.Persona;
import com.novachat.exception.ApiException;
import com.novachat.repository.ConversationRepository;
import com.novachat.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<ConversationResponse> list(Long userId) {
        return conversationRepository.findByUserIdOrderByUpdatedAtDesc(userId).stream()
                .map(ConversationResponse::from).toList();
    }

    @Transactional
    public ConversationResponse create(Long userId, CreateConversationRequest request) {
        Conversation conversation = Conversation.builder()
                .user(userRepository.getReferenceById(userId))
                .title(blankToNull(request.title()))
                .persona(request.persona() != null ? request.persona() : Persona.ASSISTANT)
                .customInstructions(blankToNull(request.customInstructions()))
                .useDocuments(Boolean.TRUE.equals(request.useDocuments()))
                .build();
        return ConversationResponse.from(conversationRepository.save(conversation));
    }

    @Transactional(readOnly = true)
    public ConversationResponse get(Long userId, Long id) {
        return ConversationResponse.from(require(userId, id));
    }

    @Transactional
    public ConversationResponse update(Long userId, Long id, UpdateConversationRequest request) {
        Conversation c = require(userId, id);
        if (request.title() != null && !request.title().isBlank()) {
            c.setTitle(request.title().trim());
        }
        if (request.persona() != null) {
            c.setPersona(request.persona());
        }
        if (request.customInstructions() != null) {
            c.setCustomInstructions(blankToNull(request.customInstructions()));
        }
        if (request.useDocuments() != null) {
            c.setUseDocuments(request.useDocuments());
        }
        c.touch();
        return ConversationResponse.from(c);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        conversationRepository.delete(require(userId, id));
    }

    public Conversation require(Long userId, Long id) {
        return conversationRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> ApiException.notFound("Conversation", id));
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
