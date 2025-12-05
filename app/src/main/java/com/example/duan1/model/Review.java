package com.example.duan1.model;

import java.io.Serializable;
import java.util.Date;

public class Review implements Serializable {
    private String reviewId;
    private String productId;
    private String userId;
    private String userName; // Tên người đánh giá
    private double rating; // 👈 ĐÃ SỬA: Thay đổi từ int sang double để cho phép điểm lẻ (ví dụ: 4.5)
    private String content; // Nội dung đánh giá
    private Date date; // Ngày đánh giá

    // Constructor mặc định (cần thiết cho Firebase/Gson)
    public Review() {
    }

    public Review(String reviewId, String productId, String userId, String userName, double rating, String content, Date date) {
        this.reviewId = reviewId;
        this.productId = productId;
        this.userId = userId;
        this.userName = userName;
        this.rating = rating; // Sử dụng double
        this.content = content;
        this.date = date;
    }

    // Getters and Setters

    public String getReviewId() {
        return reviewId;
    }

    public void setReviewId(String reviewId) {
        this.reviewId = reviewId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public double getRating() { // 👈 SỬA: Getter trả về double
        return rating;
    }

    public void setRating(double rating) { // 👈 SỬA: Setter nhận double
        this.rating = rating;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }
}