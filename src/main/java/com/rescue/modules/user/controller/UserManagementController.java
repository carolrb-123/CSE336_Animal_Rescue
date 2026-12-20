package com.rescue.modules.user.controller;

import com.rescue.core.repository.Repository;
import com.rescue.core.singleton.UserSession;
import com.rescue.modules.user.model.Role;
import com.rescue.modules.user.model.User;
import com.rescue.modules.user.view.UserManagementView;

import javax.swing.*;
import java.util.List;

public class UserManagementController {
    private final UserManagementView view;
    private final Repository<User> repo;

    public UserManagementController(UserManagementView view, Repository<User> repo) {
        this.view = view;
        this.repo = repo;
        loadUsers();
        initListeners();
    }

    private void loadUsers() {
        view.getTableModel().setRowCount(0);
        try {
            List<User> users = repo.findAll();
            for (User u : users) {
                view.getTableModel().addRow(new Object[]{
                        u.getId(),
                        u.getUsername(),
                        u.getRole(),
                        u.isActive() ? "Active" : "Inactive"
                });
            }
        } catch (SecurityException ex) {
            showAccessDenied(ex);
        }
    }

    private int nextId() {
        return repo.findAll().stream()
                .mapToInt(User::getId)
                .max()
                .orElse(0) + 1;
    }

    private boolean usernameExists(String username, int excludeId) {
        return repo.findAll().stream()
                .anyMatch(u -> u.getId() != excludeId && u.getUsername().equalsIgnoreCase(username));
    }

    private void initListeners() {
        view.getAddBtn().addActionListener(e -> {
            String username = view.getUsername();
            String password = view.getPassword();
            Role role = view.getRole();
            boolean active = view.isUserActive();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Username and password cannot be empty.");
                return;
            }
            try {
                if (usernameExists(username, -1)) {
                    JOptionPane.showMessageDialog(view, "Username already exists.");
                    return;
                }
                User newUser = new User(nextId(), username, password, role);
                newUser.setActive(active);
                repo.save(newUser);
                loadUsers();
                view.clearFields();
            } catch (SecurityException ex) {
                showAccessDenied(ex);
            }
        });

        view.getUpdateBtn().addActionListener(e -> {
            int selectedRow = view.getUserTable().getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(view, "Select a user to update.");
                return;
            }

            int id = (int) view.getTableModel().getValueAt(selectedRow, 0);
            String username = view.getUsername();
            String password = view.getPassword();
            Role role = view.getRole();
            boolean active = view.isUserActive();

            if (username.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Username cannot be empty.");
                return;
            }

            User current = UserSession.getInstance().getCurrentUser();
            if (current != null && current.getId() == id && !active) {
                JOptionPane.showMessageDialog(view, "You cannot deactivate your own active account.");
                return;
            }

            try {
                if (usernameExists(username, id)) {
                    JOptionPane.showMessageDialog(view, "Username already exists.");
                    return;
                }
                repo.findById(id).ifPresent(u -> {
                    u.setUsername(username);
                    if (!password.isEmpty()) {
                        u.updatePassword(password);
                    }
                    u.setRole(role);
                    u.setActive(active);
                    repo.save(u);
                });
                loadUsers();
                view.clearFields();
            } catch (SecurityException ex) {
                showAccessDenied(ex);
            }
        });

        view.getDeleteBtn().addActionListener(e -> {
            int selectedRow = view.getUserTable().getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(view, "Select a user to delete.");
                return;
            }

            int id = (int) view.getTableModel().getValueAt(selectedRow, 0);
            User current = UserSession.getInstance().getCurrentUser();
            if (current != null && current.getId() == id) {
                JOptionPane.showMessageDialog(view, "You cannot delete your own logged-in account.");
                return;
            }

            try {
                repo.delete(id);
                loadUsers();
                view.clearFields();
            } catch (SecurityException ex) {
                showAccessDenied(ex);
            }
        });

        view.getClearBtn().addActionListener(e -> view.clearFields());

        view.getUserTable().getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int selectedRow = view.getUserTable().getSelectedRow();
            if (selectedRow != -1) {
                String username = (String) view.getTableModel().getValueAt(selectedRow, 1);
                Role role = (Role) view.getTableModel().getValueAt(selectedRow, 2);
                boolean active = "Active".equals(view.getTableModel().getValueAt(selectedRow, 3));
                view.setFields(username, role, active);
            }
        });

        view.getBackBtn().addActionListener(e -> view.dispose());
    }

    private void showAccessDenied(SecurityException ex) {
        JOptionPane.showMessageDialog(view, ex.getMessage(), "Access Denied", JOptionPane.ERROR_MESSAGE);
    }
}