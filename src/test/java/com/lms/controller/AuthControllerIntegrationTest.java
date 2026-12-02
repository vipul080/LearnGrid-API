package com.lms.controller;

import com.lms.entity.Role;
import com.lms.entity.User;
import com.lms.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import org.springframework.http.MediaType;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void shouldLoginUserSuccessfully() throws Exception {

        User user = new User(
                "Student",
                "student@test.com",
                passwordEncoder.encode("password"),
                Role.STUDENT
        );

        userRepository.save(user);

        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "email": "student@test.com",
                                "password": "password"
                            }
                            """)
                )
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnJwtTokenOnSuccessfulLogin() throws Exception {

        User user = new User(
                "Student",
                "student@test.com",
                passwordEncoder.encode("password"),
                Role.STUDENT
        );

        userRepository.save(user);

        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "email": "student@test.com",
                                "password": "password"
                            }
                            """)
                )
                .andExpect(status().isOk())
                .andExpect(result ->
                        org.junit.jupiter.api.Assertions.assertFalse(
                                result.getResponse().getContentAsString().isBlank()
                        )
                );
    }

    @Test
    void shouldAccessProtectedEndpointWithJwt() throws Exception {

        User user = new User(
                "Student",
                "student@test.com",
                passwordEncoder.encode("password"),
                Role.STUDENT
        );

        userRepository.save(user);

        MvcResult loginResult = mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "email": "student@test.com",
                                "password": "password"
                            }
                            """)
                )
                .andExpect(status().isOk())
                .andReturn();

        String token = loginResult.getResponse().getContentAsString();

        mockMvc.perform(
                        get("/api/users/me")
                                .header("Authorization", "Bearer " + token)
                )
                .andExpect(status().isOk());
    }

    @Test
    void shouldRejectLoginWithInvalidPassword() throws Exception {

        User user = new User(
                "Student",
                "student@test.com",
                passwordEncoder.encode("password"),
                Role.STUDENT
        );

        userRepository.save(user);

        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "email": "student@test.com",
                                "password": "wrong-password"
                            }
                            """)
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectLoginWithUnknownEmail() throws Exception {

        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "email": "doesnotexist@test.com",
                                "password": "password"
                            }
                            """)
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRegisterUserSuccessfully() throws Exception {

        mockMvc.perform(
                        post("/api/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "name": "New Student",
                                "email": "newstudent@test.com",
                                "password": "password",
                                "role": "STUDENT"
                            }
                            """)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void shouldRejectSelfRegistrationAsAdmin() throws Exception {

        mockMvc.perform(
                        post("/api/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "name": "Sneaky",
                                "email": "sneaky@test.com",
                                "password": "password",
                                "role": "ADMIN"
                            }
                            """)
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldDefaultRegistrationRoleToStudent() throws Exception {

        mockMvc.perform(
                        post("/api/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "name": "No Role",
                                "email": "norole@test.com",
                                "password": "password"
                            }
                            """)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("STUDENT"));
    }

    @Test
    void shouldRejectRegistrationWithExistingEmail() throws Exception {

        User existingUser = new User(
                "Existing Student",
                "student@test.com",
                passwordEncoder.encode("password"),
                Role.STUDENT
        );

        userRepository.save(existingUser);

        mockMvc.perform(
                        post("/api/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "name": "Another Student",
                                "email": "student@test.com",
                                "password": "password",
                                "role": "STUDENT"
                            }
                            """)
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectUnauthenticatedRequest() throws Exception {

        mockMvc.perform(
                        get("/api/users/me")
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectStudentJwtFromAdminEndpoint() throws Exception {

        User user = new User(
                "Student",
                "student@test.com",
                passwordEncoder.encode("password"),
                Role.STUDENT
        );

        userRepository.save(user);

        MvcResult loginResult = mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "email": "student@test.com",
                                "password": "password"
                            }
                            """)
                )
                .andExpect(status().isOk())
                .andReturn();

        String token = loginResult.getResponse().getContentAsString();

        mockMvc.perform(
                        get("/api/users/admin")
                                .header("Authorization", "Bearer " + token)
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowAdminJwtToAccessAdminEndpoint() throws Exception {

        User user = new User(
                "Admin",
                "admin@test.com",
                passwordEncoder.encode("password"),
                Role.ADMIN
        );

        userRepository.save(user);

        MvcResult loginResult = mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "email": "admin@test.com",
                                "password": "password"
                            }
                            """)
                )
                .andExpect(status().isOk())
                .andReturn();

        String token = loginResult.getResponse().getContentAsString();

        mockMvc.perform(
                        get("/api/users/admin")
                                .header("Authorization", "Bearer " + token)
                )
                .andExpect(status().isOk());
    }

    @Test
    void shouldRejectInvalidJwt() throws Exception {

        mockMvc.perform(
                        get("/api/users/me")
                                .header(
                                        "Authorization",
                                        "Bearer invalid.jwt.token"
                                )
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectExpiredJwt() throws Exception {

        String secret = "test-secret-key-that-is-at-least-32-characters-long";

        SecretKey key = Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8)
        );

        String expiredToken = Jwts.builder()
                .subject("student@test.com")
                .claim("role", "STUDENT")
                .issuedAt(new Date(System.currentTimeMillis() - 2000))
                .expiration(new Date(System.currentTimeMillis() - 1000))
                .signWith(key)
                .compact();

        mockMvc.perform(
                        get("/api/users/me")
                                .header(
                                        "Authorization",
                                        "Bearer " + expiredToken
                                )
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectJwtSignedWithWrongSecret() throws Exception {

        String wrongSecret = "wrong-secret-key-that-is-at-least-32-chars";

        SecretKey wrongKey = Keys.hmacShaKeyFor(
                wrongSecret.getBytes(StandardCharsets.UTF_8)
        );

        String forgedToken = Jwts.builder()
                .subject("student@test.com")
                .claim("role", "STUDENT")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(wrongKey)
                .compact();

        mockMvc.perform(
                        get("/api/users/me")
                                .header(
                                        "Authorization",
                                        "Bearer " + forgedToken
                                )
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectTamperedJwt() throws Exception {

        String token = Jwts.builder()
                .subject("student@test.com")
                .claim("role", "STUDENT")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(
                        Keys.hmacShaKeyFor(
                                "test-secret-key-that-is-at-least-32-characters-long"
                                        .getBytes(StandardCharsets.UTF_8)
                        )
                )
                .compact();

        String[] parts = token.split("\\.");

        String tamperedPayload = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(
                        "{\"sub\":\"student@test.com\",\"role\":\"ADMIN\"}"
                                .getBytes(StandardCharsets.UTF_8)
                );

        String tamperedToken = parts[0] + "." + tamperedPayload + "." + parts[2];

        mockMvc.perform(
                        get("/api/users/admin")
                                .header(
                                        "Authorization",
                                        "Bearer " + tamperedToken
                                )
                )
                .andExpect(status().isForbidden());
    }
}
