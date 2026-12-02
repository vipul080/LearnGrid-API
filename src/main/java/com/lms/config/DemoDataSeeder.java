package com.lms.config;

import com.lms.entity.Course;
import com.lms.entity.Role;
import com.lms.entity.User;
import com.lms.repository.CourseRepository;
import com.lms.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds demo accounts and sample courses so the live API can be tried from Swagger UI.
 * Enabled only when app.demo.seed=true. Safe to run on every start: existing records are kept.
 */
@Component
@ConditionalOnProperty(name = "app.demo.seed", havingValue = "true")
public class DemoDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final PasswordEncoder passwordEncoder;
    private final String demoPassword;
    private final String adminEmail;
    private final String adminPassword;

    public DemoDataSeeder(UserRepository userRepository,
                          CourseRepository courseRepository,
                          PasswordEncoder passwordEncoder,
                          @Value("${app.demo.password:demo1234}") String demoPassword,
                          @Value("${app.demo.admin-email:}") String adminEmail,
                          @Value("${app.demo.admin-password:}") String adminPassword) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.passwordEncoder = passwordEncoder;
        this.demoPassword = demoPassword;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(ApplicationArguments args) {

        User teacher = ensureUser("Demo Teacher", "teacher@learngrid.dev", demoPassword, Role.TEACHER);
        ensureUser("Demo Student", "student@learngrid.dev", demoPassword, Role.STUDENT);

        // The admin account is private: created only when its credentials are configured.
        if (!adminEmail.isBlank() && !adminPassword.isBlank()) {
            ensureUser("Admin", adminEmail, adminPassword, Role.ADMIN);
        }

        if (courseRepository.count() == 0) {
            seedCourse(teacher, "Java Fundamentals",
                    "Variables, control flow, OOP, collections and exceptions in modern Java.");
            seedCourse(teacher, "Spring Boot REST APIs",
                    "Build layered REST APIs with Spring Boot, JPA, validation and error handling.");
            seedCourse(teacher, "Securing APIs with JWT",
                    "Stateless authentication, BCrypt, role-based access and method security.");
            seedCourse(teacher, "Docker for Java Developers",
                    "Containerize Spring Boot apps and run them with PostgreSQL using Docker Compose.");
            log.info("Seeded demo courses");
        }
    }

    private User ensureUser(String name, String email, String rawPassword, Role role) {
        return userRepository.findByEmail(email).orElseGet(() -> {
            log.info("Seeding demo user {} ({})", email, role);
            return userRepository.save(new User(name, email, passwordEncoder.encode(rawPassword), role));
        });
    }

    private void seedCourse(User instructor, String title, String description) {
        Course course = new Course(title, description);
        course.setInstructor(instructor);
        courseRepository.save(course);
    }
}
