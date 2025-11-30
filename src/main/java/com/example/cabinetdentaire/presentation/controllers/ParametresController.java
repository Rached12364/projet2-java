package com.example.cabinetdentaire.presentation.controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;

public class ParametresController implements Initializable {

    // === PROFIL DOCTEUR ===
    @FXML private ImageView profileImageView;
    @FXML private TextField nomField;
    @FXML private TextField specialiteField;
    @FXML private TextField emailField;
    @FXML private TextField telephoneField;

    // === CABINET ===
    @FXML private TextField cabinetNomField;
    @FXML private TextField adresseField;
    @FXML private TextField villeField;
    @FXML private TextField codePostalField;
    @FXML private TextField siteWebField;

    // === PRÉFÉRENCES ===
    @FXML private CheckBox notificationsEmail;
    @FXML private CheckBox notificationsSMS;
    @FXML private ComboBox<String> rappelComboBox;
    @FXML private ComboBox<String> themeComboBox;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("🎯 ParametresController initialisé");
        loadCurrentSettings();
    }

    /**
     * Charge les paramètres actuels
     */
    private void loadCurrentSettings() {
        // Profil docteur
        nomField.setText("Dr. Rachel");
        specialiteField.setText("Chirurgien-Dentiste");
        emailField.setText("dr.rachel@cabinet.com");
        telephoneField.setText("+33 1 23 45 67 89");

        // Cabinet
        cabinetNomField.setText("Cabinet Dentaire Dr. Rachel");
        adresseField.setText("123 Avenue des Dentistes");
        villeField.setText("Paris");
        codePostalField.setText("75000");
        siteWebField.setText("www.cabinet-rachel-dentiste.fr");

        // Préférences
        rappelComboBox.getItems().addAll("24h avant", "48h avant", "1 semaine avant", "Désactivés");
        rappelComboBox.setValue("24h avant");

        themeComboBox.getItems().addAll("Violet (par défaut)", "Bleu", "Vert", "Sombre", "Clair");
        themeComboBox.setValue("Violet (par défaut)");

        // Charger la photo de profil
        loadProfileImage();
    }

    /**
     * Charge l'image de profil
     */
    private void loadProfileImage() {
        try {
            Image profileImage = new Image(getClass().getResourceAsStream("/views/1763193025056.png"));
            profileImageView.setImage(profileImage);
        } catch (Exception e) {
            System.err.println("❌ Erreur chargement photo profil: " + e.getMessage());
            // Image par défaut
            String defaultAvatar = "data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iODAiIGhlaWdodD0iODAiIHZpZXdCb3g9IjAgMCA4MCA4MCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPGNpcmNsZSBjeD0iNDAiIGN5PSI0MCIgcj0iNDAiIGZpbGw9IiM3QjNCQTciLz4KPGNpcmNsZSBjeD0iNDAiIGN5PSIzMCIgcj0iMTAiIGZpbGw9IndoaXRlIi8+CjxwYXRoIGQ9Ik0yNSA1NUMyNSA0OS40NzA2IDMxLjQ3MDYgNDUgNDAgNDVDNDguNTI5NCA0NSA1NSA0OS40NzA2IDU1IDU1VjU3SDI1VjU1WiIgZmlsbD0id2hpdGUiLz4KPC9zdmc+Cg==";
            profileImageView.setImage(new Image(defaultAvatar));
        }
    }

    // === GESTIONNAIRES D'ÉVÉNEMENTS ===

    @FXML
    private void handleChangePhoto() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir une photo de profil");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"),
                new FileChooser.ExtensionFilter("Tous les fichiers", "*.*")
        );

        File selectedFile = fileChooser.showOpenDialog(profileImageView.getScene().getWindow());
        if (selectedFile != null) {
            try {
                Image newImage = new Image(selectedFile.toURI().toString());
                profileImageView.setImage(newImage);
                showAlert("Succès", "Photo de profil mise à jour avec succès!");
            } catch (Exception e) {
                showAlert("Erreur", "Impossible de charger l'image: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleExportData() {
        showAlert("Export", "Fonctionnalité d'export en développement");
    }

    @FXML
    private void handleClearCache() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Nettoyer le cache");
        confirm.setHeaderText("Êtes-vous sûr de vouloir nettoyer le cache ?");
        confirm.setContentText("Cette action supprimera les fichiers temporaires.");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            showAlert("Succès", "Cache nettoyé avec succès!");
        }
    }

    @FXML
    private void handleSave() {
        if (validateForm()) {
            saveSettings();
            showAlert("Succès", "Paramètres enregistrés avec succès!");
        }
    }

    @FXML
    private void handleCancel() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Annuler les modifications");
        confirm.setHeaderText("Voulez-vous vraiment annuler ?");
        confirm.setContentText("Toutes les modifications non enregistrées seront perdues.");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            loadCurrentSettings(); // Recharger les paramètres initiaux
        }
    }

    /**
     * Valide le formulaire
     */
    private boolean validateForm() {
        if (nomField.getText().trim().isEmpty()) {
            showAlert("Erreur", "Le nom est obligatoire");
            return false;
        }
        if (emailField.getText().trim().isEmpty()) {
            showAlert("Erreur", "L'email est obligatoire");
            return false;
        }
        return true;
    }

    /**
     * Sauvegarde les paramètres
     */
    private void saveSettings() {
        // Ici, vous sauvegarderiez dans la base de données ou un fichier de configuration
        System.out.println("💾 Sauvegarde des paramètres...");

        // Exemple de sauvegarde
        System.out.println("Nom: " + nomField.getText());
        System.out.println("Email: " + emailField.getText());
        System.out.println("Thème: " + themeComboBox.getValue());
    }

    /**
     * Affiche une alerte
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}