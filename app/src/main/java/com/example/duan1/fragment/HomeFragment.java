package com.example.duan1.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.duan1.Adapter.ProductAdapter;
import com.example.duan1.R;
import com.example.duan1.activity.MainActivity;
import com.example.duan1.activity.ProductDetailActivity;
import com.example.duan1.model.Product;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private RecyclerView rcvProducts;
    private ProductAdapter productAdapter;
    private List<Product> productList;
    private View mView;

    // Khai báo các nút danh mục
    private LinearLayout btnDior, btnChanel, btnGucci, btnBestSeller;

    // Khai báo Firestore
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mView = inflater.inflate(R.layout.fragment_home, container, false);

        // Khởi tạo Firestore
        db = FirebaseFirestore.getInstance();

        initUi();
        initListener();

        // Mặc định khi vào thì load tất cả (hoặc Bán chạy)
        loadProductsByBrand("ALL");

        return mView;
    }

    private void initUi() {
        rcvProducts = mView.findViewById(R.id.rcvProducts);

        // Ánh xạ các nút danh mục theo ID bạn vừa sửa trong XML
        btnDior = mView.findViewById(R.id.btnDior);
        btnChanel = mView.findViewById(R.id.btnChanel);
        btnGucci = mView.findViewById(R.id.btnGucci);
        btnBestSeller = mView.findViewById(R.id.btnBestSeller);

        // Setup RecyclerView (Grid 2 cột)
        GridLayoutManager gridLayoutManager = new GridLayoutManager(getActivity(), 2);
        rcvProducts.setLayoutManager(gridLayoutManager);
        rcvProducts.setHasFixedSize(true);

        // Khởi tạo list và adapter
        productList = new ArrayList<>();
        productAdapter = new ProductAdapter(productList);
        rcvProducts.setAdapter(productAdapter);

        // Setup chuyển tab khi ấn "Xem tất cả"
        mView.findViewById(R.id.tvSeeAll).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottomNav);
                if (bottomNav != null) {
                    bottomNav.setSelectedItemId(R.id.nav_products);
                }
            }
        });
    }

    private void initListener() {
        // Xử lý sự kiện click vào từng danh mục

        // 1. Click DIOR
        btnDior.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Đang lọc DIOR...", Toast.LENGTH_SHORT).show();
            loadProductsByBrand("DIOR");
        });

        // 2. Click CHANEL
        btnChanel.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Đang lọc CHANEL...", Toast.LENGTH_SHORT).show();
            loadProductsByBrand("CHANEL");
        });

        // 3. Click GUCCI (Unisex)
        btnGucci.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Đang lọc GUCCI...", Toast.LENGTH_SHORT).show();
            loadProductsByBrand("GUCCI");
        });

        // 4. Click Bán chạy (Load tất cả hoặc logic riêng)
        btnBestSeller.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Sản phẩm bán chạy", Toast.LENGTH_SHORT).show();
            loadProductsByBrand("ALL");
        });

        // Xử lý sự kiện Click vào sản phẩm (Chuyển sang trang chi tiết)
        productAdapter.setOnItemClickListener((product, position) -> {
            goToDetail(product);
        });
    }

    private void loadProductsByBrand(String brandName) {
        Query query;

        if (brandName.equals("ALL")) {
            // Nếu chọn "Bán chạy" hoặc mặc định -> Lấy tất cả (Giới hạn 10 cái cho nhẹ)
            query = db.collection("products").limit(10);
        } else {
            // Nếu chọn Brand cụ thể -> Lọc theo trường "brand"
            // Lưu ý: Giá trị brandName phải khớp chính xác chữ hoa/thường trong Database
            query = db.collection("products").whereEqualTo("brand", brandName);
        }

        query.get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    productList.clear(); // Xóa dữ liệu cũ
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Product product = doc.toObject(Product.class);
                        if (product != null) {
                            product.setId(doc.getId());
                            productList.add(product);
                        }
                    }
                    // Cập nhật giao diện
                    productAdapter.notifyDataSetChanged();

                    // Thông báo nếu không tìm thấy sản phẩm nào
                    if (productList.isEmpty()) {
                        Toast.makeText(getContext(), "Không có sản phẩm nào thuộc " + brandName, Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getActivity(), "Lỗi tải sản phẩm: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e("HomeFragment", "Error loading products", e);
                });
    }

    private void goToDetail(Product product) {
        Intent intent = new Intent(getActivity(), ProductDetailActivity.class);
        intent.putExtra("PRODUCT_DETAIL", product);
        startActivity(intent);
    }
}