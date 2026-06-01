package com.example.usermanager.service;

import com.example.usermanager.entity.Document;
import com.example.usermanager.entity.User;
import com.example.usermanager.exception.ResourceNotFoundException;
import com.example.usermanager.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final UserService userService;

    public List<Document> getDocumentsByUser(Long userId) {
        userService.getUserById(userId); // validates user exists first
        return documentRepository.findByUserId(userId);
    }

    public Document getDocumentById(Long id) {
        return documentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Document not found with id: " + id));
    }

    public Document createDocument(Long userId, Document document) {
        User user = userService.getUserById(userId);
        document.setUser(user);
        return documentRepository.save(document);
    }

    public Document updateDocument(Long id, Document updatedDocument) {
        Document document = getDocumentById(id);
        document.setTitle(updatedDocument.getTitle());
        document.setContent(updatedDocument.getContent());
        return documentRepository.save(document);
    }

    public void deleteDocument(Long id) {
        Document document = getDocumentById(id);
        documentRepository.delete(document);
    }
}