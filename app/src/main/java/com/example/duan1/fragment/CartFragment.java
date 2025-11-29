package com.example.duan1.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView; // Import thêm cho nút Back
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.duan1.Adapter.CartAdapter;
import com.example.duan1.R;
import com.example.duan1.model.OrderItem;
import com.example.duan1.activity.CartManager;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartFragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView tvTongTien;
    private Button btnThanhToan;
    private ImageView icBack; // ✅ Khai báo cho nút Back

    private CartAdapter adapter;
    private List<OrderItem> cartList = new ArrayList<>();

    public CartFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        // 1. Ánh xạ View
        recyclerView = view.findViewById(R.id.recyclerViewCart);
        tvTongTien = view.findViewById(R.id.tvTongTien);
        btnThanhToan = view.findViewById(R.id.btnThanhToan);
        icBack = view.findViewById(R.id.icBack); // ✅ Ánh xạ nút Back

        // 2. Lấy dữ liệu
        // Dùng reference tĩnh, đảm bảo dữ liệu mới nhất
        this.cartList = CartManager.cartList;

        // 3. Setup RecyclerView
        // Truyền hàm updateTotal vào Adapter để cập nhật tổng tiền mỗi khi số lượng/xóa item thay đổi
        adapter = new CartAdapter(cartList, this::updateTotal);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupListeners();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Cập nhật giỏ hàng và tổng tiền mỗi khi Fragment được hiển thị lại
        // (Ví dụ: sau khi thêm sản phẩm từ ProductDetailActivity)
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        updateTotal();
    }

    private void setupListeners() {
        // ✅ Xử lý nút Back (Quay lại màn hình trước đó)
        icBack.setOnClickListener(v -> {
            if (getParentFragmentManager() != null) {
                getParentFragmentManager().popBackStack();
            }
        });

        // Xử lý nút Thanh toán
        btnThanhToan.setOnClickListener(v -> handleCheckout());
    }

    private void handleCheckout() {
        if (cartList.isEmpty()) {
            Toast.makeText(getContext(), "Giỏ hàng trống. Vui lòng thêm sản phẩm.", Toast.LENGTH_SHORT).show();
            return;
        }

        // TODO: Chuyển sang Checkout Activity hoặc Fragment xác nhận đơn hàng
        Toast.makeText(getContext(), "Tiến hành thanh toán tổng cộng: " + tvTongTien.getText().toString(), Toast.LENGTH_LONG).show();

        // Sau khi thanh toán thành công (Giả lập):
        // CartManager.cartList.clear();
        // if (adapter != null) adapter.notifyDataSetChanged();
        // updateTotal();
    }

    /**
     * Tính toán tổng tiền của tất cả các mặt hàng trong giỏ và cập nhật UI.
     */
    public void updateTotal() {
        double total = 0;
        for (OrderItem item : cartList) {
            // Lấy tổng giá trị của item (số lượng * giá đơn vị)
            total += item.getTotal();
        }

        // Khởi tạo định dạng tiền tệ Mỹ
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);
        format.setMaximumFractionDigits(2);
        format.setMinimumFractionDigits(2);

        String formattedTotal = format.format(total);

        // ✅ Cập nhật TextView: Chỉ cần hiển thị giá trị tiền tệ
        tvTongTien.setText(formattedTotal);
    }
}