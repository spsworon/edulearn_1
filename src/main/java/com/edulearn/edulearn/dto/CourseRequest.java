package com.edulearn.edulearn.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data sent by the "Add / Edit course" form.
 * instructorId is only used by the Admin (an instructor always
 * creates courses for himself/herself).
 */
public class CourseRequest {

    @NotBlank(message = "Course title is required")
    @Size(max = 150, message = "Title can be at most 150 characters")
    private String title;

    @Size(max = 1000, message = "Description can be at most 1000 characters")
    private String description;

    @Size(max = 60, message = "Category can be at most 60 characters")
    private String category;

    private Long instructorId;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Long getInstructorId() {
        return instructorId;
    }

    public void setInstructorId(Long instructorId) {
        this.instructorId = instructorId;
    }
}
