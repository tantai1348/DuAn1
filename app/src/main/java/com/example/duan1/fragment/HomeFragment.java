package com.example.duan1.fragment;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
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
import com.example.duan1.activity.ProductDetailActivity;
import com.example.duan1.model.Product;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class HomeFragment extends Fragment {

    private RecyclerView rcvProducts;
    private ProductAdapter productAdapter;
    private List<Product> productList;
    private View mView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // 1. Inflate layout fragment_home.xml
        mView = inflater.inflate(R.layout.fragment_home, container, false);

        // 2. Khởi tạo giao diện
        initUi();

        return mView;
    }

    private void initUi() {
        // Tìm RecyclerView theo ID trong file fragment_home.xml
        rcvProducts = mView.findViewById(R.id.rcvProducts);

        // Sự kiện click "Xem tất cả" (Ví dụ: chuyển sang tab Sản phẩm)
        mView.findViewById(R.id.tvSeeAll).setOnClickListener(v -> {
            Toast.makeText(getActivity(), "Chuyển sang tab sản phẩm...", Toast.LENGTH_SHORT).show();
            // Trong thực tế bạn có thể gọi hàm trong MainActivity để chuyển tab
        });

        // Setup RecyclerView (Grid 2 cột)
        GridLayoutManager gridLayoutManager = new GridLayoutManager(getActivity(), 2);
        rcvProducts.setLayoutManager(gridLayoutManager);
        rcvProducts.setHasFixedSize(true);

        // Load dữ liệu giả
        loadMockData();

        // Setup Adapter
        productAdapter = new ProductAdapter(productList);
        rcvProducts.setAdapter(productAdapter);

        // Xử lý sự kiện Click vào sản phẩm
        productAdapter.setOnItemClickListener((product, position) -> {
            goToDetail(product);
        });
    }

    private void goToDetail(Product product) {
        Intent intent = new Intent(getActivity(), ProductDetailActivity.class);
        intent.putExtra("PRODUCT_DETAIL", product);
        startActivity(intent);
    }

    private void loadMockData() {
        productList = new ArrayList<>();
        // Thêm dữ liệu mẫu cho Trang Chủ
        productList.add(new Product("H01", "Chanel No.5", R.drawable.product_1, 150.0, "Hương thơm huyền thoại...", "Chanel", "Pháp", 4.8f, 200, Arrays.asList("50ml", "100ml"), Color.LTGRAY));
        productList.add(new Product("H02", "Dior Sauvage", R.drawable.product_2, 130.0, "Mạnh mẽ và nam tính...", "Dior", "Pháp", 4.7f, 150, Arrays.asList("100ml"), Color.LTGRAY));
        productList.add(new Product("H03", "Gucci Bloom", R.drawable.nuochoagiaodien3, 110.0, "Hương hoa cỏ tự nhiên...", "Gucci", "Ý", 4.5f, 90, Arrays.asList("30ml", "50ml"), Color.LTGRAY));
        productList.add(new Product("H04", "Versace Eros", R.drawable.nuochoagiaodien4, 95.0, "Vị thần tình yêu...", "Versace", "Ý", 4.6f, 120, Arrays.asList("100ml", "200ml"), Color.LTGRAY));
    }
}