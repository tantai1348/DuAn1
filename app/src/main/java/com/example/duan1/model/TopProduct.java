package com.example.duan1.model;

public class TopProduct {
    private String id;
    private String name;
    private int soldQuantity;
    private String imageUrl; // Dùng để hiển thị ảnh

    public TopProduct(String id, String name, int soldQuantity) {
        this.id = id;
        this.name = name;
        this.soldQuantity = soldQuantity;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getSoldQuantity() { return soldQuantity; }
    public void setSoldQuantity(int soldQuantity) { this.soldQuantity = soldQuantity; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}