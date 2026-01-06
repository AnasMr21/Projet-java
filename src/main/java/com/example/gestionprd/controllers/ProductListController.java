package com.example.gestionprd.controllers;

import com.example.gestionprd.models.Product;
import com.example.gestionprd.models.User;
import com.example.gestionprd.services.ProductService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.util.List;

public class ProductListController {

    @FXML private TableView<Product> tableView;
    @FXML private TableColumn<Product, Integer> colId;
    @FXML private TableColumn<Product, String> colName;
    @FXML private TableColumn<Product, Double> colPrice;
    @FXML private TableColumn<Product, Integer> colStock;
    @FXML private TableColumn<Product, String> colStatus;
    @FXML private TableColumn<Product, Void> colActions;

    @FXML private TextField searchField;
    @FXML private Button btnLogout, btnAdd, btnEdit, btnDelete;
    @FXML private Label lblCount, lblWelcome;

    private final ProductService productService = new ProductService();
    private final ObservableList<Product> productList = FXCollections.observableArrayList();

    private boolean isAdmin;

    @FXML
    public void initialize() {
        User currentUser = LoginController.getCurrentUser();
        isAdmin = currentUser != null && "admin".equals(currentUser.getRole());

        if (lblWelcome != null && currentUser != null) {
            lblWelcome.setText("Bienvenue, " + currentUser.getUsername() + "!");
        }

        initCols();
        initActionsCol();
        tableView.setItems(productList);

        applyRoleUI();
        refresh();
    }

    private void initCols() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    private void initActionsCol() {
        colActions.setText(isAdmin ? "Actions" : "Acheter");

        colActions.setCellFactory(c -> new TableCell<>() {
            final Button btnView = styledBtn("Voir", "#3498db");
            final Button btnBuy  = styledBtn("Acheter", "#2ecc71");
            final HBox box = new HBox(5, btnView, btnBuy);

            {
                btnView.setOnAction(e -> view(getItemProduct()));
                btnBuy.setOnAction(e -> buy(getItemProduct()));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }

                Product p = getItemProduct();
                boolean canBuy = p != null && p.getStock() > 0;
                btnBuy.setDisable(!canBuy);
                btnBuy.setText(canBuy ? "Acheter" : "Rupture");

                setGraphic(isAdmin ? btnView : box);
            }

            private Product getItemProduct() {
                int idx = getIndex();
                return (idx >= 0 && idx < getTableView().getItems().size())
                        ? getTableView().getItems().get(idx)
                        : null;
            }
        });
    }

    private Button styledBtn(String text, String color) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 12px;");
        return b;
    }

    private void applyRoleUI() {
        setNodeVisible(btnAdd, isAdmin);
        setNodeVisible(btnEdit, isAdmin);
        setNodeVisible(btnDelete, isAdmin);
    }

    private void setNodeVisible(Control node, boolean visible) {
        if (node == null) return;
        node.setVisible(visible);
        node.setManaged(visible);
    }

    // ==================== HANDLERS ====================

    @FXML private void handleLogout() { goTo("/com/example/gestionprd/views/login.fxml", 500, 450, "Connexion"); }

    @FXML private void handleRefresh() { refresh(); }

    @FXML private void handleSearch() {
        String k = searchField == null ? "" : searchField.getText().trim();
        if (k.isEmpty()) { refresh(); return; }
        setProducts(productService.searchProducts(k), " résultat(s)");
    }

    // AJOUTER UN PRODUIT (bouton + Ajouter)
    @FXML private void handleAdd() {
        if (isAdmin) openProductForm(null);
    }

    // MODIFIER UN PRODUIT (bouton Modifier)
    @FXML private void handleEdit() {
        if (!isAdmin) return;
        Product p = tableView.getSelectionModel().getSelectedItem();
        if (p != null) openProductForm(p);
    }

    // SUPPRIMER UN PRODUIT (bouton Supprimer)
    @FXML private void handleDelete() {
        if (!isAdmin) return;
        Product p = tableView.getSelectionModel().getSelectedItem();
        if (p == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Cette action est irréversible.", ButtonType.OK, ButtonType.CANCEL);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer " + p.getName() + " ?");

        confirm.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                productService.deleteProduct(p.getId());
                refresh();
                info("Succès", "Produit supprimé");
            }
        });
    }

    // ==================== DATA ====================

    private void refresh() {
        try {
            setProducts(productService.getAllProducts(), " produit(s)");
        } catch (Exception e) {
            info("Erreur", "Impossible de charger les produits");
        }
    }

    private void setProducts(List<Product> products, String suffix) {
        productList.setAll(products);
        if (lblCount != null) lblCount.setText(products.size() + suffix);
    }

    // ==================== PRODUCT ACTIONS ====================

    private void view(Product p) {
        if (p == null) return;
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Détails du produit");
        alert.setHeaderText(p.getName());
        alert.setContentText(
                "ID: " + p.getId() + "\n" +
                        "Nom: " + p.getName() + "\n" +
                        "Prix: " + p.getPrice() + " €\n" +
                        "Stock: " + p.getStock() + " unités\n" +
                        "Statut: " + p.getStatus()
        );
        alert.showAndWait();
    }

    private void buy(Product p) {
        if (p == null) return;

        if (p.getStock() <= 0) { info("Indisponible", "Ce produit est en rupture de stock"); return; }

        TextInputDialog qtyDialog = new TextInputDialog("1");
        qtyDialog.setTitle("Achat");
        qtyDialog.setHeaderText("Acheter " + p.getName());
        qtyDialog.setContentText("Quantité (max: " + p.getStock() + "):");

        qtyDialog.showAndWait().ifPresent(qtyStr -> {
            int q;
            try { q = Integer.parseInt(qtyStr); }
            catch (NumberFormatException ex) { info("Erreur", "Veuillez entrer un nombre valide"); return; }

            if (q <= 0) { info("Erreur", "Quantité doit être supérieure à 0"); return; }
            if (q > p.getStock()) { info("Erreur", "Stock insuffisant. Maximum: " + p.getStock()); return; }

            double total = q * p.getPrice();

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirmer l'achat");
            confirm.setHeaderText("Confirmer l'achat ?");
            confirm.setContentText(q + " x " + p.getName() + "\nTotal: " + String.format("%.2f", total) + " €");

            confirm.showAndWait().ifPresent(r -> {
                if (r != ButtonType.OK) return;

                int newStock = p.getStock() - q;
                p.setStock(newStock);

                // recompute status
                if (newStock <= 0) p.setStatus("rupture");
                else if (newStock < 10) p.setStatus("limité");
                else p.setStatus("disponible");

                productService.updateProduct(p);

                info("Achat réussi",
                        "Vous avez acheté " + q + " x " + p.getName() + "\n" +
                                "Total: " + String.format("%.2f", total) + " €\n\n" +
                                "Merci pour votre achat !");
                refresh();
            });
        });
    }

    private void openProductForm(Product product) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/gestionprd/views/product_form.fxml"));
            Parent root = loader.load();

            ProductFormController controller = loader.getController();
            controller.setProductToEdit(product);

            Stage stage = new Stage();
            stage.setScene(new Scene(root, 400, 350));
            stage.setTitle(product == null ? "Ajouter un produit" : "Modifier un produit");
            stage.setResizable(false);
            stage.showAndWait();
            refresh();
        } catch (Exception e) {
            info("Erreur", "Impossible d'ouvrir le formulaire");
        }
    }

    // ==================== UTIL ====================

    private void goTo(String fxml, int w, int h, String title) {
        try {
            Stage stage = (Stage) btnLogout.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource(fxml));
            stage.setScene(new Scene(root, w, h));
            stage.setTitle(title);
        } catch (Exception e) {
            info("Erreur", "Navigation impossible");
        }
    }

    private void info(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}