package com.example.usermanager.controller;

import com.example.usermanager.BaseIntegrationTest;
import com.example.usermanager.dto.AuthRequest;
import com.example.usermanager.dto.RegisterRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthControllerTest extends BaseIntegrationTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void register_shouldReturn201_andToken() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setName("Marco");
        request.setEmail("marco@test.com");
        request.setPassword("password123");

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.token").exists());
    }

    @Test
    void register_shouldReturn400_whenEmailMissing() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setName("Marco");
        request.setPassword("password123");
        // no email

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void register_shouldReturn400_whenPasswordTooShort() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setName("Marco");
        request.setEmail("marco@test.com");
        request.setPassword("123"); // too short

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void login_shouldReturn200_andToken() throws Exception {
        // arrange - register first
        RegisterRequest register = new RegisterRequest();
        register.setName("Marco");
        register.setEmail("marco@test.com");
        register.setPassword("password123");

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(register)))
            .andExpect(status().isCreated());

        // act - login
        AuthRequest login = new AuthRequest();
        login.setEmail("marco@test.com");
        login.setPassword("password123");

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(login)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").exists());
    }

    @Test
    void login_shouldReturn401_whenWrongPassword() throws Exception {
        // arrange - register first
        RegisterRequest register = new RegisterRequest();
        register.setName("Marco");
        register.setEmail("marco@test.com");
        register.setPassword("password123");

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(register)))
            .andExpect(status().isCreated());

        // act - login with wrong password
        AuthRequest login = new AuthRequest();
        login.setEmail("marco@test.com");
        login.setPassword("wrongpassword");

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(login)))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void login_shouldReturn401_whenUserNotFound() throws Exception {
        AuthRequest login = new AuthRequest();
        login.setEmail("unknown@test.com");
        login.setPassword("password123");

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(login)))
            .andExpect(status().isUnauthorized());
    }
}