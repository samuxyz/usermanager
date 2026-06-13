package com.example.usermanager.controller;

import com.example.usermanager.BaseIntegrationTest;
import com.example.usermanager.dto.CreateDocumentRequest;
import com.example.usermanager.dto.UpdateDocumentRequest;
import com.example.usermanager.entity.Document;
import com.example.usermanager.entity.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class DocumentControllerTest extends BaseIntegrationTest {

    @Autowired
    private ObjectMapper objectMapper;

    private User testUser;

    @BeforeEach
    void setUp() {
        // create a user to attach documents to
        User user = new User();
        user.setName("Marco");
        user.setEmail("marco@test.com");
        user.setPassword("hashedpassword");
        testUser = userRepository.save(user);
    }

    @Test
    @WithMockUser
    void getDocumentsByUser_shouldReturn200() throws Exception {
        mockMvc.perform(get("/users/" + testUser.getId() + "/documents"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    @WithMockUser
    void getDocumentsByUser_shouldReturn404_whenUserNotFound() throws Exception {
        mockMvc.perform(get("/users/999/documents"))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void createDocument_shouldReturn201() throws Exception {
        CreateDocumentRequest request = new CreateDocumentRequest();
        request.setTitle("My Document");
        request.setContent("Some content");

        mockMvc.perform(post("/users/" + testUser.getId() + "/documents")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.title").value("My Document"))
            .andExpect(jsonPath("$.content").value("Some content"))
            .andExpect(jsonPath("$.userId").value(testUser.getId()))
            .andExpect(jsonPath("$.id").exists());
    }

    @Test
    @WithMockUser
    void createDocument_shouldReturn400_whenTitleMissing() throws Exception {
        CreateDocumentRequest request = new CreateDocumentRequest();
        request.setContent("Some content");
        // no title

        mockMvc.perform(post("/users/" + testUser.getId() + "/documents")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void getDocument_shouldReturn200() throws Exception {
        // arrange - create document directly
        Document doc = new Document();
        doc.setTitle("My Document");
        doc.setContent("Some content");
        doc.setUser(testUser);
        Document saved = documentRepository.save(doc);

        mockMvc.perform(get("/documents/" + saved.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("My Document"));
    }

    @Test
    @WithMockUser
    void getDocument_shouldReturn404_whenNotFound() throws Exception {
        mockMvc.perform(get("/documents/999"))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void updateDocument_shouldReturn200() throws Exception {
        // arrange
        Document doc = new Document();
        doc.setTitle("Old Title");
        doc.setContent("Old content");
        doc.setUser(testUser);
        Document saved = documentRepository.save(doc);

        UpdateDocumentRequest request = new UpdateDocumentRequest();
        request.setTitle("New Title");
        request.setContent("New content");

        mockMvc.perform(put("/documents/" + saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("New Title"))
            .andExpect(jsonPath("$.content").value("New content"));
    }

    @Test
    @WithMockUser
    void deleteDocument_shouldReturn204() throws Exception {
        // arrange
        Document doc = new Document();
        doc.setTitle("To Delete");
        doc.setContent("content");
        doc.setUser(testUser);
        Document saved = documentRepository.save(doc);

        mockMvc.perform(delete("/documents/" + saved.getId()))
            .andExpect(status().isNoContent());
    }

    @Test
    void getDocumentsByUser_shouldReturn401_whenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/users/" + testUser.getId() + "/documents"))
            .andExpect(status().isUnauthorized());
    }
}