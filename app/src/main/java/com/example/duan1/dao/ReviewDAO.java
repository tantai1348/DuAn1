package com.example.duan1.dao;

import com.example.duan1.model.ProductReview;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {
    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    // Thêm đánh giá
    public void addReview(ProductReview review, FirestoreCallback<Void> callback) {
        String id = db.collection("productReviews").document().getId();
        review.setId(id);

        db.collection("productReviews").document(id)
                .set(review)
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    // Lấy danh sách đánh giá theo ID sản phẩm
    public void getReviewsByProduct(String productId, FirestoreCallback<List<ProductReview>> callback) {
        db.collection("productReviews")
                .whereEqualTo("productId", productId)
                .orderBy("timestamp", Query.Direction.DESCENDING) // Mới nhất lên đầu
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<ProductReview> list = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        ProductReview review = doc.toObject(ProductReview.class);
                        if (review != null) {
                            review.setId(doc.getId());
                            list.add(review);
                        }
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onFailure);
    }
}