package com.autoxpress.usedcarportal.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.Timestamp;
import java.time.Instant;

@DisplayName("User Model Tests")
class UserTest {

    private User user;
    private Timestamp testTimestamp;

    @BeforeEach
    void setUp() {
        user = new User();
        testTimestamp = Timestamp.from(Instant.now());
    }

    @Test
    @DisplayName("Should create user with valid data")
    void testUserCreation() {
        // Arrange & Act
        user.setId(1L);
        user.setUsername("john_doe");
        user.setPassword("securePassword123");
        user.setEmail("john@example.com");
        user.setRole("USER");
        user.setPhone("+1234567890");
        user.setCreatedAt(testTimestamp);
        user.setUpdatedAt(testTimestamp);

        // Assert
        assertEquals(1L, user.getId());
        assertEquals("john_doe", user.getUsername());
        assertEquals("securePassword123", user.getPassword());
        assertEquals("john@example.com", user.getEmail());
        assertEquals("USER", user.getRole());
        assertEquals("+1234567890", user.getPhone());
        assertEquals(testTimestamp, user.getCreatedAt());
        assertEquals(testTimestamp, user.getUpdatedAt());
    }

    @Test
    @DisplayName("Should handle null values appropriately")
    void testUserWithNullValues() {
        // Test that optional fields can be null
        user.setPhone(null);
        assertNull(user.getPhone());
        
        // Test that ID can be null (before persistence)
        assertNull(user.getId());
    }

    @Test
    @DisplayName("Should create admin user")
    void testAdminUserCreation() {
        user.setUsername("admin");
        user.setRole("ADMIN");
        user.setEmail("admin@autoxpress.com");
        
        assertEquals("ADMIN", user.getRole());
        assertEquals("admin", user.getUsername());
    }

    @Test
    @DisplayName("Should handle empty strings")
    void testUserWithEmptyStrings() {
        user.setPhone("");
        assertEquals("", user.getPhone());
    }

    @Test
    @DisplayName("Should validate user object state")
    void testUserObjectState() {
        // Test initial empty state
        assertNull(user.getUsername());
        assertNull(user.getPassword());
        assertNull(user.getEmail());
        assertNull(user.getRole());
        
        // Set values and verify state change
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        
        assertNotNull(user.getUsername());
        assertNotNull(user.getEmail());
        assertEquals("testuser", user.getUsername());
        assertEquals("test@example.com", user.getEmail());
    }
}