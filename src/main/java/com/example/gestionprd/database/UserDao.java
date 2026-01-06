package com.example.gestionprd.database;

import com.example.gestionprd.models.User;
import java.sql.*;

public class UserDao {


    public void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS users (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "username VARCHAR(50) UNIQUE NOT NULL, " +
                "password VARCHAR(255) NOT NULL, " +
                "role VARCHAR(20) DEFAULT 'user', " +
                "email VARCHAR(100) DEFAULT '', " +
                "full_name VARCHAR(100) DEFAULT '', " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(sql);
            System.out.println("✅ Table 'users' vérifiée/créée");

        } catch (SQLException e) {
            System.err.println("❌ Erreur création table users: " + e.getMessage());
            e.printStackTrace();
        }
    }


    public void createDefaultUsers() {
        if (!usernameExists("admin")) {
            String sql = "INSERT INTO users (username, password, role) VALUES (?, ?, 'admin')";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {


                String password = "admin123";
                pstmt.setString(1, "admin");
                pstmt.setString(2, password);

                pstmt.executeUpdate();
                System.out.println("✅ Admin créé (admin/admin123)");

            } catch (SQLException e) {
                System.err.println("❌ Erreur création admin: " + e.getMessage());
            }
        } else {
            System.out.println("ℹ️  Admin existe déjà");
        }
    }

    // Authentifier un utilisateur
    public User authenticate(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String storedPassword = rs.getString("password");


                if (password.equals(storedPassword)) {
                    return mapResultSetToUser(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur authentification: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // Ajouter un nouvel utilisateur
    public boolean addUser(User user) {
        String sql = "INSERT INTO users (username, password, role, email, full_name) VALUES (?, ?, ?, ?, ?)";

        System.out.println("💾 Tentative d'ajout de: " + user.getUsername());

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Vérifier la connexion
            if (conn == null) {
                System.err.println("❌ Connexion nulle !");
                return false;
            }

            if (conn.isClosed()) {
                System.err.println("❌ Connexion fermée !");
                return false;
            }

            System.out.println("✅ Connexion OK, préparation de l'insertion...");


            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getRole());
            pstmt.setString(4, user.getUsername() + "@example.com");
            pstmt.setString(5, user.getUsername());

            int rows = pstmt.executeUpdate();
            System.out.println("📊 Lignes affectées: " + rows);

            return rows > 0;

        } catch (SQLException e) {
            System.err.println("❌ ERREUR SQL lors de l'ajout:");
            System.err.println("Message: " + e.getMessage());
            System.err.println("Code: " + e.getErrorCode());
            System.err.println("État: " + e.getSQLState());
            e.printStackTrace();
            return false;
        }
    }


    public boolean usernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int count = rs.getInt(1);
                System.out.println("🔍 Username '" + username + "' existe: " + (count > 0));
                return count > 0;
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur vérification username: " + e.getMessage());
        }
        return false;
    }


    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setRole(rs.getString("role"));
        return user;
    }
}