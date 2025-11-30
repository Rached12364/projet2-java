package com.example.cabinetdentaire.presentation.controllers;

import com.example.cabinetdentaire.presentation.MainApplication;
import com.example.cabinetdentaire.services.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Optional;

public class MainController {

    @FXML
    private BorderPane mainBorderPane;

    @FXML
    private ImageView profileMenuImage;

    /**
     * Initialisation du contrôleur principal.
     */
    @FXML
    private void initialize() {
        System.out.println("🎯 MainController initialisé - Chargement de la vue d'accueil");
        loadProfileImage();
        loadView("home-view");
    }

    /**
     * Charge la photo de profil 1763193025056.png
     */
    private void loadProfileImage() {
        if (profileMenuImage != null) {
            try {
                System.out.println("🔄 Chargement de la photo: 1763193025056.png");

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
            // Avatar SVG simple pour le docteur
            String svgData = "data:image/svg+xml;base64,"
                    + "PHN2ZyB3aWR0aD0iNTAiIGhlaWdodD0iNTAiIHZpZXdCb3g9IjAgMCA1MCA1MCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4K"
                    + "PGNpcmNsZSBjeD0iMjUiIGN5PSIyNSIgcj0iMjUiIGZpbGw9IiM3QjNCQTciLz4K"
                    + "PGNpcmNsZSBjeD0iMjUiIGN5PSIxOCIgcj0iNiIgZmlsbD0id2hpdGUiLz4K"
                    + "PHBhdGggZD0iTTE1IDM1QzE1IDMwLjU4MTcgMTkuNTgxNyAyNyAyNSAyN0MzMC40MTgzIDI3IDM1IDMwLjU4MTcgMzUgMzVWMzZIMTVWMzVaIiBmaWxsPSJ3aGl0ZSIvPgo"
                    + "PC9zdmc+Cg==";

            Image defaultImage = new Image(svgData, 50, 50, true, true);
            profileMenuImage.setImage(defaultImage);
            System.out.println("🔄 Avatar par défaut créé");

        } catch (Exception e) {
            System.err.println("❌ Erreur création avatar: " + e.getMessage());
        }
    }

    // ===== MÉTHODES DE NAVIGATION PRINCIPALES =====

    @FXML
    private void handleHome() {
        System.out.println("🏠 Navigation vers l'accueil");
        loadView("home-view");
    }

    @FXML
    private void handlePatients() {
        System.out.println("👥 Navigation vers la gestion des patients");
        loadView("patient-view");
    }

    @FXML
    private void handleRendezVous() {
        System.out.println("📅 Navigation vers la gestion des rendez-vous");
        loadView("rendezvous-view");
    }

    @FXML
    private void handleTraitements() {
        System.out.println("🏥 Navigation vers la gestion des traitements");
        loadView("traitement-view");
    }

    @FXML
    private void handleRapports() {
        System.out.println("📈 Navigation vers les rapports");
        loadView("rapport-view");
    }

    // ===== MÉTHODES DE NAVIGATION SUPPLÉMENTAIRES =====

    @FXML
    private void handleMedicaments() {
        System.out.println("💊 Navigation vers la gestion des médicaments");
        loadView("medicament-view");
    }

    @FXML
    private void handleFacturation() {
        System.out.println("💰 Navigation vers la facturation");
        showAlert("Information", "Fonctionnalité en développement");
    }

    @FXML
    private void handleParametres() {
        System.out.println("⚙️ Navigation vers les paramètres");
        loadView("parametres-view");
    }

    @FXML
    private void handleStatistiques() {
        System.out.println("📊 Navigation vers les statistiques");
        showAlert("Information", "Fonctionnalité en développement");
    }

    @FXML
    private void handleNotifications() {
        System.out.println("🔔 Navigation vers les notifications");
        showAlert("Information", "Fonctionnalité en développement");
    }

    @FXML
    private void handleDeconnexion() {
        System.out.println("🚪 Déconnexion de l'utilisateur");

        // Confirmation de déconnexion
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Déconnexion");
        confirmAlert.setHeaderText("Êtes-vous sûr de vouloir vous déconnecter ?");
        confirmAlert.setContentText("Vous serez redirigé vers la page de connexion.");

        // Ajouter les boutons OK et Annuler
        confirmAlert.getButtonTypes().setAll(ButtonType.OK, ButtonType.CANCEL);

        // Attendre la réponse de l'utilisateur
        Optional<ButtonType> result = confirmAlert.showAndWait();

        // Si l'utilisateur confirme avec OK
        if (result.isPresent() && result.get() == ButtonType.OK) {
            System.out.println("✅ Confirmation de déconnexion reçue");

            // Déconnecter l'utilisateur
            AuthService.setCurrentUser(null);

            // Fermer la fenêtre actuelle
            Stage stage = (Stage) mainBorderPane.getScene().getWindow();
            stage.close();

            try {
                System.out.println("🔄 Redémarrage de l'application...");
                // Rouvrir l'application (retour à la page de connexion)
                new MainApplication().start(new Stage());
            } catch (Exception e) {
                System.err.println("❌ Erreur lors du redémarrage de l'application");
                e.printStackTrace();
                showAlert("Erreur", "Impossible de rouvrir l'application : " + e.getMessage());
            }
        } else {
            System.out.println("❌ Déconnexion annulée par l'utilisateur");
        }
    }

    /**
     * Charge une vue FXML dans la zone centrale.
     * @param viewName Le nom de la vue (sans extension .fxml)
     */
    private void loadView(String viewName) {
        // Chemins possibles pour les vues FXML
        String[] possiblePaths = {
                "/views/" + viewName + ".fxml",
                "/com/example/cabinetdentaire/views/" + viewName + ".fxml"
        };

        URL url = null;
        String usedPath = null;

        // Essayer les différents chemins possibles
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
                    "Impossible de trouver le fichier : " + viewName + ".fxml\n\n" +
                            "Vérifiez que le fichier existe dans le dossier resources/");
            return;
        }

        try {
            System.out.println("📁 Chargement de la vue : " + usedPath);
            FXMLLoader loader = new FXMLLoader(url);
            Parent view = loader.load();
            mainBorderPane.setCenter(view);
            System.out.println("✅ Vue chargée avec succès : " + viewName);

        } catch (IOException e) {
            System.err.println("❌ Erreur lors du chargement de la vue : " + viewName);
            e.printStackTrace();
            showAlert("Erreur de chargement",
                    "Impossible de charger la vue : " + viewName +
                            "\n\nDétails : " + e.getMessage() +
                            "\n\nChemin utilisé : " + usedPath);
        } catch (Exception e) {
            System.err.println("❌ Erreur inattendue lors du chargement : " + viewName);
            e.printStackTrace();
            showAlert("Erreur inattendue",
                    "Une erreur inattendue s'est produite : " + e.getMessage());
        }
    }

    /**
     * Affiche une alerte d'erreur.
     * @param title Le titre de l'alerte
     * @param message Le message de l'alerte
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}