package com.example.my_inventory_2;

/** Represents a completed POS transaction (SALE, RETURN, or DAMAGE). */
public class Sale {
    private String saleId;
    private String invoiceNumber;
    private String productId;
    private String productName;
    private int    quantity;
    private double pricePerUnit;
    private double totalPrice;
    private double costPrice;
    private double profitAmount; // (pricePerUnit - costPrice) * quantity
    private String paymentMethod; // CASH | CARD | UPI
    private String actionType;    // SALE | RETURN | DAMAGE
    private String soldByUid;
    private String soldByName;
    private String companyId;
    private long   createdAt;

    public Sale() {}

    public Sale(String saleId, String invoiceNumber,
                String productId, String productName,
                int quantity, double pricePerUnit, double totalPrice,
                double costPrice, String paymentMethod, String actionType,
                String soldByUid, String soldByName,
                String companyId, long createdAt) {
        this.saleId        = saleId;
        this.invoiceNumber = invoiceNumber;
        this.productId     = productId;
        this.productName   = productName;
        this.quantity      = quantity;
        this.pricePerUnit  = pricePerUnit;
        this.totalPrice    = totalPrice;
        this.costPrice     = costPrice;
        this.profitAmount  = (pricePerUnit - costPrice) * quantity;
        this.paymentMethod = paymentMethod;
        this.actionType    = actionType;
        this.soldByUid     = soldByUid;
        this.soldByName    = soldByName;
        this.companyId     = companyId;
        this.createdAt     = createdAt;
    }

    // ── Getters ──────────────────────────────────────────────────
    public String getSaleId()        { return saleId; }
    public String getInvoiceNumber() { return invoiceNumber; }
    public String getProductId()     { return productId; }
    public String getProductName()   { return productName; }
    public int    getQuantity()      { return quantity; }
    public double getPricePerUnit()  { return pricePerUnit; }
    public double getTotalPrice()    { return totalPrice; }
    public double getCostPrice()     { return costPrice; }
    public double getProfitAmount()  { return profitAmount; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getActionType()    { return actionType; }
    public String getSoldByUid()     { return soldByUid; }
    public String getSoldByName()    { return soldByName; }
    public String getCompanyId()     { return companyId; }
    public long   getCreatedAt()     { return createdAt; }

    // ── Setters ──────────────────────────────────────────────────
    public void setSaleId(String saleId)               { this.saleId = saleId; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }
    public void setProductId(String productId)         { this.productId = productId; }
    public void setProductName(String productName)     { this.productName = productName; }
    public void setQuantity(int quantity)              { this.quantity = quantity; }
    public void setPricePerUnit(double pricePerUnit)   { this.pricePerUnit = pricePerUnit; }
    public void setTotalPrice(double totalPrice)       { this.totalPrice = totalPrice; }
    public void setCostPrice(double costPrice)         { this.costPrice = costPrice; }
    public void setProfitAmount(double profitAmount)   { this.profitAmount = profitAmount; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public void setActionType(String actionType)       { this.actionType = actionType; }
    public void setSoldByUid(String soldByUid)         { this.soldByUid = soldByUid; }
    public void setSoldByName(String soldByName)       { this.soldByName = soldByName; }
    public void setCompanyId(String companyId)         { this.companyId = companyId; }
    public void setCreatedAt(long createdAt)           { this.createdAt = createdAt; }
}
