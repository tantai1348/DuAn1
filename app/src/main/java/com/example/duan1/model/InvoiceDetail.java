package com.example.duan1.model;

public class InvoiceDetail {
    private String productId;
    private String productName;
    private String volume; // Size
    private int quantity;
    private double unitPrice;
    private double totalPrice;

    public InvoiceDetail() { }

    // Getters & Setters
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getVolume() { return volume; }
    public void setVolume(String volume) { this.volume = volume; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
}