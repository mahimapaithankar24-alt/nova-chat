package com.novachat.controller;

import com.novachat.dto.ConversationDtos.*;
import com.novachat.entity.Persona;
import com.novachat.security.AppUserDetails;
import com.novachat.service.ConversationService;
import com.novachat.service.ExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Conversations")
public class ConversationController {

    private final ConversationService conversationService;
    private final ExportService exportService;

    @GetMapping("/api/personas")
    @Operation(summary = "List the built-in personas")
    public List<PersonaResponse> personas() {
        return Arrays.stream(Persona.values()).map(PersonaResponse::from).toList();
    }

    @GetMapping("/api/conversations")
    public List<ConversationResponse> list(@AuthenticationPrincipal AppUserDetails user) {
        return conversationService.list(user.id());
    }

    @PostMapping("/api/conversations")
    @ResponseStatus(HttpStatus.CREATED)
    public ConversationResponse create(@AuthenticationPrincipal AppUserDetails user,
                                       @Valid @RequestBody(required = false) CreateConversationRequest request) {
        return conversationService.create(user.id(),
                request != null ? request : new CreateConversationRequest(null, null, null, null));
    }

    @GetMapping("/api/conversations/{id}")
    public ConversationResponse get(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id) {
        return conversationService.get(user.id(), id);
    }

    @PatchMapping("/api/conversations/{id}")
    public ConversationResponse update(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id,
                                       @Valid @RequestBody UpdateConversationRequest request) {
        return conversationService.update(user.id(), id, request);
    }

    @DeleteMapping("/api/conversations/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id) {
        conversationService.delete(user.id(), id);
    }

    @GetMapping("/api/conversations/{id}/export")
    @Operation(summary = "Download the conversation as a Markdown file")
    public ResponseEntity<byte[]> export(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id) {
        String fileName = ExportService.fileNameFor(conversationService.require(user.id(), id));
        byte[] body = exportService.toMarkdown(user.id(), id).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "markdown", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(fileName).build().toString())
                .body(body);
    }
}
