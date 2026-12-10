package com.edulearn.edulearn.entity;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;

import java.time.LocalDateTime;

/**
 * OOP - INHERITANCE + ABSTRACTION
 *
 * BaseEntity is the PARENT class of User, Course and Enrollment.
 * It holds the fields every table needs (id and createdAt), so the
 * child classes do not have to write them again.
 *
 * It is "abstract": you can never create a BaseEntity object directly,
 * only its children. Every child MUST implement getSummary() in its own
 * way (this is used to show POLYMORPHISM / method overriding).
 */
@MappedSuperclass
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // Runs automatically just before a new row is saved
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    /** Each child class gives its own short description of itself. */
    public abstract String getSummary();

    // ===== Getters and setters (ENCAPSULATION) =====
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
