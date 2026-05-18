package com.example.my_inventory_2;

public class Supplier {
    private String id, name, phone, email, address;
    private long createdAt;

    public Supplier() {}
    public Supplier(String id, String name, String phone, String email, String address, long createdAt) {
        this.id = id; this.name = name; this.phone = phone;
        this.email = email; this.address = address; this.createdAt = createdAt;
    }

    public String getId()        { return id; }
    public String getName()      { return name; }
    public String getPhone()     { return phone; }
    public String getEmail()     { return email; }
    public String getAddress()   { return address; }
    public long   getCreatedAt() { return createdAt; }
    public void   setId(String id)           { this.id = id; }
    public void   setName(String name)       { this.name = name; }
    public void   setPhone(String phone)     { this.phone = phone; }
    public void   setEmail(String email)     { this.email = email; }
    public void   setAddress(String address) { this.address = address; }
    public void   setCreatedAt(long t)       { this.createdAt = t; }
}
