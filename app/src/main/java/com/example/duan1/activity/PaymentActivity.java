package com.example.duan1.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.duan1.R;
import com.example.duan1.dao.FirestoreCallback;
import com.example.duan1.dao.InvoiceDAO;
import com.example.duan1.model.Invoice;
import com.example.duan1.model.OrderItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.UUID;

public class PaymentActivity extends AppCompatActivity {

    private double totalAmount;
    private TextView tvTotalAmount;
    private LinearLayout llMoMo, llCOD;

    private InvoiceDAO invoiceDAO;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment); // Sử dụng layout vừa tạo

        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Vui lòng đăng nhập lại.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        invoiceDAO = new InvoiceDAO();
        totalAmount = getIntent().getDoubleExtra("TOTAL_AMOUNT", 0.0);

        initUi();
        displayTotalAmount();
        setupListeners();
    }

    private void initUi() {
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        llMoMo = findViewById(R.id.llMoMo);
        llCOD = findViewById(R.id.llCOD);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void displayTotalAmount() {
        tvTotalAmount.setText(String.format(Locale.US, "$%.2f", totalAmount));
    }

    private void setupListeners() {
        // MoMo Fake Payment
        llMoMo.setOnClickListener(v -> {
            showMoMoFakePaymentDialog();
        });

        // COD Payment (Thanh toán khi nhận hàng)
        llCOD.setOnClickListener(v -> {
            // COD mặc định là pending (chờ xác nhận)
            Toast.makeText(this, "Đơn hàng COD đã được ghi nhận.", Toast.LENGTH_LONG).show();
            processFinalCheckout("pending", null);
        });
    }

    private void showMoMoFakePaymentDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Thanh toán MoMo (Fake)");
        builder.setMessage("Bạn có muốn thực hiện thanh toán giả lập qua MoMo?");
        builder.setPositiveButton("Thanh Toán", (dialog, which) -> {
            dialog.dismiss();
            fakeMoMoPayment();
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void fakeMoMoPayment() {
        // Giả lập trạng thái chờ xử lý
        Toast.makeText(this, "Đang xử lý thanh toán...", Toast.LENGTH_LONG).show();

        // Random để có 2 trạng thái: Thành công và Thất bại (Tỷ lệ 80% thành công)
        boolean isSuccess = new Random().nextInt(100) < 80;
        String transactionId = UUID.randomUUID().toString().substring(0, 15); // Mã giao dịch giả lập

        // Chờ 2 giây để giả lập kết nối mạng
        new Handler().postDelayed(() -> {
            if (isSuccess) {
                // Thành công: Trạng thái "paid"
                Toast.makeText(this, "Thanh toán thành công!", Toast.LENGTH_LONG).show();
                processFinalCheckout("paid", transactionId);
            } else {
                // Thất bại: Trạng thái "cancel" (Hoặc một trạng thái lỗi khác)
                Toast.makeText(this, "Thanh toán thất bại, vui lòng thử lại.", Toast.LENGTH_LONG).show();
                processFinalCheckout("cancel", transactionId);
            }
        }, 2000);
    }

    /**
     * Xử lý cuối cùng: Lưu hóa đơn lên Firebase và điều hướng.
     * @param status Trạng thái cuối cùng của đơn hàng ("paid", "pending", "cancel").
     * @param transactionId Mã giao dịch (chỉ có nếu thanh toán qua Momo/Online).
     */
    private void processFinalCheckout(String status, String transactionId) {
        List<OrderItem> cartList = CartManager.getCartList();

        // 1. Chuẩn bị dữ liệu hóa đơn
        Invoice invoice = new Invoice();
        invoice.setCustomerId(currentUser.getUid());
        invoice.setCustomerName(currentUser.getEmail());
        invoice.setTotalAmount(totalAmount);
        invoice.setStatus(status); // Cập nhật trạng thái cuối cùng

        // 2. Gọi DAO để lưu lên Firebase
        invoiceDAO.createInvoice(invoice, cartList, new FirestoreCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                // Xóa giỏ hàng trong bộ nhớ sau khi lưu DB thành công
                CartManager.clearCart();

                // 3. Điều hướng về trang Lịch sử Đơn hàng
                Intent intent = new Intent(PaymentActivity.this, OrderHistoryActivity.class);
                // Xóa các Activity trước đó (CartFragment -> PaymentActivity)
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(PaymentActivity.this, "Lỗi ghi nhận đơn hàng: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}