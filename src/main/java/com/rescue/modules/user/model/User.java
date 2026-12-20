package com.rescue.modules.user.model;

import com.rescue.modules.shared.Entity;
import com.rescue.modules.shared.PasswordHasher;

public class User implements Entity {
    private int id;
    private String username;
    private String passwordHash;
    private Role role;
    private boolean active;

    public User(int id, String username, String plainPassword, Role role) {
        this.id = id;
        this.username = username;
        this.passwordHash = PasswordHasher.hash(plainPassword);
        this.role = role;
        this.active = true;
    }

    public boolean verifyPassword(String plainPassword) {
        return PasswordHasher.verify(plainPassword, this.passwordHash);
    }

    public void updatePassword(String newPlainPassword) {
        this.passwordHash = PasswordHasher.hash(newPlainPassword);
    }

    @Override
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}