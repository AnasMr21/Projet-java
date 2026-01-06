package com.example.gestionprd.services;

import com.example.gestionprd.database.UserDao;
import com.example.gestionprd.models.User;

public class AuthService {
    private UserDao userDao;

    public AuthService() {
        System.out.println("🔄 Initialisation AuthService");
        this.userDao = new UserDao();


        userDao.createTableIfNotExists();


        userDao.createDefaultUsers();

        System.out.println("✅ AuthService prêt");
    }

    public User login(String username, String password) {
        System.out.println("🔐 Tentative de connexion: " + username);

        if (username == null || password == null ||
                username.trim().isEmpty() || password.trim().isEmpty()) {
            System.out.println("❌ Champs vides pour login");
            return null;
        }

        User user = userDao.authenticate(username.trim(), password.trim());

        if (user != null) {
            System.out.println("✅ Connexion réussie pour: " + user.getUsername());
        } else {
            System.out.println("❌ Échec connexion pour: " + username);
        }

        return user;
    }

    public boolean register(String username, String password, String role) {
        System.out.println("📝 Début inscription pour: " + username);


        if (username == null || password == null ||
                username.trim().isEmpty() || password.trim().isEmpty()) {
            System.out.println("❌ Champs vides");
            return false;
        }

        String cleanUsername = username.trim();
        String cleanPassword = password.trim();


        if (cleanUsername.length() < 3) {
            System.out.println("❌ Username trop court: " + cleanUsername);
            return false;
        }

        if (cleanPassword.length() < 4) {
            System.out.println("❌ Password trop court");
            return false;
        }

        System.out.println("🔍 Vérification si username existe: " + cleanUsername);


        if (userDao.usernameExists(cleanUsername)) {
            System.out.println("❌ Username existe déjà");
            return false;
        }

        System.out.println("➕ Création de l'objet User");


        User newUser = new User(cleanUsername, cleanPassword, role);

        System.out.println("💾 Appel à userDao.addUser()");


        boolean result = userDao.addUser(newUser);
        System.out.println("✅ Résultat final inscription: " + result);

        return result;
    }

    public boolean register(String username, String password) {
        return register(username, password, "user");
    }

    public boolean usernameExists(String username) {
        return userDao.usernameExists(username);
    }

    public boolean isAdmin(User user) {
        return user != null && "admin".equals(user.getRole());
    }
}