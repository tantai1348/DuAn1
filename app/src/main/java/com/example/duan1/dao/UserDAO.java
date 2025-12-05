package com.example.duan1.dao;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.Map;

public class UserDAO {
    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    // Lấy thông tin user để kiểm tra Role
    public void getUserRole(String uid, FirestoreCallback<String> callback) {
        db.collection("user").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String role = doc.getString("role");
                        callback.onSuccess(role);
                    } else {
                        callback.onFailure(new Exception("User not found"));
                    }
                })
                .addOnFailureListener(callback::onFailure);
    }

    // Lưu user mới khi đăng ký
    public void registerUser(String uid, Map<String, Object> userData, FirestoreCallback<Void> callback) {
        db.collection("user").document(uid).set(userData)
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }
}