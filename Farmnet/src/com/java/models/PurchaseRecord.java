package com.java.models;

import javafx.beans.property.*;

public class PurchaseRecord {
    private final StringProperty productName;
    private final IntegerProperty quantity;
    private final DoubleProperty totalPrice;
    private final StringProperty purchaseDate;
    private final StringProperty status; // ✅ new field

    public PurchaseRecord(String productName, int quantity, double totalPrice, String purchaseDate, String status) {
        this.productName = new SimpleStringProperty(productName);
        this.quantity = new SimpleIntegerProperty(quantity);
        this.totalPrice = new SimpleDoubleProperty(totalPrice);
        this.purchaseDate = new SimpleStringProperty(purchaseDate);
        this.status = new SimpleStringProperty(status);
    }

    // Old constructor for backward compatibility
    public PurchaseRecord(String productName, int quantity, double totalPrice, String purchaseDate) {
        this(productName, quantity, totalPrice, purchaseDate, "Pending");
    }

    public String getProductName() { return productName.get(); }
    public int getQuantity() { return quantity.get(); }
    public double getTotalPrice() { return totalPrice.get(); }
    public String getPurchaseDate() { return purchaseDate.get(); }
    public String getStatus() { return status.get(); }

    public StringProperty productNameProperty() { return productName; }
    public IntegerProperty quantityProperty() { return quantity; }
    public DoubleProperty totalPriceProperty() { return totalPrice; }
    public StringProperty purchaseDateProperty() { return purchaseDate; }
    public StringProperty statusProperty() { return status; }

    public void setStatus(String status) { this.status.set(status); }
}
