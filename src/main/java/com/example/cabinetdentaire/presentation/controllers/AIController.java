package com.example.cabinetdentaire.presentation.controllers;

import com.example.cabinetdentaire.services.AIServiceManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import java.io.File;

public class AIController {

    // Composants FXML
    @FXML private Button testConnectionButton;
    @FXML private TextArea resultArea;
    @FXML private Label apiStatusLabel;
    @FXML private Button uploadButton;
    @FXML private Label fileNameLabel;
    @FXML private ImageView imageView;
    @FXML private TextField patientIdField;
    @FXML private ComboBox<String> xrayTypeCombo;
    @FXML private TextArea descriptionTextArea;
    @FXML private Button analyzeButton;
    @FXML private Label statusLabel;
    @FXML private ProgressIndicator progressIndicator;
    @FXML private Label currentModelLabel;
    @FXML private TextArea aiResultTextArea;

    private AIServiceManager aiManager;
    private File selectedImageFile;
    private double imageRotation = 0;
    private double imageScale = 1.0;

    @FXML
    public void initialize() {
        aiManager = new AIServiceManager();

        // Initialiser le comboBox du type de radiographie
        xrayTypeCombo.getItems().addAll(
                "Periapical",
                "Bite-wing",
                "Occlusal",
                "Panoramique",
                "Céphalométrique",
                "CT Scan 3D",
                "Autre"
        );

        // Initialiser les labels
        apiStatusLabel.setText("API: 🔴 Non connectée");
        currentModelLabel.setText("Gemini 2.5 Flash");
        statusLabel.setText("🟡 Sélectionnez une radiographie");
        statusLabel.setStyle("-fx-text-fill: #64748b;");

        // Désactiver le bouton d'analyse au démarrage
        analyzeButton.setDisable(true);
    }

    // Méthodes appelées depuis FXML

    @FXML
    private void handleTestAPI() {
        try {
            updateResult("🔍 Test de connexion à Gemini Flash...");

            boolean success = aiManager.testConnection();

            if (success) {
                apiStatusLabel.setText("API: 🟢 Connectée");
                apiStatusLabel.setStyle("-fx-text-fill: #059669;");
                updateResult("✅ Connexion Gemini Flash établie avec succès!");
            } else {
                apiStatusLabel.setText("API: 🔴 Non connectée");
                apiStatusLabel.setStyle("-fx-text-fill: #ef4444;");
                updateResult("❌ Échec de connexion à Gemini Flash");
            }

        } catch (Exception e) {
            apiStatusLabel.setText("API: 🔴 Erreur");
            apiStatusLabel.setStyle("-fx-text-fill: #ef4444;");
            updateResult("❌ Erreur de connexion: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSettings() {
        // Afficher les paramètres Gemini
        String stats = aiManager.getCacheStatistics();
        updateResult("⚙️ PARAMÈTRES GEMINI FLASH\n" +
                "================================\n" +
                "🌡️ Température: " + aiManager.getTemperature() + "\n" +
                "📝 Max Tokens: " + aiManager.getMaxTokens() + "\n\n" +
                stats + "\n\n" +
                "💡 Utilisez les méthodes du AIServiceManager pour\n" +
                "   modifier la température et le nombre de tokens.");
    }

    @FXML
    private void handleHelp() {
        updateResult("🆘 AIDE - ANALYSE IA DENTAIRE\n" +
                "================================\n\n" +
                "📋 ÉTAPES:\n" +
                "1. Testez la connexion à Gemini Flash\n" +
                "2. Importez une radiographie dentaire\n" +
                "3. Sélectionnez le type de radiographie\n" +
                "4. Ajoutez les informations du patient (optionnel)\n" +
                "5. Lancez l'analyse\n\n" +
                "🤖 SERVICE:\n" +
                "• Modèle: Gemini 2.5 Flash\n" +
                "• Analyse d'images: ✅\n" +
                "• Cache intelligent: ✅\n\n" +
                "🔧 FONCTIONNALITÉS:\n" +
                "• Rotation d'image (90°)\n" +
                "• Zoom avant/arrière\n" +
                "• Réinitialisation de la vue\n\n" +
                "⚠️ IMPORTANT:\n" +
                "L'analyse IA est fournie à titre informatif.\n" +
                "Consultez toujours un dentiste qualifié.");
    }

    @FXML
    private void handleUploadImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Sélectionner une radiographie");

        // Filtres pour les images
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.bmp", "*.gif", "*.webp"),
                new FileChooser.ExtensionFilter("Tous les fichiers", "*.*")
        );

        selectedImageFile = fileChooser.showOpenDialog(uploadButton.getScene().getWindow());

        if (selectedImageFile != null) {
            fileNameLabel.setText(selectedImageFile.getName());

            // Afficher l'image
            Image image = new Image(selectedImageFile.toURI().toString());
            imageView.setImage(image);
            imageView.setVisible(true);
            imageView.setRotate(0);
            imageView.setScaleX(1.0);
            imageView.setScaleY(1.0);

            // Réinitialiser les transformations
            imageRotation = 0;
            imageScale = 1.0;

            // Activer le bouton d'analyse
            analyzeButton.setDisable(false);
            statusLabel.setText("🟢 Prêt à analyser");
            statusLabel.setStyle("-fx-text-fill: #059669;");

            updateResult("✅ Image chargée: " + selectedImageFile.getName() +
                    "\n📏 Taille: " + String.format("%.1f", selectedImageFile.length() / 1024.0) + " KB");
        } else {
            updateResult("❌ Aucun fichier sélectionné");
        }
    }

    @FXML
    private void handleRotateImage() {
        if (imageView.getImage() != null) {
            imageRotation += 90;
            imageView.setRotate(imageRotation);
            updateResult("↻ Image pivotée de 90° (rotation totale: " + imageRotation + "°)");
        }
    }

    @FXML
    private void handleZoomIn() {
        if (imageView.getImage() != null) {
            imageScale *= 1.2;
            imageView.setScaleX(imageScale);
            imageView.setScaleY(imageScale);
            updateResult("🔍 Zoom avant (x" + String.format("%.1f", imageScale) + ")");
        }
    }

    @FXML
    private void handleZoomOut() {
        if (imageView.getImage() != null) {
            imageScale /= 1.2;
            imageView.setScaleX(imageScale);
            imageView.setScaleY(imageScale);
            updateResult("🔍 Zoom arrière (x" + String.format("%.1f", imageScale) + ")");
        }
    }

    @FXML
    private void handleResetView() {
        if (imageView.getImage() != null) {
            imageRotation = 0;
            imageScale = 1.0;
            imageView.setRotate(0);
            imageView.setScaleX(1.0);
            imageView.setScaleY(1.0);
            updateResult("🔄 Vue réinitialisée (rotation: 0°, zoom: x1.0)");
        }
    }

    @FXML
    private void handleAnalyze() {
        if (selectedImageFile == null) {
            updateResult("❌ Veuillez d'abord sélectionner une image");
            statusLabel.setText("❌ Aucune image sélectionnée");
            statusLabel.setStyle("-fx-text-fill: #ef4444;");
            return;
        }

        // Variables finales pour le lambda
        final File imageFile = selectedImageFile;
        final String patientId = patientIdField.getText();
        final String xrayType = xrayTypeCombo.getValue() != null ? xrayTypeCombo.getValue() : "Non spécifié";
        final String patientInfo = descriptionTextArea.getText();

        // Construire les informations patient
        final String fullPatientInfo = "ID: " + (patientId != null && !patientId.trim().isEmpty() ? patientId : "Non spécifié") +
                "\nType radio: " + xrayType +
                "\nNotes: " + (patientInfo != null && !patientInfo.trim().isEmpty() ? patientInfo : "Aucune");

        // Afficher l'indicateur de progression
        progressIndicator.setVisible(true);
        analyzeButton.setDisable(true);
        statusLabel.setText("🔬 Analyse en cours avec Gemini Flash...");
        statusLabel.setStyle("-fx-text-fill: #f59e0b;");
        updateResult("🔬 Démarrage de l'analyse IA...");

        // Lancer l'analyse dans un thread séparé
        new Thread(() -> {
            try {
                // Analyser avec Gemini Flash
                String result = aiManager.analyzeImage(
                        imageFile,
                        xrayType,
                        fullPatientInfo
                );

                // Mettre à jour l'UI dans le thread JavaFX
                javafx.application.Platform.runLater(() -> {
                    progressIndicator.setVisible(false);
                    analyzeButton.setDisable(false);
                    statusLabel.setText("✅ Analyse terminée");
                    statusLabel.setStyle("-fx-text-fill: #059669;");

                    // Afficher le résultat
                    aiResultTextArea.setText(result);
                    updateResult("✅ Analyse terminée avec succès!\n" +
                            "📊 Résultats affichés dans la zone de texte principale.");
                });

            } catch (Exception e) {
                final String errorMessage = e.getMessage() != null ? e.getMessage() : "Erreur inconnue";

                javafx.application.Platform.runLater(() -> {
                    progressIndicator.setVisible(false);
                    analyzeButton.setDisable(false);
                    statusLabel.setText("❌ Échec de l'analyse");
                    statusLabel.setStyle("-fx-text-fill: #ef4444;");

                    String errorReport = "❌ ERREUR D'ANALYSE\n" +
                            "================================\n" +
                            "Message: " + errorMessage + "\n\n" +
                            "💡 Vérifiez:\n" +
                            "• La connexion à l'API Gemini\n" +
                            "• Le format de l'image\n" +
                            "• Votre connexion internet\n\n" +
                            "Si le problème persiste, utilisez\n" +
                            "l'analyse de secours générée automatiquement.";

                    updateResult(errorReport);
                    aiResultTextArea.setText(errorReport);
                    e.printStackTrace();
                });
            }
        }).start();
    }

    @FXML
    private void handleClear() {
        // Réinitialiser l'interface
        selectedImageFile = null;
        fileNameLabel.setText("Aucun fichier sélectionné");
        imageView.setImage(null);
        imageView.setVisible(false);
        patientIdField.clear();
        xrayTypeCombo.getSelectionModel().clearSelection();
        descriptionTextArea.clear();
        aiResultTextArea.clear();
        analyzeButton.setDisable(true);
        imageRotation = 0;
        imageScale = 1.0;

        statusLabel.setText("🟡 Sélectionnez une radiographie");
        statusLabel.setStyle("-fx-text-fill: #64748b;");

        updateResult("🗑️ Interface réinitialisée\n" +
                "Prêt pour une nouvelle analyse.");
    }

    @FXML
    private void handleTestConnection() {
        handleTestAPI();
    }

    @FXML
    private void handleSaveConfiguration() {
        try {
            // Afficher les statistiques actuelles
            aiManager.printStatistics();

            updateResult("✅ CONFIGURATION GEMINI FLASH\n" +
                    "================================\n" +
                    "🌡️ Température: " + aiManager.getTemperature() + "\n" +
                    "📝 Max Tokens: " + aiManager.getMaxTokens() + "\n" +
                    "💾 Cache: " + aiManager.getCacheSize() + " analyses\n\n" +
                    "Configuration en mémoire active.\n" +
                    "Les paramètres peuvent être modifiés via\n" +
                    "setTemperature() et setMaxTokens().");

        } catch (Exception e) {
            updateResult("❌ Erreur lors de l'affichage de la configuration: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAnalyzeImage() {
        handleAnalyze();
    }

    @FXML
    private void handleClearCache() {
        try {
            int cacheSize = aiManager.getCacheSize();
            aiManager.clearAllCaches();
            updateResult("🗑️ Cache vidé avec succès\n" +
                    "Nombre d'analyses supprimées: " + cacheSize);
        } catch (Exception e) {
            updateResult("❌ Erreur lors du vidage du cache: " + e.getMessage());
        }
    }

    // Méthode utilitaire pour mettre à jour la zone de résultat
    private void updateResult(String message) {
        if (resultArea != null) {
            resultArea.setText(message);
        }
        System.out.println("[AIController] " + message);
    }
}