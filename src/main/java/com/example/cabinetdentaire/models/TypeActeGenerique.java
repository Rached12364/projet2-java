// src/main/java/com/example/cabinetdentaire/models/TypeActeGenerique.java
package com.example.cabinetdentaire.models;

/**
 * Implémentation générique de TypeActe pour la persistance (DAO).
 * Utilisée lorsqu'on charge un traitement depuis la base de données
 * et qu'on ne connaît pas le type concret à l'avance.
 */
public final class TypeActeGenerique implements TypeActe {
    private final String code;
    private final String description;
    private final double coutBase;
    private final int dureeMinutes;

    public TypeActeGenerique(String code, String description, double coutBase, int dureeMinutes) {
        this.code = code;
        this.description = description;
        this.coutBase = coutBase;
        this.dureeMinutes = dureeMinutes;
    }

    @Override
    public String code() {
        return code;
    }

    @Override
    public String description() {
        return description;
    }

    @Override
    public double coutBase() {
        return coutBase;
    }

    @Override
    public int dureeMinutes() {
        return dureeMinutes;
    }

    @Override
    public String toString() {
        return "TypeActeGenerique{" +
                "code='" + code + '\'' +
                ", description='" + description + '\'' +
                ", coutBase=" + coutBase +
                ", dureeMinutes=" + dureeMinutes +
                '}';
    }
}