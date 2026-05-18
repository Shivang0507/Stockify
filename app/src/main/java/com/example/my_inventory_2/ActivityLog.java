package com.example.my_inventory_2;

public class ActivityLog {
    private String id;
    private String action;
    private String productId;
    private String productName;
    private String details;
    private String userId;
    private String performedByName;
    private String targetType;   // "product" | "sale" | "member" | "category" | "supplier"
    private String companyId;
    private long   timestamp;

    public static final String ACTION_PRODUCT_ADDED   = "PRODUCT_ADDED";
    public static final String ACTION_PRODUCT_UPDATED = "PRODUCT_UPDATED";
    public static final String ACTION_PRODUCT_DELETED = "PRODUCT_DELETED";
    public static final String ACTION_STOCK_IN        = "STOCK_IN";
    public static final String ACTION_STOCK_OUT       = "STOCK_OUT";
    public static final String ACTION_SALE            = "SALE";
    public static final String ACTION_RETURN          = "RETURN";
    public static final String ACTION_DAMAGE          = "DAMAGE";
    public static final String ACTION_MEMBER_ADDED    = "MEMBER_ADDED";
    public static final String ACTION_MEMBER_REMOVED  = "MEMBER_REMOVED";

    public ActivityLog() {}

    public ActivityLog(String id, String action,
                       String productId, String productName,
                       String details, long timestamp,
                       String userId, String performedByName,
                       String targetType, String companyId) {
        this.id              = id;
        this.action          = action;
        this.productId       = productId;
        this.productName     = productName;
        this.details         = details;
        this.timestamp       = timestamp;
        this.userId          = userId;
        this.performedByName = performedByName;
        this.targetType      = targetType;
        this.companyId       = companyId;
    }

    // ── Getters ────────────────────────────────────────────────────
    public String getId()              { return id; }
    public String getAction()          { return action; }
    public String getProductId()       { return productId; }
    public String getProductName()     { return productName; }
    public String getDetails()         { return details; }
    public String getUserId()          { return userId; }
    public String getPerformedByName() { return performedByName; }
    public String getTargetType()      { return targetType; }
    public String getCompanyId()       { return companyId; }
    public long   getTimestamp()       { return timestamp; }

    // ── Setters ────────────────────────────────────────────────────
    public void setId(String id)                         { this.id = id; }
    public void setAction(String action)                 { this.action = action; }
    public void setProductId(String v)                   { this.productId = v; }
    public void setProductName(String v)                 { this.productName = v; }
    public void setDetails(String details)               { this.details = details; }
    public void setUserId(String userId)                 { this.userId = userId; }
    public void setPerformedByName(String v)             { this.performedByName = v; }
    public void setTargetType(String targetType)         { this.targetType = targetType; }
    public void setCompanyId(String companyId)           { this.companyId = companyId; }
    public void setTimestamp(long timestamp)             { this.timestamp = timestamp; }
}
