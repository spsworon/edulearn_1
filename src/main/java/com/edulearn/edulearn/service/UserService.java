package com.edulearn.edulearn.service;

import com.edulearn.edulearn.dto.RegisterRequest;
import com.edulearn.edulearn.dto.UserUpdateRequest;
import com.edulearn.edulearn.entity.Role;
import com.edulearn.edulearn.entity.User;

import java.util.List;

/**
 * OOP - ABSTRACTION
 * User management operations used by the Admin (CRUD for students and instructors).
 */
public interface UserService {

    User createStudent(RegisterRequest request);

    User createInstructor(RegisterRequest request);

    List<User> getAllStudents();

    List<User> getAllInstructors();

    User getUserById(Long id);

    User updateUser(Long id, UserUpdateRequest request);

    void deleteUser(Long id);

    long countByRole(Role role);
}
