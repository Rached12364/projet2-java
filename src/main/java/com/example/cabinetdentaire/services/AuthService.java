// com.example.cabinetdentaire.services.AuthService.java
package com.example.cabinetdentaire.services;

import com.example.cabinetdentaire.models.User;

import java.util.HashMap;
import java.util.Map;

public class AuthService {
    private static Map<String, User> users = new HashMap<>();

    static {
        // Exemple d’utilisateurs statiques (à remplacer par une base de données plus tard)
        users.put("rached", new User("rached", "123", "admin"));
        users.put("dentist", new User("dentist", "dentistpass", "dentist"));
    }

    public static User authenticate(String username, String password) {
        User user = users.get(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    private static User currentUser = null;

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }
}