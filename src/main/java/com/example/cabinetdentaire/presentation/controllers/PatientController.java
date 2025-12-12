// src/main/java/com/example/cabinetdentaire/presentation/controllers/PatientController.java

package com.example.cabinetdentaire.presentation.controllers;

import com.example.cabinetdentaire.database.PatientDAO;
import com.example.cabinetdentaire.models.Patient;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.scene.paint.Color;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class PatientController {

    // 🔹 TABLE VIEW & COLONNES (toutes doivent être déclarées !)
    @FXML private TableView<Patient> patientsTable;
    @FXML private TableColumn<Patient, String> colCin;        // ✅ ajoutée
    @FXML private TableColumn<Patient, String> colNom;
    @FXML private TableColumn<Patient, String> colPrenom;
    @FXML private TableColumn<Patient, String> colTelephone;
    @FXML private TableColumn<Patient, String> colEmail;      // ✅ ajoutée

    // 🔹 CHAMPS DU FORMULAIRE
    @FXML private TextField txtCin;
    @FXML private TextField txtNom, txtPrenom, txtTelephone, txtEmail, txtRecherche;
    @FXML private TextArea txtAdresse, txtAllergies, txtAntecedents;
    @FXML private DatePicker dateNaissance;

    private final PatientDAO patientDAO = new PatientDAO();
    private final ObservableList<Patient> patientsData = FXCollections.observableArrayList();

    // 🔹 INITIALISATION
    @FXML
    private void initialize() {
        // 🔸 Lier TOUTES les colonnes
        colCin.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("cin"));
        colNom.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("prenom"));
        colTelephone.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("telephone"));
        colEmail.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("email"));

        patientsTable.setItems(patientsData);
        chargerPatients();
    }

    // 🔹 GESTION DES ACTIONS
    @FXML
    private void handleAjouterPatient() {
        String cin = txtCin.getText().trim();
        if (cin.isEmpty()) {
            showAlert("Erreur", "Le CIN est obligatoire.");
            return;
        }
        if (txtNom.getText().isBlank() || txtTelephone.getText().isBlank()) {
            showAlert("Erreur", "Le nom et le téléphone sont obligatoires.");
            return;
        }

        showLoading("Ajout du patient en cours...");

        new Thread(() -> {
            try {
                Patient nouveauPatient = new Patient(
                        cin,
                        txtNom.getText(),
                        txtPrenom.getText(),
                        dateNaissance.getValue(),
                        txtTelephone.getText(),
                        txtEmail.getText(),
                        txtAdresse.getText(),
                        txtAllergies.getText(),
                        txtAntecedents.getText()
                );

                patientDAO.save(nouveauPatient);

                Platform.runLater(() -> {
                    hideLoading();
                    patientsData.add(nouveauPatient);
                    viderFormulaire();
                    showAlert("Succès", "Patient ajouté avec CIN: " + nouveauPatient.getCin());
                });

            } catch (Exception e) {
                Platform.runLater(() -> {
                    hideLoading();
                    e.printStackTrace();
                    showAlert("Erreur", "Impossible d'ajouter le patient :\n" + e.getMessage());
                });
            }
        }).start();
    }

    @FXML
    private void handleRechercherPatient() {
        showLoading("Recherche en cours...");
        new Thread(() -> {
            try {
                String critere = txtRecherche.getText().trim();
                List<Patient> resultats = critere.isEmpty()
                        ? patientDAO.findAll()
                        : patientDAO.findByNomOrPrenom(critere);

                Platform.runLater(() -> {
                    hideLoading();
                    patientsData.setAll(resultats);
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    hideLoading();
                    showAlert("Erreur", "Échec de la recherche : " + e.getMessage());
                });
            }
        }).start();
    }

    @FXML
    private void handleSupprimerPatient() {
        Patient selected = patientsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Info", "Veuillez sélectionner un patient à supprimer.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation");
        confirmation.setHeaderText(null);
        confirmation.setContentText("Êtes-vous sûr de vouloir supprimer ce patient ?\n" + selected.getNomComplet());

        ButtonType result = confirmation.showAndWait().orElse(ButtonType.CANCEL);
        if (result == ButtonType.OK) {
            showLoading("Suppression en cours...");

            new Thread(() -> {
                try {
                    patientDAO.deleteByCin(selected.getCin());
                    Platform.runLater(() -> {
                        hideLoading();
                        patientsData.remove(selected);
                        viderFormulaire();
                        showAlert("Succès", "Patient supprimé avec succès.");
                    });
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        hideLoading();
                        e.printStackTrace();
                        showAlert("Erreur", "Échec de la suppression :\n" + e.getMessage());
                    });
                }
            }).start();
        }
    }

    // 🔹 UTILITAIRES
    private void chargerPatients() {
        new Thread(() -> {
            try {
                List<Patient> patients = patientDAO.findAll();
                Platform.runLater(() -> {
                    patientsData.setAll(patients);
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert("Erreur", "Échec du chargement : " + e.getMessage());
                });
            }
        }).start();
    }

    private void viderFormulaire() {
        txtCin.clear();
        txtNom.clear();
        txtPrenom.clear();
        txtTelephone.clear();
        txtEmail.clear();
        txtAdresse.clear();
        txtAllergies.clear();
        txtAntecedents.clear();
        dateNaissance.setValue(null);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // 🔹 CHARGEMENT AVEC MINIMUM DE VISIBILITÉ
    private Stage loadingStage;
    private long loadingStartTime;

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
            loadingStage.initOwner(patientsTable.getScene().getWindow());
            loadingStage.setScene(new javafx.scene.Scene(overlay, Color.TRANSPARENT));
            loadingStage.setAlwaysOnTop(true);
            loadingStage.show();

            loadingStartTime = System.currentTimeMillis();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void hideLoading() {
        if (loadingStage == null || !loadingStage.isShowing()) {
            return;
        }

        long elapsedTime = System.currentTimeMillis() - loadingStartTime;
        long remainingTime = 300 - elapsedTime; // Minimum 300ms (corrigé)

        if (remainingTime <= 0) {
            loadingStage.close();
        } else {
            new Thread(() -> {
                try {
                    Thread.sleep(Math.max(0, remainingTime));
                    Platform.runLater(() -> {
                        if (loadingStage != null && loadingStage.isShowing()) {
                            loadingStage.close();
                        }
                    });
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        }
    }
}