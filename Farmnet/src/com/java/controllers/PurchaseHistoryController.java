package com.java.controllers;

import com.java.models.PurchaseRecord;
import com.java.application.DBConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.sql.*;

public class PurchaseHistoryController {

    @FXML
    private TableView<PurchaseRecord> historyTable;
    @FXML
    private TableColumn<PurchaseRecord, String> productColumn;
    @FXML
    private TableColumn<PurchaseRecord, Integer> quantityColumn;
    @FXML
    private TableColumn<PurchaseRecord, Double> totalPriceColumn;
    @FXML
    private TableColumn<PurchaseRecord, String> dateColumn;
    @FXML
    private TableColumn<PurchaseRecord, String> statusColumn;

    private final ObservableList<PurchaseRecord> historyList = FXCollections.observableArrayList();
    private String buyerName;

    public void setBuyerName(String buyerName) {
        this.buyerName = buyerName;
        loadPurchaseHistory();
    }

    @FXML
    public void initialize() {
        productColumn.setCellValueFactory(cellData -> cellData.getValue().productNameProperty());
        quantityColumn.setCellValueFactory(cellData -> cellData.getValue().quantityProperty().asObject());
        totalPriceColumn.setCellValueFactory(cellData -> cellData.getValue().totalPriceProperty().asObject());
        dateColumn.setCellValueFactory(cellData -> cellData.getValue().purchaseDateProperty());
        if (statusColumn != null)
            statusColumn.setCellValueFactory(cellData -> cellData.getValue().statusProperty());

        historyTable.setItems(historyList);
        historyTable.setStyle("-fx-font-size: 14px; -fx-selection-bar: #81C784;");
    }

    /**
     * Loads only confirmed orders for the buyer.
     */
    private void loadPurchaseHistory() {
        if (buyerName == null || buyerName.trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "⚠️ Buyer name not set. Cannot load history.");
            return;
        }

        historyList.clear();

        String sql = """
            SELECT product_name, quantity, total_price, purchase_date, status
            FROM purchase_history
            WHERE buyer_name = ? AND status = 'Confirmed'
            ORDER BY purchase_date DESC
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, buyerName);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                historyList.add(new PurchaseRecord(
                        rs.getString("product_name"),
                        rs.getInt("quantity"),
                        rs.getDouble("total_price"),
                        rs.getString("purchase_date"),
                        rs.getString("status")
                ));
            }

            if (historyList.isEmpty()) {
                showAlert(Alert.AlertType.INFORMATION, 
                    "No confirmed orders yet, " + buyerName + ".\nYour orders are pending farmer confirmation.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "❌ Error loading purchase history!\n" + e.getMessage());
        }
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) historyTable.getScene().getWindow();
        if (stage != null) stage.close();
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
