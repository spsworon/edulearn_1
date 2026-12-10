package com.edulearn.edulearn.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Data sent when a student clicks "Enroll".
 */
public class EnrollRequest {

    @NotNull(message = "Course id is required")
    private Long courseId;

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }
}
