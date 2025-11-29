// src/main/java/com/example/cabinetdentaire/database/PatientDAO.java

package com.example.cabinetdentaire.database;

import com.example.cabinetdentaire.models.Patient;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PatientDAO {

    /**
     * Sauvegarde un patient.
     * Utilise INSERT OR REPLACE pour gérer l'unicité du CIN.
     */
    public void save(Patient patient) {
        String sql = """
            INSERT INTO patient(cin, nom, prenom, telephone, email, date_naissance, adresse, allergies, antecedents)
            VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(cin) DO UPDATE SET
                nom = excluded.nom,
                prenom = excluded.prenom,
                telephone = excluded.telephone,
                email = excluded.email,
                date_naissance = excluded.date_naissance,
                adresse = excluded.adresse,
                allergies = excluded.allergies,
                antecedents = excluded.antecedents
            """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, patient.getCin());
            pstmt.setString(2, patient.getNom());
            pstmt.setString(3, patient.getPrenom());
            pstmt.setString(4, patient.getTelephone());
            pstmt.setString(5, patient.getEmail());

            if (patient.getDateNaissance() != null) {
                pstmt.setString(6, patient.getDateNaissance().toString());
            } else {
                pstmt.setNull(6, Types.VARCHAR);
            }

            pstmt.setString(7, patient.getAdresse());
            pstmt.setString(8, patient.getAllergies());
            pstmt.setString(9, patient.getAntecedents());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Échec de la sauvegarde du patient");
            }

            System.out.println("✅ Patient sauvegardé : " + patient.getNomComplet() + " (CIN: " + patient.getCin() + ")");

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la sauvegarde du patient : " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<Patient> findAll() {
        List<Patient> patients = new ArrayList<>();
        String sql = "SELECT * FROM patient ORDER BY nom, prenom";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                patients.add(createPatientFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lecture patients : " + e.getMessage());
            e.printStackTrace();
        }
        return patients;
    }

    public List<Patient> findByNomOrPrenom(String critere) {
        if (critere == null || critere.trim().isEmpty()) {
            return findAll();
        }

        List<Patient> patients = new ArrayList<>();
        String sql = """
            SELECT * FROM patient
            WHERE LOWER(nom) LIKE LOWER(?) OR LOWER(prenom) LIKE LOWER(?)
            ORDER BY nom, prenom
            """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String pattern = "%" + critere.trim() + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    patients.add(createPatientFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur recherche patients : " + e.getMessage());
            e.printStackTrace();
        }
        return patients;
    }

    /**
     * Recherche un patient par son CIN.
     */
    public Optional<Patient> findByCin(String cin) {
        if (cin == null || cin.trim().isEmpty()) {
            return Optional.empty();
        }
        String sql = "SELECT * FROM patient WHERE cin = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, cin.trim());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(createPatientFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur recherche patient par CIN : " + e.getMessage());
            e.printStackTrace();
        }
        return Optional.empty();
    }

    /**
     * Supprime un patient par son CIN.
     */
    public void deleteByCin(String cin) {
        if (cin == null || cin.trim().isEmpty()) {
            System.out.println("⚠️ CIN vide, suppression ignorée.");
            return;
        }
        String sql = "DELETE FROM patient WHERE cin = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, cin.trim());
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ Patient supprimé : CIN " + cin);
            } else {
                System.out.println("⚠️ Aucun patient trouvé avec le CIN : " + cin);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur suppression patient par CIN : " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Méthode utilitaire : crée un Patient à partir d'un ResultSet
    private Patient createPatientFromResultSet(ResultSet rs) throws SQLException {
        Patient patient = new Patient();
        patient.setCin(rs.getString("cin")); // ✅ Lecture du CIN
        patient.setNom(rs.getString("nom"));
        patient.setPrenom(rs.getString("prenom"));
        patient.setTelephone(rs.getString("telephone"));
        patient.setEmail(rs.getString("email"));

        String dateStr = rs.getString("date_naissance");
        if (dateStr != null && !dateStr.isEmpty()) {
            patient.setDateNaissance(LocalDate.parse(dateStr));
        }

        patient.setAdresse(rs.getString("adresse"));
        patient.setAllergies(rs.getString("allergies"));
        patient.setAntecedents(rs.getString("antecedents"));

        String dateCreationStr = rs.getString("date_creation");
        if (dateCreationStr != null && !dateCreationStr.isEmpty()) {
            patient.setDateCreation(LocalDate.parse(dateCreationStr));
        } else {
            patient.setDateCreation(LocalDate.now());
        }

        return patient;
    }
}