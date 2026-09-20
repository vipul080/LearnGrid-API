package com.lms.controller;

import com.lms.entity.Role;
import com.lms.entity.User;
import com.lms.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class UserControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldAllowAuthenticatedUserToGetCurrentUser() throws Exception {

        mockMvc.perform(
                        get("/api/users/me")
                                .with(user("student@test.com")
                                        .roles("STUDENT"))
                )
                .andExpect(status().isOk());
    }

    @Test
    void shouldAllowAdminToGetAllUsers() throws Exception {

        mockMvc.perform(
                        get("/api/users")
                                .with(user("admin@test.com")
                                        .roles("ADMIN"))
                )
                .andExpect(status().isOk());
    }

    @Test
    void shouldRejectStudentFromGettingAllUsers() throws Exception {

        mockMvc.perform(
                        get("/api/users")
                                .with(user("student@test.com")
                                        .roles("STUDENT"))
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowAdminToAccessAdminEndpoint() throws Exception {

        mockMvc.perform(
                        get("/api/users/admin")
                                .with(user("admin@test.com")
                                        .roles("ADMIN"))
                )
                .andExpect(status().isOk());
    }

    @Test
    void shouldRejectStudentFromAccessingAdminEndpoint() throws Exception {

        mockMvc.perform(
                        get("/api/users/admin")
                                .with(user("student@test.com")
                                        .roles("STUDENT"))
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowAdminToUpdateUserRole() throws Exception {

        User student = new User(
                "Student",
                "student@test.com",
                "password",
                Role.STUDENT
        );

        student = userRepository.save(student);

        mockMvc.perform(
                        put("/api/users/" + student.getId() + "/role")
                                .with(user("admin@test.com")
                                        .roles("ADMIN"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "role": "TEACHER"
                            }
                            """)
                )
                .andExpect(status().isOk());
    }

    @Test
    void shouldRejectStudentFromUpdatingUserRole() throws Exception {

        mockMvc.perform(
                        put("/api/users/1/role")
                                .with(user("student@test.com")
                                        .roles("STUDENT"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "role": "TEACHER"
                            }
                            """)
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectTeacherFromUpdatingUserRole() throws Exception {

        mockMvc.perform(
                        put("/api/users/1/role")
                                .with(user("teacher@test.com")
                                        .roles("TEACHER"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "role": "STUDENT"
                            }
                            """)
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectUnauthenticatedUserFromGettingCurrentUser() throws Exception {

        mockMvc.perform(
                        get("/api/users/me")
                )
                .andExpect(status().isForbidden());
    }
}
