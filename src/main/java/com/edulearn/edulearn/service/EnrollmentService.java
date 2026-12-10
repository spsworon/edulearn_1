package com.edulearn.edulearn.service;

import com.edulearn.edulearn.entity.Enrollment;

import java.util.List;

/**
 * OOP - ABSTRACTION
 * Enrollment operations: connect a student with a course.
 */
public interface EnrollmentService {

    Enrollment enrollStudent(Long studentId, Long courseId);

    Enrollment cancelEnrollment(Long enrollmentId);

    void deleteEnrollment(Long enrollmentId);

    Enrollment getEnrollmentById(Long enrollmentId);

    List<Enrollment> getAllEnrollments();

    List<Enrollment> getRecentEnrollments();

    List<Enrollment> getStudentEnrollments(Long studentId);

    List<Enrollment> getInstructorEnrollments(Long instructorId);

    long countActiveEnrollments();

    long countStudentEnrollments(Long studentId);

    long countInstructorEnrollments(Long instructorId);
}
