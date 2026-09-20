package com.lms.controller;

import com.lms.entity.Course;
import com.lms.entity.Role;
import com.lms.entity.User;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.http.MediaType;
import com.lms.repository.CourseRepository;
import com.lms.repository.EnrollmentRepository;
import com.lms.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CourseControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldRejectUnauthenticatedRequest() throws Exception {
        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowAuthenticatedUserToGetCourses() throws Exception {
        mockMvc.perform(
                        get("/api/courses")
                                .with(user("student@test.com")
                                        .roles("STUDENT"))
                )
                .andExpect(status().isOk());
    }

    @Test
    void shouldAllowTeacherToCreateCourse() throws Exception {

        User teacher = new User(
                "Teacher",
                "teacher@test.com",
                "password",
                Role.TEACHER
        );

        userRepository.save(teacher);

        mockMvc.perform(
                        post("/api/courses")
                                .with(user("teacher@test.com")
                                        .roles("TEACHER"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "title": "Java Spring Boot",
                                "description": "Backend development with Spring Boot"
                            }
                            """)
                )
                .andExpect(status().isCreated());
    }

    @Test
    void shouldRejectStudentFromCreatingCourse() throws Exception {

        mockMvc.perform(
                        post("/api/courses")
                                .with(user("student@test.com")
                                        .roles("STUDENT"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "title": "Java Spring Boot",
                                "description": "Backend development with Spring Boot"
                            }
                            """)
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectStudentFromDeletingCourse() throws Exception {

        mockMvc.perform(
                        delete("/api/courses/1")
                                .with(user("student@test.com")
                                        .roles("STUDENT"))
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowTeacherToDeleteOwnCourse() throws Exception {

        User teacher = new User(
                "Teacher",
                "teacher@test.com",
                "password",
                Role.TEACHER
        );

        teacher = userRepository.save(teacher);

        Course course = new Course(
                "Java Spring Boot",
                "Backend development with Spring Boot"
        );

        course.setInstructor(teacher);
        course = courseRepository.save(course);

        mockMvc.perform(
                        delete("/api/courses/" + course.getId())
                                .with(user("teacher@test.com")
                                        .roles("TEACHER"))
                )
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldRejectTeacherFromDeletingAnotherTeachersCourse() throws Exception {

        User owner = new User(
                "Owner",
                "owner@test.com",
                "password",
                Role.TEACHER
        );

        owner = userRepository.save(owner);

        User otherTeacher = new User(
                "Other Teacher",
                "other@test.com",
                "password",
                Role.TEACHER
        );

        userRepository.save(otherTeacher);

        Course course = new Course(
                "Java Spring Boot",
                "Backend development with Spring Boot"
        );

        course.setInstructor(owner);
        course = courseRepository.save(course);

        mockMvc.perform(
                        delete("/api/courses/" + course.getId())
                                .with(user("other@test.com")
                                        .roles("TEACHER"))
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowTeacherToUpdateOwnCourse() throws Exception {

        User teacher = new User(
                "Teacher",
                "teacher@test.com",
                "password",
                Role.TEACHER
        );

        teacher = userRepository.save(teacher);

        Course course = new Course(
                "Old Title",
                "Old Description"
        );

        course.setInstructor(teacher);
        course = courseRepository.save(course);

        mockMvc.perform(
                        put("/api/courses/" + course.getId())
                                .with(user("teacher@test.com")
                                        .roles("TEACHER"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "title": "Updated Title",
                                "description": "Updated Description"
                            }
                            """)
                )
                .andExpect(status().isOk());
    }

    @Test
    void shouldRejectTeacherFromUpdatingAnotherTeachersCourse() throws Exception {

        User owner = new User(
                "Owner",
                "owner@test.com",
                "password",
                Role.TEACHER
        );

        owner = userRepository.save(owner);

        User otherTeacher = new User(
                "Other Teacher",
                "other@test.com",
                "password",
                Role.TEACHER
        );

        userRepository.save(otherTeacher);

        Course course = new Course(
                "Original Title",
                "Original Description"
        );

        course.setInstructor(owner);
        course = courseRepository.save(course);

        mockMvc.perform(
                        put("/api/courses/" + course.getId())
                                .with(user("other@test.com")
                                        .roles("TEACHER"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "title": "Updated Title",
                                "description": "Updated Description"
                            }
                            """)
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectStudentFromUpdatingCourse() throws Exception {

        mockMvc.perform(
                        put("/api/courses/1")
                                .with(user("student@test.com")
                                        .roles("STUDENT"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "title": "Updated Title",
                                "description": "Updated Description"
                            }
                            """)
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowAuthenticatedUserToGetCourseById() throws Exception {

        User teacher = new User(
                "Teacher",
                "teacher@test.com",
                "password",
                Role.TEACHER
        );

        teacher = userRepository.save(teacher);

        Course course = new Course(
                "Java Spring Boot",
                "Backend development with Spring Boot"
        );

        course.setInstructor(teacher);
        course = courseRepository.save(course);

        mockMvc.perform(
                        get("/api/courses/" + course.getId())
                                .with(user("student@test.com")
                                        .roles("STUDENT"))
                )
                .andExpect(status().isOk());
    }

    @Test
    void shouldAllowTeacherToViewStudentsOfOwnCourse() throws Exception {

        User teacher = new User(
                "Teacher",
                "teacher@test.com",
                "password",
                Role.TEACHER
        );

        teacher = userRepository.save(teacher);

        Course course = new Course(
                "Java Spring Boot",
                "Backend development with Spring Boot"
        );

        course.setInstructor(teacher);
        course = courseRepository.save(course);

        mockMvc.perform(
                        get("/api/courses/" + course.getId() + "/students")
                                .with(user("teacher@test.com")
                                        .roles("TEACHER"))
                )
                .andExpect(status().isOk());
    }

    @Test
    void shouldRejectTeacherFromViewingStudentsOfAnotherTeachersCourse() throws Exception {

        User owner = new User(
                "Owner",
                "owner@test.com",
                "password",
                Role.TEACHER
        );

        owner = userRepository.save(owner);

        User otherTeacher = new User(
                "Other Teacher",
                "other@test.com",
                "password",
                Role.TEACHER
        );

        userRepository.save(otherTeacher);

        Course course = new Course(
                "Java Spring Boot",
                "Backend development with Spring Boot"
        );

        course.setInstructor(owner);
        course = courseRepository.save(course);

        mockMvc.perform(
                        get("/api/courses/" + course.getId() + "/students")
                                .with(user("other@test.com")
                                        .roles("TEACHER"))
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowAdminToViewStudentsOfAnyCourse() throws Exception {

        User teacher = new User(
                "Teacher",
                "teacher@test.com",
                "password",
                Role.TEACHER
        );

        teacher = userRepository.save(teacher);

        User admin = new User(
                "Admin",
                "admin@test.com",
                "password",
                Role.ADMIN
        );

        userRepository.save(admin);

        Course course = new Course(
                "Java Spring Boot",
                "Backend development with Spring Boot"
        );

        course.setInstructor(teacher);
        course = courseRepository.save(course);

        mockMvc.perform(
                        get("/api/courses/" + course.getId() + "/students")
                                .with(user("admin@test.com")
                                        .roles("ADMIN"))
                )
                .andExpect(status().isOk());
    }
}