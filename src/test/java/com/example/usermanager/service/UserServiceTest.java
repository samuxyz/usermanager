package com.example.usermanager.service;

import com.example.usermanager.entity.User;
import com.example.usermanager.exception.ResourceNotFoundException;
import com.example.usermanager.repository.UserRepository;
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
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void getAllUsers_shouldReturnAllUsers() {
        // arrange
        User user1 = new User();
        user1.setId(1L);
        user1.setName("Marco");
        user1.setEmail("marco@test.com");

        when(userRepository.findAll()).thenReturn(List.of(user1));

        // act
        List<User> result = userService.getAllUsers();

        // assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Marco");
        verify(userRepository, times(1)).findAll();
    }

    @Test
    void getUserById_shouldReturnUser_whenExists() {
        // arrange
        User user = new User();
        user.setId(1L);
        user.setEmail("marco@test.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // act
        User result = userService.getUserById(1L);

        // assert
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getEmail()).isEqualTo("marco@test.com");
    }

    @Test
    void getUserById_shouldThrowException_whenNotFound() {
        // arrange
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // assert
        assertThatThrownBy(() -> userService.getUserById(99L))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("User not found");
    }

    @Test
    void deleteUser_shouldCallRepository_whenUserExists() {
        // arrange
        User user = new User();
        user.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // act
        userService.deleteUser(1L);

        // assert
        verify(userRepository, times(1)).delete(user);
    }
}