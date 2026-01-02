package com.example.my_inventory_2;

public class Product {
    private String id;
    private String name;
    private String barcode;
    private int quantity;
    private double price;

    // No-arg constructor required for Firebase
    public Product() {
    }

    // Constructor WITHOUT id (for creating new product before pushing to Firebase)
    public Product(String name, String barcode, int quantity, double price) {
        this.name = name;
        this.barcode = barcode;
        this.quantity = quantity;
        this.price = price;
    }

    // Constructor WITH id (for creating product object from Firebase with known id)
    public Product(String id, String name, int quantity, double price, String barcode) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
        this.barcode = barcode;
    }

    // Getters and setters

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
