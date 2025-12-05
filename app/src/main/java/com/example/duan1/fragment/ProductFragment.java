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
import com.example.duan1.CartManager; // Import CartManager mới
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

    private List<Product> productList;
    private List<Product> displayList;

    private EditText edtSearch;
    private View mView;

    private FirebaseFirestore db;
    private CartManager cartManager; // Khai báo CartManager

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mView = inflater.inflate(R.layout.nav_product, container, false);

        db = FirebaseFirestore.getInstance();
        cartManager = CartManager.getInstance(); // Khởi tạo CartManager

        initUi();
        return mView;
    }

    @Override
    public void onResume() {
        super.onResume();

        // ✅ TẢI GIỎ HÀNG TỪ SHARED PREFERENCES MỖI KHI FRAGMENT HIỂN THỊ
        // Điều này đảm bảo khi người dùng thêm sản phẩm từ màn hình này,
        // họ đang tương tác với phiên bản giỏ hàng mới nhất.
        if (getContext() != null) {
            cartManager.loadCart(getContext());
        }
    }

    private void initUi() {
        rcvProductGrid = mView.findViewById(R.id.rcvProductGrid);
        edtSearch = mView.findViewById(R.id.edtSearch);

        GridLayoutManager gridLayoutManager = new GridLayoutManager(getActivity(), 2);
        rcvProductGrid.setLayoutManager(gridLayoutManager);

        productList = new ArrayList<>();
        displayList = new ArrayList<>();

        navProductAdapter = new NavProductAdapter(displayList);
        rcvProductGrid.setAdapter(navProductAdapter);

        loadProductsFromFirebase();

        // Xử lý sự kiện Click vào sản phẩm (Chuyển sang màn hình chi tiết)
        navProductAdapter.setOnItemClickListener((product, position) -> {
            Intent intent = new Intent(getActivity(), ProductDetailActivity.class);
            // ✅ Đảm bảo đối tượng Product là Parcelable/Serializable để truyền qua Intent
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
                        Product product = doc.toObject(Product.class);

                        if (product != null) {
                            product.setId(doc.getId());
                            productList.add(product);
                        }
                    }
                    displayList.addAll(productList);
                    navProductAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getActivity(), "Lỗi tải dữ liệu: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e("ProductFragment", "Error loading products", e);
                });
    }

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