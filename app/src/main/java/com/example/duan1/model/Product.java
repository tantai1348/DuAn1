package com.example.duan1.model;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

// ----- GHI CHÚ QUAN TRỌNG VỀ FIREBASE -----
// 1. Để Firebase Firestore có thể tự động chuyển đổi dữ liệu,
//    bạn BẮT BUỘC phải thêm một constructor rỗng (không tham số):
//    public Product() {
//        // Cần cho Firebase
//    }
//
// 2. Firebase không lưu trữ ảnh (R.drawable.product_1).
//    Bạn sẽ cần đổi kiểu dữ liệu của 'imageResource' từ 'int' thành 'String'.
//    Trường 'String' này sẽ lưu URL của ảnh (sau khi bạn upload lên Firebase Storage).
//    private String imageUrl;
//    public String getImageUrl() { return imageUrl; }
//    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
//
// Mình đang giữ 'int imageResource' để code của bạn chạy được với dữ liệu local hiện tại.

// Implement 'Serializable' để có thể gửi cả đối tượng này qua Intent
public class Product implements Serializable {

    private String id; // ID duy nhất (rất quan trọng cho Firebase)
    private String name;
    private int imageResource; // Tạm thời dùng 'int' cho ảnh local
    private double price;
    private String description;
    private String brand;
    private String origin; // Xuất xứ
    private float rating;
    private int ratingCount;
    private List<String> availableSizes; // Danh sách các size
    private int backgroundColor; // Màu nền cho item ở trang chủ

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
    // (Firebase cũng yêu cầu getters public)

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

    public float getRating() {
        return rating;
    }

    public int getRatingCount() {
        return ratingCount;
    }

    public List<String> getAvailableSizes() {
        return availableSizes;
    }

    public int getBackgroundColor() {
        return backgroundColor;
    }
}