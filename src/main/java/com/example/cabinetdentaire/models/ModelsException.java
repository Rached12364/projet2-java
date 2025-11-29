package com.example.cabinetdentaire.models;

public final class ModelsException extends Exception {
    private final TypeErreur type;
    private final String details;
//enum TypeErreur
    public enum TypeErreur {
        PATIENT_INTROUVABLE,
        RENDEZ_VOUS_CONFLIT,
        DONNEES_INVALIDES,
        TRAITEMENT_INTROUVABLE
    }

    public ModelsException(TypeErreur type, String message, String details) {
        super(message);
        this.type = type;
        this.details = details;
    }

    public static ModelsException patientIntrouvable(int patientId) {
        return new ModelsException(
                TypeErreur.PATIENT_INTROUVABLE,
                "Patient introuvable",
                "ID: " + patientId
        );
    }

    public static ModelsException rendezVousConflit(String dateHeure, String patient) {
        return new ModelsException(
                TypeErreur.RENDEZ_VOUS_CONFLIT,
                "Conflit de rendez-vous",
                "Date: " + dateHeure + ", Patient: " + patient
        );
    }

    public static ModelsException donneesInvalides(String champ, String valeur, String regle) {
        return new ModelsException(
                TypeErreur.DONNEES_INVALIDES,
                "Données invalides pour le champ: " + champ,
                "Valeur: '" + valeur + "', Règle: " + regle
        );
    }

    public static ModelsException traitementIntrouvable(int traitementId) {
        return new ModelsException(
                TypeErreur.TRAITEMENT_INTROUVABLE,
                "Traitement introuvable",
                "ID: " + traitementId
        );
    }

    public TypeErreur getType() { return type; }
    public String getDetails() { return details; }

    @Override
    public String toString() {
        return String.format("%s [%s] - %s", getMessage(), type, details);
    }
}