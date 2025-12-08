package com.example.duan1.model;

public class TopCustomer {
    private String id;
    private String name;
    private String email;
    private double totalSpent; // Tổng tiền đã chi tiêu

    public TopCustomer(String id, String name, String email, double totalSpent) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.totalSpent = totalSpent;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public double getTotalSpent() { return totalSpent; }
}