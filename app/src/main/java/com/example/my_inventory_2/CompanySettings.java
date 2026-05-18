package com.example.my_inventory_2;

public class CompanySettings {
    private String currency; // e.g., "$", "₹"
    private int lowStockThreshold;
    private double taxPercentage;
    private String receiptFooter;
    private boolean allowNegativeStock;

    public CompanySettings() {
        // Defaults
        this.currency = "$";
        this.lowStockThreshold = 5;
        this.taxPercentage = 0.0;
        this.receiptFooter = "Thank you for your business!";
        this.allowNegativeStock = false;
    }

    public CompanySettings(String currency, int lowStockThreshold, double taxPercentage, String receiptFooter, boolean allowNegativeStock) {
        this.currency = currency;
        this.lowStockThreshold = lowStockThreshold;
        this.taxPercentage = taxPercentage;
        this.receiptFooter = receiptFooter;
        this.allowNegativeStock = allowNegativeStock;
    }

    // Getters and Setters
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public int getLowStockThreshold() { return lowStockThreshold; }
    public void setLowStockThreshold(int lowStockThreshold) { this.lowStockThreshold = lowStockThreshold; }

    public double getTaxPercentage() { return taxPercentage; }
    public void setTaxPercentage(double taxPercentage) { this.taxPercentage = taxPercentage; }

    public String getReceiptFooter() { return receiptFooter; }
    public void setReceiptFooter(String receiptFooter) { this.receiptFooter = receiptFooter; }

    public boolean isAllowNegativeStock() { return allowNegativeStock; }
    public void setAllowNegativeStock(boolean allowNegativeStock) { this.allowNegativeStock = allowNegativeStock; }
}
