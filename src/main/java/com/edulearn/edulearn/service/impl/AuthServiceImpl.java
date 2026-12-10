package com.edulearn.edulearn.service.impl;

import com.edulearn.edulearn.dto.LoginRequest;
import com.edulearn.edulearn.dto.RegisterRequest;
import com.edulearn.edulearn.entity.User;
import com.edulearn.edulearn.exception.UnauthorizedException;
import com.edulearn.edulearn.repository.UserRepository;
import com.edulearn.edulearn.service.AuthService;
import com.edulearn.edulearn.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * OOP - POLYMORPHISM: this class IMPLEMENTS the AuthService interface
 * and gives the real code for each method (@Override).
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    // Spring gives us these objects automatically (constructor injection)
    public AuthServiceImpl(UserRepository userRepository, UserService userService, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User login(LoginRequest request) {
        String email = request.getEmail().trim().toLowerCase();

        // Same message for "no such email" and "wrong password",
        // so nobody can find out which emails exist.
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        // BCrypt compares the typed password with the saved hash
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        // The role chosen on the login page must match the account's role
        if (user.getRole() != request.getRole()) {
            throw new UnauthorizedException("This account is not registered as " + request.getRole().name().toLowerCase());
        }

        return user;
    }

    @Override
    public User register(RegisterRequest request) {
        // Public sign-up always creates a STUDENT account
        return userService.createStudent(request);
    }
}
