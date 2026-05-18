package com.example.my_inventory_2;

public class StockLog {
    private String id;
    private String productId;
    private String productName;
    private String movementType;   // IN | OUT | SALE | RETURN | DAMAGE
    private String note;
    private String userId;
    private String performedByName;
    private String companyId;
    private int    quantity;
    private int    previousQuantity;
    private int    newQuantity;
    private long   timestamp;

    public StockLog() {}

    public StockLog(String id, String productId, String productName,
                    String movementType, int quantity,
                    int previousQty, int newQty,
                    String note, long timestamp,
                    String userId, String performedByName, String companyId) {
        this.id               = id;
        this.productId        = productId;
        this.productName      = productName;
        this.movementType     = movementType;
        this.quantity         = quantity;
        this.previousQuantity = previousQty;
        this.newQuantity      = newQty;
        this.note             = note;
        this.timestamp        = timestamp;
        this.userId           = userId;
        this.performedByName  = performedByName;
        this.companyId        = companyId;
    }

    // ── Getters ───────────────────────────────────────────────────────────
    public String getId()               { return id; }
    public String getProductId()        { return productId; }
    public String getProductName()      { return productName; }
    /** Legacy alias — returns movementType. */
    public String getType()             { return movementType; }
    public String getMovementType()     { return movementType; }
    public String getNote()             { return note; }
    public String getUserId()           { return userId; }
    public String getPerformedByName()  { return performedByName; }
    public String getCompanyId()        { return companyId; }
    public int    getQuantity()         { return quantity; }
    public int    getPreviousQuantity() { return previousQuantity; }
    public int    getNewQuantity()      { return newQuantity; }
    public long   getTimestamp()        { return timestamp; }

    // ── Setters ───────────────────────────────────────────────────────────
    public void setId(String id)                         { this.id = id; }
    public void setProductId(String v)                   { this.productId = v; }
    public void setProductName(String v)                 { this.productName = v; }
    public void setType(String type)                     { this.movementType = type; }
    public void setMovementType(String movementType)     { this.movementType = movementType; }
    public void setNote(String note)                     { this.note = note; }
    public void setUserId(String userId)                 { this.userId = userId; }
    public void setPerformedByName(String performedByName) { this.performedByName = performedByName; }
    public void setCompanyId(String companyId)           { this.companyId = companyId; }
    public void setQuantity(int q)                       { this.quantity = q; }
    public void setPreviousQuantity(int q)               { this.previousQuantity = q; }
    public void setNewQuantity(int q)                    { this.newQuantity = q; }
    public void setTimestamp(long t)                     { this.timestamp = t; }
}
