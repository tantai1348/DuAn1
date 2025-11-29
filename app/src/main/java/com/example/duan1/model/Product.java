package com.example.duan1.model;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Locale; // Cần cho việc định dạng (hoặc cho các hàm phụ trợ)

// Implement 'Serializable' để có thể gửi cả đối tượng này qua Intent
public class Product implements Serializable {

    private String id; // ID duy nhất (rất quan trọng cho Firebase)
    private String name;
    private int imageResource; // Tạm thời dùng 'int' cho ảnh local
    private double price;
    private String description;
    private String brand;
    private String origin; // Xuất xứ

    // ✅ THUỘC TÍNH ĐÁNH GIÁ MỚI (đã đổi tên)
    private float rating; // Điểm trung bình (Average Rating)
    private int ratingCount; // Số lượng đánh giá

    private List<String> availableSizes; // Danh sách các size
    private int backgroundColor; // Màu nền cho item ở trang chủ

    // 1. ✅ CONSTRUCTOR RỖNG (BẮT BUỘC CHO FIREBASE)
    public Product() {
        // Cần cho Firebase Firestore để tự động chuyển đổi dữ liệu
    }

    // Constructor để tạo dữ liệu (hiện tại)
    public Product(String id, String name, int imageResource, double price,
                   String description, String brand, String origin,
                   float rating, int ratingCount, List<String> availableSizes,
                   int backgroundColor) {
        this.id = id;
        this.name = name;
        this.imageResource = imageResource;
        this.price = price;
        this.description = description;
        this.brand = brand;
        this.origin = origin;
        this.rating = rating;
        this.ratingCount = ratingCount;
        this.availableSizes = availableSizes;
        this.backgroundColor = backgroundColor;
    }

    // --- Getters cho tất cả các trường ---

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getImageResource() {
        return imageResource;
    }

    public double getPrice() {
        return price;
    }

    public String getDescription() {
        return description;
    }

    public String getBrand() {
        return brand;
    }

    public String getOrigin() {
        return origin;
    }

    // Đã có: public float getRating() { return rating; }
    public float getRating() {
        return rating;
    }

    // Đã có: public int getRatingCount() { return ratingCount; }
    public int getRatingCount() {
        return ratingCount;
    }

    public List<String> getAvailableSizes() {
        return availableSizes;
    }

    public int getBackgroundColor() {
        return backgroundColor;
    }

    // --- ✅ Setters cho tất cả các trường (BẮT BUỘC CHO FIREBASE) ---

    public void setId(String id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setImageResource(int imageResource) {
        this.imageResource = imageResource;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }

    // ✅ Setter cho Đánh giá (Rating và RatingCount)
    public void setRating(float rating) {
        this.rating = rating;
    }

    public void setRatingCount(int ratingCount) {
        this.ratingCount = ratingCount;
    }

    public void setAvailableSizes(List<String> availableSizes) {
        this.availableSizes = availableSizes;
    }

    public void setBackgroundColor(int backgroundColor) {
        this.backgroundColor = backgroundColor;
    }

    // --- ✅ LOGIC XỬ LÝ ĐÁNH GIÁ MỚI (Không xóa mà thêm mới) ---

    /**
     * Cập nhật điểm đánh giá trung bình và số lượng đánh giá khi có đánh giá mới.
     * @param newRating Điểm sao mới từ 1 đến 5.
     */
    public void addReview(int newRating) {
        // Tổng điểm hiện tại = Điểm trung bình * Số lượng đánh giá
        double currentTotalScore = this.rating * this.ratingCount;

        // Tổng điểm mới
        double newTotalScore = currentTotalScore + newRating;

        // Tăng số lượng đánh giá
        this.ratingCount++;

        // Tính lại điểm trung bình
        this.rating = (float) (newTotalScore / this.ratingCount);

        // Giới hạn điểm trung bình ở 5.0
        if (this.rating > 5.0f) {
            this.rating = 5.0f;
        }
    }
}