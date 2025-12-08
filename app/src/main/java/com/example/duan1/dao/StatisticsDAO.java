package com.example.duan1.dao;

import com.example.duan1.model.Invoice;
import com.example.duan1.model.InvoiceDetail;
import com.example.duan1.model.TopCustomer;
import com.example.duan1.model.TopProduct;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StatisticsDAO {
    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    public interface StatsCallback {
        void onSuccess(double totalRevenue, int totalOrders, List<TopProduct> topProducts, List<TopCustomer> topCustomers);
        void onFailure(Exception e);
    }

    public void getStatistics(StatsCallback callback) {
        // 1. Lấy tất cả hóa đơn ĐÃ THANH TOÁN
        db.collection("invoices")
                .whereEqualTo("status", "paid")
                .get()
                .addOnSuccessListener(invoiceSnapshots -> {
                    double tempTotalRev = 0; // Đổi tên biến tạm để tính toán
                    List<String> paidInvoiceIds = new ArrayList<>();
                    Map<String, TopCustomer> customerMap = new HashMap<>();

                    // --- TÍNH DOANH THU & TOP KHÁCH HÀNG ---
                    for (DocumentSnapshot doc : invoiceSnapshots) {
                        Invoice inv = doc.toObject(Invoice.class);
                        if (inv != null) {
                            paidInvoiceIds.add(doc.getId());
                            tempTotalRev += inv.getTotalAmount(); // Cộng dồn vào biến tạm

                            String cusId = inv.getCustomerId();
                            String cusName = inv.getCustomerName();

                            if (customerMap.containsKey(cusId)) {
                                TopCustomer existing = customerMap.get(cusId);
                                customerMap.put(cusId, new TopCustomer(cusId, cusName, existing.getEmail(), existing.getTotalSpent() + inv.getTotalAmount()));
                            } else {
                                customerMap.put(cusId, new TopCustomer(cusId, cusName, "", inv.getTotalAmount()));
                            }
                        }
                    }

                    // Sắp xếp Top Customer
                    List<TopCustomer> tempListCustomers = new ArrayList<>(customerMap.values());
                    Collections.sort(tempListCustomers, (o1, o2) -> Double.compare(o2.getTotalSpent(), o1.getTotalSpent()));
                    if (tempListCustomers.size() > 5) {
                        tempListCustomers = tempListCustomers.subList(0, 5);
                    }

                    // --- QUAN TRỌNG: TẠO BIẾN FINAL ĐỂ DÙNG TRONG LAMBDA BÊN DƯỚI ---
                    // Các biến này sẽ không bị thay đổi nữa, nên Java chấp nhận
                    double finalTotalRev = tempTotalRev;
                    List<TopCustomer> finalTopCustomers = tempListCustomers;

                    // --- TÍNH TOP SẢN PHẨM ---
                    if (paidInvoiceIds.isEmpty()) {
                        callback.onSuccess(0, 0, new ArrayList<>(), new ArrayList<>());
                        return;
                    }

                    db.collection("invoiceDetails").get().addOnSuccessListener(detailSnapshots -> {
                        Map<String, TopProduct> productMap = new HashMap<>();

                        for (DocumentSnapshot doc : detailSnapshots) {
                            InvoiceDetail detail = doc.toObject(InvoiceDetail.class);
                            String detailInvoiceId = doc.getString("invoiceId");

                            if (detailInvoiceId != null && paidInvoiceIds.contains(detailInvoiceId)) {
                                String pId = detail.getProductId();
                                String pName = detail.getProductName();
                                int qty = detail.getQuantity();

                                if (productMap.containsKey(pId)) {
                                    TopProduct tp = productMap.get(pId);
                                    tp.setSoldQuantity(tp.getSoldQuantity() + qty);
                                } else {
                                    productMap.put(pId, new TopProduct(pId, pName, qty));
                                }
                            }
                        }

                        List<TopProduct> topProducts = new ArrayList<>(productMap.values());
                        Collections.sort(topProducts, (o1, o2) -> Integer.compare(o2.getSoldQuantity(), o1.getSoldQuantity()));
                        if (topProducts.size() > 5) topProducts = topProducts.subList(0, 5);

                        // SỬ DỤNG CÁC BIẾN FINAL ĐÃ TẠO Ở TRÊN
                        callback.onSuccess(finalTotalRev, paidInvoiceIds.size(), topProducts, finalTopCustomers);

                    }).addOnFailureListener(callback::onFailure);

                })
                .addOnFailureListener(callback::onFailure);
    }
}