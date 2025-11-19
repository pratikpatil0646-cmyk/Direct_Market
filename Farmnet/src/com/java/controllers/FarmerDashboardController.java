package com.java.controllers;

import com.java.application.DBConnection;
import com.java.models.Product;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class FarmerDashboardController {

    @FXML
    private TableView<Product> productTable;

    @FXML
    private TableColumn<Product, Integer> idColumn;

    @FXML
    private TableColumn<Product, String> nameColumn;

    @FXML
    private TableColumn<Product, String> categoryColumn;

    @FXML
    private TableColumn<Product, Double> priceColumn;

    @FXML
    private TableColumn<Product, Integer> quantityColumn;

    @FXML
    private TextField nameField;

    @FXML
    private TextField categoryField;

    @FXML
    private TextField priceField;

    @FXML
    private TextField quantityField;

    private String farmerName;
    private final ObservableList<Product> products = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));

        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceColumn.setCellFactory(_ -> new TableCell<Product, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : "₹" + String.format("%.2f", item));
            }
        });

        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        quantityColumn.setCellFactory(_ -> new TableCell<Product, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item + " kg");
            }
        });

        loadProductsFromDatabase();
        productTable.setItems(products);
    }

    private void loadProductsFromDatabase() {
        products.clear();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM products")) {

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                products.add(new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getDouble("price"),
                        rs.getInt("quantity")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAddProduct() {
        String name = nameField.getText();
        String category = categoryField.getText();
        String priceText = priceField.getText();
        String quantityText = quantityField.getText();

        if (name.isEmpty() || category.isEmpty() || priceText.isEmpty() || quantityText.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Please fill all fields!");
            return;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "INSERT INTO products (name, category, price, quantity) VALUES (?, ?, ?, ?)")) {

            stmt.setString(1, name);
            stmt.setString(2, category);
            stmt.setDouble(3, Double.parseDouble(priceText));
            stmt.setInt(4, Integer.parseInt(quantityText));
            stmt.executeUpdate();

            showAlert(Alert.AlertType.INFORMATION, "✅ Product added successfully!");
            clearFields();
            loadProductsFromDatabase();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "❌ Error adding product!");
        }
    }

    @FXML
    private void handleEditProduct() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a product to edit!");
            return;
        }

        String name = nameField.getText();
        String category = categoryField.getText();
        String priceText = priceField.getText();
        String quantityText = quantityField.getText();

        if (name.isEmpty() || category.isEmpty() || priceText.isEmpty() || quantityText.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Please fill all fields before updating!");
            return;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "UPDATE products SET name=?, category=?, price=?, quantity=? WHERE id=?")) {

            stmt.setString(1, name);
            stmt.setString(2, category);
            stmt.setDouble(3, Double.parseDouble(priceText));
            stmt.setInt(4, Integer.parseInt(quantityText));
            stmt.setInt(5, selected.getId());
            stmt.executeUpdate();

            showAlert(Alert.AlertType.INFORMATION, "✏ Product updated successfully!");
            clearFields();
            loadProductsFromDatabase();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "❌ Error updating product!");
        }
    }

    @FXML
    private void handleDeleteProduct() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a product to delete!");
            return;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM products WHERE id=?")) {

            stmt.setInt(1, selected.getId());
            stmt.executeUpdate();

            showAlert(Alert.AlertType.INFORMATION, "🗑 Product deleted successfully!");
            loadProductsFromDatabase();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "❌ Error deleting product!");
        }
    }

    @FXML
    private void handleViewProducts() {
        loadProductsFromDatabase();
        showAlert(Alert.AlertType.INFORMATION, "📋 Product list refreshed!");
    }

    // ✅ View Orders (safe addition)
    @FXML
    private void handleViewOrders() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM purchase_history ORDER BY purchase_date DESC")) {

            ResultSet rs = stmt.executeQuery();
            StringBuilder orders = new StringBuilder();

            while (rs.next()) {
                orders.append("🧾 Buyer: ").append(rs.getString("buyer_name"))
                        .append("\nProduct: ").append(rs.getString("product_name"))
                        .append("\nQty: ").append(rs.getInt("quantity")).append(" kg")
                        .append("\nTotal: ₹").append(rs.getDouble("total_price"))
                        .append("\nDate: ").append(rs.getString("purchase_date"))
                        .append("\nStatus: ").append(rs.getString("status"))
                        .append("\n-----------------------------\n");
            }

            if (orders.length() == 0)
                showAlert(Alert.AlertType.INFORMATION, "No orders found.");
            else
                showAlert(Alert.AlertType.INFORMATION, orders.toString());

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "❌ Error loading orders!");
        }
    }

    // ✅ Confirm Orders (safe addition)
    @FXML
    private void handleConfirmOrder() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Confirm Order");
        dialog.setHeaderText("Enter Buyer Name to Confirm Pending Orders");
        dialog.setContentText("Buyer Name:");
        dialog.showAndWait().ifPresent(buyer -> {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(
                         "UPDATE purchase_history SET status='Confirmed' WHERE buyer_name=? AND status='Pending'")) {

                stmt.setString(1, buyer);
                int rows = stmt.executeUpdate();

                if (rows > 0)
                    showAlert(Alert.AlertType.INFORMATION, "✅ " + rows + " order(s) confirmed for " + buyer);
                else
                    showAlert(Alert.AlertType.WARNING, "⚠️ No pending orders found for " + buyer);
            } catch (Exception e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "❌ Error confirming orders!");
            }
        });
    }

    @FXML
    private void handleLogout() {
        Stage stage = (Stage) productTable.getScene().getWindow();
        stage.close();
    }

    private void clearFields() {
        nameField.clear();
        categoryField.clear();
        priceField.clear();
        quantityField.clear();
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void setFarmerName(String farmerName) {
        this.farmerName = farmerName;
        System.out.println("Logged in as farmer: " + farmerName);
    }
}
