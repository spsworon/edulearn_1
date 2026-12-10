package com.edulearn.edulearn.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

/**
 * A course that students can enroll in.
 * Relationship: many courses belong to one instructor (Many-to-One).
 */
@Entity
@Table(name = "courses")
public class Course extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String title;

    @Column(length = 1000)
    private String description;

    @Column(length = 60)
    private String category;

    // Many courses -> one instructor (stored as instructor_id column)
    @ManyToOne
    @JoinColumn(name = "instructor_id", nullable = false)
    private User instructor;

    // Not saved in the database. Filled by the service so the
    // dashboard can show "18 enrolled".
    @Transient
    private long enrolledCount;

    public Course() {
    }

    public Course(String title, String description, String category, User instructor) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.instructor = instructor;
    }

    // POLYMORPHISM: Course gives its own version of getSummary()
    @Override
    public String getSummary() {
        String instructorName = (instructor == null) ? "No instructor" : instructor.getFullName();
        return title + " by " + instructorName;
    }

    // ===== Getters and setters =====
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

    public User getInstructor() {
        return instructor;
    }

    public void setInstructor(User instructor) {
        this.instructor = instructor;
    }

    public long getEnrolledCount() {
        return enrolledCount;
    }

    public void setEnrolledCount(long enrolledCount) {
        this.enrolledCount = enrolledCount;
    }
}
