// src/main/java/com/example/cabinetdentaire/rapport/ServiceRapportMedical.java

package com.example.cabinetdentaire.rapport;

import com.example.cabinetdentaire.database.RendezVousDAO;
import com.example.cabinetdentaire.models.RendezVous;

import java.time.YearMonth;
import java.util.List;
import java.util.function.Predicate;

public class ServiceRapportMedical {
    private final RendezVousDAO rdvDAO = new RendezVousDAO();

    public long compterRdvCeMois() {
        YearMonth moisCourant = YearMonth.now();

        return rdvDAO.findAll().stream()
                .filter(rdv -> YearMonth.from(rdv.dateHeure().toLocalDate()).equals(moisCourant))
                .count();
    }

    public <T> String genererRapportStatistique(
            List<T> donnees,
            Predicate<T> filtre,
            java.util.function.Function<T, String> transformateur
    ) {
        return donnees.stream()
                .filter(filtre)
                .map(transformateur)
                .collect(java.util.stream.Collectors.joining("\n"));
    }
}