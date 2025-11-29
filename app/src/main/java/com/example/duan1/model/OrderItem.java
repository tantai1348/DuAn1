package com.example.duan1.model;

import java.io.Serializable;

public class OrderItem implements Serializable {
    private String productId;
    private String productName;
    private String volume;
    private double unitPrice;
    private int quantity;
    private String imageUrl; // Đổi từ int sang String
    private double totalPrice;

    public OrderItem() {}

    // Constructor dùng khi thêm vào giỏ
    public OrderItem(Product product, int quantity, String volume, double totalPrice) {
        this.productId = product.getId();
        //  SỬA: getName() -> getProductName()
        this.productName = product.getProductName();
        this.volume = volume;
        this.unitPrice = product.getPrice();
        this.quantity = quantity;
        //  SỬA: Lấy URL ảnh
        this.imageUrl = product.getImageUrl();
        this.totalPrice = totalPrice;
    }

    // Getters & Setters
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getVolume() { return volume; }
    public void setVolume(String volume) { this.volume = volume; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public double getTotal() { return this.unitPrice * this.quantity; }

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
}