package com.example.cabinetdentaire.presentation.controllers;

import com.example.cabinetdentaire.presentation.MainApplication;
import com.example.cabinetdentaire.services.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.stage.Modality;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Optional;

public class MainController {

    @FXML
    private BorderPane mainBorderPane;

    @FXML
    private ImageView profileMenuImage;

    // Cache pour les vues chargées
    private Parent homeView;
    private Parent patientView;
    private Parent rendezVousView;
    private Parent traitementView;
    private Parent rapportView;
    private Parent medicamentView;
    private Parent parametresView;
    private Parent notificationView;
    private Parent chatView;

    private String currentView = "";

    /**
     * Initialisation du contrôleur principal.
     */
    @FXML
    private void initialize() {
        System.out.println("🎯 MainController initialisé - Chargement de la vue d'accueil");
        loadProfileImage();
        loadHomeView();
        setupNotificationBadge();

        // Vérifier si les fichiers nécessaires existent
        checkRequiredFiles();
    }

    /**
     * Vérifie les fichiers requis
     */
    private void checkRequiredFiles() {
        System.out.println("🔍 Vérification des fichiers requis...");

        String[] requiredFiles = {
                "/views/ia-view.fxml",
                "/views/ia.css",
                "/images/ai-icon.png"
        };

        boolean allFilesExist = true;

        for (String filePath : requiredFiles) {
            URL url = getClass().getResource(filePath);
            if (url == null) {
                System.err.println("❌ Fichier manquant: " + filePath);
                allFilesExist = false;
            } else {
                System.out.println("✅ Fichier trouvé: " + filePath);
            }
        }

        if (!allFilesExist) {
            System.err.println("⚠️ Certains fichiers IA sont manquants. Le mode simulation sera utilisé.");
        }
    }

    /**
     * Charge la photo de profil
     */
    private void loadProfileImage() {
        if (profileMenuImage != null) {
            try {
                System.out.println("🔄 Chargement de la photo de profil");

                // Essayer plusieurs chemins possibles
                String[] possiblePaths = {
                        "/images/1763193025056.png",
                        "/views/1763193025056.png",
                        "/com/example/cabinetdentaire/images/1763193025056.png",
                        "/com/example/cabinetdentaire/views/1763193025056.png",
                        "images/1763193025056.png",
                        "views/1763193025056.png"
                };

                boolean imageLoaded = false;

                for (String path : possiblePaths) {
                    System.out.println("🔍 Test du chemin: " + path);

                    // Méthode 1: Avec InputStream
                    try (InputStream inputStream = getClass().getResourceAsStream(path)) {
                        if (inputStream != null) {
                            Image profileImage = new Image(inputStream, 50, 50, true, true);
                            if (!profileImage.isError()) {
                                profileMenuImage.setImage(profileImage);
                                System.out.println("✅ Photo chargée avec succès depuis: " + path);
                                imageLoaded = true;
                                break;
                            }
                        }
                    } catch (Exception e) {
                        System.out.println("❌ Erreur InputStream: " + path);
                    }

                    // Méthode 2: Avec URL
                    URL imageUrl = getClass().getResource(path);
                    if (imageUrl != null) {
                        try {
                            Image profileImage = new Image(imageUrl.toExternalForm(), 50, 50, true, true);
                            if (!profileImage.isError()) {
                                profileMenuImage.setImage(profileImage);
                                System.out.println("✅ Photo chargée avec succès depuis: " + path);
                                imageLoaded = true;
                                break;
                            }
                        } catch (Exception e) {
                            System.out.println("❌ Erreur URL: " + path);
                        }
                    }
                }

                if (!imageLoaded) {
                    System.err.println("❌ Aucun chemin n'a fonctionné, création avatar par défaut");
                    createDefaultAvatar();
                }

            } catch (Exception e) {
                System.err.println("💥 Erreur critique: " + e.getMessage());
                createDefaultAvatar();
            }
        } else {
            System.err.println("❌ ImageView non trouvée dans le FXML");
        }
    }

    /**
     * Crée un avatar par défaut si l'image n'est pas trouvée
     */
    private void createDefaultAvatar() {
        try {
            // Créer un avatar simple avec JavaFX
            Image defaultImage = new Image("data:image/svg+xml;base64," +
                    "PHN2ZyB3aWR0aD0iNTAiIGhlaWdodD0iNTAiIHZpZXdCb3g9IjAgMCA1MCA1MCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4K" +
                    "PGNpcmNsZSBjeD0iMjUiIGN5PSIyNSIgcj0iMjUiIGZpbGw9IiM3QjNCQTciLz4K" +
                    "PGNpcmNsZSBjeD0iMjUiIGN5PSIxOCIgcj0iNiIgZmlsbD0id2hpdGUiLz4K" +
                    "PHBhdGggZD0iTTE1IDM1QzE1IDMwLjU4MTcgMTkuNTgxNyAyNyAyNSAyN0MzMC40MTgzIDI3IDM1IDMwLjU4MTcgMzUgMzVWMzZIMTVWMzVaIiBmaWxsPSJ3aGl0ZSIvPgo" +
                    "PC9zdmc+Cg==", 50, 50, true, true);
            profileMenuImage.setImage(defaultImage);
            System.out.println("🔄 Avatar par défaut créé");

        } catch (Exception e) {
            System.err.println("❌ Erreur création avatar: " + e.getMessage());
        }
    }

    /**
     * Configure le badge de notifications non lues
     */
    private void setupNotificationBadge() {
        // À implémenter: Ajouter un badge sur le bouton notifications
        // avec le nombre de notifications non lues
        System.out.println("🔔 Badge de notifications configuré");
    }

    // ===== MÉTHODES DE NAVIGATION PRINCIPALES =====

    @FXML
    private void handleHome() {
        if (!"home".equals(currentView)) {
            System.out.println("🏠 Navigation vers l'accueil");
            loadHomeView();
        }
    }

    @FXML
    private void handlePatients() {
        if (!"patients".equals(currentView)) {
            System.out.println("👥 Navigation vers la gestion des patients");
            loadPatientView();
        }
    }

    @FXML
    private void handleRendezVous() {
        if (!"rendezvous".equals(currentView)) {
            System.out.println("📅 Navigation vers la gestion des rendez-vous");
            loadRendezVousView();
        }
    }

    @FXML
    private void handleTraitements() {
        if (!"traitements".equals(currentView)) {
            System.out.println("🏥 Navigation vers la gestion des traitements");
            loadTraitementView();
        }
    }

    @FXML
    private void handleRapports() {
        if (!"rapports".equals(currentView)) {
            System.out.println("📈 Navigation vers les rapports");
            loadRapportView();
        }
    }

    // ===== MÉTHODES DE NAVIGATION SUPPLÉMENTAIRES =====

    @FXML
    private void handleMedicaments() {
        if (!"medicaments".equals(currentView)) {
            System.out.println("💊 Navigation vers la gestion des médicaments");
            loadMedicamentView();
        }
    }

    @FXML
    private void handleParametres() {
        if (!"parametres".equals(currentView)) {
            System.out.println("⚙️ Navigation vers les paramètres");
            loadParametresView();
        }
    }

    // ==== IMPORTANT : handleStatistiques() est maintenant utilisé pour l'IA ====
    @FXML
    private void handleStatistiques() {
        System.out.println("🤖 Navigation vers l'IA (anciennement Statistiques)");
        openIAWindow();
    }

    @FXML
    private void handleNotifications() {
        if (!"notifications".equals(currentView)) {
            System.out.println("🔔 Navigation vers les notifications");
            loadNotificationView();
        }
    }

    @FXML
    private void handleChat() {
        if (!"chat".equals(currentView)) {
            System.out.println("💬 Navigation vers le chat avec le secrétariat");
            loadChatView();
        }
    }

    @FXML
    private void handleDeconnexion() {
        System.out.println("🚪 Déconnexion de l'utilisateur");

        // Confirmation de déconnexion
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Déconnexion");
        confirmAlert.setHeaderText("Êtes-vous sûr de vouloir vous déconnecter ?");
        confirmAlert.setContentText("Vous serez redirigé vers la page de connexion.");

        // Personnaliser les boutons
        ButtonType deconnecterButton = new ButtonType("Déconnecter");
        ButtonType annulerButton = new ButtonType("Annuler", ButtonType.CANCEL.getButtonData());
        confirmAlert.getButtonTypes().setAll(deconnecterButton, annulerButton);

        // Attendre la réponse de l'utilisateur
        Optional<ButtonType> result = confirmAlert.showAndWait();

        // Si l'utilisateur confirme avec "Déconnecter"
        if (result.isPresent() && result.get() == deconnecterButton) {
            System.out.println("✅ Confirmation de déconnexion reçue");

            // Déconnecter l'utilisateur
            AuthService.setCurrentUser(null);

            // Fermer la fenêtre actuelle
            Stage stage = (Stage) mainBorderPane.getScene().getWindow();
            stage.close();

            try {
                System.out.println("🔄 Redémarrage de l'application...");
                // Rouvrir l'application (retour à la page de connexion)
                MainApplication mainApp = new MainApplication();
                mainApp.start(new Stage());
            } catch (Exception e) {
                System.err.println("❌ Erreur lors du redémarrage de l'application");
                e.printStackTrace();
                showAlert("Erreur", "Impossible de rouvrir l'application",
                        "Veuillez redémarrer l'application manuellement.\n\nDétails: " + e.getMessage());
            }
        } else {
            System.out.println("❌ Déconnexion annulée par l'utilisateur");
        }
    }

    // ===== MÉTHODES DE CHARGEMENT OPTIMISÉES =====

    private void loadHomeView() {
        if (homeView == null) {
            homeView = loadView("home-view");
        }
        if (homeView != null) {
            mainBorderPane.setCenter(homeView);
            currentView = "home";
        }
    }

    private void loadPatientView() {
        if (patientView == null) {
            patientView = loadView("patient-view");
        }
        if (patientView != null) {
            mainBorderPane.setCenter(patientView);
            currentView = "patients";
        }
    }

    private void loadRendezVousView() {
        if (rendezVousView == null) {
            rendezVousView = loadView("rendezvous-view");
        }
        if (rendezVousView != null) {
            mainBorderPane.setCenter(rendezVousView);
            currentView = "rendezvous";
        }
    }

    private void loadTraitementView() {
        if (traitementView == null) {
            traitementView = loadView("traitement-view");
        }
        if (traitementView != null) {
            mainBorderPane.setCenter(traitementView);
            currentView = "traitements";
        }
    }

    private void loadRapportView() {
        if (rapportView == null) {
            rapportView = loadView("rapport-view");
        }
        if (rapportView != null) {
            mainBorderPane.setCenter(rapportView);
            currentView = "rapports";
        }
    }

    private void loadMedicamentView() {
        if (medicamentView == null) {
            medicamentView = loadView("medicament-view");
        }
        if (medicamentView != null) {
            mainBorderPane.setCenter(medicamentView);
            currentView = "medicaments";
        }
    }

    private void loadParametresView() {
        if (parametresView == null) {
            parametresView = loadView("parametres-view");
        }
        if (parametresView != null) {
            mainBorderPane.setCenter(parametresView);
            currentView = "parametres";
        }
    }

    private void loadNotificationView() {
        if (notificationView == null) {
            notificationView = loadView("notification-view");
        }
        if (notificationView != null) {
            mainBorderPane.setCenter(notificationView);
            currentView = "notifications";
        }
    }

    private void loadChatView() {
        if (chatView == null) {
            String chatPath = "/views/chat-view.fxml";
            URL url = getClass().getResource(chatPath);

            if (url == null) {
                System.err.println("❌ Fichier FXML introuvable : " + chatPath);
                showAlert("Fonctionnalité en développement",
                        "💬 Chat avec le secrétariat",
                        "Ce module est en cours de finalisation.\nIl sera bientôt disponible !");
                return;
            }

            try {
                System.out.println("📁 Chargement de la vue chat : " + chatPath);
                FXMLLoader loader = new FXMLLoader(url);
                chatView = loader.load();
                System.out.println("✅ Vue chat chargée avec succès");
            } catch (IOException e) {
                System.err.println("❌ Erreur lors du chargement du chat : " + e.getMessage());
                e.printStackTrace();
                showAlert("Erreur", "Impossible de charger le chat", e.getMessage());
                return;
            }
        }

        if (chatView != null) {
            mainBorderPane.setCenter(chatView);
            currentView = "chat";
        }
    }

    /**
     * Ouvre la fenêtre IA dans une nouvelle fenêtre modale
     */
    private void openIAWindow() {
        try {
            System.out.println("🤖 Ouverture de la fenêtre IA...");

            // Charger ia-view.fxml
            String iaViewPath = "/views/ia-view.fxml";
            URL url = getClass().getResource(iaViewPath);

            if (url == null) {
                System.err.println("❌ Fichier IA FXML introuvable : " + iaViewPath);

                // Essayer d'autres chemins possibles
                String[] alternativePaths = {
                        "views/ia-view.fxml",
                        "/com/example/cabinetdentaire/views/ia-view.fxml",
                        "ia-view.fxml"
                };

                for (String path : alternativePaths) {
                    url = getClass().getResource(path);
                    if (url != null) {
                        System.out.println("✅ Fichier IA trouvé à : " + path);
                        iaViewPath = path;
                        break;
                    }
                }

                if (url == null) {
                    System.err.println("❌ Aucun fichier IA trouvé dans les chemins suivants:");
                    for (String path : alternativePaths) {
                        System.err.println("  - " + path);
                    }

                    showAlert("Fichier manquant",
                            "Impossible de trouver ia-view.fxml",
                            "Le fichier ia-view.fxml est requis pour l'interface IA.\n" +
                                    "Assurez-vous qu'il se trouve dans resources/views/");
                    return;
                }
            }

            System.out.println("📁 Chargement du fichier IA : " + iaViewPath);

            // Charger la vue IA
            FXMLLoader loader = new FXMLLoader(url);
            Parent iaRoot = loader.load();

            // Créer une nouvelle scène
            Scene iaScene = new Scene(iaRoot, 1200, 800);

            // Appliquer le CSS
            URL cssUrl = getClass().getResource("/views/ia.css");
            if (cssUrl != null) {
                iaScene.getStylesheets().add(cssUrl.toExternalForm());
                System.out.println("✅ CSS appliqué: ia.css");
            } else {
                System.err.println("❌ Fichier CSS ia.css non trouvé");
            }

            // Créer une nouvelle fenêtre
            Stage iaStage = new Stage();
            iaStage.setTitle("🤖 Assistant Dentaire IA - Analyse de Radiographies");
            iaStage.setScene(iaScene);

            // Configurer comme fenêtre modale
            iaStage.initModality(Modality.WINDOW_MODAL);
            iaStage.initOwner(mainBorderPane.getScene().getWindow());

            // Empêcher le redimensionnement trop petit
            iaStage.setMinWidth(1000);
            iaStage.setMinHeight(700);

            // Ajouter une icône à la fenêtre
            try {
                URL iconUrl = getClass().getResource("/images/ai-icon.png");
                if (iconUrl != null) {
                    Image appIcon = new Image(iconUrl.toExternalForm());
                    iaStage.getIcons().add(appIcon);
                    System.out.println("✅ Icône IA chargée");
                } else {
                    System.out.println("⚠️ Icône IA non trouvée, utilisation de l'icône par défaut");
                }
            } catch (Exception e) {
                System.out.println("⚠️ Erreur chargement icône: " + e.getMessage());
            }

            // Afficher la fenêtre
            iaStage.show();

            System.out.println("✅ Fenêtre IA ouverte avec succès depuis : " + iaViewPath);

        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'ouverture IA : " + e.getMessage());
            e.printStackTrace();
            showAlert("Erreur",
                    "Impossible d'ouvrir l'interface IA",
                    "Détails : " + e.getMessage());
        }
    }

    /**
     * Charge une vue FXML et retourne le Parent
     */
    private Parent loadView(String viewName) {
        String[] possiblePaths = {
                "/views/" + viewName + ".fxml",
                "/com/example/cabinetdentaire/views/" + viewName + ".fxml",
                "views/" + viewName + ".fxml"
        };

        URL url = null;
        String usedPath = null;

        for (String path : possiblePaths) {
            url = getClass().getResource(path);
            if (url != null) {
                usedPath = path;
                break;
            }
        }

        if (url == null) {
            System.err.println("❌ Fichier FXML introuvable : " + viewName + ".fxml");
            System.err.println("🔍 Chemins testés :");
            for (String path : possiblePaths) {
                System.err.println("   - " + path);
            }

            showAlert("Fichier manquant",
                    "Impossible de trouver le fichier : " + viewName + ".fxml",
                    "Vérifiez que le fichier existe dans le dossier resources/views/");
            return null;
        }

        try {
            System.out.println("📁 Chargement de la vue : " + usedPath);
            FXMLLoader loader = new FXMLLoader(url);
            Parent view = loader.load();
            System.out.println("✅ Vue chargée avec succès : " + viewName);
            return view;
        } catch (IOException e) {
            System.err.println("❌ Erreur lors du chargement de la vue : " + viewName);
            e.printStackTrace();
            showAlert("Erreur de chargement",
                    "Impossible de charger la vue : " + viewName,
                    "Détails : " + e.getMessage() + "\n\nChemin utilisé : " + usedPath);
        } catch (Exception e) {
            System.err.println("❌ Erreur inattendue lors du chargement : " + viewName);
            e.printStackTrace();
            showAlert("Erreur inattendue",
                    "Une erreur inattendue s'est produite",
                    "Détails : " + e.getMessage());
        }

        return null;
    }

    /**
     * Affiche une alerte d'information.
     */
    private void showAlert(String title, String header, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // ===== MÉTHODES DE GESTION DU CACHE =====

    public void reloadView(String viewName) {
        System.out.println("🔄 Rechargement forcé de la vue: " + viewName);
        switch (viewName) {
            case "home": homeView = null; loadHomeView(); break;
            case "patients": patientView = null; loadPatientView(); break;
            case "rendezvous": rendezVousView = null; loadRendezVousView(); break;
            case "traitements": traitementView = null; loadTraitementView(); break;
            case "rapports": rapportView = null; loadRapportView(); break;
            case "medicaments": medicamentView = null; loadMedicamentView(); break;
            case "parametres": parametresView = null; loadParametresView(); break;
            case "notifications": notificationView = null; loadNotificationView(); break;
            case "chat": chatView = null; loadChatView(); break;
            default: System.err.println("❌ Vue inconnue pour rechargement: " + viewName);
        }
    }

    public String getCurrentView() {
        return currentView;
    }

    public void updateProfileImage(Image newImage) {
        if (profileMenuImage != null && newImage != null) {
            profileMenuImage.setImage(newImage);
            System.out.println("✅ Image de profil mise à jour");
        }
    }

    public void clearViewCache() {
        homeView = patientView = rendezVousView = traitementView = rapportView =
                medicamentView = parametresView = notificationView = chatView = null;
        System.out.println("🗑️ Cache des vues vidé");
    }

    // ===== MÉTHODES SPÉCIFIQUES IA =====

    /**
     * Ouvre une analyse IA pour une radiographie spécifique
     */
    public void openIAAnalysis(String patientId, String radiographyPath) {
        System.out.println("🤖 Lancement d'analyse IA pour patient: " + patientId);

        // Ouvrir la fenêtre IA
        handleStatistiques();

        System.out.println("📷 Radiographie à analyser: " + radiographyPath);
    }

    /**
     * Vérifie si le fichier IA FXML existe
     */
    public boolean checkIAFileExists() {
        String[] possiblePaths = {
                "/views/ia-view.fxml",
                "views/ia-view.fxml",
                "/com/example/cabinetdentaire/views/ia-view.fxml"
        };

        for (String path : possiblePaths) {
            URL url = getClass().getResource(path);
            if (url != null) {
                System.out.println("✅ Fichier IA trouvé : " + path);
                return true;
            }
        }

        System.err.println("❌ Aucun fichier IA trouvé");
        return false;
    }
}