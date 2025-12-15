// src/main/java/com/example/cabinetdentaire/models/Traitement.java

package com.example.cabinetdentaire.models;

import java.time.LocalDate;

public record Traitement(
        int id,
        Patient patient,
        TypeActe typeActe,
        LocalDate date,
        String statut,
        String notesCliniques,
        double coutFinal
) {
    public Traitement {
        if (patient == null) {
            throw new IllegalArgumentException("Le patient ne peut pas être null");
        }
        if (typeActe == null) {
            throw new IllegalArgumentException("Le type d'acte ne peut pas être null");
        }
        if (date == null) {
            date = LocalDate.now();
        }
        if (statut == null || statut.isBlank()) {
            statut = "PLANIFIE";
        }
        if (coutFinal <= 0) {
            coutFinal = typeActe.coutBase();
        }
    }

    // Méthodes utilitaires
    public boolean estTermine() {
        return "TERMINE".equals(statut);
    }

    public Traitement withStatut(String nouveauStatut) {
        return new Traitement(id, patient, typeActe, date, nouveauStatut, notesCliniques, coutFinal);
    }

    public Traitement withNotesCliniques(String nouvellesNotes) {
        return new Traitement(id, patient, typeActe, date, statut, nouvellesNotes, coutFinal);
    }

    public static Traitement creerTraitement(int id, Patient patient, TypeActe typeActe) {
        return new Traitement(id, patient, typeActe, LocalDate.now(), "PLANIFIE", "", typeActe.coutBase());
    }

    public String resume() {
        return String.format("Traitement #%d - %s - %s - %s - %.2fDT",
                id, typeActe.description(), patient.getNomComplet(), statut, coutFinal);
    }

    @Override
    public String toString() {
        return resume();
    }
}