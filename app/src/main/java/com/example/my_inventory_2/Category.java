package com.example.my_inventory_2;

public class Category {
    private String id, name;
    private long createdAt;

    public Category() {}
    public Category(String id, String name, long createdAt) {
        this.id = id; this.name = name; this.createdAt = createdAt;
    }

    public String getId()        { return id; }
    public String getName()      { return name; }
    public long   getCreatedAt() { return createdAt; }
    public void   setId(String id)          { this.id = id; }
    public void   setName(String name)      { this.name = name; }
    public void   setCreatedAt(long t)      { this.createdAt = t; }
}
