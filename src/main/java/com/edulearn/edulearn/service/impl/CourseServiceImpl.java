package com.edulearn.edulearn.service.impl;

import com.edulearn.edulearn.dto.CourseRequest;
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
import com.edulearn.edulearn.service.CourseService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * OOP - POLYMORPHISM
 * CourseServiceImpl implements the CourseService interface.
 * The controller works with the interface type (CourseService),
 * and this class supplies the real behaviour through @Override.
 */
@Service
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;

    public CourseServiceImpl(CourseRepository courseRepository,
                             UserRepository userRepository,
                             EnrollmentRepository enrollmentRepository) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Override
    public List<Course> getAllCourses() {
        List<Course> courses = courseRepository.findAllByOrderByIdAsc();
        addEnrolledCounts(courses);
        return courses;
    }

    @Override
    public List<Course> searchCourses(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return getAllCourses();
        }
        String text = keyword.trim();
        List<Course> courses = courseRepository
                .findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCaseOrderByIdAsc(text, text);
        addEnrolledCounts(courses);
        return courses;
    }

    @Override
    public List<Course> getCoursesByInstructor(Long instructorId) {
        List<Course> courses = courseRepository.findByInstructorIdOrderByIdAsc(instructorId);
        addEnrolledCounts(courses);
        return courses;
    }

    @Override
    public Course getCourseById(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        course.setEnrolledCount(enrollmentRepository.countByCourseIdAndStatus(id, EnrollmentStatus.ACTIVE));
        return course;
    }

    @Override
    public Course createCourse(Course course) {
        if (course.getInstructor() == null) {
            throw new BadRequestException("A course must have an instructor");
        }
        return courseRepository.save(course);
    }

    // OVERLOADED version: builds the Course object from the form data
    @Override
    public Course createCourse(CourseRequest request, Long instructorId) {
        User instructor = findInstructor(instructorId);
        Course course = new Course(
                request.getTitle().trim(),
                clean(request.getDescription()),
                clean(request.getCategory()),
                instructor);
        return createCourse(course); // calls the first version
    }

    @Override
    public Course updateCourse(Long id, CourseRequest request) {
        Course course = getCourseById(id);
        course.setTitle(request.getTitle().trim());
        course.setDescription(clean(request.getDescription()));
        course.setCategory(clean(request.getCategory()));

        // Only the admin sends instructorId (to move a course to another instructor)
        if (request.getInstructorId() != null) {
            course.setInstructor(findInstructor(request.getInstructorId()));
        }
        Course saved = courseRepository.save(course);
        saved.setEnrolledCount(course.getEnrolledCount());
        return saved;
    }

    @Override
    @Transactional
    public void deleteCourse(Long id) {
        Course course = getCourseById(id);
        // First remove the enrollments of this course, then the course itself
        List<Enrollment> enrollments = enrollmentRepository.findByCourseId(id);
        enrollmentRepository.deleteAll(enrollments);
        courseRepository.delete(course);
    }

    @Override
    public long countCourses() {
        return courseRepository.count();
    }

    // ===== private helper methods =====

    private User findInstructor(Long instructorId) {
        if (instructorId == null) {
            throw new BadRequestException("Please choose an instructor");
        }
        User instructor = userRepository.findById(instructorId)
                .orElseThrow(() -> new ResourceNotFoundException("Instructor not found"));
        if (instructor.getRole() != Role.INSTRUCTOR) {
            throw new BadRequestException("The selected user is not an instructor");
        }
        return instructor;
    }

    private void addEnrolledCounts(List<Course> courses) {
        for (Course course : courses) {
            long count = enrollmentRepository.countByCourseIdAndStatus(course.getId(), EnrollmentStatus.ACTIVE);
            course.setEnrolledCount(count);
        }
    }

    private String clean(String text) {
        return (text == null) ? "" : text.trim();
    }
}
