package com.example.cabinetdentaire.models;

public final class Extraction implements TypeActe {
    public String code() { return "EXT"; }
    public String description() { return "Extraction dentaire"; }
    public double coutBase() { return 150.0; }
    public int dureeMinutes() { return 60; }
    private Extraction() {}
    public static final Extraction INSTANCE = new Extraction();

    @Override
    public String toString() {
        return infoComplete();
    }
}