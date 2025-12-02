package com.example.duan1.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.duan1.Adapter.ProductAdapter;
import com.example.duan1.R;
import com.example.duan1.activity.MainActivity; // Import MainActivity để chuyển tab
import com.example.duan1.activity.ProductDetailActivity;
import com.example.duan1.model.Product;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private RecyclerView rcvProducts;
    private ProductAdapter productAdapter;
    private List<Product> productList;
    private View mView;

    // Khai báo Firestore
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mView = inflater.inflate(R.layout.fragment_home, container, false);

        // Khởi tạo Firestore
        db = FirebaseFirestore.getInstance();

        initUi();
        return mView;
    }

    private void initUi() {
        rcvProducts = mView.findViewById(R.id.rcvProducts);

        // Setup RecyclerView (Grid 2 cột)
        GridLayoutManager gridLayoutManager = new GridLayoutManager(getActivity(), 2);
        rcvProducts.setLayoutManager(gridLayoutManager);
        rcvProducts.setHasFixedSize(true);

        // Khởi tạo list và adapter
        productList = new ArrayList<>();
        productAdapter = new ProductAdapter(productList);
        rcvProducts.setAdapter(productAdapter);

        // Load dữ liệu từ Firebase thay vì MockData
        loadProductsFromFirebase();

        // Xử lý sự kiện Click vào sản phẩm (Chuyển sang trang chi tiết)
        productAdapter.setOnItemClickListener((product, position) -> {
            goToDetail(product);
        });

        // Xử lý sự kiện click "Xem tất cả" -> Chuyển sang tab Sản phẩm
        mView.findViewById(R.id.tvSeeAll).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                // Tìm BottomNav trong MainActivity và chọn tab Sản phẩm
                BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottomNav);
                if (bottomNav != null) {
                    bottomNav.setSelectedItemId(R.id.nav_products);
                }
            }
        });
    }

    private void loadProductsFromFirebase() {
        // Lấy dữ liệu từ collection "products"
        db.collection("products")
                .limit(10) // Chỉ lấy 10 sản phẩm hiển thị ở trang chủ cho nhẹ
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    productList.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        // Map dữ liệu vào Model Product
                        Product product = doc.toObject(Product.class);

                        // QUAN TRỌNG: Gán ID document vào object
                        if (product != null) {
                            product.setId(doc.getId());
                            productList.add(product);
                        }
                    }
                    // Cập nhật giao diện
                    productAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getActivity(), "Lỗi tải sản phẩm: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e("HomeFragment", "Error loading products", e);
                });
    }

    private void goToDetail(Product product) {
        Intent intent = new Intent(getActivity(), ProductDetailActivity.class);
        // Truyền object Product đã có đầy đủ ID và thông tin
        intent.putExtra("PRODUCT_DETAIL", product);
        startActivity(intent);
    }
}