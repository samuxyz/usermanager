package com.example.usermanager.controller;

import com.example.usermanager.dto.CreateDocumentRequest;
import com.example.usermanager.dto.DocumentDTO;
import com.example.usermanager.dto.UpdateDocumentRequest;
import com.example.usermanager.entity.Document;
import com.example.usermanager.service.DocumentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class DocumentController {

    private final DocumentService documentService;

    @GetMapping("/users/{userId}/documents")
    public ResponseEntity<List<DocumentDTO>> getDocumentsByUser(@PathVariable Long userId) {
        List<DocumentDTO> docs = documentService.getDocumentsByUser(userId).stream()
            .map(this::toDTO)
            .toList();
        return ResponseEntity.ok(docs);
    }

    @PostMapping("/users/{userId}/documents")
    public ResponseEntity<DocumentDTO> createDocument(@PathVariable Long userId, @Valid @RequestBody CreateDocumentRequest request) {
        Document document = new Document();
        document.setTitle(request.getTitle());
        document.setContent(request.getContent());
        return ResponseEntity.status(201).body(toDTO(documentService.createDocument(userId, document)));
    }

    @GetMapping("/documents/{id}")
    public ResponseEntity<DocumentDTO> getDocument(@PathVariable Long id) {
        return ResponseEntity.ok(toDTO(documentService.getDocumentById(id)));
    }

    @PutMapping("/documents/{id}")
    public ResponseEntity<DocumentDTO> updateDocument(@PathVariable Long id, @Valid @RequestBody UpdateDocumentRequest request) {
        Document updated = new Document();
        updated.setTitle(request.getTitle());
        updated.setContent(request.getContent());
        return ResponseEntity.ok(toDTO(documentService.updateDocument(id, updated)));
    }

    @DeleteMapping("/documents/{id}")
    public ResponseEntity<Void> deleteDocument(@PathVariable Long id) {
        documentService.deleteDocument(id);
        return ResponseEntity.noContent().build();
    }

    private DocumentDTO toDTO(Document document) {
        return DocumentDTO.builder()
            .id(document.getId())
            .title(document.getTitle())
            .content(document.getContent())
            .userId(document.getUser().getId())
            .createdAt(document.getCreatedAt())
            .build();
    }
}