// src/main/java/com/example/cabinetdentaire/presentation/controllers/TraitementController.java

package com.example.cabinetdentaire.presentation.controllers;

import com.example.cabinetdentaire.database.PatientDAO;
import com.example.cabinetdentaire.database.TraitementDAO;
import com.example.cabinetdentaire.models.Patient;
import com.example.cabinetdentaire.models.Traitement;
import com.example.cabinetdentaire.models.TypeActe;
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
import java.time.LocalDate;
import java.util.List;

public class TraitementController {

    @FXML private TableView<Traitement> traitementTable;
    @FXML private TableColumn<Traitement, String> colPatient;
    @FXML private TableColumn<Traitement, String> colType;
    @FXML private TableColumn<Traitement, String> colCout;
    @FXML private TableColumn<Traitement, String> colStatut;

    // ✅ Modification : on utilise un champ CIN au lieu de "ID Patient"
    @FXML private TextField patientCinField; // ← Renommé
    @FXML private ComboBox<TypeActe> typeActeComboBox;
    @FXML private TextField coutField;
    @FXML private TextArea notesCliniquesArea;

    private final TraitementDAO traitementDAO = new TraitementDAO();
    private final PatientDAO patientDAO = new PatientDAO();
    private final ObservableList<Traitement> traitementData = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colPatient.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().patient().getNomComplet()));
        colType.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().typeActe().description()));
        colCout.setCellValueFactory(cell -> {
            double cout = cell.getValue().coutFinal();
            return new SimpleStringProperty(String.format("%.2fDT", cout));
        });
        colStatut.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().statut()));

        traitementTable.setItems(traitementData);
        typeActeComboBox.setItems(FXCollections.observableArrayList(TypeActe.tousLesTypesActes()));
        chargerTraitements();
    }

    @FXML
    private void creerTraitement() {
        if (patientCinField.getText().trim().isEmpty() || typeActeComboBox.getValue() == null) {
            showAlert("Erreur", "CIN du patient et type d'acte requis.");
            return;
        }

        showLoading("Création du traitement en cours...");

        new Thread(() -> {
            try {
                String cin = patientCinField.getText().trim(); // ✅ CIN au lieu de ID

                TypeActe typeActe = typeActeComboBox.getValue();
                double cout = coutField.getText().trim().isEmpty()
                        ? typeActe.coutBase()
                        : Double.parseDouble(coutField.getText().trim());
                String notes = notesCliniquesArea.getText().trim();

                // ✅ Utilisation de findByCin (doit exister dans PatientDAO)
                Patient patient = patientDAO.findByCin(cin)
                        .orElseThrow(() -> new IllegalArgumentException("Patient non trouvé avec CIN : " + cin));

                Traitement traitement = new Traitement(
                        0,
                        patient,
                        typeActe,
                        LocalDate.now(),
                        "PLANIFIE",
                        notes.isEmpty() ? null : notes,
                        cout
                );

                traitementDAO.save(traitement);

                Platform.runLater(() -> {
                    hideLoading();
                    traitementData.add(traitement);
                    viderFormulaire();
                    showAlert("Succès", "Traitement ajouté !");
                });
            } catch (NumberFormatException e) {
                Platform.runLater(() -> {
                    hideLoading();
                    showAlert("Erreur", "Coût invalide.");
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
    private void rafraichir() {
        showLoading("Actualisation en cours...");
        new Thread(() -> {
            try {
                List<Traitement> traitements = traitementDAO.findAll();
                Platform.runLater(() -> {
                    hideLoading();
                    traitementData.setAll(traitements);
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    hideLoading();
                    showAlert("Erreur", "Échec actualisation : " + e.getMessage());
                });
            }
        }).start();
    }

    private void chargerTraitements() {
        new Thread(() -> {
            try {
                List<Traitement> traitements = traitementDAO.findAll();
                Platform.runLater(() -> {
                    traitementData.setAll(traitements);
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert("Erreur", "Échec chargement : " + e.getMessage());
                });
            }
        }).start();
    }

    private void viderFormulaire() {
        patientCinField.clear(); // ✅ Efface le CIN
        typeActeComboBox.setValue(null);
        coutField.clear();
        notesCliniquesArea.clear();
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
            loadingStage.initOwner(traitementTable.getScene().getWindow());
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