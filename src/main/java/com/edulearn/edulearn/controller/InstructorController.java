package com.edulearn.edulearn.controller;

import com.edulearn.edulearn.entity.Course;
import com.edulearn.edulearn.entity.Enrollment;
import com.edulearn.edulearn.entity.Role;
import com.edulearn.edulearn.service.CourseService;
import com.edulearn.edulearn.service.EnrollmentService;
import com.edulearn.edulearn.util.SessionUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Instructor dashboard data, the instructor's own courses and the
 * students enrolled in them. (Creating/editing courses is in CourseController.)
 * Base URL: /api/instructor
 */
@RestController
@RequestMapping("/api/instructor")
public class InstructorController {

    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    public InstructorController(CourseService courseService, EnrollmentService enrollmentService) {
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
    }

    // GET /api/instructor/dashboard
    @GetMapping("/dashboard")
    public Map<String, Object> dashboard(HttpSession session) {
        Long instructorId = SessionUtil.requireRole(session, Role.INSTRUCTOR);

        List<Course> myCourses = courseService.getCoursesByInstructor(instructorId);

        Map<String, Object> data = new HashMap<>();
        data.put("totalCourses", myCourses.size());
        data.put("totalEnrolledStudents", enrollmentService.countInstructorEnrollments(instructorId));
        data.put("courses", myCourses);
        return data;
    }

    // GET /api/instructor/courses
    @GetMapping("/courses")
    public List<Course> getMyCourses(HttpSession session) {
        Long instructorId = SessionUtil.requireRole(session, Role.INSTRUCTOR);
        return courseService.getCoursesByInstructor(instructorId);
    }

    // GET /api/instructor/students            -> students in all my courses
    // GET /api/instructor/students?courseId=3 -> students in one of my courses
    @GetMapping("/students")
    public List<Enrollment> getEnrolledStudents(@RequestParam(required = false) Long courseId, HttpSession session) {
        Long instructorId = SessionUtil.requireRole(session, Role.INSTRUCTOR);
        List<Enrollment> all = enrollmentService.getInstructorEnrollments(instructorId);

        if (courseId == null) {
            return all;
        }
        List<Enrollment> filtered = new ArrayList<>();
        for (Enrollment enrollment : all) {
            if (enrollment.getCourse().getId().equals(courseId)) {
                filtered.add(enrollment);
            }
        }
        return filtered;
    }
}
