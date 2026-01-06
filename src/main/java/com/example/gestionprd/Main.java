package com.example.gestionprd;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

import javafx.stage.Stage;

import java.net.URL;

public class Main extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        try {
            primaryStage = stage;

            System.out.println("Démarrage de l'application...");

            setRoot("/com/example/gestionprd/views/login.fxml", "Gestion des Produits - Connexion", 500, 450, false);


            primaryStage.show();

        } catch (Exception e) {
            System.err.println("ERREUR CRITIQUE lors du démarrage:");
            e.printStackTrace();
            showErrorDialog(e);
        }
    }


    public static void setRoot(String fxmlPath, String title, double width, double height, boolean resizable) {
        try {
            URL url = Main.class.getResource(fxmlPath);
            if (url == null) {
                throw new IllegalArgumentException("FXML introuvable: " + fxmlPath);
            }

            Parent root = FXMLLoader.load(url);
            Scene scene = new Scene(root, width, height);

            primaryStage.setTitle(title);
            primaryStage.setScene(scene);
            primaryStage.setResizable(resizable);

        } catch (Exception e) {
            e.printStackTrace();
            showErrorDialog(e);
        }
    }

    private static void showErrorDialog(Exception e) {
        javafx.application.Platform.runLater(() -> {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.ERROR
            );
            alert.setTitle("Erreur d'application");
            alert.setHeaderText("Impossible de charger la page");
            alert.setContentText(
                    "Erreur: " + (e.getMessage() == null ? "inconnue" : e.getMessage()) + "\n\n" +
                            "Vérifiez que:\n" +
                            "1. Les fichiers FXML sont au bon endroit\n" +
                            "2. fx:controller est correct\n" +
                            "3. Tous les fx:id existent\n"
            );
            alert.showAndWait();
        });
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}