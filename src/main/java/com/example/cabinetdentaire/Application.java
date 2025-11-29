// src/main/java/com/example/cabinetdentaire/Application.java

package com.example.cabinetdentaire;

import com.example.cabinetdentaire.database.DatabaseManager;
import com.example.cabinetdentaire.presentation.MainApplication;

public class Application {
    public static void main(String[] args) {
        System.out.println("Demarrage Cabinet Dentaire...");

        // Verifier l'etat de la BD
        DatabaseManager.checkDatabaseStatus();



        try {
            // Lancer l'interface graphique
            MainApplication.main(args);

        } catch (Exception e) {
            System.err.println("Erreur: " + e.getMessage());
            e.printStackTrace();
        }

    }
}