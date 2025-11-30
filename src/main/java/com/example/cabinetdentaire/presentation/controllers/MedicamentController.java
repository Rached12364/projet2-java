package com.example.cabinetdentaire.presentation.controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox; // IMPORT MANQUANT AJOUTÉ

import java.net.URL;
import java.util.ResourceBundle;

public class MedicamentController implements Initializable {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> categorieFilter;
    @FXML private ComboBox<String> statutFilter;

    @FXML private TableView<Medicament> medicamentsTable;
    @FXML private TableColumn<Medicament, String> nomCol;
    @FXML private TableColumn<Medicament, String> categorieCol;
    @FXML private TableColumn<Medicament, Integer> stockCol;
    @FXML private TableColumn<Medicament, Integer> seuilCol;
    @FXML private TableColumn<Medicament, Double> prixCol;
    @FXML private TableColumn<Medicament, String> statutCol;
    @FXML private TableColumn<Medicament, String> actionsCol;

    @FXML private Button prevPageBtn;
    @FXML private Button nextPageBtn;
    @FXML private Label pageInfoLabel;

    @FXML private Label totalMedicamentsLabel;
    @FXML private Label stockFaibleLabel;
    @FXML private Label ruptureStockLabel;
    @FXML private Label stockOptimalLabel;

    private ObservableList<Medicament> medicamentsData;
    private ObservableList<Medicament> medicamentsFiltres;
    private int pageActuelle = 1;
    private int itemsParPage = 10;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("💊 MedicamentController initialisé");
        initialiserComposants();
        chargerDonneesTest();
        mettreAJourStats();
    }

    /**
     * Initialise les composants de l'interface
     */
    private void initialiserComposants() {
        // Initialisation des filtres
        categorieFilter.setItems(FXCollections.observableArrayList(
                "Toutes catégories", "Antibiotique", "Antidouleur", "Anti-inflammatoire",
                "Anesthésique", "Antiseptique", "Autre"
        ));
        categorieFilter.setValue("Toutes catégories");

        statutFilter.setItems(FXCollections.observableArrayList(
                "Tous statuts", "Stock optimal", "Stock faible", "Rupture de stock"
        ));
        statutFilter.setValue("Tous statuts");

        // Configuration de la table
        configurerTableau();

        // Désactiver les boutons de pagination initialement
        prevPageBtn.setDisable(true);
        nextPageBtn.setDisable(true);
    }

    /**
     * Configure les colonnes du tableau
     */
    private void configurerTableau() {
        nomCol.setCellValueFactory(new PropertyValueFactory<>("nom"));
        categorieCol.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stock"));
        seuilCol.setCellValueFactory(new PropertyValueFactory<>("seuilMin"));
        prixCol.setCellValueFactory(new PropertyValueFactory<>("prix"));
        statutCol.setCellValueFactory(new PropertyValueFactory<>("statut"));

        // Colonne d'actions avec boutons
        actionsCol.setCellFactory(col -> new TableCell<Medicament, String>() {
            private final Button editBtn = new Button("✏️");
            private final Button deleteBtn = new Button("🗑️");
            private final HBox buttons = new HBox(5, editBtn, deleteBtn);

            {
                // Styles pour les boutons d'action
                editBtn.getStyleClass().add("edit-button");
                deleteBtn.getStyleClass().add("delete-button");

                editBtn.setOnAction(e -> {
                    Medicament medicament = getTableView().getItems().get(getIndex());
                    modifierMedicament(medicament);
                });

                deleteBtn.setOnAction(e -> {
                    Medicament medicament = getTableView().getItems().get(getIndex());
                    supprimerMedicament(medicament);
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(buttons);
                }
            }
        });
    }

    /**
     * Charge des données de test
     */
    private void chargerDonneesTest() {
        medicamentsData = FXCollections.observableArrayList(
                new Medicament("Amoxicilline 500mg", "Antibiotique", 45, 10, 8.50, "Stock optimal"),
                new Medicament("Ibuprofène 400mg", "Antidouleur", 8, 15, 5.20, "Stock faible"),
                new Medicament("Paracétamol 1g", "Antidouleur", 0, 20, 3.80, "Rupture de stock"),
                new Medicament("Lidocaïne", "Anesthésique", 25, 5, 12.30, "Stock optimal"),
                new Medicament("Chlorhexidine", "Antiseptique", 15, 8, 7.90, "Stock optimal"),
                new Medicament("Diclofénac", "Anti-inflammatoire", 30, 12, 6.75, "Stock optimal"),
                new Medicament("Erythromycine", "Antibiotique", 5, 10, 9.20, "Stock faible"),
                new Medicament("Morphine", "Antidouleur", 18, 5, 25.50, "Stock optimal")
        );

        medicamentsFiltres = FXCollections.observableArrayList(medicamentsData);
        medicamentsTable.setItems(medicamentsFiltres);
        mettreAJourPagination();
    }

    // ===== GESTIONNAIRES D'ÉVÉNEMENTS =====

    @FXML
    private void handleNouveauMedicament() {
        System.out.println("➕ Nouveau médicament");
        afficherFormulaireMedicament(null);
    }

    @FXML
    private void handleRecherche() {
        String recherche = searchField.getText().toLowerCase();
        String categorie = categorieFilter.getValue();
        String statut = statutFilter.getValue();

        medicamentsFiltres.clear();

        for (Medicament med : medicamentsData) {
            boolean matchRecherche = recherche.isEmpty() ||
                    med.getNom().toLowerCase().contains(recherche) ||
                    med.getCategorie().toLowerCase().contains(recherche);

            boolean matchCategorie = categorie.equals("Toutes catégories") ||
                    med.getCategorie().equals(categorie);

            boolean matchStatut = statut.equals("Tous statuts") ||
                    med.getStatut().equals(statut);

            if (matchRecherche && matchCategorie && matchStatut) {
                medicamentsFiltres.add(med);
            }
        }

        pageActuelle = 1;
        mettreAJourPagination();
        mettreAJourStats();
    }

    @FXML
    private void handleActualiser() {
        searchField.clear();
        categorieFilter.setValue("Toutes catégories");
        statutFilter.setValue("Tous statuts");
        handleRecherche();
    }

    @FXML
    private void handlePagePrecedente() {
        if (pageActuelle > 1) {
            pageActuelle--;
            mettreAJourPagination();
        }
    }

    @FXML
    private void handlePageSuivante() {
        int totalPages = (int) Math.ceil((double) medicamentsFiltres.size() / itemsParPage);
        if (pageActuelle < totalPages) {
            pageActuelle++;
            mettreAJourPagination();
        }
    }

    // ===== MÉTHODES UTILITAIRES =====

    /**
     * Met à jour la pagination
     */
    private void mettreAJourPagination() {
        int totalItems = medicamentsFiltres.size();
        int totalPages = (int) Math.ceil((double) totalItems / itemsParPage);

        int debut = (pageActuelle - 1) * itemsParPage;
        int fin = Math.min(debut + itemsParPage, totalItems);

        ObservableList<Medicament> pageData = FXCollections.observableArrayList(
                medicamentsFiltres.subList(debut, fin)
        );

        medicamentsTable.setItems(pageData);
        pageInfoLabel.setText(pageActuelle + "/" + totalPages);

        prevPageBtn.setDisable(pageActuelle <= 1);
        nextPageBtn.setDisable(pageActuelle >= totalPages || totalPages == 0);
    }

    /**
     * Met à jour les statistiques
     */
    private void mettreAJourStats() {
        int total = medicamentsFiltres.size();
        int faible = 0;
        int rupture = 0;
        int optimal = 0;

        for (Medicament med : medicamentsFiltres) {
            switch (med.getStatut()) {
                case "Stock faible":
                    faible++;
                    break;
                case "Rupture de stock":
                    rupture++;
                    break;
                case "Stock optimal":
                    optimal++;
                    break;
            }
        }

        totalMedicamentsLabel.setText(String.valueOf(total));
        stockFaibleLabel.setText(String.valueOf(faible));
        ruptureStockLabel.setText(String.valueOf(rupture));
        stockOptimalLabel.setText(String.valueOf(optimal));
    }

    /**
     * Affiche le formulaire de médicament
     */
    private void afficherFormulaireMedicament(Medicament medicament) {
        // TODO: Implémenter le formulaire de création/édition
        String action = medicament == null ? "création" : "modification";
        System.out.println("📝 Formulaire de " + action + " médicament");

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Formulaire Médicament");
        alert.setHeaderText("Fonctionnalité en développement");
        alert.setContentText("Le formulaire de " + action + " de médicament sera bientôt disponible!");
        alert.showAndWait();
    }

    /**
     * Modifie un médicament
     */
    private void modifierMedicament(Medicament medicament) {
        System.out.println("✏️ Modification de: " + medicament.getNom());
        afficherFormulaireMedicament(medicament);
    }

    /**
     * Supprime un médicament
     */
    private void supprimerMedicament(Medicament medicament) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Supprimer le médicament");
        confirm.setHeaderText("Êtes-vous sûr de vouloir supprimer ce médicament ?");
        confirm.setContentText("Médicament: " + medicament.getNom() + "\nCette action est irréversible.");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            medicamentsData.remove(medicament);
            handleRecherche(); // Re-appliquer les filtres
            System.out.println("🗑️ Médicament supprimé: " + medicament.getNom());
        }
    }

    /**
     * Classe interne représentant un médicament
     */
    public static class Medicament {
        private final String nom;
        private final String categorie;
        private final int stock;
        private final int seuilMin;
        private final double prix;
        private final String statut;

        public Medicament(String nom, String categorie, int stock, int seuilMin, double prix, String statut) {
            this.nom = nom;
            this.categorie = categorie;
            this.stock = stock;
            this.seuilMin = seuilMin;
            this.prix = prix;
            this.statut = statut;
        }

        // Getters
        public String getNom() { return nom; }
        public String getCategorie() { return categorie; }
        public int getStock() { return stock; }
        public int getSeuilMin() { return seuilMin; }
        public double getPrix() { return prix; }
        public String getStatut() { return statut; }
    }
}