package com.example.duan1.model;

import com.google.firebase.firestore.Exclude;
import java.io.Serializable;
import java.util.List;

public class Product implements Serializable {
    private String id;
    private String productName;
    private double price;
    private int quantity;
    private String description;
    private String brand;
    private String imageUrl;

    // --- LOGIC ĐÁNH GIÁ ---
    private double rating = 0.0; // Điểm đánh giá trung bình (Ví dụ: 4.5)
    private int reviewCount = 0; // Số lượng đánh giá đã nhận

    // --- CÁC TRƯỜNG BỔ SUNG ---
    private String categoryId;
    private String supplierId;
    private String origin;
    private List<String> availableSizes;

    // 1. Constructor rỗng (BẮT BUỘC cho Firebase)
    public Product() { }

    // 2. Constructor đầy đủ (Đã cập nhật)
    public Product(String id, String productName, double price, int quantity, String description, String brand, String imageUrl,
                   double rating, int reviewCount, String categoryId, String supplierId, String origin, List<String> availableSizes) {
        this.id = id;
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
        this.description = description;
        this.brand = brand;
        this.imageUrl = imageUrl;
        this.rating = rating;
        this.reviewCount = reviewCount;
        this.categoryId = categoryId;
        this.supplierId = supplierId;
        this.origin = origin;
        this.availableSizes = availableSizes;
    }

    // --- Getters & Setters ---

    @Exclude
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    // Getters & Setters cho ĐÁNH GIÁ
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }

    public List<String> getAvailableSizes() { return availableSizes; }
    public void setAvailableSizes(List<String> availableSizes) { this.availableSizes = availableSizes; }

    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }

    public String getSupplierId() { return supplierId; }
    public void setSupplierId(String supplierId) { this.supplierId = supplierId; }

    // --- LOGIC ĐÁNH GIÁ (CÁCH TÍNH TOÁN CHÍNH XÁC) ---

    /**
     * Cập nhật điểm đánh giá trung bình sau khi nhận được đánh giá mới.
     * @param newRating Điểm đánh giá mới (double, ví dụ: 4.5).
     */
    public void addReview(double newRating) { // ✅ SỬA: Nhận double
        // Tính tổng điểm tích lũy hiện tại: Điểm TB * Số lượng đánh giá
        double currentTotalScore = this.rating * this.reviewCount;

        // Tăng số lượng đánh giá
        this.reviewCount++;

        // Tính tổng điểm mới (Tổng cũ + Điểm mới)
        double newTotalScore = currentTotalScore + newRating; // ✅ Tính toán với double

        // Tính rating trung bình mới và gán lại
        if (this.reviewCount > 0) {
            this.rating = newTotalScore / this.reviewCount;
        }
    }

    // --- Phương thức giả định cho ReviewFragment ---

    @Exclude
    public int getImageResource() {
        return com.example.duan1.R.drawable.nuochoa_nu;
    }
}