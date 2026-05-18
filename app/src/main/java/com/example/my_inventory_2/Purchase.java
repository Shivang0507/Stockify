package com.example.my_inventory_2;

public class Purchase {
    private String purchaseId;
    private String supplierId;
    private String supplierName;
    private String productId;
    private String productName;
    private int quantity;
    private double costPrice;
    private double totalCost;
    private String purchasedBy;
    private long timestamp;

    public Purchase() { }

    public Purchase(String supplierId, String supplierName, String productId, String productName, int quantity, double costPrice, double totalCost, String purchasedBy, long timestamp) {
        this.supplierId = supplierId;
        this.supplierName = supplierName;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.costPrice = costPrice;
        this.totalCost = totalCost;
        this.purchasedBy = purchasedBy;
        this.timestamp = timestamp;
    }

    public String getPurchaseId() { return purchaseId; }
    public void setPurchaseId(String purchaseId) { this.purchaseId = purchaseId; }

    public String getSupplierId() { return supplierId; }
    public void setSupplierId(String supplierId) { this.supplierId = supplierId; }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getCostPrice() { return costPrice; }
    public void setCostPrice(double costPrice) { this.costPrice = costPrice; }

    public double getTotalCost() { return totalCost; }
    public void setTotalCost(double totalCost) { this.totalCost = totalCost; }

    public String getPurchasedBy() { return purchasedBy; }
    public void setPurchasedBy(String purchasedBy) { this.purchasedBy = purchasedBy; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
