// src/main/java/com/example/cabinetdentaire/models/RendezVous.java

package com.example.cabinetdentaire.models;

import java.time.LocalDateTime;

public final class RendezVous {
    private final int id;
    private final Patient patient;
    private final LocalDateTime dateHeure;
    private final String raison;
    private final String statut;

    public RendezVous(int id, Patient patient, LocalDateTime dateHeure, String raison, String statut) {
        if (patient == null) {
            throw new IllegalArgumentException("Le patient ne peut pas être null");
        }
        if (dateHeure == null) {
            throw new IllegalArgumentException("La date/heure ne peut pas être null");
        }



        this.id = id;
        this.patient = patient;
        this.dateHeure = dateHeure;
        this.raison = raison;
        this.statut = (statut != null && !statut.isBlank()) ? statut : "PLANIFIE";
    }

    // Getters
    public int id() { return id; }
    public Patient patient() { return patient; }
    public LocalDateTime dateHeure() { return dateHeure; }
    public String raison() { return raison; }
    public String statut() { return statut; }

    // Méthodes utilitaires
    public RendezVous withStatut(String nouveauStatut) {
        return new RendezVous(this.id, this.patient, this.dateHeure, this.raison, nouveauStatut);
    }

    public boolean estPasse() {
        return dateHeure.isBefore(LocalDateTime.now());
    }

    public boolean estAnnule() {
        return "ANNULE".equals(statut);
    }

    public static RendezVous creerRendezVous(int id, Patient patient, LocalDateTime dateHeure, String raison) {
        return new RendezVous(id, patient, dateHeure, raison, "PLANIFIE");
    }

    @Override
    public String toString() {
        return "RendezVous{id=" + id + ", patient=" + patient.getNomComplet() + ", date=" + dateHeure + "}";
    }
}