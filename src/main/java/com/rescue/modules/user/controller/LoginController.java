package com.rescue.modules.user.controller;

import com.rescue.core.proxy.AuditLogEntry;
import com.rescue.core.proxy.Operation;
import com.rescue.core.singleton.DataStore;
import com.rescue.core.singleton.UserSession;
import com.rescue.modules.user.model.User;
import com.rescue.modules.user.repository.UserRepository;
import com.rescue.modules.user.view.LoginView;

import java.time.LocalDateTime;
import java.util.Optional;

public class LoginController {
    private final LoginView view;
    private final UserRepository userRepo;
    private final Runnable onLoginSuccess;

    public LoginController(LoginView view, UserRepository userRepo, Runnable onLoginSuccess) {
        this.view = view;
        this.userRepo = userRepo;
        this.onLoginSuccess = onLoginSuccess;
        this.view.getLoginBtn().addActionListener(e -> handleLogin());
    }

    private void handleLogin() {
        String username = view.getUsername();
        String password = view.getPassword();

        if (username.isEmpty() || password.isEmpty()) {
            view.showError("Enter both username and password.");
            return;
        }

        Optional<User> match = userRepo.findAll().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst();

        if (match.isEmpty() || !match.get().verifyPassword(password)) {
            logAuth(username, "Guest", "DENIED", "Invalid credentials");
            view.showError("Invalid username or password.");
            view.clearPassword();
            return;
        }

        User user = match.get();
        if (!user.isActive()) {
            logAuth(user.getUsername(), user.getRole().getDisplayName(), "DENIED", "Account is inactive");
            view.showError("This account has been deactivated.");
            view.clearPassword();
            return;
        }

        UserSession.getInstance().login(user);
        logAuth(user.getUsername(), user.getRole().getDisplayName(), "ALLOWED", "Signed in");
        view.dispose();
        onLoginSuccess.run();
    }

    private void logAuth(String username, String role, String outcome, String details) {
        DataStore.getInstance().getAuditLogs().add(new AuditLogEntry(
                LocalDateTime.now(),
                username,
                role,
                "auth",
                Operation.READ,
                outcome,
                details
        ));
    }
}