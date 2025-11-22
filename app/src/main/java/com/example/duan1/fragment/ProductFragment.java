package com.example.duan1.fragment;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

// Import Adapter mới
import com.example.duan1.Adapter.NavProductAdapter;
import com.example.duan1.R;
import com.example.duan1.activity.ProductDetailActivity;
import com.example.duan1.model.Product;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ProductFragment extends Fragment {

    private RecyclerView rcvProductGrid;
    // Đổi sang dùng NavProductAdapter
    private NavProductAdapter navProductAdapter;
    private List<Product> productList;
    private EditText edtSearch;
    private View mView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mView = inflater.inflate(R.layout.nav_product, container, false);
        initUi();
        return mView;
    }

    private void initUi() {
        rcvProductGrid = mView.findViewById(R.id.rcvProductGrid);
        edtSearch = mView.findViewById(R.id.edtSearch);

        // Setup RecyclerView (Grid 2 cột)
        GridLayoutManager gridLayoutManager = new GridLayoutManager(getActivity(), 2);
        rcvProductGrid.setLayoutManager(gridLayoutManager);

        // Load dữ liệu giả
        loadMockData();

        // --- KHỞI TẠO ADAPTER MỚI ---
        navProductAdapter = new NavProductAdapter(productList);
        rcvProductGrid.setAdapter(navProductAdapter);

        // Xử lý sự kiện Click (Adapter mới cũng cần set listener)
        navProductAdapter.setOnItemClickListener((product, position) -> {
            Intent intent = new Intent(getActivity(), ProductDetailActivity.class);
            // Vì vẫn dùng Model Product nên dòng này hoạt động hoàn hảo
            intent.putExtra("PRODUCT_DETAIL", product);
            startActivity(intent);
        });

        // Xử lý tìm kiếm (Giữ nguyên)
        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadMockData() {
        productList = new ArrayList<>();
        // Dữ liệu mẫu (Như cũ)
        productList.add(new Product("P01", "Rose Goldea", R.drawable.product_1, 229.00, "Mô tả...", "BVLGARI", "Ý", 4.5f, 85, Arrays.asList("50ml"), 0));
        productList.add(new Product("P02", "Happy Spirit", R.drawable.product_2, 249.00, "Mô tả...", "Chopard", "Pháp", 4.7f, 120, Arrays.asList("75ml"), 0));
        productList.add(new Product("P03", "Idol", R.drawable.nuochoa_nu, 109.00, "Mô tả...", "Lancome", "Pháp", 4.3f, 200, Arrays.asList("50ml", "75ml"), 0));
        productList.add(new Product("P04", "Sauvage", R.drawable.nuochoa_nam, 219.00, "Mô tả...", "Dior", "Pháp", 4.8f, 99, Arrays.asList("100ml"), 0));
        // Thêm các sản phẩm khác...
    }
}