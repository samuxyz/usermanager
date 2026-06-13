package com.example.usermanager.service;

import com.example.usermanager.entity.Document;
import com.example.usermanager.entity.User;
import com.example.usermanager.exception.ResourceNotFoundException;
import com.example.usermanager.repository.DocumentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private DocumentService documentService;

    @Test
    void getDocumentsByUser_shouldReturnDocuments() {
        // arrange
        User user = new User();
        user.setId(1L);

        Document doc = new Document();
        doc.setId(1L);
        doc.setTitle("Test Doc");
        doc.setUser(user);

        when(userService.getUserById(1L)).thenReturn(user);
        when(documentRepository.findByUserId(1L)).thenReturn(List.of(doc));

        // act
        List<Document> result = documentService.getDocumentsByUser(1L);

        // assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Test Doc");
        verify(userService).getUserById(1L);
        verify(documentRepository).findByUserId(1L);
    }

    @Test
    void getDocumentById_shouldReturnDocument_whenExists() {
        // arrange
        Document doc = new Document();
        doc.setId(1L);
        doc.setTitle("Test Doc");

        when(documentRepository.findById(1L)).thenReturn(Optional.of(doc));

        // act
        Document result = documentService.getDocumentById(1L);

        // assert
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Test Doc");
    }

    @Test
    void getDocumentById_shouldThrowException_whenNotFound() {
        // arrange
        when(documentRepository.findById(99L)).thenReturn(Optional.empty());

        // assert
        assertThatThrownBy(() -> documentService.getDocumentById(99L))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Document not found");
    }

    @Test
    void createDocument_shouldSaveAndReturnDocument() {
        // arrange
        User user = new User();
        user.setId(1L);

        Document doc = new Document();
        doc.setTitle("New Doc");
        doc.setContent("Some content");

        Document saved = new Document();
        saved.setId(1L);
        saved.setTitle("New Doc");
        saved.setContent("Some content");
        saved.setUser(user);

        when(userService.getUserById(1L)).thenReturn(user);
        when(documentRepository.save(any(Document.class))).thenReturn(saved);

        // act
        Document result = documentService.createDocument(1L, doc);

        // assert
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("New Doc");
        assertThat(result.getUser()).isEqualTo(user);
        verify(documentRepository).save(any(Document.class));
    }

    @Test
    void updateDocument_shouldUpdateAndReturnDocument() {
        // arrange
        Document existing = new Document();
        existing.setId(1L);
        existing.setTitle("Old Title");
        existing.setContent("Old content");

        Document updated = new Document();
        updated.setTitle("New Title");
        updated.setContent("New content");

        when(documentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(documentRepository.save(any(Document.class))).thenReturn(existing);

        // act
        Document result = documentService.updateDocument(1L, updated);

        // assert
        assertThat(result.getTitle()).isEqualTo("New Title");
        assertThat(result.getContent()).isEqualTo("New content");
        verify(documentRepository).save(existing);
    }

    @Test
    void deleteDocument_shouldCallRepository_whenExists() {
        // arrange
        Document doc = new Document();
        doc.setId(1L);

        when(documentRepository.findById(1L)).thenReturn(Optional.of(doc));

        // act
        documentService.deleteDocument(1L);

        // assert
        verify(documentRepository, times(1)).delete(doc);
    }
}