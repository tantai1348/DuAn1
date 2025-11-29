package com.example.duan1.dao;

import com.example.duan1.model.Product;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    private final FirebaseFirestore db;
    private final String COLLECTION_NAME = "products";

    public ProductDAO() {
        db = FirebaseFirestore.getInstance();
    }

    // 1. Lấy toàn bộ sản phẩm
    public void getAllProducts(FirestoreCallback<List<Product>> callback) {
        db.collection(COLLECTION_NAME)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Product> list = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Product product = doc.toObject(Product.class);
                        if (product != null) {
                            // QUAN TRỌNG: Lấy ID từ document gán vào model để sau này Sửa/Xóa được
                            product.setId(doc.getId());
                            list.add(product);
                        }
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onFailure);
    }

    // 2. Xóa sản phẩm
    public void deleteProduct(String productId, FirestoreCallback<Void> callback) {
        db.collection(COLLECTION_NAME).document(productId)
                .delete()
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    // 3. Thêm mới HOẶC Cập nhật sản phẩm
    public void insertOrUpdateProduct(Product product, FirestoreCallback<Void> callback) {
        // Logic: Nếu sản phẩm chưa có ID -> Là thêm mới -> Tự tạo ID
        // Nếu đã có ID -> Là cập nhật -> Giữ nguyên ID
        String docId = (product.getId() == null || product.getId().isEmpty())
                ? db.collection(COLLECTION_NAME).document().getId()
                : product.getId();

        product.setId(docId); // Set ID vào model để đảm bảo đồng bộ

        db.collection(COLLECTION_NAME).document(docId)
                .set(product) // Lệnh .set() sẽ tự động ghi đè nếu ID đã tồn tại
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }
}