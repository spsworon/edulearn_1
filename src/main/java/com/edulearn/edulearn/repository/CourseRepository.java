package com.edulearn.edulearn.repository;

import com.edulearn.edulearn.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Talks to the "courses" table.
 */
public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findAllByOrderByIdAsc();

    List<Course> findByInstructorIdOrderByIdAsc(Long instructorId);

    // Search by title OR category, ignoring upper/lower case
    List<Course> findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCaseOrderByIdAsc(String title, String category);

    long countByInstructorId(Long instructorId);
}
