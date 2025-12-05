package com.example.duan1.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.duan1.Adapter.CartAdapter;
import com.example.duan1.R;
import com.example.duan1.model.OrderItem;
import com.example.duan1.CartManager; // Sử dụng CartManager mới
import com.example.duan1.activity.MainActivity;
import com.example.duan1.model.Product;
import com.example.duan1.model.Invoice;
import com.example.duan1.model.InvoiceDetail;
import com.example.duan1.model.DBManager;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class CartFragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView tvTongTien;
    private Button btnThanhToan;
    private ImageView icBack;

    private CartAdapter adapter;
    private List<OrderItem> cartList;
    private CartManager cartManager; // Khai báo CartManager

    private static final String CURRENT_CUSTOMER_ID = "CUST_KH_123";
    private static final String CURRENT_EMPLOYEE_ID = "EMP_DUMMY_000";

    private final NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

    public CartFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        cartManager = CartManager.getInstance();

        // 1. TẢI GIỎ HÀNG TỪ SharedPreferences KHI KHỞI TẠO
        if (getContext() != null) {
            cartManager.loadCart(getContext());
        }

        recyclerView = view.findViewById(R.id.recyclerViewCart);
        tvTongTien = view.findViewById(R.id.tvTongTien);
        btnThanhToan = view.findViewById(R.id.btnThanhToan);
        icBack = view.findViewById(R.id.icBack);

        // 2. Lấy danh sách giỏ hàng từ CartManager (đã được load)
        this.cartList = cartManager.getCartList();

        // 3. Sử dụng hàm callback mới để xử lý thay đổi giỏ hàng (bao gồm lưu SharedPreferences)
        adapter = new CartAdapter(cartList, this::onCartChanged);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        updateTotal();
        setupListeners();

        return view;
    }

    /**
     * Hàm được gọi bởi CartAdapter sau khi tăng, giảm, hoặc xóa sản phẩm.
     * Hàm này chịu trách nhiệm lưu thay đổi vào SharedPreferences.
     */
    private void onCartChanged() {
        updateTotal();
        // LƯU THAY ĐỔI VÀO SharedPreferences sau khi Adapter thay đổi dữ liệu
        if (getContext() != null) {
            cartManager.saveCart(getContext());
        }
    }


    @Override
    public void onResume() {
        super.onResume();
        // Tải lại dữ liệu (đảm bảo cập nhật nếu có thao tác từ Activity khác)
        if (getContext() != null) {
            cartManager.loadCart(getContext());
        }
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        updateTotal();
    }

    private void updateTotal() {
        double totalVND = 0;
        for (OrderItem item : cartList) {
            // Đảm bảo OrderItem.getTotalPrice() tính đúng tổng tiền
            totalVND += item.getTotalPrice();
        }

        String formattedPrice = currencyFormatter.format(totalVND);
        tvTongTien.setText(formattedPrice);
    }

    private void setupListeners() {
        icBack.setOnClickListener(v -> {
            if (getParentFragmentManager() != null) {
                getParentFragmentManager().popBackStack();
            }
        });

        btnThanhToan.setOnClickListener(v -> handleCheckout());
    }

    private void handleCheckout() {
        if (cartList.isEmpty()) {
            Toast.makeText(getContext(), "Giỏ hàng trống! Vui lòng thêm sản phẩm.", Toast.LENGTH_SHORT).show();
            return;
        }

        String newInvoiceId = "HD" + System.currentTimeMillis();
        double totalAmountVND = 0;

        List<InvoiceDetail> invoiceDetails = new ArrayList<>();

        for (OrderItem item : cartList) {
            Product p = item.getProduct();

            if (p != null) {
                // ... [Giữ nguyên logic tạo hóa đơn và cập nhật tồn kho] ...
                totalAmountVND += item.getTotalPrice();

                InvoiceDetail detail = new InvoiceDetail(
                        UUID.randomUUID().toString(),
                        newInvoiceId,
                        p.getId(),
                        item.getQuantity(),
                        p.getPrice()
                );
                invoiceDetails.add(detail);

                int newQuantity = p.getQuantity() - item.getQuantity();
                if (newQuantity < 0) newQuantity = 0;
                p.setQuantity(newQuantity);
                DBManager.getInstance().saveProduct(p);
            }
        }

        if (invoiceDetails.isEmpty()) {
            Toast.makeText(getContext(), "Không tìm thấy sản phẩm hợp lệ để thanh toán.", Toast.LENGTH_SHORT).show();
            return;
        }

        Invoice newInvoice = new Invoice(
                newInvoiceId,
                CURRENT_CUSTOMER_ID,
                CURRENT_EMPLOYEE_ID,
                new Date(),
                "Hoàn thành",
                totalAmountVND
        );

        boolean invoiceSaved = DBManager.getInstance().addInvoice(newInvoice, invoiceDetails);

        if (invoiceSaved) {
            // ✅ SỬA: Xóa giỏ hàng khỏi bộ nhớ và SharedPreferences
            if (getContext() != null) {
                cartManager.clearCart(getContext());
            }

            // Cập nhật UI
            cartList.clear();
            if (adapter != null) {
                adapter.notifyDataSetChanged();
            }
            updateTotal();

            Toast.makeText(getContext(), "Thanh toán thành công! Vui lòng đánh giá sản phẩm.", Toast.LENGTH_LONG).show();

            if (getActivity() != null) {
                Intent intent = new Intent(getActivity(), MainActivity.class);
                intent.putExtra("NAVIGATE_TO", "PRODUCT_LIST_TO_REVIEW");
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
            }
        } else {
            Toast.makeText(getContext(), "Thanh toán thất bại. Lỗi lưu trữ dữ liệu.", Toast.LENGTH_LONG).show();
        }
    }
}