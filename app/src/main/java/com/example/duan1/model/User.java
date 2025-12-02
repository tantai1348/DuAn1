package com.example.duan1.model;

import com.google.firebase.firestore.Exclude;
import java.io.Serializable;

public class User implements Serializable {
    private String id;       // ID document Firestore
    private String name;
    private String email;
    private String password; // Lưu ý: Chỉ lưu DB để quản lý, không can thiệp Auth
    private String phone;
    private String address;
    private String role;     // "customer" hoặc "admin"

    public User() { }

    // Constructor đầy đủ
    public User(String id, String name, String email, String password, String phone, String address, String role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.address = address;
        this.role = role;
    }

    // Getters & Setters
    @Exclude
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}