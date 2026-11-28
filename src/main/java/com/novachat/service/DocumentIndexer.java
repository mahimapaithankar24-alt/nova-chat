package com.novachat.service;

import com.novachat.entity.Document;
import com.novachat.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Runs in its own bean so {@code @Async} actually takes effect (calling an @Async method on
 * {@code this} bypasses the proxy, which made uploads in the reference project block).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DocumentIndexer {

    private final VectorStore vectorStore;
    private final DocumentRepository documentRepository;

    @Async
    public void index(Long documentId, Long userId, String fileName, byte[] bytes) {
        try {
            var resource = new ByteArrayResource(bytes) {
                @Override
                public String getFilename() {
                    return fileName;
                }
            };
            List<org.springframework.ai.document.Document> pages = new TikaDocumentReader(resource).get();
            List<org.springframework.ai.document.Document> chunks =
                    new TokenTextSplitter(600, 300, 10, 5000, true).apply(pages);
            if (chunks.isEmpty()) {
                throw new IllegalStateException("No readable text found in the file");
            }
            chunks.forEach(chunk -> {
                chunk.getMetadata().put("userId", userId.toString());
                chunk.getMetadata().put("documentId", documentId.toString());
                chunk.getMetadata().put("fileName", fileName);
            });
            vectorStore.add(chunks);

            documentRepository.findById(documentId).ifPresent(doc -> {
                doc.setStatus(Document.Status.READY);
                doc.setChunkCount(chunks.size());
                doc.setChunkIds(String.join(",",
                        chunks.stream().map(org.springframework.ai.document.Document::getId).toList()));
                documentRepository.save(doc);
            });
            log.info("Indexed document {} ({} chunks)", documentId, chunks.size());
        } catch (Exception e) {
            log.warn("Indexing failed for document {}: {}", documentId, e.getMessage());
            documentRepository.findById(documentId).ifPresent(doc -> {
                doc.setStatus(Document.Status.FAILED);
                doc.setErrorMessage(e.getMessage());
                documentRepository.save(doc);
            });
        }
    }
}
