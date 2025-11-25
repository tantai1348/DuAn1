package com.example.duan1.model;

import java.io.Serializable;

public class OrderItem implements Serializable {
    private String productName;
    private String volume;
    private double unitPrice;
    private int quantity;
    private int imageRes;

    public OrderItem(String productName, String volume, double unitPrice, int quantity, int imageRes) {
        this.productName = productName;
        this.volume = volume;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.imageRes = imageRes;
    }

    public String getProductName() { return productName; }
    public String getVolume() { return volume; }
    public double getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public int getImageRes() { return imageRes; }
    public double getTotal() { return unitPrice * quantity; }
}
