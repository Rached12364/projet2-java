package com.example.cabinetdentaire.presentation.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class HomeController {

    @FXML
    private ComboBox<String> periodSelector;

    @FXML
    public void initialize() {
        System.out.println("🏠 Dashboard Controller initialisé");

        // Initialiser les données du dashboard
        initializeDashboardData();

        // Configurer le sélecteur de période
        initializePeriodSelector();

        System.out.println("✅ Dashboard configuré avec succès");
    }

    private void initializeDashboardData() {
        // Données simulées pour le dashboard
        // Les labels sont maintenant directement dans le FXML
        System.out.println("📊 Données du dashboard initialisées");
    }

    private void initializePeriodSelector() {
        if (periodSelector != null) {
            ObservableList<String> periods = FXCollections.observableArrayList(
                    "7 derniers jours",
                    "30 derniers jours",
                    "6 derniers mois",
                    "Cette année"
            );
            periodSelector.setItems(periods);
            periodSelector.setValue("6 derniers mois");

            // Écouteur pour les changements de période
            periodSelector.valueProperty().addListener((observable, oldValue, newValue) -> {
                System.out.println("📅 Période sélectionnée: " + newValue);
                updateChartData(newValue);
            });
        }
    }

    private void updateChartData(String period) {
        // Logique pour mettre à jour les données du graphique selon la période
        System.out.println("🔄 Mise à jour des données pour: " + period);
    }

    // Méthodes pour les actions rapides
    @FXML
    private void handleNewAppointment() {
        System.out.println("📅 Nouveau rendez-vous demandé");
    }

    @FXML
    private void handleNewPatient() {
        System.out.println("👥 Nouveau patient demandé");
    }

    @FXML
    private void handleViewReports() {
        System.out.println("📊 Voir rapports demandé");
    }

    @FXML
    private void handleSeeAllActivities() {
        System.out.println("📋 Voir toutes les activités");
    }
}