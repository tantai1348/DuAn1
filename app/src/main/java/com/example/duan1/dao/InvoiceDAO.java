package com.example.duan1.dao;

import com.example.duan1.model.Invoice;
import com.example.duan1.model.InvoiceDetail;
import com.example.duan1.model.OrderItem;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InvoiceDAO {
    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    // Hàm tạo hóa đơn + chi tiết hóa đơn
    public void createInvoice(Invoice invoice, List<OrderItem> cartList, FirestoreCallback<Void> callback) {
        // Sử dụng WriteBatch để đảm bảo dữ liệu toàn vẹn (Lưu tất cả hoặc không lưu gì cả)
        WriteBatch batch = db.batch();

        // 1. Tạo ID và lưu thông tin Hóa đơn (Invoices)
        String invoiceId = db.collection("invoices").document().getId();
        invoice.setId(invoiceId);
        // Lưu document vào batch
        batch.set(db.collection("invoices").document(invoiceId), invoice);

        // 2. Lưu từng sản phẩm vào Chi tiết hóa đơn (InvoiceDetails)
        for (OrderItem item : cartList) {
            String detailId = db.collection("invoiceDetails").document().getId();

            // Tạo map dữ liệu khớp với ảnh Firebase detail01 bạn gửi
            Map<String, Object> detailData = new HashMap<>();
            detailData.put("invoiceId", invoiceId); // Để biết chi tiết này thuộc hóa đơn nào
            detailData.put("productId", item.getProductId());
            detailData.put("productName", item.getProductName()); // Lưu thêm tên để tiện hiển thị
            detailData.put("quantity", item.getQuantity());
            detailData.put("unitPrice", item.getUnitPrice());
            detailData.put("totalPrice", item.getTotalPrice());
            detailData.put("volume", item.getVolume()); // Lưu size

            // Lưu document chi tiết vào batch
            batch.set(db.collection("invoiceDetails").document(detailId), detailData);
        }

        // 3. Thực thi Batch (Gửi lên Firebase)
        batch.commit()
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onFailure(e));
    }
    public void getAllInvoices(FirestoreCallback<List<Invoice>> callback) {
        db.collection("invoices")
                .orderBy("createdDate", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Invoice> list = new ArrayList<>();
                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {
                        Invoice invoice = doc.toObject(Invoice.class);
                        if (invoice != null) {
                            invoice.setId(doc.getId());
                            list.add(invoice);
                        }
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onFailure(e));
    }

    // 2. Cập nhật trạng thái đơn hàng
    public void updateInvoiceStatus(String invoiceId, String newStatus, FirestoreCallback<Void> callback) {
        db.collection("invoices").document(invoiceId)
                .update("status", newStatus)
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onFailure(e));
    }
    // 3. Lấy chi tiết sản phẩm của một hóa đơn
    public void getInvoiceDetails(String invoiceId, FirestoreCallback<List<InvoiceDetail>> callback) {
        db.collection("invoiceDetails")
                .whereEqualTo("invoiceId", invoiceId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<InvoiceDetail> list = new ArrayList<>();
                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {
                        InvoiceDetail detail = doc.toObject(InvoiceDetail.class);
                        list.add(detail);
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onFailure(e));
    }
    // 4. Lấy danh sách hóa đơn của một khách hàng cụ thể
    public void getInvoicesByCustomer(String customerId, FirestoreCallback<List<Invoice>> callback) {
        db.collection("invoices")
                .whereEqualTo("customerId", customerId)
                // Sắp xếp ngày mới nhất lên đầu
                .orderBy("createdDate", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Invoice> list = new ArrayList<>();
                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {
                        Invoice invoice = doc.toObject(Invoice.class);
                        if (invoice != null) {
                            invoice.setId(doc.getId());
                            list.add(invoice);
                        }
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onFailure(e));
    }
}