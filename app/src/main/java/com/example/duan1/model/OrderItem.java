package com.example.duan1.model;

import java.io.Serializable;

public class OrderItem implements Serializable {
    private String productId;
    private String productName;
    private String volume;     // Kích thước (Size)
    private double unitPrice;  // Giá đơn vị
    private int quantity;      // Số lượng
    private String imageUrl;
    private double totalPrice; // Tổng tiền = unitPrice * quantity

    public OrderItem() {}

    // Constructor dùng khi thêm vào giỏ
    public OrderItem(Product product, int quantity, String volume) {
        this.productId = product.getId();
        this.productName = product.getProductName();
        this.volume = volume;
        this.unitPrice = product.getPrice();
        this.quantity = quantity;
        this.imageUrl = product.getImageUrl();
        this.totalPrice = this.unitPrice * this.quantity;
    }

    // --- CÁC HÀM LOGIC TĂNG GIẢM ---

    public void setQuantity(int quantity) {
        this.quantity = quantity;
        this.totalPrice = this.unitPrice * this.quantity; // Tự động cập nhật tổng tiền
    }

    public void increaseQuantity() {
        this.quantity++;
        this.totalPrice = this.unitPrice * this.quantity;
    }

    public void decreaseQuantity() {
        if (this.quantity > 1) {
            this.quantity--;
            this.totalPrice = this.unitPrice * this.quantity;
        }
    }

    // --- GETTERS & SETTERS CƠ BẢN ---
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getVolume() { return volume; }
    public void setVolume(String volume) { this.volume = volume; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public int getQuantity() { return quantity; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    // Hàm tiện ích để tính tổng tiền (dự phòng)
    public double getTotal() { return this.unitPrice * this.quantity; }
}