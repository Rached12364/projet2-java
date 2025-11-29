package com.example.cabinetdentaire.presentation.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class LoadingController {
    @FXML private Label messageLabel;

    public void setMessage(String message) {
        if (messageLabel != null) {
            messageLabel.setText(message);
        }
    }
}