package com.edulearn.edulearn.controller;

import com.edulearn.edulearn.dto.LoginRequest;
import com.edulearn.edulearn.dto.RegisterRequest;
import com.edulearn.edulearn.entity.User;
import com.edulearn.edulearn.service.AuthService;
import com.edulearn.edulearn.service.UserService;
import com.edulearn.edulearn.util.SessionUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Login, logout, sign-up and "who am I".
 * Base URL: /api/auth
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    // POST /api/auth/login
    @PostMapping("/login")
    public User login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        User user = authService.login(request);

        // Start a fresh session for this user (safer than re-using an old one)
        HttpSession oldSession = httpRequest.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        SessionUtil.login(httpRequest.getSession(true), user);
        return user;
    }

    // POST /api/auth/register  (creates a STUDENT account)
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public User register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    // POST /api/auth/logout
    @PostMapping("/logout")
    public Map<String, String> logout(HttpSession session) {
        SessionUtil.logout(session);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Logged out");
        return response;
    }

    // GET /api/auth/me  -> the user that is currently logged in
    @GetMapping("/me")
    public User me(HttpSession session) {
        Long userId = SessionUtil.requireLogin(session);
        return userService.getUserById(userId);
    }
}
