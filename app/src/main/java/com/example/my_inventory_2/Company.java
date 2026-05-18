package com.example.my_inventory_2;

public class Company {
    private String companyId;
    private String companyName;
    private String companyCode;
    private String createdBy; // uid
    private long createdAt;
    private String logoUrl;

    public Company() {}

    public Company(String companyId, String companyName, String companyCode, String createdBy, long createdAt, String logoUrl) {
        this.companyId = companyId;
        this.companyName = companyName;
        this.companyCode = companyCode;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.logoUrl = logoUrl;
    }

    public String getCompanyId() { return companyId; }
    public void setCompanyId(String companyId) { this.companyId = companyId; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getCompanyCode() { return companyCode; }
    public void setCompanyCode(String companyCode) { this.companyCode = companyCode; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public String getLogoUrl() { return logoUrl; }
    public void setLogoUrl(String logoUrl) { this.logoUrl = logoUrl; }
}
