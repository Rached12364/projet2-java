package com.example.cabinetdentaire.presentation.controllers;

import com.example.cabinetdentaire.services.AIServiceManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import java.io.File;

public class AIController {

    // Déclaration des composants FXML
    @FXML private ComboBox<String> serviceComboBox;
    @FXML private CheckBox simulationCheckBox;
    @FXML private TextField apiKeyField;
    @FXML private Button testConnectionButton;
    @FXML private TextArea resultArea;

    // Nouveaux composants de ia-view.fxml
    @FXML private ComboBox<String> apiComboBox;
    @FXML private ComboBox<String> freeModelComboBox;
    @FXML private VBox freeModelSection;
    @FXML private VBox apiKeySection;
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
    @FXML private Label modelLabel;
    @FXML private Label currentModelLabel;
    @FXML private TextArea aiResultTextArea;
    @FXML private Label freeModelLabel;

    private AIServiceManager aiManager;
    private File selectedImageFile;
    private double imageRotation = 0;
    private double imageScale = 1.0;

    @FXML
    public void initialize() {
        aiManager = new AIServiceManager();

        // Initialiser le comboBox principal
        apiComboBox.getItems().addAll(
                "IA Gratuite (OpenRouter)",
                "Google Gemini Pro",
                "OpenAI GPT-4 Vision"
        );
        apiComboBox.getSelectionModel().selectFirst();

        // Initialiser le comboBox de modèles gratuits
        freeModelComboBox.getItems().addAll(
                "Claude 3 Haiku (gratuit)",
                "GPT-4o Mini (gratuit)",
                "DeepSeek Chat (gratuit)",
                "Llama 3.1 8B (gratuit)"
        );
        freeModelComboBox.getSelectionModel().selectFirst();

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

        // Gestionnaire d'événements
        apiComboBox.setOnAction(e -> updateUIForSelectedService());
        simulationCheckBox.setOnAction(e -> handleSimulationModeChange());

        // Mettre à jour le modèle affiché
        freeModelComboBox.setOnAction(e -> updateModelLabel());

        // Mettre à jour l'UI initiale
        updateUIForSelectedService();
        updateModelLabel();

        // Initialiser les labels
        apiStatusLabel.setText("API: 🔴 Non connectée");
        statusLabel.setText("🟡 Sélectionnez une radiographie");
        statusLabel.setStyle("-fx-text-fill: #64748b;");
    }

    private void updateUIForSelectedService() {
        String selectedService = apiComboBox.getValue();

        if (selectedService == null) return;

        if ("IA Gratuite (OpenRouter)".equals(selectedService)) {
            // Service gratuit - montre les modèles gratuits
            freeModelSection.setVisible(true);
            freeModelSection.setManaged(true);
            apiKeySection.setVisible(false);
            apiKeySection.setManaged(false);
            apiKeyField.clear();
            freeModelLabel.setText("Modèle IA:");

            // Mettre à jour le service dans le manager
            aiManager.setCurrentService("IA Gratuite (OpenRouter)");

        } else if ("Google Gemini Pro".equals(selectedService)) {
            // Google AI
            freeModelSection.setVisible(false);
            freeModelSection.setManaged(false);
            apiKeySection.setVisible(true);
            apiKeySection.setManaged(true);
            apiKeyField.setPromptText("Entrez votre clé Google AI (commence par AIza...)");
            apiKeyField.clear();

            // Mettre à jour le service dans le manager
            aiManager.setCurrentService("Google Gemini Pro");

        } else if ("OpenAI GPT-4 Vision".equals(selectedService)) {
            // OpenAI
            freeModelSection.setVisible(false);
            freeModelSection.setManaged(false);
            apiKeySection.setVisible(true);
            apiKeySection.setManaged(true);
            apiKeyField.setPromptText("Entrez votre clé OpenAI (commence par sk-...)");
            apiKeyField.clear();

            // Mettre à jour le service dans le manager
            aiManager.setCurrentService("OpenAI GPT-4 Vision");
        }
    }

    private void updateModelLabel() {
        String selectedModel = freeModelComboBox.getValue();
        if (selectedModel != null) {
            modelLabel.setText(selectedModel);
            currentModelLabel.setText(selectedModel);

            // Mettre à jour le modèle dans le service gratuit
            if ("IA Gratuite (OpenRouter)".equals(apiComboBox.getValue())) {
                aiManager.getFreeAIService().setCurrentModel(convertDisplayNameToModelId(selectedModel));
            }
        }
    }

    private String convertDisplayNameToModelId(String displayName) {
        switch (displayName) {
            case "Claude 3 Haiku (gratuit)":
                return "anthropic/claude-3-haiku:beta";
            case "GPT-4o Mini (gratuit)":
                return "openai/gpt-4o-mini";
            case "DeepSeek Chat (gratuit)":
                return "deepseek/deepseek-chat";
            case "Llama 3.1 8B (gratuit)":
                return "meta-llama/llama-3.1-8b-instruct";
            default:
                return "anthropic/claude-3-haiku:beta";
        }
    }

    private void handleSimulationModeChange() {
        boolean simulationMode = simulationCheckBox.isSelected();
        String selectedService = apiComboBox.getValue();

        if (selectedService == null) return;

        if ("Google Gemini Pro".equals(selectedService)) {
            aiManager.getGoogleAIService().setSimulationMode(simulationMode);
        } else if ("OpenAI GPT-4 Vision".equals(selectedService)) {
            aiManager.getOpenAIService().setSimulationMode(simulationMode);
        }
        // FreeAIService n'a pas de mode simulation
    }

    // Méthodes appelées depuis FXML

    @FXML
    private void handleTestAPI() {
        String selectedService = apiComboBox.getValue();
        String apiKey = apiKeyField.getText();
        boolean simulationMode = simulationCheckBox.isSelected();

        if (selectedService == null) {
            updateResult("❌ Veuillez sélectionner un service");
            return;
        }

        try {
            boolean success = false;

            if ("IA Gratuite (OpenRouter)".equals(selectedService)) {
                // Service gratuit
                success = aiManager.getFreeAIService().testConnection();
                if (success) {
                    apiStatusLabel.setText("API: 🟢 Connectée");
                    updateResult("✅ Connexion au service gratuit établie!");
                } else {
                    apiStatusLabel.setText("API: 🔴 Non connectée");
                    updateResult("❌ Échec de connexion au service gratuit");
                }

            } else if ("Google Gemini Pro".equals(selectedService)) {
                if (!simulationMode && (apiKey == null || apiKey.trim().isEmpty())) {
                    updateResult("❌ Veuillez entrer une clé API Google AI");
                    return;
                }

                // Configurer le service Google AI
                if (!simulationMode) {
                    aiManager.getGoogleAIService().setApiKey(apiKey);
                }
                aiManager.getGoogleAIService().setSimulationMode(simulationMode);

                // Tester la connexion
                success = aiManager.getGoogleAIService().testConnection();
                if (success) {
                    apiStatusLabel.setText("API: 🟢 Connectée");
                    updateResult("✅ Connexion Google AI établie!");
                } else {
                    apiStatusLabel.setText("API: 🔴 Non connectée");
                    updateResult("❌ Échec de connexion Google AI");
                }

            } else if ("OpenAI GPT-4 Vision".equals(selectedService)) {
                if (!simulationMode && (apiKey == null || apiKey.trim().isEmpty())) {
                    updateResult("❌ Veuillez entrer une clé API OpenAI");
                    return;
                }

                // Configurer le service OpenAI
                if (!simulationMode) {
                    aiManager.getOpenAIService().setApiKey(apiKey);
                }
                aiManager.getOpenAIService().setSimulationMode(simulationMode);

                // Tester la connexion
                success = aiManager.getOpenAIService().testConnection();
                if (success) {
                    apiStatusLabel.setText("API: 🟢 Connectée");
                    updateResult("✅ Connexion OpenAI établie!");
                } else {
                    apiStatusLabel.setText("API: 🔴 Non connectée");
                    updateResult("❌ Échec de connexion OpenAI");
                }
            }

        } catch (Exception e) {
            apiStatusLabel.setText("API: 🔴 Erreur");
            updateResult("❌ Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSettings() {
        updateResult("⚙️ Paramètres IA - Cette fonctionnalité est en développement");
    }

    @FXML
    private void handleHelp() {
        updateResult("🆘 Aide IA\n\n" +
                "1. Sélectionnez un service IA\n" +
                "2. Configurez votre clé API si nécessaire\n" +
                "3. Importez une radiographie\n" +
                "4. Ajoutez les informations du patient (optionnel)\n" +
                "5. Lancez l'analyse\n\n" +
                "Service gratuit: Utilise OpenRouter API avec modèles gratuits\n" +
                "Services payants: Requièrent une clé API valide");
    }

    @FXML
    private void handleUploadImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Sélectionner une radiographie");

        // Filtres pour les images
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.bmp", "*.gif"),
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
                    "\n📏 Taille: " + (selectedImageFile.length() / 1024) + " KB");
        } else {
            updateResult("❌ Aucun fichier sélectionné");
        }
    }

    @FXML
    private void handleRotateImage() {
        if (imageView.getImage() != null) {
            imageRotation += 90;
            imageView.setRotate(imageRotation);
            updateResult("↻ Image pivotée de 90°");
        }
    }

    @FXML
    private void handleZoomIn() {
        if (imageView.getImage() != null) {
            imageScale *= 1.2;
            imageView.setScaleX(imageScale);
            imageView.setScaleY(imageScale);
            updateResult("🔍 Zoom avant");
        }
    }

    @FXML
    private void handleZoomOut() {
        if (imageView.getImage() != null) {
            imageScale /= 1.2;
            imageView.setScaleX(imageScale);
            imageView.setScaleY(imageScale);
            updateResult("🔍 Zoom arrière");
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
            updateResult("🔄 Vue réinitialisée");
        }
    }

    @FXML
    private void handleAnalyze() {
        if (selectedImageFile == null) {
            updateResult("❌ Veuillez d'abord sélectionner une image");
            return;
        }

        // Variables finales pour le lambda
        final File imageFile = selectedImageFile;
        final String selectedService = apiComboBox.getValue();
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
        statusLabel.setText("🔬 Analyse en cours...");
        statusLabel.setStyle("-fx-text-fill: #f59e0b;");

        // Lancer l'analyse dans un thread séparé
        new Thread(() -> {
            try {
                String result = "";

                if (selectedService == null) {
                    result = "❌ Veuillez sélectionner un service IA";
                } else if ("IA Gratuite (OpenRouter)".equals(selectedService)) {
                    // Utiliser le service gratuit
                    result = aiManager.getFreeAIService().analyzeImage(
                            imageFile,
                            xrayType,
                            fullPatientInfo
                    );

                } else if ("Google Gemini Pro".equals(selectedService)) {
                    // Utiliser Google AI
                    result = aiManager.getGoogleAIService().analyzeImage(
                            imageFile,
                            xrayType,
                            fullPatientInfo
                    );

                } else if ("OpenAI GPT-4 Vision".equals(selectedService)) {
                    // Utiliser OpenAI
                    result = aiManager.getOpenAIService().analyzeImage(
                            imageFile,
                            xrayType,
                            fullPatientInfo
                    );

                } else {
                    result = "❌ Service IA non reconnu";
                }

                final String finalResult = result;

                // Mettre à jour l'UI dans le thread JavaFX
                javafx.application.Platform.runLater(() -> {
                    progressIndicator.setVisible(false);
                    analyzeButton.setDisable(false);
                    statusLabel.setText("✅ Analyse terminée");
                    statusLabel.setStyle("-fx-text-fill: #059669;");

                    // Afficher le résultat
                    aiResultTextArea.setText(finalResult);
                    updateResult("✅ Analyse terminée avec succès!");
                });

            } catch (Exception e) {
                final String errorMessage = e.getMessage() != null ? e.getMessage() : "Erreur inconnue";

                javafx.application.Platform.runLater(() -> {
                    progressIndicator.setVisible(false);
                    analyzeButton.setDisable(false);
                    statusLabel.setText("❌ Échec de l'analyse");
                    statusLabel.setStyle("-fx-text-fill: #ef4444;");

                    updateResult("❌ Erreur lors de l'analyse: " + errorMessage);
                    aiResultTextArea.setText("❌ Erreur d'analyse:\n" + errorMessage);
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
        statusLabel.setText("🟡 Sélectionnez une radiographie");
        statusLabel.setStyle("-fx-text-fill: #64748b;");

        updateResult("🗑️ Interface réinitialisée");
    }

    @FXML
    private void handleTestConnection() {
        handleTestAPI();
    }

    @FXML
    private void handleSaveConfiguration() {
        String selectedService = apiComboBox.getValue();
        String apiKey = apiKeyField.getText();
        boolean simulationMode = simulationCheckBox.isSelected();

        if (selectedService == null) {
            updateResult("❌ Veuillez sélectionner un service");
            return;
        }

        try {
            if ("Google Gemini Pro".equals(selectedService)) {
                aiManager.getGoogleAIService().setApiKey(apiKey);
                aiManager.getGoogleAIService().setSimulationMode(simulationMode);
                updateResult("✅ Configuration Google AI sauvegardée");

            } else if ("OpenAI GPT-4 Vision".equals(selectedService)) {
                aiManager.getOpenAIService().setApiKey(apiKey);
                aiManager.getOpenAIService().setSimulationMode(simulationMode);
                updateResult("✅ Configuration OpenAI sauvegardée");

            } else {
                // Sauvegarder le modèle sélectionné pour le service gratuit
                String selectedModel = freeModelComboBox.getValue();
                if (selectedModel != null) {
                    aiManager.getFreeAIService().setCurrentModel(convertDisplayNameToModelId(selectedModel));
                }
                updateResult("✅ Configuration service gratuit sauvegardée");
            }

        } catch (Exception e) {
            updateResult("❌ Erreur lors de la sauvegarde: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAnalyzeImage() {
        handleAnalyze();
    }

    // Méthode utilitaire pour mettre à jour la zone de résultat
    private void updateResult(String message) {
        if (resultArea != null) {
            resultArea.setText(message);
        }
        System.out.println("[AIController] " + message);
    }
}