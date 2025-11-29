// src/main/java/com/example/cabinetdentaire/models/TypeActe.java
package com.example.cabinetdentaire.models;

import java.util.List;

/**
 * Interface scellée représentant les types d'actes dentaires.
 * Seules les classes listées dans 'permits' peuvent l'implémenter.
 */
public sealed interface TypeActe
        permits Detartrage, Plombage, Extraction, Blanchiment, Orthodontie, Consultation, TypeActeGenerique {

    String code();
    String description();
    double coutBase();
    int dureeMinutes();

    /**
     * Validation basique du type d'acte.
     */
    default void validerTypeActe() {
        if (code() == null || code().isBlank()) {
            throw new IllegalArgumentException("Code ne peut pas être vide");
        }
    }

    /**
     * Retourne une description complète de l'acte.
     */
    default String infoComplete() {
        return String.format("%s (%s) - %.2f€ - %d min", code(), description(), coutBase(), dureeMinutes());
    }

    /**
     * Crée un TypeActe à partir d'un code.
     */
    static TypeActe fromCode(String code) {
        return switch (code.toUpperCase()) {
            case "DET" -> Detartrage.INSTANCE;
            case "PLO" -> Plombage.INSTANCE;
            case "EXT" -> Extraction.INSTANCE;
            case "BLA" -> Blanchiment.INSTANCE;
            case "ORT" -> Orthodontie.INSTANCE;
            case "CON" -> Consultation.INSTANCE;
            default -> throw new IllegalArgumentException("Code d'acte inconnu: " + code);
        };
    }

    /**
     * Retourne tous les types d'actes prédéfinis.
     */
    static List<TypeActe> tousLesTypesActes() {
        return List.of(
                Detartrage.INSTANCE,
                Plombage.INSTANCE,
                Extraction.INSTANCE,
                Blanchiment.INSTANCE,
                Orthodontie.INSTANCE,
                Consultation.INSTANCE
        );
    }
}