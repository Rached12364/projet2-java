// src/main/java/com/example/cabinetdentaire/presentation/controllers/RapportController.java

package com.example.cabinetdentaire.presentation.controllers;

import com.example.cabinetdentaire.rapport.ServiceRapportFinancier;
import com.example.cabinetdentaire.rapport.ServiceRapportMedical; // ✅ IMPORT AJOUTÉ
import com.example.cabinetdentaire.rapport.ServiceRapportPatient;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.Label;

import java.time.YearMonth;
import java.util.List;

public class RapportController {

    @FXML private Label labelTotalPatients;
    @FXML private Label labelRdvMois;
    @FXML private Label labelChiffreAffaires;
    @FXML private Label labelPatientsAllergies;

    // ✅ Graphiques
    @FXML private BarChart<String, Number> patientsBarChart;
    @FXML private LineChart<String, Number> caLineChart;

    private final ServiceRapportPatient servicePatient = new ServiceRapportPatient();
    private final ServiceRapportFinancier serviceFinancier = new ServiceRapportFinancier();
    private final ServiceRapportMedical serviceMedical = new ServiceRapportMedical(); // ✅ SERVICE AJOUTÉ

    @FXML
    private void initialize() {
        chargerRapports();
        genererGraphiques();
    }

    private void chargerRapports() {
        try {
            labelTotalPatients.setText(String.valueOf(servicePatient.compterPatientsTotal()));
            // ✅ CORRIGÉ : utiliser serviceMedical au lieu de serviceFinancier
            labelRdvMois.setText(String.valueOf(serviceMedical.compterRdvCeMois()));
            labelChiffreAffaires.setText(serviceFinancier.genererRapportMensuel(YearMonth.now()));
            labelPatientsAllergies.setText(String.valueOf(servicePatient.compterPatientsAvecAllergies()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void genererGraphiques() {
        // 🔹 Graphique 1 : Patients par mois (BarChart)
        CategoryAxis xAxis1 = new CategoryAxis();
        NumberAxis yAxis1 = new NumberAxis();
        xAxis1.setLabel("Mois");
        yAxis1.setLabel("Nombre de patients");

        XYChart.Series<String, Number> series1 = new XYChart.Series<>();
        series1.setName("Patients");

        // Données simulées
        List<String> mois = List.of("Jan", "Fév", "Mar", "Avr", "Mai", "Juin");
        for (String m : mois) {
            int nb = (int) (Math.random() * 20 + 5);
            series1.getData().add(new XYChart.Data<>(m, nb));
        }

        patientsBarChart.getData().add(series1); // ✅ UTILISER LE CHAMP EXISTANT

        // 🔹 Graphique 2 : Chiffre d'affaires mensuel (LineChart)
        CategoryAxis xAxis2 = new CategoryAxis();
        NumberAxis yAxis2 = new NumberAxis();
        xAxis2.setLabel("Mois");
        yAxis2.setLabel("Chiffre d'affaires (€)");

        XYChart.Series<String, Number> series2 = new XYChart.Series<>();
        series2.setName("CA");

        for (String m : mois) {
            double ca = Math.random() * 10000;
            series2.getData().add(new XYChart.Data<>(m, ca));
        }

        caLineChart.getData().add(series2); // ✅ UTILISER LE CHAMP EXISTANT
    }
}