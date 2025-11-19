package com.java.models;

import javafx.beans.property.*;

public class Product {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty category = new SimpleStringProperty();
    private final DoubleProperty price = new SimpleDoubleProperty();
    private final IntegerProperty quantity = new SimpleIntegerProperty(); // renamed

    public Product(int id, String name, String category, double price, int quantity) {
        this.id.set(id);
        this.name.set(name);
        this.category.set(category);
        this.price.set(price);
        this.quantity.set(quantity);
    }

    // Properties
    public IntegerProperty idProperty() { return id; }
    public StringProperty nameProperty() { return name; }
    public StringProperty categoryProperty() { return category; }
    public DoubleProperty priceProperty() { return price; }
    public IntegerProperty quantityProperty() { return quantity; } // ✅ matches FXML

    // Getters
    public int getId() { return id.get(); }
    public String getName() { return name.get(); }
    public String getCategory() { return category.get(); }
    public double getPrice() { return price.get(); }
    public int getQuantity() { return quantity.get(); }

    // Setters
    public void setId(int value) { id.set(value); }
    public void setName(String value) { name.set(value); }
    public void setCategory(String value) { category.set(value); }
    public void setPrice(double value) { price.set(value); }
    public void setQuantity(int value) { quantity.set(value); }
}
