package com.java.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class RoleSelectionController {

    private String username; // Stores username from login

    // ✅ Step 1 — allow LoginController to pass username here
    public void setUsername(String username) {
        this.username = username;
    }

    // ✅ Step 2 — when user selects "Buyer"
    @FXML
    private void openBuyerDashboard(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/java/views/BuyerDashboard.fxml"));
            Parent root = loader.load();

            BuyerDashboardController controller = loader.getController();
            // Pass both name and role dynamically
            controller.setBuyerDetails(username, "Buyer");

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Buyer Dashboard");
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ✅ Step 3 — when user selects "Farmer"
    @FXML
    private void openFarmerDashboard(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/java/views/FarmerDashboard.fxml"));
            Parent root = loader.load();

            FarmerDashboardController controller = loader.getController();
            controller.setFarmerName(username); // keep as before, since your farmer controller uses this

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Farmer Dashboard");
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
