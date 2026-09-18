package com.lms.repository;

import com.lms.entity.Course;
import com.lms.entity.Role;
import com.lms.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CourseRepositoryIntegrationTest {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldFindCoursesByInstructor() {

        User teacher = new User();
        teacher.setName("Test Teacher");
        teacher.setEmail("teacher@test.com");
        teacher.setPassword("password");
        teacher.setRole(Role.TEACHER);

        User savedTeacher = userRepository.save(teacher);

        Course course1 = new Course(
                "Spring Boot",
                "Learn Spring Boot"
        );
        course1.setInstructor(savedTeacher);

        Course course2 = new Course(
                "Spring Security",
                "Learn Spring Security"
        );
        course2.setInstructor(savedTeacher);

        courseRepository.save(course1);
        courseRepository.save(course2);

        List<Course> courses =
                courseRepository.findByInstructor(savedTeacher);

        assertEquals(2, courses.size());
        assertTrue(
                courses.stream()
                        .anyMatch(course ->
                                course.getTitle().equals("Spring Boot"))
        );
        assertTrue(
                courses.stream()
                        .anyMatch(course ->
                                course.getTitle().equals("Spring Security"))
        );
    }
}