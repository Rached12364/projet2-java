package com.example.cabinetdentaire.models;

public final class Blanchiment implements TypeActe {
    public String code() { return "BLA"; }
    public String description() { return "Blanchiment dentaire"; }
    public double coutBase() { return 300.0; }
    public int dureeMinutes() { return 90; }
    private Blanchiment() {}
    public static final Blanchiment INSTANCE = new Blanchiment();

    @Override
    public String toString() {
        return infoComplete();
    }
}