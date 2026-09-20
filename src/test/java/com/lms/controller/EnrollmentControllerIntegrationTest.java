package com.lms.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

import com.lms.entity.Course;
import com.lms.entity.Enrollment;
import com.lms.entity.Role;
import com.lms.entity.User;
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


@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class EnrollmentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Test
    void shouldAllowStudentToEnrollInCourse() throws Exception {
        User teacher = new User(
                "Teacher",
                "teacher@test.com",
                "password",
                Role.TEACHER
        );

        teacher = userRepository.save(teacher);

        User student = new User(
                "Student",
                "student@test.com",
                "password",
                Role.STUDENT
        );

        student = userRepository.save(student);

        Course course = new Course(
                "Java Spring Boot",
                "Backend development with Spring Boot"
        );

        course.setInstructor(teacher);
        course = courseRepository.save(course);
        mockMvc.perform(
                        post("/api/enrollments/1")
                                .with(user("student@test.com")
                                        .roles("STUDENT"))
                )
                .andExpect(status().isCreated());
    }

    @Test
    void shouldRejectTeacherFromEnrolling() throws Exception {

        mockMvc.perform(
                        post("/api/enrollments/1")
                                .with(user("teacher@test.com")
                                        .roles("TEACHER"))
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowStudentToGetMyEnrollments() throws Exception {

        User student = new User(
                "Student",
                "student@test.com",
                "password",
                Role.STUDENT
        );

        userRepository.save(student);

        mockMvc.perform(
                        get("/api/enrollments/my")
                                .with(user("student@test.com")
                                        .roles("STUDENT"))
                )
                .andExpect(status().isOk());
    }

    @Test
    void shouldRejectTeacherFromGettingMyEnrollments() throws Exception {

        mockMvc.perform(
                        get("/api/enrollments/my")
                                .with(user("teacher@test.com")
                                        .roles("TEACHER"))
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowStudentToCancelEnrollment() throws Exception {

        User teacher = new User(
                "Teacher",
                "teacher@test.com",
                "password",
                Role.TEACHER
        );

        teacher = userRepository.save(teacher);

        User student = new User(
                "Student",
                "student@test.com",
                "password",
                Role.STUDENT
        );

        student = userRepository.save(student);

        Course course = new Course(
                "Java Spring Boot",
                "Backend development with Spring Boot"
        );

        course.setInstructor(teacher);
        course = courseRepository.save(course);

        Enrollment enrollment = new Enrollment(student, course);
        enrollment = enrollmentRepository.save(enrollment);

        mockMvc.perform(
                        delete("/api/enrollments/" + enrollment.getId())
                                .with(user("student@test.com")
                                        .roles("STUDENT"))
                )
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldRejectTeacherFromCancelingEnrollment() throws Exception {

        mockMvc.perform(
                        delete("/api/enrollments/1")
                                .with(user("teacher@test.com")
                                        .roles("TEACHER"))
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowAdminToGetAllEnrollments() throws Exception {

        mockMvc.perform(
                        get("/api/enrollments")
                                .with(user("admin@test.com")
                                        .roles("ADMIN"))
                )
                .andExpect(status().isOk());
    }

    @Test
    void shouldRejectStudentFromGettingAllEnrollments() throws Exception {

        mockMvc.perform(
                        get("/api/enrollments")
                                .with(user("student@test.com")
                                        .roles("STUDENT"))
                )
                .andExpect(status().isForbidden());
    }
}
