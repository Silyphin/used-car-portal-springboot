package com.autoxpress.usedcarportal.service;

import com.autoxpress.usedcarportal.model.User;
import com.autoxpress.usedcarportal.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword("password123");
        testUser.setEmail("test@example.com");
        testUser.setRole("ROLE_USER");
    }

    @Test
    void registerUser_ShouldEncodePasswordAndSetRole() {
        User userToRegister = new User();
        userToRegister.setUsername("newuser");
        userToRegister.setPassword("plainpassword");
        userToRegister.setEmail("new@example.com");

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setUsername("newuser");
        savedUser.setPassword("$2a$10$encodedpassword");
        savedUser.setEmail("new@example.com");
        savedUser.setRole("ROLE_USER");

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        User result = userService.registerUser(userToRegister);

        assertEquals("ROLE_USER", userToRegister.getRole());
        assertNotEquals("plainpassword", userToRegister.getPassword());
        assertTrue(new BCryptPasswordEncoder().matches("plainpassword", userToRegister.getPassword()));
        assertEquals(savedUser, result);
        verify(userRepository).save(userToRegister);
    }

    @Test
    void findByUsername_ShouldReturnUser() {
        when(userRepository.findByUsername("testuser")).thenReturn(testUser);

        User result = userService.findByUsername("testuser");

        assertEquals(testUser, result);
        verify(userRepository).findByUsername("testuser");
    }

    @Test
    void updateUser_ShouldReturnUpdatedUser() {
        when(userRepository.save(testUser)).thenReturn(testUser);

        User result = userService.updateUser(testUser);

        assertEquals(testUser, result);
        verify(userRepository).save(testUser);
    }

    @Test
    void getAllUsers_ShouldReturnAllUsers() {
        List<User> expectedUsers = Arrays.asList(testUser);
        when(userRepository.findAll()).thenReturn(expectedUsers);

        List<User> result = userService.getAllUsers();

        assertEquals(expectedUsers, result);
        verify(userRepository).findAll();
    }

    @Test
    void setAdminRole_WithValidUserId_ShouldSetAdminRole() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(testUser)).thenReturn(testUser);

        User result = userService.setAdminRole(1L);

        assertEquals("ROLE_ADMIN", testUser.getRole());
        assertEquals(testUser, result);
        verify(userRepository).findById(1L);
        verify(userRepository).save(testUser);
    }

    @Test
    void setAdminRole_WithInvalidUserId_ShouldThrowException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(Exception.class, () -> userService.setAdminRole(1L));
        verify(userRepository).findById(1L);
        verify(userRepository, never()).save(any());
    }
}