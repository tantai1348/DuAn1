package com.example.duan1.model;

import com.google.firebase.firestore.Exclude;
import java.io.Serializable;
import java.util.List;

public class Product implements Serializable {
    private String id;
    private String productName; // Khớp Firebase
    private double price;
    private int quantity;       // Khớp Firebase
    private String description;
    private String brand;
    private String imageUrl;    // Lưu link ảnh thay vì int resource


    // Các trường bổ sung nếu cần (để tránh lỗi khi convert)
    private String categoryId;
    private String supplierId;
    private List<String> availableSizes; // Giữ lại để dùng cho logic chọn size

    // 1. Constructor rỗng (BẮT BUỘC cho Firebase)
    public Product() { }

    // 2. Constructor đầy đủ
    public Product(String id, String productName, double price, int quantity, String description, String brand, String imageUrl, List<String> availableSizes) {
        this.id = id;
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
        this.description = description;
        this.brand = brand;
        this.imageUrl = imageUrl;
        this.availableSizes = availableSizes;
    }

    // --- Getters & Setters ---
    @Exclude
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getProductName() { return productName; } // Tên mới
    public void setProductName(String productName) { this.productName = productName; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public List<String> getAvailableSizes() { return availableSizes; }
    public void setAvailableSizes(List<String> availableSizes) { this.availableSizes = availableSizes; }
    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }

    public String getSupplierId() { return supplierId; }
    public void setSupplierId(String supplierId) { this.supplierId = supplierId; }
}