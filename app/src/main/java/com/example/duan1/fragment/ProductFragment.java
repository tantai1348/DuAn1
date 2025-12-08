package com.example.duan1.fragment;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class ProductFragment extends Fragment {

    private View mView;
    private RecyclerView rvProducts;
    private EditText etSearch;

    // Các nút lọc danh mục
    private Button btnAll, btnDior, btnChanel, btnGucci;

    private NavProductAdapter productAdapter;

    // productList: Danh sách đang hiển thị trên màn hình
    private List<Product> productList;
    // originalList: Danh sách gốc (dùng để khôi phục khi xóa từ khóa tìm kiếm)
    private List<Product> originalList;

    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate layout mới: fragment_bottom_product.xml
        mView = inflater.inflate(R.layout.fragment_bottom_product, container, false);

        db = FirebaseFirestore.getInstance();

        initUi();
        initListener();

        // Mặc định chọn nút "Tất cả" và load toàn bộ sản phẩm
        selectButton(btnAll);
        loadProducts("ALL");

        return mView;
    }

    private void initUi() {
        rvProducts = mView.findViewById(R.id.rvProducts);
        etSearch = mView.findViewById(R.id.etSearch);

        btnAll = mView.findViewById(R.id.btnAll);
        btnDior = mView.findViewById(R.id.btnDior);
        btnChanel = mView.findViewById(R.id.btnChanel);
        btnGucci = mView.findViewById(R.id.btnGucci);

        // Setup RecyclerView Grid 2 cột
        GridLayoutManager gridLayoutManager = new GridLayoutManager(getActivity(), 2);
        rvProducts.setLayoutManager(gridLayoutManager);

        // Khởi tạo các danh sách
        productList = new ArrayList<>();
        originalList = new ArrayList<>();

        // Khởi tạo Adapter
        productAdapter = new NavProductAdapter(productList);
        rvProducts.setAdapter(productAdapter);
    }

    private void initListener() {
        // --- 1. SỰ KIỆN CÁC NÚT LỌC DANH MỤC ---
        btnAll.setOnClickListener(v -> {
            selectButton(btnAll);
            loadProducts("ALL");
        });

        btnDior.setOnClickListener(v -> {
            selectButton(btnDior);
            loadProducts("DIOR");
        });

        btnChanel.setOnClickListener(v -> {
            selectButton(btnChanel);
            loadProducts("CHANEL");
        });

        btnGucci.setOnClickListener(v -> {
            selectButton(btnGucci);
            loadProducts("GUCCI");
        });

        // --- 2. SỰ KIỆN CLICK VÀO SẢN PHẨM ---
        productAdapter.setOnItemClickListener((product, position) -> {
            Intent intent = new Intent(getActivity(), ProductDetailActivity.class);
            intent.putExtra("PRODUCT_DETAIL", product);
            startActivity(intent);
        });

        // --- 3. SỰ KIỆN TÌM KIẾM (SEARCH) ---
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                // Gọi hàm lọc local mỗi khi người dùng nhập liệu
                filterLocalList(s.toString());
            }
        });
    }

    /**
     * Hàm xử lý giao diện: Đổi màu nút được chọn (Đen/Trắng) và reset các nút khác (Xám/Đen)
     */
    private void selectButton(Button selectedBtn) {
        Button[] allButtons = {btnAll, btnDior, btnChanel, btnGucci};

        for (Button btn : allButtons) {
            if (btn == selectedBtn) {
                // Nút được chọn: Nền Đen, Chữ Trắng
                btn.setBackgroundTintList(ColorStateList.valueOf(Color.BLACK));
                btn.setTextColor(Color.WHITE);
            } else {
                // Nút không chọn: Nền Xám nhạt, Chữ Đen
                btn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F5F5F5")));
                btn.setTextColor(Color.BLACK);
            }
        }
    }

    /**
     * Hàm load dữ liệu từ Firebase theo Brand
     * @param brand: "ALL", "DIOR", "CHANEL", "GUCCI"
     */
    private void loadProducts(String brand) {
        Query query;
        if (brand.equals("ALL")) {
            query = db.collection("products");
        } else {
            // Lọc chính xác theo trường "brand" trong Firestore
            query = db.collection("products").whereEqualTo("brand", brand);
        }

        query.get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    productList.clear();
                    originalList.clear(); // Xóa sạch list gốc cũ để lưu data mới

                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Product product = doc.toObject(Product.class);
                        if (product != null) {
                            product.setId(doc.getId());

                            // Thêm vào cả 2 danh sách
                            productList.add(product);
                            originalList.add(product);
                        }
                    }
                    // Cập nhật Adapter
                    productAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Log.e("ProductFragment", "Lỗi load sản phẩm", e);
                    Toast.makeText(getContext(), "Lỗi kết nối", Toast.LENGTH_SHORT).show();
                });
    }

    /**
     * Hàm lọc tìm kiếm nội bộ (không gọi lại Firebase)
     * Dựa trên danh sách originalList đã tải về trước đó
     */
    private void filterLocalList(String keyword) {
        // 1. Nếu từ khóa rỗng -> Hiển thị lại toàn bộ danh sách gốc
        if (keyword == null || keyword.isEmpty()) {
            productAdapter.updateData(new ArrayList<>(originalList));
            return;
        }

        // 2. Lọc danh sách
        List<Product> filteredList = new ArrayList<>();
        String query = keyword.toLowerCase().trim();

        for (Product item : originalList) {
            // Kiểm tra tên sản phẩm
            if (item.getProductName() != null && item.getProductName().toLowerCase().contains(query)) {
                filteredList.add(item);
            }
        }

        // 3. Cập nhật Adapter với danh sách đã lọc
        productAdapter.updateData(filteredList);
    }
}