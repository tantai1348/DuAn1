package com.example.duan1.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.duan1.Adapter.OrderHistoryAdapter;
import com.example.duan1.R;
import com.example.duan1.dao.FirestoreCallback;
import com.example.duan1.dao.InvoiceDAO;
import com.example.duan1.model.Invoice;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class OrderHistoryActivity extends AppCompatActivity {

    private RecyclerView rcvOrderHistory;
    private OrderHistoryAdapter adapter;
    private List<Invoice> list;
    private InvoiceDAO invoiceDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history); // Nhớ tạo layout này

        // Ánh xạ (Giả sử bạn dùng chung header giống Admin)
        rcvOrderHistory = findViewById(R.id.rcvOrderHistory);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Setup
        invoiceDAO = new InvoiceDAO();
        list = new ArrayList<>();

        adapter = new OrderHistoryAdapter(this, list, invoice -> {
            // Khi click vào đơn hàng -> Mở lại màn hình InvoiceDetailActivity (Tái sử dụng)
            Intent intent = new Intent(OrderHistoryActivity.this, InvoiceDetailActivity.class);
            intent.putExtra("INVOICE_DATA", (Serializable) invoice);
            startActivity(intent);
        });

        rcvOrderHistory.setLayoutManager(new LinearLayoutManager(this));
        rcvOrderHistory.setAdapter(adapter);

        loadData();
    }

    private void loadData() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        // Gọi hàm lấy theo CustomerId
        invoiceDAO.getInvoicesByCustomer(user.getUid(), new FirestoreCallback<List<Invoice>>() {
            @Override
            public void onSuccess(List<Invoice> result) {
                list.clear();
                list.addAll(result);
                adapter.notifyDataSetChanged();

                if (list.isEmpty()) {
                    Toast.makeText(OrderHistoryActivity.this, "Bạn chưa có đơn hàng nào", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(OrderHistoryActivity.this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}