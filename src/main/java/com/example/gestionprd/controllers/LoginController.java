package com.example.gestionprd.controllers;

import com.example.gestionprd.models.User;
import com.example.gestionprd.services.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Button btnLogin;
    @FXML private Button btnRegister;
    @FXML private Label lblMessage;

    private final AuthService authService = new AuthService();
    private static User currentUser;

    @FXML
    public void initialize() {
        // Actions des boutons
        btnLogin.setOnAction(e -> handleLogin());
        btnRegister.setOnAction(e -> openRegisterWindow());


        txtPassword.setOnAction(e -> handleLogin());
    }

    @FXML
    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();


        if (username.isEmpty() || password.isEmpty()) {
            showError("Veuillez remplir tous les champs");
            return;
        }

        try {
            User user = authService.login(username, password);

            if (user != null) {
                currentUser = user;
                showSuccess("Connexion réussie !");
                openProductList();
            } else {
                showError("Identifiants incorrects");
            }
        } catch (Exception e) {
            showError("Erreur de connexion: " + e.getMessage());
        }
    }

    @FXML
    private void openRegisterWindow() {
        try {

            Stage currentStage = (Stage) btnLogin.getScene().getWindow();


            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/gestionprd/views/register.fxml")
            );
            Parent root = loader.load();


            Stage registerStage = new Stage();
            registerStage.setTitle("Créer un compte");
            registerStage.setScene(new Scene(root, 500, 500));
            registerStage.setResizable(false);

            currentStage.close();
            registerStage.show();

        } catch (IOException e) {
            showError("Impossible d'ouvrir l'inscription");
            e.printStackTrace();
        }
    }


    private void openProductList() {
        try {
            Stage currentStage = (Stage) btnLogin.getScene().getWindow();

            String fxmlPath = (currentUser != null && "admin".equals(currentUser.getRole()))
                    ? "/com/example/gestionprd/views/product_list_admin.fxml"
                    : "/com/example/gestionprd/views/product_list_user.fxml";

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage productStage = new Stage();
            productStage.setTitle("Gestion des Produits - " + currentUser.getUsername());
            productStage.setScene(new Scene(root, 900, 600));

            currentStage.close();
            productStage.show();

        } catch (IOException e) {
            showError("Impossible d'ouvrir la liste des produits");
            e.printStackTrace();
        }
    }

    private void showError(String message) {
        lblMessage.setText(message);
        lblMessage.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
        lblMessage.setVisible(true);
    }

    private void showSuccess(String message) {
        lblMessage.setText(message);
        lblMessage.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
        lblMessage.setVisible(true);
    }

    public static User getCurrentUser() {
        return currentUser;
    }
}