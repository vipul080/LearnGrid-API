package com.lms.service;

import com.lms.exception.AlreadyEnrolledException;
import com.lms.exception.ResourceNotFoundException;
import com.lms.repository.CourseRepository;
import com.lms.repository.EnrollmentRepository;
import com.lms.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.lms.entity.Course;
import com.lms.entity.Enrollment;
import com.lms.entity.User;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private EnrollmentService enrollmentService;

    @Test
    void enrollStudent_shouldCreateAndSaveEnrollment() {

        User student = mock(User.class);
        Course course = new Course(
                "Spring Boot",
                "Learn Spring Boot"
        );

        when(userRepository.findByEmail("student@example.com"))
                .thenReturn(Optional.of(student));

        when(courseRepository.findById(1L))
                .thenReturn(Optional.of(course));

        when(enrollmentRepository.existsByStudentAndCourse(student, course))
                .thenReturn(false);

        when(enrollmentRepository.save(any(Enrollment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Enrollment result = enrollmentService.enrollStudent(
                "student@example.com",
                1L
        );

        assertEquals(student, result.getStudent());
        assertEquals(course, result.getCourse());

        verify(userRepository).findByEmail("student@example.com");
        verify(courseRepository).findById(1L);
        verify(enrollmentRepository)
                .existsByStudentAndCourse(student, course);
        verify(enrollmentRepository).save(any(Enrollment.class));
    }

    @Test
    void enrollStudent_shouldThrowWhenStudentIsAlreadyEnrolled() {

        User student = mock(User.class);

        Course course = new Course(
                "Spring Boot",
                "Learn Spring Boot"
        );

        when(userRepository.findByEmail("student@example.com"))
                .thenReturn(Optional.of(student));

        when(courseRepository.findById(1L))
                .thenReturn(Optional.of(course));

        when(enrollmentRepository.existsByStudentAndCourse(student, course))
                .thenReturn(true);

        assertThrows(
                AlreadyEnrolledException.class,
                () -> enrollmentService.enrollStudent(
                        "student@example.com",
                        1L
                )
        );

        verify(enrollmentRepository)
                .existsByStudentAndCourse(student, course);

        verify(enrollmentRepository, never())
                .save(any(Enrollment.class));
    }

    @Test
    void cancelEnrollment_shouldDeleteStudentEnrollment() {

        User student = mock(User.class);

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);

        when(userRepository.findByEmail("student@example.com"))
                .thenReturn(Optional.of(student));

        when(enrollmentRepository.findByIdAndStudent(1L, student))
                .thenReturn(Optional.of(enrollment));

        enrollmentService.cancelEnrollment(
                1L,
                "student@example.com"
        );

        verify(userRepository).findByEmail("student@example.com");

        verify(enrollmentRepository)
                .findByIdAndStudent(1L, student);

        verify(enrollmentRepository)
                .delete(enrollment);
    }

    @Test
    void cancelEnrollment_shouldThrowWhenEnrollmentDoesNotBelongToStudent() {

        User student = mock(User.class);

        when(userRepository.findByEmail("student@example.com"))
                .thenReturn(Optional.of(student));

        when(enrollmentRepository.findByIdAndStudent(1L, student))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> enrollmentService.cancelEnrollment(
                        1L,
                        "student@example.com"
                )
        );

        verify(userRepository).findByEmail("student@example.com");

        verify(enrollmentRepository)
                .findByIdAndStudent(1L, student);

        verify(enrollmentRepository, never())
                .delete(any(Enrollment.class));
    }

}