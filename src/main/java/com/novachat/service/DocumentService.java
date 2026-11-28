package com.novachat.service;

import com.novachat.dto.DocumentResponse;
import com.novachat.entity.Document;
import com.novachat.exception.ApiException;
import com.novachat.repository.DocumentRepository;
import com.novachat.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentService {

    static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "docx", "txt", "md", "csv", "html");
    private static final long MAX_BYTES = 20L * 1024 * 1024;

    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;
    private final DocumentIndexer indexer;
    private final VectorStore vectorStore;

    public DocumentResponse upload(Long userId, MultipartFile file) {
        String fileName = file.getOriginalFilename() == null ? "upload" : file.getOriginalFilename();
        validate(file, fileName);

        byte[] bytes;
        try {
            // Copy now: the multipart temp file is deleted when the request ends.
            bytes = file.getBytes();
        } catch (IOException e) {
            throw ApiException.badRequest("Could not read the uploaded file");
        }

        Document doc = documentRepository.save(Document.builder()
                .user(userRepository.getReferenceById(userId))
                .fileName(fileName)
                .contentType(file.getContentType())
                .fileSize(file.getSize())
                .status(Document.Status.PROCESSING)
                .build());

        indexer.index(doc.getId(), userId, fileName, bytes);
        return DocumentResponse.from(doc);
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> list(Long userId) {
        return documentRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(DocumentResponse::from).toList();
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Document doc = documentRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> ApiException.notFound("Document", id));
        if (doc.getChunkIds() != null && !doc.getChunkIds().isBlank()) {
            try {
                vectorStore.delete(Arrays.asList(doc.getChunkIds().split(",")));
            } catch (Exception e) {
                log.warn("Could not remove vectors for document {}: {}", id, e.getMessage());
            }
        }
        documentRepository.delete(doc);
    }

    static void validate(MultipartFile file, String fileName) {
        if (file.isEmpty()) {
            throw ApiException.badRequest("The file is empty");
        }
        if (file.getSize() > MAX_BYTES) {
            throw ApiException.badRequest("File is larger than the 20 MB limit");
        }
        int dot = fileName.lastIndexOf('.');
        String ext = dot < 0 ? "" : fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw ApiException.badRequest("Unsupported file type. Allowed: PDF, DOCX, TXT, MD, CSV, HTML");
        }
    }
}
