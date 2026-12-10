package com.edulearn.edulearn.controller;

import com.edulearn.edulearn.entity.Enrollment;
import com.edulearn.edulearn.entity.Role;
import com.edulearn.edulearn.service.CourseService;
import com.edulearn.edulearn.service.EnrollmentService;
import com.edulearn.edulearn.util.SessionUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Student dashboard data and "My Courses".
 * (Browsing courses uses CourseController, enrolling uses EnrollmentController.)
 * Base URL: /api/student
 */
@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    public StudentController(CourseService courseService, EnrollmentService enrollmentService) {
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
    }

    // GET /api/student/dashboard
    @GetMapping("/dashboard")
    public Map<String, Object> dashboard(HttpSession session) {
        Long studentId = SessionUtil.requireRole(session, Role.STUDENT);

        Map<String, Object> data = new HashMap<>();
        data.put("enrolledCourses", enrollmentService.countStudentEnrollments(studentId));
        data.put("availableCourses", courseService.countCourses());
        data.put("enrollments", enrollmentService.getStudentEnrollments(studentId));
        return data;
    }

    // GET /api/student/my-courses
    @GetMapping("/my-courses")
    public List<Enrollment> getMyCourses(HttpSession session) {
        Long studentId = SessionUtil.requireRole(session, Role.STUDENT);
        return enrollmentService.getStudentEnrollments(studentId);
    }
}
