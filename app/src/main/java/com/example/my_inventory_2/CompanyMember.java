package com.example.my_inventory_2;

public class CompanyMember {
    private String uid;
    private String role; // "admin", "staff", "viewer"
    private String status; // "active", "banned"
    private long joinedAt;

    public CompanyMember() {}

    public CompanyMember(String uid, String role, String status, long joinedAt) {
        this.uid = uid;
        this.role = role;
        this.status = status;
        this.joinedAt = joinedAt;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getJoinedAt() { return joinedAt; }
    public void setJoinedAt(long joinedAt) { this.joinedAt = joinedAt; }
}
