// src/main/java/com/example/cabinetdentaire/models/Patient.java
package com.example.cabinetdentaire.models;

import java.time.LocalDate;
import java.util.Objects;

public class Patient {
    private String cin;
    private String nom;
    private String prenom;
    private LocalDate dateNaissance;
    private String telephone;
    private String email;
    private String adresse;
    private String allergies;
    private String antecedents;
    private LocalDate dateCreation;

    public Patient() {
        this.dateCreation = LocalDate.now();
    }

    public Patient(String cin, String nom, String prenom, LocalDate dateNaissance,
                   String telephone, String email, String adresse,
                   String allergies, String antecedents, LocalDate dateCreation) {
        setCin(cin);
        setNom(nom);
        setPrenom(prenom);
        setTelephone(telephone);
        this.dateNaissance = dateNaissance;
        this.email = email;
        this.adresse = adresse;
        this.allergies = allergies;
        this.antecedents = antecedents;
        this.dateCreation = (dateCreation != null) ? dateCreation : LocalDate.now();
    }

    public Patient(String cin, String nom, String prenom, LocalDate dateNaissance,
                   String telephone, String email, String adresse,
                   String allergies, String antecedents) {
        this(cin, nom, prenom, dateNaissance, telephone, email, adresse, allergies, antecedents, null);
    }

    public String getCin() { return cin; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public LocalDate getDateNaissance() { return dateNaissance; }
    public String getTelephone() { return telephone; }
    public String getEmail() { return email; }
    public String getAdresse() { return adresse; }
    public String getAllergies() { return allergies; }
    public String getAntecedents() { return antecedents; }
    public LocalDate getDateCreation() { return dateCreation; }

    public void setCin(String cin) {
        if (cin == null || !cin.matches("\\d{8,12}")) {
            throw new IllegalArgumentException("CIN invalide. Doit contenir 8 à 12 chiffres.");
        }
        this.cin = cin;
    }

    public void setNom(String nom) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom ne peut pas être vide");
        }
        this.nom = nom.trim();
    }

    public void setPrenom(String prenom) {
        this.prenom = (prenom != null) ? prenom.trim() : null;
    }

    public void setTelephone(String telephone) {
        if (telephone == null || telephone.trim().isEmpty()) {
            throw new IllegalArgumentException("Le téléphone ne peut pas être vide");
        }
        this.telephone = telephone.trim();
    }

    public void setDateNaissance(LocalDate dateNaissance) { this.dateNaissance = dateNaissance; }
    public void setEmail(String email) { this.email = (email != null && !email.trim().isEmpty()) ? email.trim() : null; }
    public void setAdresse(String adresse) { this.adresse = (adresse != null) ? adresse.trim() : null; }
    public void setAllergies(String allergies) { this.allergies = (allergies != null) ? allergies.trim() : null; }
    public void setAntecedents(String antecedents) { this.antecedents = (antecedents != null) ? antecedents.trim() : null; }
    public void setDateCreation(LocalDate dateCreation) {
        this.dateCreation = (dateCreation != null) ? dateCreation : LocalDate.now();
    }

    public String getNomComplet() {
        if (nom == null) return "";
        return (prenom == null || prenom.isEmpty())
                ? nom
                : nom + " " + prenom;
    }

    public static Patient creerAvecInfosMinimales(String cin, String nom, String telephone) {
        return new Patient(cin, nom, null, null, telephone, null, null, null, null);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Patient patient = (Patient) o;
        return Objects.equals(cin, patient.cin);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cin);
    }

    @Override
    public String toString() {
        return "Patient{cin='" + cin + "', nom='" + nom + "', prenom='" + prenom + "'}";
    }
}