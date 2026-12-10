package com.edulearn.edulearn.util;

import com.edulearn.edulearn.entity.Role;
import com.edulearn.edulearn.entity.User;
import com.edulearn.edulearn.exception.ForbiddenException;
import com.edulearn.edulearn.exception.UnauthorizedException;
import jakarta.servlet.http.HttpSession;

/**
 * Small helper for login sessions (ROLE-BASED ACCESS).
 *
 * After a successful login we remember the user's id and role in the
 * HTTP session (the browser keeps a JSESSIONID cookie).
 * Every protected controller method calls requireRole(...) first.
 */
public class SessionUtil {

    private static final String USER_ID = "userId";
    private static final String ROLE = "role";

    // Utility class: no objects needed
    private SessionUtil() {
    }

    public static void login(HttpSession session, User user) {
        session.setAttribute(USER_ID, user.getId());
        session.setAttribute(ROLE, user.getRole());
    }

    public static void logout(HttpSession session) {
        session.invalidate();
    }

    /** Returns the logged-in user's id, or throws 401 if nobody is logged in. */
    public static Long requireLogin(HttpSession session) {
        Object userId = session.getAttribute(USER_ID);
        if (userId == null) {
            throw new UnauthorizedException("Please log in first");
        }
        return (Long) userId;
    }

    public static Role getRole(HttpSession session) {
        requireLogin(session);
        return (Role) session.getAttribute(ROLE);
    }

    /**
     * Checks that the logged-in user has one of the allowed roles.
     * "Role... allowedRoles" means we can pass one OR more roles (varargs).
     * Returns the user's id.
     */
    public static Long requireRole(HttpSession session, Role... allowedRoles) {
        Long userId = requireLogin(session);
        Role role = (Role) session.getAttribute(ROLE);
        for (Role allowed : allowedRoles) {
            if (allowed == role) {
                return userId;
            }
        }
        throw new ForbiddenException("You do not have permission to do this");
    }
}
