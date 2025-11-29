package com.example.duan1.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.duan1.Adapter.NavProductAdapter;
import com.example.duan1.R;
import com.example.duan1.activity.ProductDetailActivity;
import com.example.duan1.model.Product;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class ProductFragment extends Fragment {

    private RecyclerView rcvProductGrid;
    private NavProductAdapter navProductAdapter;

    // Hai danh sách: 1 chứa toàn bộ data, 1 chứa data đang hiển thị (để lọc tìm kiếm)
    private List<Product> productList;
    private List<Product> displayList;

    private EditText edtSearch;
    private View mView;

    // Firebase
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mView = inflater.inflate(R.layout.nav_product, container, false);

        // Khởi tạo Firestore
        db = FirebaseFirestore.getInstance();

        initUi();
        return mView;
    }

    private void initUi() {
        rcvProductGrid = mView.findViewById(R.id.rcvProductGrid);
        edtSearch = mView.findViewById(R.id.edtSearch);

        // Setup RecyclerView (Grid 2 cột)
        GridLayoutManager gridLayoutManager = new GridLayoutManager(getActivity(), 2);
        rcvProductGrid.setLayoutManager(gridLayoutManager);

        // Khởi tạo danh sách
        productList = new ArrayList<>();
        displayList = new ArrayList<>();

        // Khởi tạo Adapter với danh sách hiển thị (displayList)
        navProductAdapter = new NavProductAdapter(displayList);
        rcvProductGrid.setAdapter(navProductAdapter);

        // Load dữ liệu từ Firebase
        loadProductsFromFirebase();

        // Xử lý sự kiện Click vào sản phẩm
        navProductAdapter.setOnItemClickListener((product, position) -> {
            Intent intent = new Intent(getActivity(), ProductDetailActivity.class);
            intent.putExtra("PRODUCT_DETAIL", product);
            startActivity(intent);
        });

        // Xử lý tìm kiếm
        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                filter(s.toString());
            }
        });
    }

    private void loadProductsFromFirebase() {
        db.collection("products")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    productList.clear();
                    displayList.clear();

                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        // Map dữ liệu vào Product
                        Product product = doc.toObject(Product.class);

                        // Gán ID document
                        if (product != null) {
                            product.setId(doc.getId());
                            productList.add(product);
                        }
                    }
                    // Ban đầu hiển thị tất cả
                    displayList.addAll(productList);
                    navProductAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getActivity(), "Lỗi tải dữ liệu: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e("ProductFragment", "Error loading products", e);
                });
    }

    // Hàm lọc sản phẩm theo tên hoặc thương hiệu
    private void filter(String text) {
        displayList.clear();
        if (text.isEmpty()) {
            displayList.addAll(productList);
        } else {
            text = text.toLowerCase();
            for (Product item : productList) {
                String name = item.getProductName() != null ? item.getProductName().toLowerCase() : "";
                String brand = item.getBrand() != null ? item.getBrand().toLowerCase() : "";

                if (name.contains(text) || brand.contains(text)) {
                    displayList.add(item);
                }
            }
        }
        navProductAdapter.notifyDataSetChanged();
    }
}