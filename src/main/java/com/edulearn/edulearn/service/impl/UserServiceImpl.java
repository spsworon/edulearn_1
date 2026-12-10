package com.edulearn.edulearn.service.impl;

import com.edulearn.edulearn.dto.RegisterRequest;
import com.edulearn.edulearn.dto.UserUpdateRequest;
import com.edulearn.edulearn.entity.Enrollment;
import com.edulearn.edulearn.entity.Role;
import com.edulearn.edulearn.entity.User;
import com.edulearn.edulearn.exception.BadRequestException;
import com.edulearn.edulearn.exception.ResourceNotFoundException;
import com.edulearn.edulearn.repository.CourseRepository;
import com.edulearn.edulearn.repository.EnrollmentRepository;
import com.edulearn.edulearn.repository.UserRepository;
import com.edulearn.edulearn.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository,
                           CourseRepository courseRepository,
                           EnrollmentRepository enrollmentRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User createStudent(RegisterRequest request) {
        return createUser(request, Role.STUDENT);
    }

    @Override
    public User createInstructor(RegisterRequest request) {
        return createUser(request, Role.INSTRUCTOR);
    }

    // Private helper used by both methods above (no repeated code)
    private User createUser(RegisterRequest request, Role role) {
        String email = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("An account with this email already exists");
        }
        String hashedPassword = passwordEncoder.encode(request.getPassword());
        User user = new User(request.getFullName().trim(), email, hashedPassword, role);
        return userRepository.save(user);
    }

    @Override
    public List<User> getAllStudents() {
        return userRepository.findByRoleOrderByIdAsc(Role.STUDENT);
    }

    @Override
    public List<User> getAllInstructors() {
        return userRepository.findByRoleOrderByIdAsc(Role.INSTRUCTOR);
    }

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));
    }

    @Override
    public User updateUser(Long id, UserUpdateRequest request) {
        User user = getUserById(id);
        String newEmail = request.getEmail().trim().toLowerCase();

        // If the email changed, make sure nobody else uses it
        if (!newEmail.equals(user.getEmail()) && userRepository.existsByEmail(newEmail)) {
            throw new BadRequestException("An account with this email already exists");
        }

        user.setFullName(request.getFullName().trim());
        user.setEmail(newEmail);

        // Only change the password if a new one was typed
        String newPassword = request.getPassword();
        if (newPassword != null && !newPassword.isBlank()) {
            if (newPassword.length() < 6) {
                throw new BadRequestException("Password must be at least 6 characters");
            }
            user.setPassword(passwordEncoder.encode(newPassword));
        }
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = getUserById(id);

        if (user.getRole() == Role.ADMIN) {
            throw new BadRequestException("Admin accounts cannot be deleted");
        }

        if (user.getRole() == Role.INSTRUCTOR && courseRepository.countByInstructorId(id) > 0) {
            throw new BadRequestException("This instructor still has courses. Delete or reassign the courses first.");
        }

        if (user.getRole() == Role.STUDENT) {
            // Remove the student's enrollments first, then the student
            List<Enrollment> enrollments = enrollmentRepository.findByStudentId(id);
            enrollmentRepository.deleteAll(enrollments);
        }

        userRepository.delete(user);
    }

    @Override
    public long countByRole(Role role) {
        return userRepository.countByRole(role);
    }
}
