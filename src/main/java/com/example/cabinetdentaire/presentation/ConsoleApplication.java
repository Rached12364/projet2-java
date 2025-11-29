// src/main/java/com/example/cabinetdentaire/presentation/ConsoleApplication.java

package com.example.cabinetdentaire.presentation;

import com.example.cabinetdentaire.database.*;
import com.example.cabinetdentaire.models.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class ConsoleApplication {
    private final PatientDAO patientDAO = new PatientDAO();
    private final RendezVousDAO rdvDAO = new RendezVousDAO();
    private final TraitementDAO traitementDAO = new TraitementDAO();
    private final Scanner scanner = new Scanner(System.in);
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public void demarrer() {
        com.example.cabinetdentaire.database.DatabaseManager.checkDatabaseStatus();
        System.out.println("\n🦷 Cabinet Dentaire - Application Console démarrée");

        while (true) {
            afficherMenu();
            String choix = scanner.nextLine().trim();

            switch (choix) {
                case "1" -> ajouterPatient();
                case "2" -> listerPatients();
                case "3" -> rechercherPatient();
                case "4" -> ajouterRendezVous();
                case "5" -> listerRendezVous();
                case "6" -> ajouterTraitement();
                case "7" -> listerTraitements();
                case "8" -> supprimerPatient();
                case "0" -> {
                    System.out.println("👋 Au revoir !");
                    return;
                }
                default -> System.out.println("❌ Choix invalide");
            }
        }
    }

    private void afficherMenu() {
        System.out.println("\n=== MENU PRINCIPAL ===");
        System.out.println("1. Ajouter un patient");
        System.out.println("2. Lister tous les patients");
        System.out.println("3. Rechercher un patient");
        System.out.println("4. Ajouter un rendez-vous");
        System.out.println("5. Lister les rendez-vous");
        System.out.println("6. Ajouter un traitement");
        System.out.println("7. Lister les traitements");
        System.out.println("8. Supprimer un patient");
        System.out.println("0. Quitter");
        System.out.print("Votre choix: ");
    }

    private void ajouterPatient() {
        try {
            System.out.println("\n=== AJOUTER UN PATIENT ===");
            System.out.print("CIN (8 à 12 chiffres): ");
            String cin = scanner.nextLine().trim();
            if (cin.isEmpty()) {
                System.out.println("❌ Le CIN est obligatoire.");
                return;
            }

            System.out.print("Nom: ");
            String nom = scanner.nextLine().trim();
            if (nom.isEmpty()) {
                System.out.println("❌ Le nom est obligatoire.");
                return;
            }

            System.out.print("Prénom: ");
            String prenom = scanner.nextLine().trim();

            System.out.print("Téléphone: ");
            String telephone = scanner.nextLine().trim();
            if (telephone.isEmpty()) {
                System.out.println("❌ Le téléphone est obligatoire.");
                return;
            }

            System.out.print("Email (optionnel): ");
            String email = scanner.nextLine().trim();
            System.out.print("Date de naissance (jj/mm/aaaa, optionnel): ");
            String dateNaissStr = scanner.nextLine().trim();
            System.out.print("Adresse (optionnel): ");
            String adresse = scanner.nextLine().trim();
            System.out.print("Allergies (optionnel): ");
            String allergies = scanner.nextLine().trim();
            System.out.print("Antécédents (optionnel): ");
            String antecedents = scanner.nextLine().trim();

            LocalDate dateNaissance = null;
            if (!dateNaissStr.isEmpty()) {
                try {
                    dateNaissance = LocalDate.parse(dateNaissStr, dateFormatter);
                } catch (DateTimeParseException e) {
                    System.out.println("❌ Format de date invalide. Utilisez jj/mm/aaaa");
                    return;
                }
            }

            Patient patient = new Patient(
                    cin,
                    nom,
                    prenom,
                    dateNaissance,
                    telephone,
                    email.isEmpty() ? null : email,
                    adresse.isEmpty() ? null : adresse,
                    allergies.isEmpty() ? null : allergies,
                    antecedents.isEmpty() ? null : antecedents
            );

            patientDAO.save(patient);
            System.out.println("✅ Patient ajouté avec succès ! (CIN: " + patient.getCin() + ")");

        } catch (IllegalArgumentException e) {
            System.err.println("❌ Erreur de validation : " + e.getMessage());
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'ajout du patient: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void listerPatients() {
        List<Patient> patients = patientDAO.findAll();
        if (patients.isEmpty()) {
            System.out.println("📝 Aucun patient trouvé.");
        } else {
            System.out.println("\n=== LISTE DES PATIENTS ===");
            for (Patient p : patients) {
                System.out.printf("CIN: %s - %s - Tel: %s",
                        p.getCin(), p.getNomComplet(), p.getTelephone());
                if (p.getEmail() != null) {
                    System.out.printf(" - Email: %s", p.getEmail());
                }
                System.out.println();
            }
        }
    }

    private void rechercherPatient() {
        System.out.print("\n🔍 Rechercher (nom ou prénom): ");
        String critere = scanner.nextLine().trim();
        List<Patient> patients = patientDAO.findByNomOrPrenom(critere);

        if (patients.isEmpty()) {
            System.out.println("❌ Aucun patient trouvé.");
        } else {
            System.out.println("\n=== RÉSULTATS DE RECHERCHE ===");
            for (Patient p : patients) {
                System.out.printf("CIN: %s - %s - Tel: %s",
                        p.getCin(), p.getNomComplet(), p.getTelephone());
                if (p.getEmail() != null) {
                    System.out.printf(" - Email: %s", p.getEmail());
                }
                System.out.println();
            }
        }
    }

    private void ajouterRendezVous() {
        try {
            System.out.println("\n=== AJOUTER UN RENDEZ-VOUS ===");
            List<Patient> patients = patientDAO.findAll();
            if (patients.isEmpty()) {
                System.out.println("❌ Aucun patient disponible. Ajoutez d'abord un patient.");
                return;
            }

            System.out.println("Patients disponibles:");
            for (Patient p : patients) {
                System.out.printf("CIN: %s - %s%n", p.getCin(), p.getNomComplet());
            }

            System.out.print("CIN du patient: ");
            String patientCin = scanner.nextLine().trim();

            Optional<Patient> patientOpt = patientDAO.findByCin(patientCin);
            if (patientOpt.isEmpty()) {
                System.out.println("❌ Patient non trouvé.");
                return;
            }

            System.out.print("Date et heure (jj/mm/aaaa HH:MM): ");
            String dateTimeStr = scanner.nextLine().trim();
            LocalDateTime dateHeure;
            try {
                dateHeure = LocalDateTime.parse(dateTimeStr, dateTimeFormatter);
            } catch (DateTimeParseException e) {
                System.out.println("❌ Format de date/heure invalide. Utilisez jj/mm/aaaa HH:MM");
                return;
            }

            if (dateHeure.isBefore(LocalDateTime.now())) {
                System.out.println("❌ La date/heure ne peut pas être dans le passé.");
                return;
            }

            System.out.print("Raison du rendez-vous: ");
            String raison = scanner.nextLine().trim();

            RendezVous rdv = new RendezVous(0, patientOpt.get(), dateHeure, raison, "PLANIFIE");
            rdvDAO.save(rdv);
            System.out.println("✅ Rendez-vous ajouté avec succès !");

        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'ajout du rendez-vous: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void listerRendezVous() {
        List<RendezVous> rdvs = rdvDAO.findAll();
        if (rdvs.isEmpty()) {
            System.out.println("📅 Aucun rendez-vous trouvé.");
        } else {
            System.out.println("\n=== LISTE DES RENDEZ-VOUS ===");
            for (RendezVous rdv : rdvs) {
                System.out.printf("ID: %d - Patient: %s (CIN: %s) - Date: %s - Raison: %s - Statut: %s%n",
                        rdv.id(),
                        rdv.patient().getNomComplet(),
                        rdv.patient().getCin(),
                        rdv.dateHeure().format(dateTimeFormatter),
                        rdv.raison(),
                        rdv.statut()
                );
            }
        }
    }

    private void ajouterTraitement() {
        try {
            System.out.println("\n=== AJOUTER UN TRAITEMENT ===");
            List<Patient> patients = patientDAO.findAll();
            if (patients.isEmpty()) {
                System.out.println("❌ Aucun patient disponible. Ajoutez d'abord un patient.");
                return;
            }

            System.out.println("Patients disponibles:");
            for (Patient p : patients) {
                System.out.printf("CIN: %s - %s%n", p.getCin(), p.getNomComplet());
            }

            System.out.print("CIN du patient: ");
            String patientCin = scanner.nextLine().trim();

            Optional<Patient> patientOpt = patientDAO.findByCin(patientCin);
            if (patientOpt.isEmpty()) {
                System.out.println("❌ Patient non trouvé.");
                return;
            }

            List<TypeActe> typesActes = TypeActe.tousLesTypesActes();
            System.out.println("\nTypes d'actes disponibles:");
            for (int i = 0; i < typesActes.size(); i++) {
                System.out.printf("%d. %s%n", i + 1, typesActes.get(i).infoComplete());
            }

            System.out.print("Choix (1-" + typesActes.size() + "): ");
            int choix = Integer.parseInt(scanner.nextLine().trim()) - 1;

            if (choix < 0 || choix >= typesActes.size()) {
                System.out.println("❌ Choix invalide.");
                return;
            }

            TypeActe typeActe = typesActes.get(choix);

            System.out.print("Notes cliniques (optionnel): ");
            String notes = scanner.nextLine().trim();

            double coutFinal = typeActe.coutBase();
            System.out.printf("Coût (par défaut: %.2f€, appuyez sur Entrée pour confirmer): ", coutFinal);
            String coutStr = scanner.nextLine().trim();
            if (!coutStr.isEmpty()) {
                coutFinal = Double.parseDouble(coutStr);
            }

            Traitement traitement = new Traitement(
                    0,
                    patientOpt.get(),
                    typeActe,
                    LocalDate.now(),
                    "PLANIFIE",
                    notes.isEmpty() ? null : notes,
                    coutFinal
            );

            traitementDAO.save(traitement);
            System.out.println("✅ Traitement ajouté avec succès !");

        } catch (NumberFormatException e) {
            System.out.println("❌ Saisie numérique invalide.");
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'ajout du traitement: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void listerTraitements() {
        List<Traitement> traitements = traitementDAO.findAll();
        if (traitements.isEmpty()) {
            System.out.println("💊 Aucun traitement trouvé.");
        } else {
            System.out.println("\n=== LISTE DES TRAITEMENTS ===");
            for (Traitement t : traitements) {
                System.out.printf("ID: %d - Patient: %s (CIN: %s) - Acte: %s - Coût: %.2f€ - Statut: %s%n",
                        t.id(),
                        t.patient().getNomComplet(),
                        t.patient().getCin(),
                        t.typeActe().description(),
                        t.coutFinal(),
                        t.statut()
                );
            }
        }
    }

    private void supprimerPatient() {
        try {
            System.out.println("\n=== SUPPRIMER UN PATIENT ===");
            listerPatients();

            System.out.print("CIN du patient à supprimer: ");
            String cin = scanner.nextLine().trim();

            Optional<Patient> patientOpt = patientDAO.findByCin(cin);
            if (patientOpt.isEmpty()) {
                System.out.println("❌ Patient non trouvé.");
                return;
            }

            Patient patient = patientOpt.get();
            System.out.printf("Êtes-vous sûr de vouloir supprimer %s (CIN: %s)? (oui/non): ",
                    patient.getNomComplet(), patient.getCin());
            String confirmation = scanner.nextLine().trim();

            if ("oui".equalsIgnoreCase(confirmation)) {
                patientDAO.deleteByCin(cin);
                System.out.println("✅ Patient supprimé avec succès !");
            } else {
                System.out.println("❌ Suppression annulée.");
            }

        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la suppression: " + e.getMessage());
            e.printStackTrace();
        }
    }
}