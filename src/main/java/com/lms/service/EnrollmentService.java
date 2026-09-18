package com.lms.service;

import com.lms.dto.StudentResponseDTO;
import com.lms.entity.Course;
import com.lms.entity.Enrollment;
import com.lms.entity.EnrollmentStatus;
import com.lms.entity.User;
import com.lms.exception.AlreadyEnrolledException;
import com.lms.exception.ForbiddenException;
import com.lms.exception.ResourceNotFoundException;
import com.lms.repository.CourseRepository;
import com.lms.repository.EnrollmentRepository;
import com.lms.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final NotificationService notificationService;

    public EnrollmentService(
            EnrollmentRepository enrollmentRepository,
            UserRepository userRepository,
            CourseRepository courseRepository, NotificationService notificationService) {

        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.notificationService = notificationService;
    }

    public Enrollment enrollStudent(String email, Long courseId) {

        User student = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        if (enrollmentRepository.existsByStudentAndCourse(student, course)) {
            throw new AlreadyEnrolledException(
                    "Student is already enrolled in this course"
            );
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setEnrolledAt(LocalDateTime.now());
        //enrollment.setStatus(EnrollmentStatus.ACTIVE);

        Enrollment savedEnrollment = enrollmentRepository.save(enrollment);

        notificationService.sendEnrollmentConfirmation(
                student.getEmail(),
                course.getTitle()
        );

        return savedEnrollment;
    }

    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepository.findAll();
    }

    public List<Enrollment> getMyEnrollments(String email) {

        User student = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return enrollmentRepository.findByStudent(student);
    }

    public void cancelEnrollment(Long enrollmentId, String email) {

        User student = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Enrollment enrollment = enrollmentRepository
                .findByIdAndStudent(enrollmentId, student)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Enrollment not found"
                ));

        enrollmentRepository.delete(enrollment);
    }

    public List<StudentResponseDTO> getStudentsForCourse(
            Long courseId,
            String email
    ) {

        User teacher = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Course not found")
                );


        if (teacher.getRole().name().equals("TEACHER")
                && !course.getInstructor().getId().equals(teacher.getId())) {

            throw new ForbiddenException(
                    "You cannot view students of another teacher's course"
            );
        }


        return enrollmentRepository.findByCourse(course)
                .stream()
                .map(enrollment ->
                        new StudentResponseDTO(enrollment.getStudent())
                )
                .toList();
    }
}