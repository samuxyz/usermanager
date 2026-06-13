package com.example.usermanager.service;

import com.example.usermanager.dto.AuthRequest;
import com.example.usermanager.dto.AuthResponse;
import com.example.usermanager.dto.RegisterRequest;
import com.example.usermanager.entity.User;
import com.example.usermanager.repository.UserRepository;
import com.example.usermanager.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_shouldCreateUserAndReturnToken() {
        // arrange
        RegisterRequest request = new RegisterRequest();
        request.setName("Marco");
        request.setEmail("marco@test.com");
        request.setPassword("password123");

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setEmail("marco@test.com");

        when(passwordEncoder.encode("password123")).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(jwtService.generateToken(any(User.class))).thenReturn("jwt-token");

        // act
        AuthResponse response = authService.register(request);

        // assert
        assertThat(response.getToken()).isEqualTo("jwt-token");
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
        verify(jwtService).generateToken(any(User.class));
    }

    @Test
    void login_shouldAuthenticateAndReturnToken() {
        // arrange
        AuthRequest request = new AuthRequest();
        request.setEmail("marco@test.com");
        request.setPassword("password123");

        User user = new User();
        user.setEmail("marco@test.com");

        when(userRepository.findByEmail("marco@test.com")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(user)).thenReturn("jwt-token");

        // act
        AuthResponse response = authService.login(request);

        // assert
        assertThat(response.getToken()).isEqualTo("jwt-token");
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtService).generateToken(user);
    }

    @Test
    void login_shouldThrowException_whenUserNotFound() {
        // arrange
        AuthRequest request = new AuthRequest();
        request.setEmail("unknown@test.com");
        request.setPassword("password123");

        when(userRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

        // assert
        assertThatThrownBy(() -> authService.login(request))
            .isInstanceOf(RuntimeException.class);
    }
}