// src/main/java/com/example/cabinetdentaire/rapport/ServiceRapportPatient.java

package com.example.cabinetdentaire.rapport;

import com.example.cabinetdentaire.database.PatientDAO;
import com.example.cabinetdentaire.models.Patient;
import java.util.List;
import java.util.function.Predicate;

public class ServiceRapportPatient {
    private final PatientDAO patientDAO = new PatientDAO();

    public long compterPatientsAvecAllergies() {

        GenerateurRapport<Patient> compteur = new GenerateurRapport<Patient>() {
            @Override
            public String generer(List<Patient> donnees, Predicate<Patient> filtre) {
                List<Patient> filtres = this.filtrer(donnees, filtre);
                return String.valueOf(filtres.size());
            }
        };

        Predicate<Patient> filtreAllergies = p ->
                p.getAllergies() != null && !p.getAllergies().trim().isEmpty();

        return Long.parseLong(compteur.generer(patientDAO.findAll(), filtreAllergies));
    }

    public long compterPatientsTotal() {
        return patientDAO.findAll().size();
    }

    public <T> long compterElements(List<T> liste, Predicate<T> condition) {
        return liste.stream().filter(condition).count();
    }
}