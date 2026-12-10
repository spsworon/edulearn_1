package com.edulearn.edulearn.config;

import com.edulearn.edulearn.entity.Course;
import com.edulearn.edulearn.entity.Enrollment;
import com.edulearn.edulearn.entity.Role;
import com.edulearn.edulearn.entity.User;
import com.edulearn.edulearn.repository.CourseRepository;
import com.edulearn.edulearn.repository.EnrollmentRepository;
import com.edulearn.edulearn.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Runs once when the application starts.
 * If the database is EMPTY, it adds demo accounts, courses and enrollments
 * so you can log in and try the system immediately.
 *
 * Demo logins:
 *   Admin      : admin@edulearn.com       / admin123
 *   Instructor : instructor1@edulearn.com / instructor123
 *   Student    : student1@edulearn.com    / student123
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      CourseRepository courseRepository,
                      EnrollmentRepository enrollmentRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            System.out.println("EduLearn: database already has data, skipping demo data.");
            return;
        }

        // ---- Admin ----
        userRepository.save(new User("System Admin", "admin@edulearn.com",
                passwordEncoder.encode("admin123"), Role.ADMIN));

        // ---- Instructors ----
        String instructorPassword = passwordEncoder.encode("instructor123");
        User farhana = userRepository.save(new User("Farhana Islam", "instructor1@edulearn.com", instructorPassword, Role.INSTRUCTOR));
        User tanvir = userRepository.save(new User("Tanvir Hasan", "instructor2@edulearn.com", instructorPassword, Role.INSTRUCTOR));
        User sadia = userRepository.save(new User("Sadia Rahman", "instructor3@edulearn.com", instructorPassword, Role.INSTRUCTOR));

        // ---- Students ----
        String studentPassword = passwordEncoder.encode("student123");
        String[] studentNames = {"Arif Hossain", "Nusrat Jahan", "Rafiq Uddin", "Mim Akter", "Sabbir Khan", "Tania Sultana"};
        List<User> students = new ArrayList<>();
        for (int i = 0; i < studentNames.length; i++) {
            String email = "student" + (i + 1) + "@edulearn.com";
            students.add(userRepository.save(new User(studentNames[i], email, studentPassword, Role.STUDENT)));
        }

        // ---- Courses ----
        Course java = courseRepository.save(new Course("Introduction to Java",
                "Start programming with Java: variables, loops, methods, arrays and your first classes.",
                "Programming", farhana));
        Course ds = courseRepository.save(new Course("Data Structures",
                "Arrays, linked lists, stacks, queues, trees and graphs, with Java examples.",
                "Computer Science", tanvir));
        Course db = courseRepository.save(new Course("Database Systems",
                "Relational design, ER diagrams, normalization and SQL queries with MySQL.",
                "Database", farhana));
        Course web = courseRepository.save(new Course("Web Development",
                "Build web pages with HTML, CSS and JavaScript and connect them to a REST API.",
                "Web", sadia));
        Course oop = courseRepository.save(new Course("Object-Oriented Programming",
                "Learn how to design programs with classes and objects. Covers encapsulation, inheritance, "
                        + "polymorphism and abstraction through hands-on Java examples.",
                "Programming", tanvir));
        Course se = courseRepository.save(new Course("Software Engineering",
                "Requirements, design, testing and teamwork in real software projects.",
                "Software", sadia));

        // ---- Enrollments ----
        enrollmentRepository.save(new Enrollment(students.get(0), java));
        enrollmentRepository.save(new Enrollment(students.get(0), ds));
        enrollmentRepository.save(new Enrollment(students.get(0), db));
        enrollmentRepository.save(new Enrollment(students.get(1), java));
        enrollmentRepository.save(new Enrollment(students.get(1), oop));
        enrollmentRepository.save(new Enrollment(students.get(2), ds));
        enrollmentRepository.save(new Enrollment(students.get(2), web));
        enrollmentRepository.save(new Enrollment(students.get(3), oop));
        enrollmentRepository.save(new Enrollment(students.get(4), se));
        enrollmentRepository.save(new Enrollment(students.get(5), java));

        System.out.println("EduLearn: demo data created.");
    }
}
