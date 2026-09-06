package com.lms;

import com.lms.entity.Role;
import com.lms.entity.User;
import com.lms.repository.UserRepository;
import com.lms.service.UserService;
import com.lms.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import com.lms.exception.BadRequestException;

import java.util.Optional;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UserService userService;

    @Test
    void registerUser_shouldEncryptPasswordAndSaveUser() {

        User user = new User();
        user.setName("Test User");
        user.setEmail("test@example.com");
        user.setPassword("password");

        when(userRepository.existsByEmail(user.getEmail())).thenReturn(false);
        when(passwordEncoder.encode("password")).thenReturn("hashedPassword");
        when(userRepository.save(user)).thenReturn(user);

        User result = userService.registerUser(user);

        assertEquals(user, result);
        assertEquals("hashedPassword", result.getPassword());

        verify(userRepository).existsByEmail("test@example.com");
        verify(passwordEncoder).encode("password");
        verify(userRepository).save(user);
    }

    @Test
    void registerUser_shouldThrowWhenEmailAlreadyExists() {

        User user = new User();
        user.setName("Test User");
        user.setEmail("test@example.com");
        user.setPassword("password");

        when(userRepository.existsByEmail(user.getEmail())).thenReturn(true);

        assertThrows(
                BadRequestException.class,
                () -> userService.registerUser(user)
        );

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void login_shouldReturnJwtTokenForValidCredentials() {

        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword("hashedPassword");
        user.setRole(Role.STUDENT);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("password", "hashedPassword"))
                .thenReturn(true);

        when(jwtService.generateToken("test@example.com", "STUDENT"))
                .thenReturn("mock-jwt-token");

        String result = userService.login(
                "test@example.com",
                "password"
        );

        assertEquals("mock-jwt-token", result);

        verify(userRepository).findByEmail("test@example.com");
        verify(passwordEncoder).matches("password", "hashedPassword");
        verify(jwtService).generateToken("test@example.com", "STUDENT");
    }

    @Test
    void login_shouldThrowWhenPasswordIsIncorrect() {

        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword("hashedPassword");
        user.setRole(Role.STUDENT);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("wrongPassword", "hashedPassword"))
                .thenReturn(false);

        assertThrows(
                BadRequestException.class,
                () -> userService.login(
                        "test@example.com",
                        "wrongPassword"
                )
        );

        verify(userRepository).findByEmail("test@example.com");
        verify(passwordEncoder).matches("wrongPassword", "hashedPassword");

        verify(jwtService, never())
                .generateToken(anyString(), anyString());
    }

    @Test
    void login_shouldThrowWhenEmailDoesNotExist() {

        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                BadRequestException.class,
                () -> userService.login(
                        "unknown@example.com",
                        "password"
                )
        );

        verify(userRepository).findByEmail("unknown@example.com");

        verify(passwordEncoder, never())
                .matches(anyString(), anyString());

        verify(jwtService, never())
                .generateToken(anyString(), anyString());
    }

}