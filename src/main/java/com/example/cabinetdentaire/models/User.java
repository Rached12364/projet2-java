// com.example.cabinetdentaire.models.User.java
package com.example.cabinetdentaire.models;

public class User {
    private String username;
    private String password;
    private String role; // "admin", "dentist", "assistant"

    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // Getters
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }


}