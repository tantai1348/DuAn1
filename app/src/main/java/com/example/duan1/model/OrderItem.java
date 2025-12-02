package com.example.duan1.model;

import java.io.Serializable;

public class OrderItem implements Serializable {

    private Product product;

    private String productId;
    private String productName;
    private String volume;
    private double unitPrice;
    private int quantity;
    private String imageUrl;
    private double totalPrice;

    /**
     * ✅ BẮT BUỘC: Constructor không tham số cho Gson (Deserialization)
     */
    public OrderItem() {
        // Constructor rỗng (No-argument constructor)
    }

    /**
     * ✅ Constructor Chính: Dùng để khởi tạo OrderItem từ Product và số lượng.
     * @param product Đối tượng Product hoàn chỉnh.
     * @param quantity Số lượng sản phẩm.
     * @param volume Thể tích/Kích thước đã chọn (Dùng "N/A" nếu Product không có volume).
     * @param totalPrice Tổng giá ban đầu (unitPrice * quantity).
     */
    public OrderItem(Product product, int quantity, String volume, double totalPrice) {
        // 1. Lưu trữ đối tượng Product
        this.product = product;

        // 2. Lưu trữ các thuộc tính riêng lẻ (Dễ truy cập và an toàn hơn cho Serialization)
        this.productId = product.getId();
        this.productName = product.getProductName();
        this.volume = volume; // Sử dụng volume đã được truyền vào
        this.unitPrice = product.getPrice();
        this.quantity = quantity;
        this.imageUrl = product.getImageUrl();
        this.totalPrice = totalPrice;
    }

    /**
     * Phương thức cập nhật totalPrice khi quantity thay đổi.
     */
    private void updatePrice() {
        this.totalPrice = this.unitPrice * this.quantity;
    }

    // --- Getters & Setters ---

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getVolume() { return volume; }
    public void setVolume(String volume) { this.volume = volume; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        updatePrice(); // Cập nhật tổng tiền ngay khi số lượng thay đổi
    }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public double getTotal() {
        return this.totalPrice;
    }

    public void increaseQuantity() {
        this.quantity++;
        updatePrice();
    }

    public void decreaseQuantity() {
        if (this.quantity > 1) {
            this.quantity--;
            updatePrice();
        }
    }
}