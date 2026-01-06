package com.example.gestionprd.controllers;

import com.example.gestionprd.models.Product;
import com.example.gestionprd.services.ProductService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class ProductFormController {

    @FXML private TextField nameField;
    @FXML private TextField priceField;
    @FXML private TextField stockField;
    @FXML private Label messageLabel;

    private ProductService productService;
    private Product productToEdit;
    private boolean isEditMode = false;

    public ProductFormController() {
        productService = new ProductService();
    }

    @FXML
    private void initialize() {
        messageLabel.setText("");
    }

    public void setProductToEdit(Product product) {
        this.productToEdit = product;
        this.isEditMode = true;

        if (product != null) {
            nameField.setText(product.getName());
            priceField.setText(String.valueOf(product.getPrice()));
            stockField.setText(String.valueOf(product.getStock()));
        }
    }

    @FXML
    private void handleSubmit() {
        // Validation
        if (nameField.getText().trim().isEmpty()) {
            showError("Le nom est requis");
            return;
        }

        double price;
        int stock;

        try {
            price = Double.parseDouble(priceField.getText().trim());
            if (price <= 0) {
                showError("Le prix doit être positif");
                return;
            }
        } catch (NumberFormatException e) {
            showError("Prix invalide. Exemple: 29.99");
            return;
        }

        try {
            stock = Integer.parseInt(stockField.getText().trim());
            if (stock < 0) {
                showError("Le stock ne peut pas être négatif");
                return;
            }
        } catch (NumberFormatException e) {
            showError("Stock invalide. Doit être un nombre entier");
            return;
        }


        if (isEditMode && productToEdit != null) {
            // MODE ÉDITION
            productToEdit.setName(nameField.getText().trim());
            productToEdit.setPrice(price);
            productToEdit.setStock(stock);


            if (stock <= 0) {
                productToEdit.setStatus("rupture");
            } else {
                productToEdit.setStatus("disponible");
            }

            if (productService.updateProduct(productToEdit)) {
                showSuccess("✅ Produit modifié avec succès");
                closeWindowAfterDelay();
            } else {
                showError("❌ Erreur lors de la modification");
            }
        } else {

            Product newProduct = new Product();
            newProduct.setName(nameField.getText().trim());
            newProduct.setPrice(price);
            newProduct.setStock(stock);


            if (stock <= 0) {
                newProduct.setStatus("rupture");
            } else {
                newProduct.setStatus("disponible");
            }

            if (productService.addProduct(newProduct)) {
                showSuccess("✅ Produit ajouté avec succès");
                clearFields();
                closeWindowAfterDelay();
            } else {
                showError("❌ Erreur lors de l'ajout");
            }
        }
    }

    @FXML
    private void handleCancel() {
        Stage stage = (Stage) nameField.getScene().getWindow();
        stage.close();
    }

    private void showError(String message) {
        messageLabel.setText(message);
        messageLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
    }

    private void showSuccess(String message) {
        messageLabel.setText(message);
        messageLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
    }

    private void clearFields() {
        nameField.clear();
        priceField.clear();
        stockField.clear();
        nameField.requestFocus();
    }

    private void closeWindowAfterDelay() {
        new Thread(() -> {
            try {
                Thread.sleep(1500);
                Platform.runLater(() -> {
                    Stage stage = (Stage) nameField.getScene().getWindow();
                    stage.close();
                });
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }
}