package com.example.duan1.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.duan1.Adapter.InvoiceDetailAdapter;
import com.example.duan1.R;
import com.example.duan1.dao.FirestoreCallback;
import com.example.duan1.dao.InvoiceDAO;
import com.example.duan1.model.Invoice;
import com.example.duan1.model.InvoiceDetail;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class InvoiceDetailActivity extends AppCompatActivity {

    private TextView tvInvoiceId, tvDate, tvCustomer, tvStatus, tvTotalAmount;
    private RecyclerView rcvDetails;
    private Button btnUpdateStatus;
    private Invoice currentInvoice;
    private InvoiceDAO invoiceDAO;
    private List<InvoiceDetail> detailList = new ArrayList<>();
    private InvoiceDetailAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invoice_detail);

        // Nhận dữ liệu Invoice từ màn hình danh sách
        currentInvoice = (Invoice) getIntent().getSerializableExtra("INVOICE_DATA");
        if (currentInvoice == null) {
            finish(); return;
        }

        invoiceDAO = new InvoiceDAO();
        initUi();
        fillInfo();
        loadDetails();
    }

    private void initUi() {
        tvInvoiceId = findViewById(R.id.tvInvoiceId);
        tvDate = findViewById(R.id.tvDate);
        tvCustomer = findViewById(R.id.tvCustomer);
        tvStatus = findViewById(R.id.tvStatus);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        rcvDetails = findViewById(R.id.rcvDetails);
        btnUpdateStatus = findViewById(R.id.btnUpdateStatus);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Setup RecyclerView với Listener
        // Thay vì: adapter = new InvoiceDetailAdapter(detailList);
        // Sửa thành:
        adapter = new InvoiceDetailAdapter(detailList, detail -> {
            // Khi bấm "Viết đánh giá", code này sẽ chạy
            goToWriteReview(detail);
        });

        rcvDetails.setLayoutManager(new LinearLayoutManager(this));
        rcvDetails.setAdapter(adapter);

        // Sự kiện cập nhật trạng thái
        btnUpdateStatus.setOnClickListener(v -> showUpdateStatusDialog());
    }

    // Hàm chuyển sang màn hình viết đánh giá
    private void goToWriteReview(com.example.duan1.model.InvoiceDetail detail) {
        com.example.duan1.model.Product product = new com.example.duan1.model.Product();
        product.setId(detail.getProductId());
        product.setProductName(detail.getProductName());
        Intent intent = new Intent(InvoiceDetailActivity.this, com.example.duan1.activity.WriteReviewActivity.class);
        intent.putExtra("PRODUCT_TO_REVIEW", product);
        startActivity(intent);
    }

    private void fillInfo() {
        // ID (xử lý tránh lỗi substring)
        String id = currentInvoice.getId();
        tvInvoiceId.setText("Mã đơn: " + (id.length() > 8 ? id.substring(0,8)+"..." : id));

        tvCustomer.setText("Khách: " + currentInvoice.getCustomerName());
        tvTotalAmount.setText(String.format(Locale.US, "$%.2f", currentInvoice.getTotalAmount()));
        tvStatus.setText("Trạng thái: " + getStatusText(currentInvoice.getStatus()));

        if(currentInvoice.getCreatedDate() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US);
            tvDate.setText("Ngày đặt: " + sdf.format(currentInvoice.getCreatedDate()));
        }
    }

    private void loadDetails() {
        invoiceDAO.getInvoiceDetails(currentInvoice.getId(), new FirestoreCallback<List<InvoiceDetail>>() {
            @Override
            public void onSuccess(List<InvoiceDetail> result) {
                detailList.clear();
                detailList.addAll(result);
                adapter.notifyDataSetChanged();
            }
            @Override
            public void onFailure(Exception e) {
                Toast.makeText(InvoiceDetailActivity.this, "Lỗi tải chi tiết", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showUpdateStatusDialog() {
        String[] statuses = {"Chờ xác nhận", "Đang giao hàng", "Đã thanh toán/Giao xong", "Hủy đơn"};
        String[] statusCodes = {"pending", "shipping", "paid", "cancel"};

        new AlertDialog.Builder(this)
                .setTitle("Cập nhật trạng thái")
                .setItems(statuses, (dialog, which) -> {
                    updateStatus(statusCodes[which]);
                })
                .show();
    }

    private void updateStatus(String newStatus) {
        invoiceDAO.updateInvoiceStatus(currentInvoice.getId(), newStatus, new FirestoreCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                Toast.makeText(InvoiceDetailActivity.this, "Đã cập nhật!", Toast.LENGTH_SHORT).show();
                tvStatus.setText("Trạng thái: " + getStatusText(newStatus));
                currentInvoice.setStatus(newStatus); // Update UI local
            }
            @Override
            public void onFailure(Exception e) {
                Toast.makeText(InvoiceDetailActivity.this, "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getStatusText(String status) {
        if (status == null) return "Không rõ";
        switch (status) {
            case "pending": return "Chờ xác nhận";
            case "shipping": return "Đang giao";
            case "paid": return "Đã giao/TT";
            case "cancel": return "Đã hủy";
            default: return status;
        }
    }
}