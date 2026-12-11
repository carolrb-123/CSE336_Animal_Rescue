package com.rescue.modules.user.model;

import com.rescue.modules.donation.model.Donor;
import com.rescue.modules.shared.Entity;
import com.rescue.modules.volunteer.model.Volunteer;

public class User implements Entity {
    private int id;
    private String username;
    private String password;
    private String role; // "Admin", "Volunteer", "Donor"

    public User(int id, String username, String password, String role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    @Override
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}