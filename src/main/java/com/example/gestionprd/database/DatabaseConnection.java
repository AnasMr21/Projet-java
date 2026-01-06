package com.example.gestionprd.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/gestion_produits?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    static {
        try {
            System.out.println("🚀 Chargement driver MySQL...");
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✅ Driver MySQL chargé");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ DRIVER MYSQL INTROUVABLE!");
            System.err.println("Ajoutez mysql-connector-java.jar à votre classpath");
            throw new RuntimeException("Driver MySQL manquant", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        System.out.println("🔗 Tentative connexion BD...");
        System.out.println("URL: " + URL);
        System.out.println("User: " + USER);

        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✅ Connexion MySQL établie");


            if (conn.isValid(2)) {
                System.out.println("✅ Connexion valide");
            }

            return conn;

        } catch (SQLException e) {
            System.err.println("❌ ERREUR CONNEXION MYSQL!");
            System.err.println("Message: " + e.getMessage());
            System.err.println("Code: " + e.getErrorCode());
            System.err.println("SQL State: " + e.getSQLState());

            System.err.println("\n🔧 VÉRIFIEZ:");
            System.err.println("1. MySQL est-il démarré?");
            System.err.println("2. La base 'gestion_produits' existe?");
            System.err.println("3. Les identifiants sont corrects?");
            System.err.println("4. Le port 3306 est accessible?");

            throw e;
        }
    }


    public static void testConnection() {
        System.out.println("🧪 Test de connexion...");
        try (Connection conn = getConnection()) {
            System.out.println("✅ Test réussi!");
        } catch (SQLException e) {
            System.err.println("❌ Test échoué!");
        }
    }
}