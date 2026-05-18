package com.example.my_inventory_2;

public class Product {
    // Core fields (existing)
    private String id, name, barcode, imageUrl;
    private String categoryId, categoryName;
    private String supplierId, supplierName;
    private int    quantity;
    private double price; // kept for backward compat — mirrors sellingPrice

    // Phase 3 — New enterprise fields
    private String sku;
    private String unitType;       // e.g. "pcs", "kg", "litre"
    private String expiryDate;     // ISO date string, nullable
    private double costPrice;      // purchase cost
    private double sellingPrice;   // sale price (use this for POS)

    // Search optimisation
    private String productNameLowercase;
    private String barcodeLowercase;

    // Soft delete
    private boolean isDeleted;

    // Audit
    private String createdBy;
    private String updatedBy;
    private long   createdAt;
    private long   updatedAt;

    public Product() {}

    // Legacy minimal constructor
    public Product(String name, String barcode, int quantity, double price) {
        this.name = name; this.barcode = barcode;
        this.quantity = quantity; this.price = price;
        this.sellingPrice = price;
        if (name != null)    this.productNameLowercase = name.toLowerCase();
        if (barcode != null) this.barcodeLowercase     = barcode.toLowerCase();
    }

    // Full constructor (legacy, no new fields)
    public Product(String id, String name, int quantity, double price,
                   String barcode, String imageUrl) {
        this.id = id; this.name = name; this.quantity = quantity;
        this.price = price; this.sellingPrice = price;
        this.barcode = barcode; this.imageUrl = imageUrl;
        if (name != null)    this.productNameLowercase = name.toLowerCase();
        if (barcode != null) this.barcodeLowercase     = barcode.toLowerCase();
    }

    // Full constructor (legacy + category/supplier)
    public Product(String id, String name, int quantity, double price,
                   String barcode, String imageUrl,
                   String categoryId, String categoryName,
                   String supplierId, String supplierName) {
        this.id = id; this.name = name; this.quantity = quantity;
        this.price = price; this.sellingPrice = price;
        this.barcode = barcode; this.imageUrl = imageUrl;
        this.categoryId = categoryId; this.categoryName = categoryName;
        this.supplierId = supplierId; this.supplierName = supplierName;
        if (name != null)    this.productNameLowercase = name.toLowerCase();
        if (barcode != null) this.barcodeLowercase     = barcode.toLowerCase();
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public String  getId()                   { return id; }
    public String  getName()                 { return name; }
    public String  getBarcode()              { return barcode; }
    public String  getImageUrl()             { return imageUrl; }
    public String  getCategoryId()           { return categoryId; }
    public String  getCategoryName()         { return categoryName; }
    public String  getSupplierId()           { return supplierId; }
    public String  getSupplierName()         { return supplierName; }
    public int     getQuantity()             { return quantity; }
    public double  getPrice()                { return sellingPrice > 0 ? sellingPrice : price; }
    public String  getSku()                  { return sku; }
    public String  getUnitType()             { return unitType; }
    public String  getExpiryDate()           { return expiryDate; }
    public double  getCostPrice()            { return costPrice; }
    public double  getSellingPrice()         { return sellingPrice > 0 ? sellingPrice : price; }
    public String  getProductNameLowercase() { return productNameLowercase; }
    public String  getBarcodeLowercase()     { return barcodeLowercase; }
    public boolean isDeleted()               { return isDeleted; }
    public String  getCreatedBy()            { return createdBy; }
    public String  getUpdatedBy()            { return updatedBy; }
    public long    getCreatedAt()            { return createdAt; }
    public long    getUpdatedAt()            { return updatedAt; }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setId(String id)                           { this.id = id; }
    public void setName(String name) {
        this.name = name;
        this.productNameLowercase = name != null ? name.toLowerCase() : null;
    }
    public void setBarcode(String barcode) {
        this.barcode = barcode;
        this.barcodeLowercase = barcode != null ? barcode.toLowerCase() : null;
    }
    public void setImageUrl(String url)                    { this.imageUrl = url; }
    public void setCategoryId(String v)                    { this.categoryId = v; }
    public void setCategoryName(String v)                  { this.categoryName = v; }
    public void setSupplierId(String v)                    { this.supplierId = v; }
    public void setSupplierName(String v)                  { this.supplierName = v; }
    public void setQuantity(int quantity)                  { this.quantity = quantity; }
    public void setPrice(double price)                     { this.price = price; }
    public void setSku(String sku)                         { this.sku = sku; }
    public void setUnitType(String unitType)               { this.unitType = unitType; }
    public void setExpiryDate(String expiryDate)           { this.expiryDate = expiryDate; }
    public void setCostPrice(double costPrice)             { this.costPrice = costPrice; }
    public void setSellingPrice(double sellingPrice) {
        this.sellingPrice = sellingPrice;
        this.price = sellingPrice; // keep in sync
    }
    public void setProductNameLowercase(String v)          { this.productNameLowercase = v; }
    public void setBarcodeLowercase(String v)              { this.barcodeLowercase = v; }
    public void setDeleted(boolean deleted)                { isDeleted = deleted; }
    public void setCreatedBy(String createdBy)             { this.createdBy = createdBy; }
    public void setUpdatedBy(String updatedBy)             { this.updatedBy = updatedBy; }
    public void setCreatedAt(long createdAt)               { this.createdAt = createdAt; }
    public void setUpdatedAt(long updatedAt)               { this.updatedAt = updatedAt; }
}
