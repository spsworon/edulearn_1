package com.edulearn.edulearn.service;

import com.edulearn.edulearn.dto.CourseRequest;
import com.edulearn.edulearn.entity.Course;

import java.util.List;

/**
 * OOP - ABSTRACTION
 * Declares the course operations (CRUD). Other classes (controllers)
 * only depend on this simple contract, not on the implementation.
 */
public interface CourseService {

    List<Course> getAllCourses();

    List<Course> searchCourses(String keyword);

    List<Course> getCoursesByInstructor(Long instructorId);

    Course getCourseById(Long id);

    Course createCourse(Course course);

    // Method OVERLOADING: same name, different parameters
    Course createCourse(CourseRequest request, Long instructorId);

    Course updateCourse(Long id, CourseRequest request);

    void deleteCourse(Long id);

    long countCourses();
}
