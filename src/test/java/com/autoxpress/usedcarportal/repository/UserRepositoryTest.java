package com.autoxpress.usedcarportal.repository;

import com.autoxpress.usedcarportal.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.sql.Timestamp;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    @Test
    public void testFindByUsername() {
        // Given
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("password");
        user.setEmail("test@example.com");
        user.setRole("ROLE_USER");
        user.setPhone("123456789");
        user.setCreatedAt(Timestamp.from(Instant.now()));
        user.setUpdatedAt(Timestamp.from(Instant.now()));
        entityManager.persistAndFlush(user);

        // When
        User found = userRepository.findByUsername("testuser");

        // Then
        assertThat(found).isNotNull();
        assertThat(found.getUsername()).isEqualTo("testuser");
        assertThat(found.getEmail()).isEqualTo("test@example.com");
    }

    @Test
    public void testFindByEmail() {
        // Given
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("password");
        user.setEmail("test@example.com");
        user.setRole("ROLE_USER");
        user.setPhone("123456789");
        user.setCreatedAt(Timestamp.from(Instant.now()));
        user.setUpdatedAt(Timestamp.from(Instant.now()));
        entityManager.persistAndFlush(user);

        // When
        User found = userRepository.findByEmail("test@example.com");

        // Then
        assertThat(found).isNotNull();
        assertThat(found.getUsername()).isEqualTo("testuser");
        assertThat(found.getEmail()).isEqualTo("test@example.com");
    }

    @Test
    public void testFindByUsernameNotFound() {
        // When
        User found = userRepository.findByUsername("nonexistent");

        // Then
        assertThat(found).isNull();
    }

    @Test
    public void testFindByEmailNotFound() {
        // When
        User found = userRepository.findByEmail("nonexistent@example.com");

        // Then
        assertThat(found).isNull();
    }
}