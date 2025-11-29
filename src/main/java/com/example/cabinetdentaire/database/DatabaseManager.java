// src/main/java/com/example/cabinetdentaire/database/DatabaseManager.java
package com.example.cabinetdentaire.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.File;

public class DatabaseManager {
    // ✅ Nouveau chemin : dossier fixe dans le répertoire utilisateur
    private static final String DB_FOLDER = System.getProperty("user.home")
            + File.separator + "cabinet_dentaire_data";
    private static final String DB_PATH = DB_FOLDER + File.separator + "cabinet_dentaire.db";
    private static final String URL = "jdbc:sqlite:" + DB_PATH;

    static {
        try {
            // ✅ Crée le dossier parent si nécessaire
            new File(DB_FOLDER).mkdirs();
            Class.forName("org.sqlite.JDBC");
            System.out.println("✅ Driver SQLite chargé.");
            System.out.println("📁 Emplacement base de données : " + DB_PATH);
        } catch (ClassNotFoundException e) {
            System.err.println("❌ Driver SQLite non trouvé : " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        conn.createStatement().execute("PRAGMA foreign_keys = ON");
        createTablesIfNotExists(conn);
        return conn;
    }

    private static void createTablesIfNotExists(Connection conn) {
        try {
            String sqlPatient = """
                CREATE TABLE IF NOT EXISTS patient (
                    cin TEXT PRIMARY KEY,
                    nom TEXT NOT NULL,
                    prenom TEXT NOT NULL,
                    telephone TEXT NOT NULL,
                    email TEXT,
                    date_naissance TEXT,
                    adresse TEXT,
                    allergies TEXT,
                    antecedents TEXT,
                    date_creation TEXT DEFAULT CURRENT_DATE
                );
                """;

            String sqlRdv = """
                CREATE TABLE IF NOT EXISTS rendez_vous (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    patient_cin TEXT NOT NULL,
                    date_heure TEXT NOT NULL,
                    raison TEXT,
                    statut TEXT DEFAULT 'PLANIFIE',
                    FOREIGN KEY (patient_cin) REFERENCES patient (cin) ON DELETE CASCADE
                );
                """;

            String sqlTraitement = """
                CREATE TABLE IF NOT EXISTS traitement (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    patient_cin TEXT NOT NULL,
                    type_acte TEXT NOT NULL,
                    cout REAL NOT NULL,
                    notes TEXT,
                    date_creation TEXT DEFAULT CURRENT_DATE,
                    statut TEXT DEFAULT 'PLANIFIE',
                    FOREIGN KEY (patient_cin) REFERENCES patient (cin) ON DELETE CASCADE
                );
                """;

            conn.createStatement().execute(sqlPatient);
            conn.createStatement().execute(sqlRdv);
            conn.createStatement().execute(sqlTraitement);
            System.out.println("✅ Tables créées avec CIN comme identifiant.");

        } catch (SQLException e) {
            System.err.println("❌ Erreur création tables : " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("❌ Erreur fermeture connexion : " + e.getMessage());
            }
        }
    }

    public static String getDatabasePath() {
        return DB_PATH;
    }

    public static boolean databaseExists() {
        return new File(DB_PATH).exists();
    }

    public static void checkDatabaseStatus() {
        System.out.println("=== ÉTAT DE LA BASE DE DONNÉES ===");
        System.out.println("Dossier parent : " + DB_FOLDER);
        System.out.println("Fichier BD : " + DB_PATH);
        System.out.println("Existe sur disque : " + databaseExists());
        try {
            try (Connection conn = getConnection()) {
                System.out.println("✅ Connexion test réussie !");
            }
        } catch (SQLException e) {
            System.err.println("❌ Échec test connexion : " + e.getMessage());
        }
        System.out.println("==================================");
    }
}