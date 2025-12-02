package com.example.duan1.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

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
import java.util.Locale; // Import này đã tồn tại

public class CartFragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView tvTongTien;
    private Button btnThanhToan;
    private CartAdapter adapter;
    private List<OrderItem> cartList = new ArrayList<>();

    public CartFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewCart);
        tvTongTien = view.findViewById(R.id.tvTongTien);
        btnThanhToan = view.findViewById(R.id.btnThanhToan);

        // ✅ LẤY DỮ LIỆU TỪ CARTMANAGER STATIC
        this.cartList = CartManager.cartList;

        // Truyền hàm updateTotal vào Adapter để cập nhật tổng tiền mỗi khi số lượng thay đổi
        adapter = new CartAdapter(cartList, this::updateTotal);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        updateTotal();

        btnThanhToan.setOnClickListener(v -> {
            if (cartList.isEmpty()) {
                Toast.makeText(getContext(), "Giỏ hàng trống. Không thể thanh toán.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Thanh toán thành công!", Toast.LENGTH_SHORT).show();
                // Logic xử lý thanh toán thực tế sẽ ở đây
            }
        });

        return view;
    }

    private void updateTotal() {
        double total = 0;
        for (OrderItem item : cartList) {
            // Sử dụng getTotal() hoặc getTotalPrice() tùy thuộc vào hàm nào bạn dùng để tính tổng giá trị của item
            // Hàm getTotal() trong OrderItem là cách tính lại tổng: return this.unitPrice * this.quantity;
            total += item.getTotal();
        }

        // ✅ SỬA ĐỊNH DẠNG TIỀN TỆ SANG ĐÔ LA MỸ ($)
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);
        // Đảm bảo có 2 số thập phân (ví dụ: $1,234.00)
        format.setMaximumFractionDigits(2);
        format.setMinimumFractionDigits(2);

        String formattedTotal = format.format(total);

        // Hiển thị kết quả (ví dụ: Tổng cộng: $458.00)
        tvTongTien.setText(String.format("Tổng cộng: %s", formattedTotal));
    }
}