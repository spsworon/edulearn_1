package com.edulearn.edulearn.controller;

import com.edulearn.edulearn.dto.EnrollRequest;
import com.edulearn.edulearn.entity.Enrollment;
import com.edulearn.edulearn.entity.Role;
import com.edulearn.edulearn.exception.ForbiddenException;
import com.edulearn.edulearn.service.EnrollmentService;
import com.edulearn.edulearn.util.SessionUtil;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Enrollment actions.
 *   POST   /api/enrollments              -> student enrolls in a course
 *   PUT    /api/enrollments/{id}/cancel  -> student (own) or admin cancels
 *   DELETE /api/enrollments/{id}         -> admin removes the record completely
 */
@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Enrollment enrollStudent(@Valid @RequestBody EnrollRequest request, HttpSession session) {
        Long studentId = SessionUtil.requireRole(session, Role.STUDENT);
        return enrollmentService.enrollStudent(studentId, request.getCourseId());
    }

    @PutMapping("/{id}/cancel")
    public Enrollment cancelEnrollment(@PathVariable Long id, HttpSession session) {
        Long userId = SessionUtil.requireRole(session, Role.STUDENT, Role.ADMIN);

        if (SessionUtil.getRole(session) == Role.STUDENT) {
            Enrollment enrollment = enrollmentService.getEnrollmentById(id);
            if (!enrollment.getStudent().getId().equals(userId)) {
                throw new ForbiddenException("You can only cancel your own enrollments");
            }
        }
        return enrollmentService.cancelEnrollment(id);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> deleteEnrollment(@PathVariable Long id, HttpSession session) {
        SessionUtil.requireRole(session, Role.ADMIN);
        enrollmentService.deleteEnrollment(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Enrollment deleted");
        return response;
    }
}
