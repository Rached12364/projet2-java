package com.example.cabinetdentaire.models;

public final class Detartrage implements TypeActe {
    public String code() { return "DET"; }
    public String description() { return "Détartrage complet"; }
    public double coutBase() { return 80.0; }
    public int dureeMinutes() { return 30; }
    private Detartrage() {}
    public static final Detartrage INSTANCE = new Detartrage();

    @Override
    public String toString() {
        return infoComplete();
    }
}