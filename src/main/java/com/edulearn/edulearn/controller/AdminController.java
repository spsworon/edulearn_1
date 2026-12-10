package com.edulearn.edulearn.controller;

import com.edulearn.edulearn.dto.RegisterRequest;
import com.edulearn.edulearn.dto.UserUpdateRequest;
import com.edulearn.edulearn.entity.Enrollment;
import com.edulearn.edulearn.entity.Role;
import com.edulearn.edulearn.entity.User;
import com.edulearn.edulearn.service.CourseService;
import com.edulearn.edulearn.service.EnrollmentService;
import com.edulearn.edulearn.service.UserService;
import com.edulearn.edulearn.util.SessionUtil;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Everything only the ADMIN can do: dashboard, student CRUD,
 * instructor CRUD and viewing all enrollments.
 * (Course CRUD for the admin is in CourseController.)
 * Base URL: /api/admin
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserService userService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    public AdminController(UserService userService, CourseService courseService, EnrollmentService enrollmentService) {
        this.userService = userService;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
    }

    // GET /api/admin/dashboard
    @GetMapping("/dashboard")
    public Map<String, Object> dashboard(HttpSession session) {
        SessionUtil.requireRole(session, Role.ADMIN);

        Map<String, Object> data = new HashMap<>();
        data.put("totalStudents", userService.countByRole(Role.STUDENT));
        data.put("totalInstructors", userService.countByRole(Role.INSTRUCTOR));
        data.put("totalCourses", courseService.countCourses());
        data.put("totalEnrollments", enrollmentService.countActiveEnrollments());
        data.put("recentEnrollments", enrollmentService.getRecentEnrollments());
        return data;
    }

    // ===================== STUDENTS =====================

    // GET /api/admin/students
    @GetMapping("/students")
    public List<User> getAllStudents(HttpSession session) {
        SessionUtil.requireRole(session, Role.ADMIN);
        return userService.getAllStudents();
    }

    // POST /api/admin/students
    @PostMapping("/students")
    @ResponseStatus(HttpStatus.CREATED)
    public User createStudent(@Valid @RequestBody RegisterRequest request, HttpSession session) {
        SessionUtil.requireRole(session, Role.ADMIN);
        return userService.createStudent(request);
    }

    // ===================== INSTRUCTORS =====================

    // GET /api/admin/instructors
    @GetMapping("/instructors")
    public List<User> getAllInstructors(HttpSession session) {
        SessionUtil.requireRole(session, Role.ADMIN);
        return userService.getAllInstructors();
    }

    // POST /api/admin/instructors
    @PostMapping("/instructors")
    @ResponseStatus(HttpStatus.CREATED)
    public User createInstructor(@Valid @RequestBody RegisterRequest request, HttpSession session) {
        SessionUtil.requireRole(session, Role.ADMIN);
        return userService.createInstructor(request);
    }

    // UPDATE / DELETE any student or instructor ============

    // GET /api/admin/users/{id}
    @GetMapping("/users/{id}")
    public User getUser(@PathVariable Long id, HttpSession session) {
        SessionUtil.requireRole(session, Role.ADMIN);
        return userService.getUserById(id);
    }

    // PUT /api/admin/users/{id}
    @PutMapping("/users/{id}")
    public User updateUser(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request, HttpSession session) {
        SessionUtil.requireRole(session, Role.ADMIN);
        return userService.updateUser(id, request);
    }

    // DELETE /api/admin/users/{id}
    @DeleteMapping("/users/{id}")
    public Map<String, String> deleteUser(@PathVariable Long id, HttpSession session) {
        SessionUtil.requireRole(session, Role.ADMIN);
        userService.deleteUser(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "User deleted");
        return response;
    }

    // ENROLLMENTS

    // GET /api/admin/enrollments
    @GetMapping("/enrollments")
    public List<Enrollment> getAllEnrollments(HttpSession session) {
        SessionUtil.requireRole(session, Role.ADMIN);
        return enrollmentService.getAllEnrollments();
    }
}
