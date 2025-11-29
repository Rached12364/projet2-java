// src/main/java/com/example/cabinetdentaire/presentation/controllers/LoginController.java
package com.example.cabinetdentaire.presentation.controllers;

import com.example.cabinetdentaire.presentation.MainApplication;
import com.example.cabinetdentaire.services.AuthService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorMessage;

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Champs requis");
            return;
        }

        var user = AuthService.authenticate(username, password);
        if (user != null) {
            AuthService.setCurrentUser(user);
            // Fermer la fenêtre de login
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.close();
            // Charger la vue principale SANS argument
            MainApplication.loadMainView(); // ✅ CORRIGÉ : appel sans paramètre
        } else {
            showError("Identifiants invalides");
        }
    }

    private void showError(String message) {
        errorMessage.setText(message);
        errorMessage.setVisible(true);
    }
}