package com.example.duan1.model;

import java.io.Serializable;
import java.util.Date;

public class Invoice implements Serializable {
    private String invoiceId;   // PK: MaHD
    private String customerId;  // FK1: MaKH
    private String employeeId;  // FK2: MaNV (Người lập)
    private Date invoiceDate;   // NgayLap
    private String status;      // TrangThai
    private double totalAmount; // TongTien

    // Constructor mặc định (Cần thiết cho Firebase/Deserialization)
    public Invoice() {
    }

    public Invoice(String invoiceId, String customerId, String employeeId, Date invoiceDate, String status, double totalAmount) {
        this.invoiceId = invoiceId;
        this.customerId = customerId;
        this.employeeId = employeeId;
        this.invoiceDate = invoiceDate;
        this.status = status;
        this.totalAmount = totalAmount;
    }

    // --- Getters and Setters ---
    public String getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(String invoiceId) {
        this.invoiceId = invoiceId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public Date getInvoiceDate() {
        return invoiceDate;
    }

    public void setInvoiceDate(Date invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
}