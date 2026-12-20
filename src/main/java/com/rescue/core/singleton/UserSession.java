package com.rescue.core.singleton;

import com.rescue.modules.user.model.Role;
import com.rescue.modules.user.model.User;

/**
 * Singleton holding the currently authenticated user session.
 */
public final class UserSession {
    private static final UserSession INSTANCE = new UserSession();

    private User currentUser;

    private UserSession() {}

    public static UserSession getInstance() {
        return INSTANCE;
    }

    public void login(User user) {
        if (user == null || !user.isActive()) {
            throw new IllegalArgumentException("Cannot start session for null or inactive user.");
        }
        this.currentUser = user;
    }

    public void logout() {
        this.currentUser = null;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public Role getCurrentRole() {
        return currentUser != null ? currentUser.getRole() : null;
    }

    public String getCurrentUsername() {
        return currentUser != null ? currentUser.getUsername() : "anonymous";
    }

    public boolean hasRole(Role role) {
        return currentUser != null && currentUser.getRole() == role;
    }
}