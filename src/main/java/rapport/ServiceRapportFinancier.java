// src/main/java/com/example/cabinetdentaire/rapport/ServiceRapportFinancier.java

package com.example.cabinetdentaire.rapport;

import com.example.cabinetdentaire.database.TraitementDAO;
import com.example.cabinetdentaire.models.Traitement;
import java.time.YearMonth;
import java.util.List;
import java.util.function.Predicate;

public class ServiceRapportFinancier {
    private final TraitementDAO traitementDAO = new TraitementDAO();

    public String genererRapportMensuel(YearMonth mois) {
        Predicate<Traitement> filtreMensuel = t ->

                YearMonth.from(t.date()).equals(mois);

        //  Classe anonyme au lieu de lambda
        GenerateurRapport<Traitement> generateur = new GenerateurRapport<Traitement>() {
            @Override
            public String generer(List<Traitement> donnees, Predicate<Traitement> filtre) {
                List<Traitement> filtres = this.filtrer(donnees, filtre);
                double total = filtres.stream()
                        .mapToDouble(Traitement::coutFinal)
                        .sum();
                return String.format("Chiffre d'affaires %s : %.2f€", mois, total);
            }
        };

        return generateur.generer(traitementDAO.findAll(), filtreMensuel);
    }
}