package com.java.controllers;

import com.java.application.DBConnection;
import com.java.models.Product;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;

public class BuyerDashboardController {

    @FXML private TableView<Product> productTable;
    @FXML private TableColumn<Product, Integer> idColumn;
    @FXML private TableColumn<Product, String> nameColumn;
    @FXML private TableColumn<Product, String> categoryColumn;
    @FXML private TableColumn<Product, Double> priceColumn;
    @FXML private TableColumn<Product, Integer> quantityColumn;
    @FXML private TextField searchField;
    @FXML private Label welcomeLabel;

    private final ObservableList<Product> productList = FXCollections.observableArrayList();
    private String buyerName;
    private String role;

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(cellData -> cellData.getValue().idProperty().asObject());
        nameColumn.setCellValueFactory(cellData -> cellData.getValue().nameProperty());
        categoryColumn.setCellValueFactory(cellData -> cellData.getValue().categoryProperty());
        priceColumn.setCellValueFactory(cellData -> cellData.getValue().priceProperty().asObject());
        quantityColumn.setCellValueFactory(cellData -> cellData.getValue().quantityProperty().asObject()); // ✅ fixed

        loadProducts(""); // load all products
    }

    public void setBuyerDetails(String name, String role) {
        this.buyerName = name;
        this.role = role;

        if (welcomeLabel != null)
            welcomeLabel.setText("Welcome, " + name + " (" + role + ")");
    }

    // Load all products
    private void loadProducts(String keyword) {
        productList.clear();
        String sql = "SELECT * FROM products WHERE name LIKE ? OR category LIKE ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String like = "%" + keyword.trim() + "%";
            stmt.setString(1, like);
            stmt.setString(2, like);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                productList.add(new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getDouble("price"),
                        rs.getInt("available_quantity") // DB column name stays same
                ));
            }
            productTable.setItems(productList);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error loading products.");
        }
    }

    @FXML
    private void handleSearch(ActionEvent event) {
        loadProducts(searchField.getText());
    }

    @FXML
    private void handleRefresh(ActionEvent event) {
        searchField.clear();
        loadProducts("");
    }

    // Handle order placement
    @FXML
    private void handleBuyProduct(ActionEvent event) {
        Product selected = productTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a product to order.");
            return;
        }

        if (selected.getQuantity() <= 0) { // ✅ fixed
            showAlert(Alert.AlertType.WARNING, "❌ This product is out of stock.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Place Order");
        dialog.setHeaderText("Enter quantity for: " + selected.getName());
        dialog.setContentText("Quantity (kg):");

        dialog.showAndWait().ifPresent(input -> {
            try {
                int quantityToBuy = Integer.parseInt(input);
                if (quantityToBuy <= 0) {
                    showAlert(Alert.AlertType.WARNING, "Quantity must be greater than 0.");
                    return;
                }

                if (quantityToBuy > selected.getQuantity()) { // ✅ fixed
                    showAlert(Alert.AlertType.WARNING, "Only " + selected.getQuantity() + " kg available.");
                    return;
                }

                double totalPrice = selected.getPrice() * quantityToBuy;

                String insertSQL = """
                    INSERT INTO purchase_history (buyer_name, product_name, quantity, total_price, purchase_date, status)
                    VALUES (?, ?, ?, ?, ?, 'Pending')
                """;
                String updateSQL = "UPDATE products SET available_quantity = available_quantity - ? WHERE id = ?";

                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement insertStmt = conn.prepareStatement(insertSQL);
                     PreparedStatement updateStmt = conn.prepareStatement(updateSQL)) {

                    insertStmt.setString(1, buyerName);
                    insertStmt.setString(2, selected.getName());
                    insertStmt.setInt(3, quantityToBuy);
                    insertStmt.setDouble(4, totalPrice);
                    insertStmt.setString(5, LocalDate.now().toString());
                    insertStmt.executeUpdate();

                    updateStmt.setInt(1, quantityToBuy);
                    updateStmt.setInt(2, selected.getId());
                    updateStmt.executeUpdate();

                    showAlert(Alert.AlertType.INFORMATION, "✅ Order placed successfully!\nPending confirmation from farmer.");
                    loadProducts("");

                } catch (Exception ex) {
                    ex.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "Error placing order.");
                }

            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Invalid quantity entered.");
            }
        });
    }

    @FXML
    private void handleViewPurchaseHistory(ActionEvent event) {
        if (buyerName == null || buyerName.trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Buyer name not set. Please log in again.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/java/views/purchase_history.fxml"));
            Parent root = loader.load();

            PurchaseHistoryController controller = loader.getController();
            controller.setBuyerName(buyerName);

            Stage stage = new Stage();
            stage.setTitle("Purchase History");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Unable to open Purchase History.");
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        try {
            Stage stage = (Stage) productTable.getScene().getWindow();
            stage.close();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/java/views/Login.fxml"));
            Parent root = loader.load();
            Stage loginStage = new Stage();
            loginStage.setTitle("Login");
            loginStage.setScene(new Scene(root));
            loginStage.show();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error returning to login screen.");
        }
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
