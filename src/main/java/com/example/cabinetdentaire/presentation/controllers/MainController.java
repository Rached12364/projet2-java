package com.example.cabinetdentaire.presentation.controllers;

import com.example.cabinetdentaire.presentation.MainApplication;
import com.example.cabinetdentaire.services.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;

public class MainController {

    @FXML
    private BorderPane mainBorderPane;

    /**
     * Initialisation du contrôleur principal.
     */
    @FXML
    private void initialize() {
        System.out.println("🎯 MainController initialisé - Chargement de la vue d'accueil");
        loadView("home-view"); // ✅ Chargement de la vue d'accueil
    }

    // ✅ NOUVELLE MÉTHODE POUR LE BOUTON ACCUEIL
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
            AuthService.setCurrentUser(null);
            Stage stage = (Stage) mainBorderPane.getScene().getWindow();
            stage.close();

            try {
                System.out.println("🔄 Redémarrage de l'application...");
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
        // CORRECTION : Utiliser le chemin correct basé sur votre structure
        String[] possiblePaths = {
                "/views/" + viewName + ".fxml",                    // Chemin : resources/views/
                "/com/example/cabinetdentaire/views/" + viewName + ".fxml"  // Chemin : resources/com/example/cabinetdentaire/views/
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
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Méthode utilitaire pour debugger la structure des ressources
     */
    private void debugResourceStructure() {
        System.out.println("🔍 Debug structure des ressources :");
        String[] testFiles = {
                "/views/home-view.fxml",
                "/com/example/cabinetdentaire/views/home-view.fxml",
                "/views/patient-view.fxml",
                "/com/example/cabinetdentaire/views/patient-view.fxml"
        };

        for (String file : testFiles) {
            URL testUrl = getClass().getResource(file);
            if (testUrl != null) {
                System.out.println("✅ Trouvé : " + file);
            } else {
                System.out.println("❌ Introuvable : " + file);
            }
        }
    }
}