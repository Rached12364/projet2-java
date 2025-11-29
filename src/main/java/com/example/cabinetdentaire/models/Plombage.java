package com.example.cabinetdentaire.models;

public final class Plombage implements TypeActe {
    public String code() { return "PLO"; }
    public String description() { return "Plombage dentaire"; }
    public double coutBase() { return 120.0; }
    public int dureeMinutes() { return 45; }
    private Plombage() {}
    public static final Plombage INSTANCE = new Plombage();

    @Override
    public String toString() {
        return infoComplete();
    }
}