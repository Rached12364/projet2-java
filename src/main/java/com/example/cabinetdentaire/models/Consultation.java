package com.example.cabinetdentaire.models;

public final class Consultation implements TypeActe {
    public String code() { return "CON"; }
    public String description() { return "Consultation de routine"; }
    public double coutBase() { return 50.0; }
    public int dureeMinutes() { return 20; }
    private Consultation() {}
    public static final Consultation INSTANCE = new Consultation();

    @Override
    public String toString() {
        return infoComplete();
    }
}