// src/main/java/com/example/cabinetdentaire/database/RendezVousDAO.java

package com.example.cabinetdentaire.database;

import com.example.cabinetdentaire.models.RendezVous;
import com.example.cabinetdentaire.models.Patient;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RendezVousDAO {

    public void save(RendezVous rdv) {
        String sql;
        if (rdv.id() == 0) {
            sql = "INSERT INTO rendez_vous(patient_cin, date_heure, raison, statut) VALUES(?,?,?,?)";
        } else {
            sql = "UPDATE rendez_vous SET patient_cin=?, date_heure=?, raison=?, statut=? WHERE id=?";
        }

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, rdv.patient().getCin()); // ✅ Utilise CIN
            pstmt.setString(2, rdv.dateHeure().toString());
            pstmt.setString(3, rdv.raison());
            pstmt.setString(4, rdv.statut());

            if (rdv.id() != 0) {
                pstmt.setInt(5, rdv.id());
            }

            int rows = pstmt.executeUpdate();

            if (rdv.id() == 0 && rows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        System.out.println("Nouvel ID RDV : " + generatedKeys.getInt(1));
                    }
                }
            }

            System.out.println("✅ Rendez-vous sauvegardé pour : " + rdv.patient().getNomComplet());

        } catch (SQLException e) {
            System.err.println("❌ Erreur sauvegarde rendez-vous : " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<RendezVous> findAll() {
        List<RendezVous> rdvs = new ArrayList<>();
        String sql = "SELECT * FROM rendez_vous ORDER BY date_heure DESC";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                createRendezVousFromResultSet(rs, conn).ifPresent(rdvs::add);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lecture rendez-vous : " + e.getMessage());
            e.printStackTrace();
        }
        return rdvs;
    }

    // ✅ Méthode pour chercher par CIN (remplace findByPatientId)
    public List<RendezVous> findByPatientCin(String cin) {
        List<RendezVous> rdvs = new ArrayList<>();
        String sql = "SELECT * FROM rendez_vous WHERE patient_cin = ? ORDER BY date_heure ASC";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, cin);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    createRendezVousFromResultSet(rs, conn).ifPresent(rdvs::add);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur recherche RDV par CIN : " + e.getMessage());
            e.printStackTrace();
        }
        return rdvs;
    }

    public void delete(int id) {
        String sql = "DELETE FROM rendez_vous WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Rendez-vous supprimé : ID " + id);
            } else {
                System.out.println("⚠️ Aucun rendez-vous trouvé avec l'ID : " + id);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur suppression RDV : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Optional<RendezVous> createRendezVousFromResultSet(ResultSet rs, Connection conn) throws SQLException {
        String patientCin = rs.getString("patient_cin"); // ✅ lire patient_cin
        Patient patient = null;

        // Rechercher le patient par CIN
        try (PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM patient WHERE cin = ?")) {
            pstmt.setString(1, patientCin);
            try (ResultSet patientRs = pstmt.executeQuery()) {
                if (patientRs.next()) {
                    patient = createPatientFromResultSet(patientRs);
                }
            }
        }

        if (patient != null) {
            return Optional.of(new RendezVous(
                    rs.getInt("id"),
                    patient,
                    LocalDateTime.parse(rs.getString("date_heure")),
                    rs.getString("raison"),
                    rs.getString("statut")
            ));
        } else {
            System.out.println("⚠️ RDV ID " + rs.getInt("id") + " ignoré : patient CIN " + patientCin + " introuvable.");
            return Optional.empty();
        }
    }

    // ✅ Crée un Patient à partir d'un ResultSet (utilise cin)
    private Patient createPatientFromResultSet(ResultSet rs) throws SQLException {
        Patient patient = new Patient();
        patient.setCin(rs.getString("cin"));
        patient.setNom(rs.getString("nom"));
        patient.setPrenom(rs.getString("prenom"));
        patient.setTelephone(rs.getString("telephone"));
        patient.setEmail(rs.getString("email"));

        String dateStr = rs.getString("date_naissance");
        if (dateStr != null && !dateStr.isEmpty()) {
            patient.setDateNaissance(java.time.LocalDate.parse(dateStr));
        }

        patient.setAdresse(rs.getString("adresse"));
        patient.setAllergies(rs.getString("allergies"));
        patient.setAntecedents(rs.getString("antecedents"));

        String dateCreationStr = rs.getString("date_creation");
        if (dateCreationStr != null && !dateCreationStr.isEmpty()) {
            patient.setDateCreation(java.time.LocalDate.parse(dateCreationStr));
        } else {
            patient.setDateCreation(java.time.LocalDate.now());
        }

        return patient;
    }
}