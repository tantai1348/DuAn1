package com.example.duan1.dao;

import com.example.duan1.model.Category;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final String COLLECTION = "categories";

    // 1. Lấy tất cả danh mục
    public void getAllCategories(FirestoreCallback<List<Category>> callback) {
        db.collection(COLLECTION).get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Category> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Category category = doc.toObject(Category.class);
                        category.setId(doc.getId());
                        list.add(category);
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onFailure);
    }

    // 2. Thêm hoặc cập nhật
    public void insertOrUpdate(Category category, FirestoreCallback<Void> callback) {
        String id = (category.getId() == null) ? db.collection(COLLECTION).document().getId() : category.getId();
        category.setId(id);

        db.collection(COLLECTION).document(id).set(category)
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    // 3. Xóa
    public void deleteCategory(String id, FirestoreCallback<Void> callback) {
        db.collection(COLLECTION).document(id).delete()
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }
}