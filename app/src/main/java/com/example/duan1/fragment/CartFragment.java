package com.example.duan1.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.duan1.Adapter.CartAdapter;
import com.example.duan1.R;
import com.example.duan1.activity.CartManager;
import com.example.duan1.activity.PaymentActivity;
import com.example.duan1.dao.FirestoreCallback;
import com.example.duan1.dao.InvoiceDAO; // Import DAO mới
import com.example.duan1.model.Invoice; // Import Model mới
import com.example.duan1.model.OrderItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CartFragment extends Fragment {

    private View mView;
    private RecyclerView recyclerViewCart;
    private TextView tvTongTien;
    private Button btnThanhToan;
    private CartAdapter cartAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mView = inflater.inflate(R.layout.fragment_cart, container, false);
        initUi();
        setupRecyclerView();
        updateTotalPrice();
        return mView;
    }

    private void initUi() {
        recyclerViewCart = mView.findViewById(R.id.recyclerViewCart);
        tvTongTien = mView.findViewById(R.id.tvTongTien);
        btnThanhToan = mView.findViewById(R.id.btnThanhToan);

        // Sự kiện nút Back
        View btnBack = mView.findViewById(R.id.icBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                if (getActivity() != null) getActivity().getOnBackPressedDispatcher().onBackPressed();
            });
        }

        // --- SỰ KIỆN NÚT THANH TOÁN ---
        btnThanhToan.setOnClickListener(v -> handleCheckout());
    }

    private void setupRecyclerView() {
        List<OrderItem> cartList = CartManager.getCartList();
        cartAdapter = new CartAdapter(cartList, this::updateTotalPrice);
        recyclerViewCart.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewCart.setAdapter(cartAdapter);
    }

    private void updateTotalPrice() {
        double total = CartManager.getTotalPrice();
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);
        tvTongTien.setText(format.format(total));

        // Ẩn hiện nút thanh toán tùy theo giỏ hàng có trống không
        boolean isEmpty = CartManager.getCartList().isEmpty();
        btnThanhToan.setEnabled(!isEmpty);
        btnThanhToan.setAlpha(isEmpty ? 0.5f : 1.0f);
    }

    // --- HÀM XỬ LÝ THANH TOÁN ---
    private void handleCheckout() {
        List<OrderItem> cartList = CartManager.getCartList();

        // 1. Kiểm tra giỏ hàng
        if (cartList.isEmpty()) {
            Toast.makeText(getContext(), "Giỏ hàng trống!", Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. Kiểm tra đăng nhập
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(getContext(), "Bạn cần đăng nhập để thanh toán", Toast.LENGTH_SHORT).show();
            return;
        }

        // --- SỬA ĐỔI: CHUYỂN HƯỚNG SANG PAYMENT ACTIVITY ---
        // Chuẩn bị dữ liệu tổng tiền để truyền sang màn hình thanh toán
        double totalAmount = CartManager.getTotalPrice();

        Intent intent = new Intent(getContext(), PaymentActivity.class);
        intent.putExtra("TOTAL_AMOUNT", totalAmount);
        // Có thể truyền thêm các thông tin khác nếu cần cho màn hình thanh toán
        startActivity(intent);

        // Đã xóa phần gọi InvoiceDAO.createInvoice() cũ
        // Chức năng này sẽ được chuyển sang PaymentActivity sau khi thanh toán thành công.
    }
}