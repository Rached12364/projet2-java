// src/main/java/com/example/cabinetdentaire/presentation/controllers/RendezVousController.java

package com.example.cabinetdentaire.presentation.controllers;

import com.example.cabinetdentaire.database.PatientDAO;
import com.example.cabinetdentaire.database.RendezVousDAO;
import com.example.cabinetdentaire.models.Patient;
import com.example.cabinetdentaire.models.RendezVous;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.scene.paint.Color;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class RendezVousController {

    @FXML private TableView<RendezVous> rdvTable;
    @FXML private TableColumn<RendezVous, String> colPatient;
    @FXML private TableColumn<RendezVous, String> colDate;
    @FXML private TableColumn<RendezVous, String> colRaison;
    @FXML private TableColumn<RendezVous, String> colStatut;

    // ✅ Utiliser CIN au lieu de ID
    @FXML private TextField patientCinField; // Renommé
    @FXML private TextField dateHeureField;
    @FXML private TextField raisonField;

    private final RendezVousDAO rdvDAO = new RendezVousDAO();
    private final PatientDAO patientDAO = new PatientDAO();
    private final ObservableList<RendezVous> rdvData = FXCollections.observableArrayList();
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    private void initialize() {
        colPatient.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().patient().getNomComplet()));
        colDate.setCellValueFactory(cell -> {
            String dateStr = cell.getValue().dateHeure().format(formatter);
            return new SimpleStringProperty(dateStr);
        });
        colRaison.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().raison()));
        colStatut.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().statut()));

        rdvTable.setItems(rdvData);
        chargerRendezVous();
    }

    @FXML
    private void planifierRendezVous() {
        if (patientCinField.getText().trim().isEmpty() ||
                dateHeureField.getText().trim().isEmpty() ||
                raisonField.getText().trim().isEmpty()) {
            showAlert("Erreur", "Tous les champs sont obligatoires.");
            return;
        }

        showLoading("Planification en cours...");

        new Thread(() -> {
            try {
                String cin = patientCinField.getText().trim(); // ✅ CIN
                LocalDateTime dateHeure = LocalDateTime.parse(dateHeureField.getText().trim(), formatter);
                String raison = raisonField.getText().trim();

                // ✅ Utiliser findByCin
                Patient patient = patientDAO.findByCin(cin)
                        .orElseThrow(() -> new IllegalArgumentException("Patient non trouvé avec CIN : " + cin));

                RendezVous rdv = new RendezVous(0, patient, dateHeure, raison, "PLANIFIE");
                rdvDAO.save(rdv);

                Platform.runLater(() -> {
                    hideLoading();
                    rdvData.add(rdv);
                    viderFormulaire();
                    showAlert("Succès", "Rendez-vous ajouté !");
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    hideLoading();
                    e.printStackTrace();
                    showAlert("Erreur", "Échec : " + e.getMessage());
                });
            }
        }).start();
    }

    @FXML
    private void actualiserRendezVous() {
        showLoading("Actualisation en cours...");
        new Thread(() -> {
            try {
                List<RendezVous> rdvs = rdvDAO.findAll();
                Platform.runLater(() -> {
                    hideLoading();
                    rdvData.setAll(rdvs);
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    hideLoading();
                    showAlert("Erreur", "Échec actualisation : " + e.getMessage());
                });
            }
        }).start();
    }

    private void chargerRendezVous() {
        new Thread(() -> {
            try {
                List<RendezVous> rdvs = rdvDAO.findAll();
                Platform.runLater(() -> {
                    rdvData.setAll(rdvs);
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert("Erreur", "Échec chargement : " + e.getMessage());
                });
            }
        }).start();
    }

    private void viderFormulaire() {
        patientCinField.clear(); // ✅ Effacer CIN
        dateHeureField.clear();
        raisonField.clear();
    }

    private void showAlert(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // === MÉTHODES DE CHARGEMENT AVEC DÉLAI MINIMUM ===
    private Stage loadingStage;

    private void showLoading(String message) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/views/LoadingOverlay.fxml")
            );
            StackPane overlay = loader.load();

            LoadingController controller = loader.getController();
            if (controller != null) {
                controller.setMessage(message);
            }

            loadingStage = new Stage();
            loadingStage.initStyle(StageStyle.TRANSPARENT);
            loadingStage.initOwner(rdvTable.getScene().getWindow());
            loadingStage.setScene(new javafx.scene.Scene(overlay, Color.TRANSPARENT));
            loadingStage.setAlwaysOnTop(true);
            loadingStage.show();

            new Thread(() -> {
                try {
                    Thread.sleep(600);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void hideLoading() {
        if (loadingStage != null && loadingStage.isShowing()) {
            loadingStage.close();
        }
    }
}