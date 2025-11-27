package com.example.duan1.model;

import java.io.Serializable;

public class OrderItem implements Serializable {
    private String productId;
    private String productName;
    private String volume;
    private double unitPrice;
    private int quantity;
    private int imageRes;
    private double totalPrice; // Lưu trữ tổng giá (để truy cập nhanh)

    // 🔹 Constructor rỗng
    public OrderItem() {}

    // ✅ Constructor tiện ích (Dùng khi thêm sản phẩm từ Product sang giỏ hàng)
    // Cần đảm bảo class Product có các getter tương ứng (getId, getName, getPrice, getImageResource)
    public OrderItem(Product product, int quantity, String volume, double totalPrice) {
        this.productId = product.getId();
        this.productName = product.getName();
        this.volume = volume;
        this.unitPrice = product.getPrice();
        this.quantity = quantity;
        this.imageRes = product.getImageResource();
        this.totalPrice = totalPrice;
    }

    // 🔹 Constructor đầy đủ
    public OrderItem(String productId, String productName, String volume,
                     double unitPrice, int quantity, int imageRes) {
        this.productId = productId;
        this.productName = productName;
        this.volume = volume;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.imageRes = imageRes;
        this.totalPrice = unitPrice * quantity;
    }

    // --- Getters & Setters ---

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

    public int getImageRes() { return imageRes; }
    public void setImageRes(int imageRes) { this.imageRes = imageRes; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    // --- Helper methods (Không cần @Override) ---

    // Tính tổng giá trị của mặt hàng này
    public double getTotal() {
        // Tốt nhất là tính lại để đảm bảo totalPrice luôn được cập nhật chính xác
        return this.unitPrice * this.quantity;
    }

    // Tăng số lượng
    public void increaseQuantity() {
        this.quantity++;
        // Cập nhật tổng giá sau khi thay đổi số lượng
        this.totalPrice = this.unitPrice * this.quantity;
    }

    // Giảm số lượng
    public void decreaseQuantity() {
        if (this.quantity > 1) {
            this.quantity--;
            // Cập nhật tổng giá sau khi thay đổi số lượng
            this.totalPrice = this.unitPrice * this.quantity;
        }
    }
}