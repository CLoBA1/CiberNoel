package com.example.cibern.model;

import java.io.Serializable;

public class User implements Serializable {
    private int id;
    private String username;
    private String role;
    private String email;

    // Constructor vacío
    public User() {}

    // Constructor con parámetros
    public User(int id, String username, String role, String email) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.email = email;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}