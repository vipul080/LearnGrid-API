package com.lms.repository;

import com.lms.entity.Role;
import com.lms.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoryIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldFindUserByEmail() {

        User user = new User();
        user.setName("Test User");
        user.setEmail("test@example.com");
        user.setPassword("password");
        user.setRole(Role.STUDENT);

        userRepository.save(user);

        Optional<User> foundUser =
                userRepository.findByEmail("test@example.com");

        assertTrue(foundUser.isPresent());
        assertEquals("test@example.com", foundUser.get().getEmail());
    }

    @Test
    void shouldCheckIfEmailExists() {

        User user = new User();
        user.setName("Test User");
        user.setEmail("exists@example.com");
        user.setPassword("password");
        user.setRole(Role.STUDENT);

        userRepository.save(user);

        assertTrue(
                userRepository.existsByEmail("exists@example.com")
        );

        assertFalse(
                userRepository.existsByEmail("doesnotexist@example.com")
        );
    }
}