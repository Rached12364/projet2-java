// src/main/java/com/example/cabinetdentaire/presentation/MainApplication.java
package com.example.cabinetdentaire.presentation;

import com.example.cabinetdentaire.services.AuthService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApplication extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        if (AuthService.isLoggedIn()) {
            loadMainView();
        } else {
            showLoginView();
        }
    }

    private void showLoginView() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/LoginView.fxml")
            );
            Parent root = loader.load();
            primaryStage.setTitle("Connexion - Cabinet Dentaire");
            primaryStage.setScene(new Scene(root, 400, 300));
            primaryStage.setResizable(false);
            primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Impossible de charger l'écran de connexion.");
            System.exit(1);
        }
    }

    public static void loadMainView() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    MainApplication.class.getResource("/views/main-view.fxml")
            );
            Parent root = loader.load();
            primaryStage.setTitle("Cabinet Dentaire - Gestion");
            primaryStage.setScene(new Scene(root, 1200, 800));
            primaryStage.setResizable(true);
            primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Impossible de charger l'interface principale.");
        }
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}