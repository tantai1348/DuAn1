package com.example.duan1.dao;

import com.example.duan1.model.User;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    // 1. Lấy danh sách khách hàng (Role = "customer")
    public void getAllCustomers(FirestoreCallback<List<User>> callback) {
        db.collection("user")
                .whereEqualTo("role", "customer")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<User> list = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        User user = doc.toObject(User.class);
                        if (user != null) {
                            user.setId(doc.getId());
                            list.add(user);
                        }
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onFailure);
    }

    // 2. Thêm mới User vào Firestore
    public void addNewCustomer(User user, FirestoreCallback<Void> callback) {
        String newId = db.collection("user").document().getId();
        user.setId(newId); // Tự động sinh ID

        db.collection("user").document(newId)
                .set(user)
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    // 3. Cập nhật thông tin User
    public void updateUser(User user, FirestoreCallback<Void> callback) {
        db.collection("user").document(user.getId())
                .update(
                        "name", user.getName(),
                        "phone", user.getPhone(),
                        "address", user.getAddress()
                        // Không update Email/Password ở đây để tránh lỗi Auth
                )
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    // 4. Xóa User khỏi Firestore
    public void deleteUser(String uid, FirestoreCallback<Void> callback) {
        db.collection("user").document(uid)
                .delete()
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }
}