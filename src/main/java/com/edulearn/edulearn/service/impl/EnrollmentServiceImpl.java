package com.edulearn.edulearn.service.impl;

import com.edulearn.edulearn.entity.Course;
import com.edulearn.edulearn.entity.Enrollment;
import com.edulearn.edulearn.entity.EnrollmentStatus;
import com.edulearn.edulearn.entity.Role;
import com.edulearn.edulearn.entity.User;
import com.edulearn.edulearn.exception.BadRequestException;
import com.edulearn.edulearn.exception.ResourceNotFoundException;
import com.edulearn.edulearn.repository.CourseRepository;
import com.edulearn.edulearn.repository.EnrollmentRepository;
import com.edulearn.edulearn.repository.UserRepository;
import com.edulearn.edulearn.service.EnrollmentService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    public EnrollmentServiceImpl(EnrollmentRepository enrollmentRepository,
                                 UserRepository userRepository,
                                 CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
    }

    @Override
    public Enrollment enrollStudent(Long studentId, Long courseId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        if (student.getRole() != Role.STUDENT) {
            throw new BadRequestException("Only students can enroll in courses");
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        // Has this student been in this course before?
        Optional<Enrollment> existing = enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId);
        if (existing.isPresent()) {
            Enrollment old = existing.get();
            if (old.isActive()) {
                throw new BadRequestException("You are already enrolled in this course");
            }
            // It was cancelled before -> make it active again
            old.setStatus(EnrollmentStatus.ACTIVE);
            return enrollmentRepository.save(old);
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        return enrollmentRepository.save(enrollment);
    }

    @Override
    public Enrollment cancelEnrollment(Long enrollmentId) {
        Enrollment enrollment = getEnrollmentById(enrollmentId);
        if (!enrollment.isActive()) {
            throw new BadRequestException("This enrollment is already cancelled");
        }
        enrollment.setStatus(EnrollmentStatus.CANCELLED);
        return enrollmentRepository.save(enrollment);
    }

    @Override
    public void deleteEnrollment(Long enrollmentId) {
        Enrollment enrollment = getEnrollmentById(enrollmentId);
        enrollmentRepository.delete(enrollment);
    }

    @Override
    public Enrollment getEnrollmentById(Long enrollmentId) {
        return enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));
    }

    @Override
    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepository.findAllByOrderByIdDesc();
    }

    @Override
    public List<Enrollment> getRecentEnrollments() {
        // COLLECTIONS: keep only the active ones in a new ArrayList
        List<Enrollment> recent = new ArrayList<>();
        for (Enrollment enrollment : enrollmentRepository.findTop6ByOrderByIdDesc()) {
            if (enrollment.isActive()) {
                recent.add(enrollment);
            }
        }
        return recent;
    }

    @Override
    public List<Enrollment> getStudentEnrollments(Long studentId) {
        return enrollmentRepository.findByStudentIdAndStatusOrderByIdDesc(studentId, EnrollmentStatus.ACTIVE);
    }

    @Override
    public List<Enrollment> getInstructorEnrollments(Long instructorId) {
        return enrollmentRepository.findByCourseInstructorIdAndStatusOrderByIdDesc(instructorId, EnrollmentStatus.ACTIVE);
    }

    @Override
    public long countActiveEnrollments() {
        return enrollmentRepository.countByStatus(EnrollmentStatus.ACTIVE);
    }

    @Override
    public long countStudentEnrollments(Long studentId) {
        return enrollmentRepository.countByStudentIdAndStatus(studentId, EnrollmentStatus.ACTIVE);
    }

    @Override
    public long countInstructorEnrollments(Long instructorId) {
        return enrollmentRepository.countByCourseInstructorIdAndStatus(instructorId, EnrollmentStatus.ACTIVE);
    }
}
