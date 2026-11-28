package com.novachat.dto;

import com.novachat.entity.Document;

import java.time.Instant;

public record DocumentResponse(
        Long id,
        String fileName,
        String contentType,
        Long fileSize,
        Integer chunkCount,
        Document.Status status,
        String errorMessage,
        Instant createdAt) {

    public static DocumentResponse from(Document d) {
        return new DocumentResponse(d.getId(), d.getFileName(), d.getContentType(), d.getFileSize(),
                d.getChunkCount(), d.getStatus(), d.getErrorMessage(), d.getCreatedAt());
    }
}
