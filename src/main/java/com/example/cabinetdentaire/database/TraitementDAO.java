// src/main/java/com/example/cabinetdentaire/database/TraitementDAO.java
package com.example.cabinetdentaire.database;

import com.example.cabinetdentaire.models.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TraitementDAO {

    public void save(Traitement traitement) {
        String sql;
        if (traitement.id() == 0) {
            sql = "INSERT INTO traitement(patient_cin, type_acte, cout, notes, date_creation, statut) VALUES(?,?,?,?,?,?)";
        } else {
            sql = "UPDATE traitement SET patient_cin=?, type_acte=?, cout=?, notes=?, date_creation=?, statut=? WHERE id=?";
        }

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, traitement.patient().getCin());
            pstmt.setString(2, traitement.typeActe().code());
            pstmt.setDouble(3, traitement.coutFinal());
            pstmt.setString(4, traitement.notesCliniques());
            pstmt.setString(5, traitement.date().toString());
            pstmt.setString(6, traitement.statut());

            if (traitement.id() != 0) {
                pstmt.setInt(7, traitement.id());
            }

            int rows = pstmt.executeUpdate();
            if (traitement.id() == 0 && rows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        System.out.println("Nouvel ID traitement : " + generatedKeys.getInt(1));
                    }
                }
            }

            System.out.println("✅ Traitement sauvegardé : " + traitement.typeActe().description());

        } catch (SQLException e) {
            System.err.println("❌ Erreur sauvegarde traitement : " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<Traitement> findAll() {
        List<Traitement> traitements = new ArrayList<>();
        String sql = """
            SELECT t.*, p.cin, p.nom, p.prenom, p.telephone, p.email, p.date_naissance, 
                   p.adresse, p.allergies, p.antecedents
            FROM traitement t
            JOIN patient p ON t.patient_cin = p.cin
            ORDER BY t.date_creation DESC
            """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                createTraitementFromResultSet(rs).ifPresent(traitements::add);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lecture traitements : " + e.getMessage());
            e.printStackTrace();
        }
        return traitements;
    }

    public List<Traitement> findByPatientCin(String cin) {
        List<Traitement> traitements = new ArrayList<>();
        String sql = """
            SELECT t.*, p.cin, p.nom, p.prenom, p.telephone, p.email, p.date_naissance, 
                   p.adresse, p.allergies, p.antecedents
            FROM traitement t
            JOIN patient p ON t.patient_cin = p.cin
            WHERE t.patient_cin = ?
            ORDER BY t.date_creation DESC
            """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, cin);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    createTraitementFromResultSet(rs).ifPresent(traitements::add);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur recherche traitements par CIN : " + e.getMessage());
            e.printStackTrace();
        }
        return traitements;
    }

    public void updateStatut(int id, String nouveauStatut) {
        String sql = "UPDATE traitement SET statut = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nouveauStatut);
            pstmt.setInt(2, id);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Statut mis à jour : ID " + id);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur mise à jour statut : " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM traitement WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Traitement supprimé : ID " + id);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur suppression traitement : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Optional<Traitement> createTraitementFromResultSet(ResultSet rs) {
        try {
            Patient patient = createPatientFromResultSet(rs);
            TypeActe typeActe = TypeActe.fromCode(rs.getString("type_acte"));
            Traitement traitement = new Traitement(
                    rs.getInt("id"),
                    patient,
                    typeActe,
                    LocalDate.parse(rs.getString("date_creation")),
                    rs.getString("statut"),
                    rs.getString("notes"),
                    rs.getDouble("cout")
            );
            return Optional.of(traitement);
        } catch (Exception e) {
            System.err.println("❌ Erreur création traitement depuis ResultSet : " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }
    }

    private Patient createPatientFromResultSet(ResultSet rs) throws SQLException {
        Patient patient = new Patient();
        patient.setCin(rs.getString("cin"));
        patient.setNom(rs.getString("nom"));
        patient.setPrenom(rs.getString("prenom"));
        patient.setTelephone(rs.getString("telephone"));
        patient.setEmail(rs.getString("email"));

        String dateNaissStr = rs.getString("date_naissance");
        if (dateNaissStr != null && !dateNaissStr.isEmpty()) {
            patient.setDateNaissance(LocalDate.parse(dateNaissStr));
        }

        patient.setAdresse(rs.getString("adresse"));
        patient.setAllergies(rs.getString("allergies"));
        patient.setAntecedents(rs.getString("antecedents"));
        return patient;
    }
}