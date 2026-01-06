package com.example.gestionprd.controllers;

import com.example.gestionprd.services.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class RegisterController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private PasswordField txtConfirmPassword;
    @FXML private Button btnRegister;
    @FXML private Button btnBack;
    @FXML private Label lblMessage;

    private final AuthService authService = new AuthService();

    @FXML
    public void initialize() {

        btnRegister.setOnAction(e -> handleRegister());
        btnBack.setOnAction(e -> goBackToLogin());


        txtConfirmPassword.setOnAction(e -> handleRegister());
    }

    @FXML
    private void handleRegister() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();
        String confirm = txtConfirmPassword.getText();

        // Validation
        if (username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            showError("Veuillez remplir tous les champs");
            txtUsername.requestFocus();
            return;
        }

        if (!password.equals(confirm)) {
            showError("Les mots de passe ne correspondent pas");
            txtPassword.clear();
            txtConfirmPassword.clear();
            txtPassword.requestFocus();
            return;
        }

        if (username.length() < 3) {
            showError("Nom d'utilisateur trop court (min 3 caractères)");
            txtUsername.requestFocus();
            return;
        }

        if (password.length() < 4) {
            showError("Mot de passe trop court (min 4 caractères)");
            txtPassword.requestFocus();
            return;
        }


        if (authService.usernameExists(username)) {
            showError("Ce nom d'utilisateur est déjà utilisé");
            txtUsername.requestFocus();
            return;
        }


        boolean success = authService.register(username, password, "user");

        if (success) {
            showSuccess("Compte créé avec succès !\nRedirection vers la connexion...");


            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                    javafx.application.Platform.runLater(this::goBackToLogin);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        } else {
            showError("Erreur lors de la création du compte");
        }
    }

    @FXML
    private void goBackToLogin() {
        try {
            Stage currentStage = (Stage) btnBack.getScene().getWindow();


            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/gestionprd/views/login.fxml")
            );
            Parent root = loader.load();

            Stage loginStage = new Stage();
            loginStage.setTitle("Connexion");
            loginStage.setScene(new Scene(root, 500, 450));
            loginStage.setResizable(false);

            currentStage.close();
            loginStage.show();

        } catch (IOException e) {
            showError("Impossible de retourner à la connexion");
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
}