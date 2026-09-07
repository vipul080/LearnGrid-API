package com.lms;

import com.lms.entity.Role;
import com.lms.exception.ForbiddenException;
import com.lms.exception.ResourceNotFoundException;
import com.lms.repository.CourseRepository;
import com.lms.repository.UserRepository;
import com.lms.service.CourseService;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;

import com.lms.dto.CourseRequestDTO;
import com.lms.entity.Course;
import com.lms.entity.User;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CourseService courseService;

    @Test
    void createCourse_shouldAssignInstructorAndSaveCourse() {

        User instructor = new User();
        instructor.setEmail("teacher@example.com");

        CourseRequestDTO request = new CourseRequestDTO();
        request.setTitle("Spring Boot");
        request.setDescription("Learn Spring Boot");

        when(userRepository.findByEmail("teacher@example.com"))
                .thenReturn(Optional.of(instructor));

        Course savedCourse = new Course(
                "Spring Boot",
                "Learn Spring Boot"
        );
        savedCourse.setInstructor(instructor);

        when(courseRepository.save(any(Course.class)))
                .thenReturn(savedCourse);

        Course result = courseService.createCourse(
                request,
                "teacher@example.com"
        );

        assertEquals("Spring Boot", result.getTitle());
        assertEquals("Learn Spring Boot", result.getDescription());
        assertEquals(instructor, result.getInstructor());

        verify(userRepository).findByEmail("teacher@example.com");
        verify(courseRepository).save(any(Course.class));
    }

    @Test
    void createCourse_shouldThrowWhenInstructorDoesNotExist() {

        CourseRequestDTO request = new CourseRequestDTO();
        request.setTitle("Spring Boot");
        request.setDescription("Learn Spring Boot");

        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> courseService.createCourse(
                        request,
                        "unknown@example.com"
                )
        );

        verify(userRepository).findByEmail("unknown@example.com");

        verify(courseRepository, never())
                .save(any(Course.class));
    }

    @Test
    void deleteCourse_shouldThrowWhenTeacherDoesNotOwnCourse() {

        User teacher = mock(User.class);
        User otherTeacher = mock(User.class);

        when(teacher.getId()).thenReturn(1L);
        when(teacher.getRole()).thenReturn(Role.TEACHER);

        when(otherTeacher.getId()).thenReturn(2L);

        Course course = new Course(
                "Spring Boot",
                "Learn Spring Boot"
        );
        course.setInstructor(otherTeacher);

        when(userRepository.findByEmail("teacher1@example.com"))
                .thenReturn(Optional.of(teacher));

        when(courseRepository.findById(1L))
                .thenReturn(Optional.of(course));

        assertThrows(
                ForbiddenException.class,
                () -> courseService.deleteCourse(
                        1L,
                        "teacher1@example.com"
                )
        );

        verify(courseRepository, never())
                .delete(any(Course.class));
    }

    @Test
    void deleteCourse_shouldDeleteWhenTeacherOwnsCourse() {

        User teacher = mock(User.class);

        when(teacher.getId()).thenReturn(1L);
        when(teacher.getRole()).thenReturn(Role.TEACHER);

        Course course = new Course(
                "Spring Boot",
                "Learn Spring Boot"
        );
        course.setInstructor(teacher);

        when(userRepository.findByEmail("teacher@example.com"))
                .thenReturn(Optional.of(teacher));

        when(courseRepository.findById(1L))
                .thenReturn(Optional.of(course));

        courseService.deleteCourse(
                1L,
                "teacher@example.com"
        );

        verify(courseRepository).delete(course);
    }

    @Test
    void updateCourse_shouldThrowWhenTeacherDoesNotOwnCourse() {

        User teacher = mock(User.class);
        User otherTeacher = mock(User.class);

        when(teacher.getId()).thenReturn(1L);
        when(teacher.getRole()).thenReturn(Role.TEACHER);

        when(otherTeacher.getId()).thenReturn(2L);

        Course course = new Course(
                "Spring Boot",
                "Old description"
        );
        course.setInstructor(otherTeacher);

        CourseRequestDTO request = new CourseRequestDTO();
        request.setTitle("Updated Spring Boot");
        request.setDescription("Updated description");

        when(userRepository.findByEmail("teacher@example.com"))
                .thenReturn(Optional.of(teacher));

        when(courseRepository.findById(1L))
                .thenReturn(Optional.of(course));

        assertThrows(
                ForbiddenException.class,
                () -> courseService.updateCourse(
                        1L,
                        request,
                        "teacher@example.com"
                )
        );

        verify(courseRepository, never())
                .save(any(Course.class));
    }

}