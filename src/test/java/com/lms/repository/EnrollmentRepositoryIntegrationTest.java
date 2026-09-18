package com.lms.repository;

import com.lms.entity.Course;
import com.lms.entity.Enrollment;
import com.lms.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;
import com.lms.entity.Role;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class EnrollmentRepositoryIntegrationTest {

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Test
    void shouldFindEnrollmentByStudentAndCourse() {

        User student = new User();
        student.setName("Test Student");
        student.setEmail("student@test.com");
        student.setPassword("password");
        student.setRole(Role.STUDENT);

        User savedStudent = userRepository.save(student);

        Course course = new Course(
                "Spring Boot Testing",
                "Integration testing course"
        );

        course.setInstructor(savedStudent);

        Course savedCourse = courseRepository.save(course);

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(savedStudent);
        enrollment.setCourse(savedCourse);
        enrollment.setEnrolledAt(LocalDateTime.now());

        enrollmentRepository.save(enrollment);

        assertTrue(
                enrollmentRepository.existsByStudentAndCourse(
                        savedStudent,
                        savedCourse
                )
        );
    }

    @Test
    void shouldFindEnrollmentsByStudent() {

        User student = new User();
        student.setName("Test Student");
        student.setEmail("student2@test.com");
        student.setPassword("password");
        student.setRole(Role.STUDENT);

        User savedStudent = userRepository.save(student);

        User teacher = new User();
        teacher.setName("Test Teacher");
        teacher.setEmail("teacher2@test.com");
        teacher.setPassword("password");
        teacher.setRole(Role.TEACHER);

        User savedTeacher = userRepository.save(teacher);

        Course course1 = new Course(
                "Java",
                "Java course"
        );
        course1.setInstructor(savedTeacher);

        Course course2 = new Course(
                "Spring Boot",
                "Spring Boot course"
        );
        course2.setInstructor(savedTeacher);

        Course savedCourse1 = courseRepository.save(course1);
        Course savedCourse2 = courseRepository.save(course2);

        Enrollment enrollment1 = new Enrollment();
        enrollment1.setStudent(savedStudent);
        enrollment1.setCourse(savedCourse1);
        enrollment1.setEnrolledAt(LocalDateTime.now());

        Enrollment enrollment2 = new Enrollment();
        enrollment2.setStudent(savedStudent);
        enrollment2.setCourse(savedCourse2);
        enrollment2.setEnrolledAt(LocalDateTime.now());

        enrollmentRepository.save(enrollment1);
        enrollmentRepository.save(enrollment2);

        List<Enrollment> enrollments =
                enrollmentRepository.findByStudent(savedStudent);

        assertEquals(2, enrollments.size());
    }

    @Test
    void shouldFindEnrollmentsByCourse() {

        User teacher = new User();
        teacher.setName("Test Teacher");
        teacher.setEmail("teacher3@test.com");
        teacher.setPassword("password");
        teacher.setRole(Role.TEACHER);

        User savedTeacher = userRepository.save(teacher);

        User student1 = new User();
        student1.setName("Student One");
        student1.setEmail("student3@test.com");
        student1.setPassword("password");
        student1.setRole(Role.STUDENT);

        User student2 = new User();
        student2.setName("Student Two");
        student2.setEmail("student4@test.com");
        student2.setPassword("password");
        student2.setRole(Role.STUDENT);

        User savedStudent1 = userRepository.save(student1);
        User savedStudent2 = userRepository.save(student2);

        Course course = new Course(
                "Spring Boot",
                "Spring Boot course"
        );
        course.setInstructor(savedTeacher);

        Course savedCourse = courseRepository.save(course);

        Enrollment enrollment1 = new Enrollment();
        enrollment1.setStudent(savedStudent1);
        enrollment1.setCourse(savedCourse);
        enrollment1.setEnrolledAt(LocalDateTime.now());

        Enrollment enrollment2 = new Enrollment();
        enrollment2.setStudent(savedStudent2);
        enrollment2.setCourse(savedCourse);
        enrollment2.setEnrolledAt(LocalDateTime.now());

        enrollmentRepository.save(enrollment1);
        enrollmentRepository.save(enrollment2);

        List<Enrollment> enrollments =
                enrollmentRepository.findByCourse(savedCourse);

        assertEquals(2, enrollments.size());
    }

    @Test
    void shouldFindEnrollmentByIdAndStudent() {

        User student = new User();
        student.setName("Test Student");
        student.setEmail("student5@test.com");
        student.setPassword("password");
        student.setRole(Role.STUDENT);

        User savedStudent = userRepository.save(student);

        User teacher = new User();
        teacher.setName("Test Teacher");
        teacher.setEmail("teacher5@test.com");
        teacher.setPassword("password");
        teacher.setRole(Role.TEACHER);

        User savedTeacher = userRepository.save(teacher);

        Course course = new Course(
                "Java",
                "Java course"
        );
        course.setInstructor(savedTeacher);

        Course savedCourse = courseRepository.save(course);

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(savedStudent);
        enrollment.setCourse(savedCourse);
        enrollment.setEnrolledAt(LocalDateTime.now());

        Enrollment savedEnrollment =
                enrollmentRepository.save(enrollment);

        Optional<Enrollment> foundEnrollment =
                enrollmentRepository.findByIdAndStudent(
                        savedEnrollment.getId(),
                        savedStudent
                );

        assertTrue(foundEnrollment.isPresent());
        assertEquals(
                savedEnrollment.getId(),
                foundEnrollment.get().getId()
        );
    }
}