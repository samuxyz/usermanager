package com.example.usermanager.security;

import com.example.usermanager.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import static org.assertj.core.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret", "test-secret-key-that-is-long-enough-32chars");
        ReflectionTestUtils.setField(jwtService, "expiration", 86400000L);
    }

    @Test
    void generateToken_shouldReturnToken() {
        User user = new User();
        user.setEmail("marco@test.com");

        String token = jwtService.generateToken(user);

        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
    }

    @Test
    void extractEmail_shouldReturnEmail() {
        User user = new User();
        user.setEmail("marco@test.com");

        String token = jwtService.generateToken(user);
        String email = jwtService.extractEmail(token);

        assertThat(email).isEqualTo("marco@test.com");
    }

    @Test
    void isTokenValid_shouldReturnTrue_whenValid() {
        User user = new User();
        user.setEmail("marco@test.com");
        user.setPassword("password");

        String token = jwtService.generateToken(user);

        assertThat(jwtService.isTokenValid(token, user)).isTrue();
    }

    @Test
    void isTokenValid_shouldReturnFalse_whenWrongUser() {
        User user1 = new User();
        user1.setEmail("marco@test.com");

        User user2 = new User();
        user2.setEmail("other@test.com");

        String token = jwtService.generateToken(user1);

        assertThat(jwtService.isTokenValid(token, user2)).isFalse();
    }

    @Test
    void isTokenValid_shouldReturnFalse_whenExpired() {
        JwtService expiredJwtService = new JwtService();
        ReflectionTestUtils.setField(expiredJwtService, "secret", "test-secret-key-that-is-long-enough-32chars");
        ReflectionTestUtils.setField(expiredJwtService, "expiration", -1000L); // already expired

        User user = new User();
        user.setEmail("marco@test.com");

        String token = expiredJwtService.generateToken(user);

        assertThatThrownBy(() -> jwtService.isTokenValid(token, user))
            .isInstanceOf(Exception.class);
    }
}