// com.example.cabinetdentaire.models.User.java
package com.example.cabinetdentaire.models;

public class User {
    private String username;
    private String password;


    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;

    }

    // Getters
    public String getUsername() { return username; }
    public String getPassword() { return password; }



}