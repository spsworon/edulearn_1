package com.edulearn.edulearn.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

/**
 * A person who can log in: an Admin, an Instructor or a Student.
 *
 * OOP - ENCAPSULATION: all fields are private. Other classes can only
 *       read/change them through the public getters and setters.
 * OOP - INHERITANCE:   User extends BaseEntity, so it gets id and createdAt
 *       from the parent class for free.
 */
@Entity
@Table(name = "users")
public class User extends BaseEntity {

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    // The password is stored as a BCrypt HASH, never as plain text.
    // @JsonIgnore = it is never sent to the browser.
    @JsonIgnore
    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    // ===== Constructors =====

    // Empty constructor is required by JPA/Hibernate
    public User() {
    }

    // Constructor OVERLOADING: a second constructor with parameters
    public User(String fullName, String email, String password, Role role) {
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    // ===== POLYMORPHISM: overriding the abstract method of BaseEntity =====
    @Override
    public String getSummary() {
        return fullName + " (" + role + ")";
    }

    // ===== Getters and setters =====
    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    // Small check inside the setter: email is always saved in lower case
    public void setEmail(String email) {
        this.email = (email == null) ? null : email.trim().toLowerCase();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
