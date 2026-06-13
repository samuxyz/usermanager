package com.example.usermanager.controller;

import com.example.usermanager.BaseIntegrationTest;
import com.example.usermanager.entity.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UserControllerTest extends BaseIntegrationTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    void getAllUsers_shouldReturn200() throws Exception {
        mockMvc.perform(get("/users"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void getAllUsers_shouldReturn401_whenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/users"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void deleteUser_shouldReturn204() throws Exception {
        // arrange - create user directly via repository
        User user = new User();
        user.setName("Marco");
        user.setEmail("marco@test.com");
        user.setPassword("hashedpassword");
        User saved = userRepository.save(user);

        // act + assert
        mockMvc.perform(delete("/users/" + saved.getId()))
            .andExpect(status().isNoContent());
    }
}