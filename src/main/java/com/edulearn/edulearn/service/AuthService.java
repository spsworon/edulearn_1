package com.edulearn.edulearn.service;

import com.edulearn.edulearn.dto.LoginRequest;
import com.edulearn.edulearn.dto.RegisterRequest;
import com.edulearn.edulearn.entity.User;

/**
 * OOP - ABSTRACTION
 * This interface only says WHAT the authentication part can do.
 * HOW it is done is written in AuthServiceImpl.
 */
public interface AuthService {

    /** Checks email, password and role. Returns the user if everything is correct. */
    User login(LoginRequest request);

    /** Creates a new STUDENT account (self sign-up from the login page). */
    User register(RegisterRequest request);
}
