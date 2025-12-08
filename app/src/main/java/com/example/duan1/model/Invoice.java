package com.example.duan1.model;

import com.google.firebase.firestore.ServerTimestamp;

import java.io.Serializable;
import java.util.Date;

public class Invoice implements Serializable {
    private String id;
    private String customerId; // ID người mua
    private String customerName; // Lưu thêm tên/email để dễ quản lý
    private double totalAmount; // Tổng tiền
    private String status;      // Trạng thái: "pending" (chờ xử lý), "paid" (đã thanh toán)
    private Date createdDate;   // Ngày tạo

    // Constructor rỗng (Bắt buộc cho Firebase)
    public Invoice() {
    }

    public Invoice(String id, String customerId, String customerName, double totalAmount, String status) {
        this.id = id;
        this.customerId = customerId;
        this.customerName = customerName;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    // Getters và Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @ServerTimestamp // Tự động lấy giờ server Firebase
    public Date getCreatedDate() { return createdDate; }
    public void setCreatedDate(Date createdDate) { this.createdDate = createdDate; }
}