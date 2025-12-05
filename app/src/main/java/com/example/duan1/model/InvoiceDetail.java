package com.example.duan1.model;

import java.io.Serializable;

public class InvoiceDetail implements Serializable {
    private String detailId;    // PK: MaCTHD
    private String invoiceId;   // FK1: MaHD
    private String productId;   // FK2: MaSP
    private int quantity;       // SoLuong
    private double unitPrice;   // DonGia (Giá tại thời điểm mua)

    // Constructor mặc định (Cần thiết cho Firebase/Deserialization)
    public InvoiceDetail() {
    }

    public InvoiceDetail(String detailId, String invoiceId, String productId, int quantity, double unitPrice) {
        this.detailId = detailId;
        this.invoiceId = invoiceId;
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    // --- Getters and Setters ---
    public String getDetailId() {
        return detailId;
    }

    public void setDetailId(String detailId) {
        this.detailId = detailId;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(String invoiceId) {
        this.invoiceId = invoiceId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    // Phương thức tiện ích tính tổng tiền cho dòng chi tiết này
    public double calculateSubtotal() {
        return (double) quantity * unitPrice;
    }
}