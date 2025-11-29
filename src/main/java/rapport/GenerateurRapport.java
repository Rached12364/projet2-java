// src/main/java/com/example/cabinetdentaire/rapport/GenerateurRapport.java
package com.example.cabinetdentaire.rapport;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@FunctionalInterface
public interface GenerateurRapport<T> {
    String generer(List<T> donnees, Predicate<T> filtre);

    default List<T> filtrer(List<T> donnees, Predicate<T> filtre) {
        return donnees.stream()
                .filter(filtre)
                .collect(Collectors.toList());
    }
}