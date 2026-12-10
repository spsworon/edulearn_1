package com.edulearn.edulearn.repository;

import com.edulearn.edulearn.entity.Enrollment;
import com.edulearn.edulearn.entity.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Talks to the "enrollments" table.
 */
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    List<Enrollment> findAllByOrderByIdDesc();

    List<Enrollment> findTop6ByOrderByIdDesc();

    List<Enrollment> findByStudentIdAndStatusOrderByIdDesc(Long studentId, EnrollmentStatus status);

    List<Enrollment> findByCourseInstructorIdAndStatusOrderByIdDesc(Long instructorId, EnrollmentStatus status);

    List<Enrollment> findByCourseId(Long courseId);

    List<Enrollment> findByStudentId(Long studentId);

    Optional<Enrollment> findByStudentIdAndCourseId(Long studentId, Long courseId);

    long countByStatus(EnrollmentStatus status);

    long countByCourseIdAndStatus(Long courseId, EnrollmentStatus status);

    long countByStudentIdAndStatus(Long studentId, EnrollmentStatus status);

    long countByCourseInstructorIdAndStatus(Long instructorId, EnrollmentStatus status);
}
