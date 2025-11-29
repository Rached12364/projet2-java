package com.example.cabinetdentaire.models;

public final class Orthodontie implements TypeActe {
    public String code() { return "ORT"; }
    public String description() { return "Traitement orthodontique"; }
    public double coutBase() { return 500.0; }
    public int dureeMinutes() { return 120; }
    private Orthodontie() {}
    public static final Orthodontie INSTANCE = new Orthodontie();

    @Override
    public String toString() {
        return infoComplete();
    }
}