package com.example.duan1.model;

import com.google.firebase.firestore.PropertyName;
import com.google.firebase.firestore.ServerTimestamp;
import java.io.Serializable;
import java.util.Date;

public class ProductReview implements Serializable {
    private String id;
    private String productId;
    private String userId;
    private String userName;
    private double rating;
    private String reviewText; // Đổi tên biến cho khớp logic (hoặc dùng annotation)
    private Date timestamp;

    public ProductReview() {}

    public ProductReview(String productId, String userId, String userName, double rating, String reviewText) {
        this.productId = productId;
        this.userId = userId;
        this.userName = userName;
        this.rating = rating;
        this.reviewText = reviewText;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    // Ánh xạ trường 'reviewText' trong Firestore
    @PropertyName("reviewText")
    public String getReviewText() { return reviewText; }

    @PropertyName("reviewText")
    public void setReviewText(String reviewText) { this.reviewText = reviewText; }

    @ServerTimestamp
    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }
}