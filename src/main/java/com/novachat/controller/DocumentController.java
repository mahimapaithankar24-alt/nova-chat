package com.novachat.controller;

import com.novachat.dto.DocumentResponse;
import com.novachat.security.AppUserDetails;
import com.novachat.service.DocumentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
@Tag(name = "Documents")
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.ACCEPTED)
    public DocumentResponse upload(@AuthenticationPrincipal AppUserDetails user,
                                   @RequestParam("file") MultipartFile file) {
        return documentService.upload(user.id(), file);
    }

    @GetMapping
    public List<DocumentResponse> list(@AuthenticationPrincipal AppUserDetails user) {
        return documentService.list(user.id());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id) {
        documentService.delete(user.id(), id);
    }
}
