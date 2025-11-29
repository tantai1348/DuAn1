package com.example.duan1.fragment.admin;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.duan1.Adapter.AdminProductAdapter;
import com.example.duan1.R;
import com.example.duan1.activity.admin.AddOrEditProductActivity;
import com.example.duan1.dao.FirestoreCallback;
import com.example.duan1.dao.ProductDAO; // Import DAO
import com.example.duan1.model.Product;

import java.util.ArrayList;
import java.util.List;

public class AdminProductFragment extends Fragment {

    private View mView;
    private RecyclerView rcvAdminProducts;
    private AdminProductAdapter adapter;
    private List<Product> productList = new ArrayList<>();
    private List<Product> displayList = new ArrayList<>();

    private EditText edtSearchProduct;
    private Button btnAddProduct;
    private ImageView btnBack;

    private ProductDAO productDAO; // 1. Khai báo DAO

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mView = inflater.inflate(R.layout.fragment_admin_product, container, false);

        productDAO = new ProductDAO(); // 2. Khởi tạo DAO

        initUi();
        setupRecyclerView();
        // Không loadData() ở đây nữa, mà chuyển sang onResume() để khi thêm/sửa xong quay lại nó tự load mới
        initListeners();

        return mView;
    }

    // Load lại dữ liệu mỗi khi màn hình này hiện lên (ví dụ sau khi Thêm/Sửa xong quay lại)
    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    private void initUi() {
        rcvAdminProducts = mView.findViewById(R.id.rcvAdminProducts);
        edtSearchProduct = mView.findViewById(R.id.edtSearchProduct);
        btnAddProduct = mView.findViewById(R.id.btnAddProduct);
        btnBack = mView.findViewById(R.id.btnBack);
    }

    private void setupRecyclerView() {
        adapter = new AdminProductAdapter(getContext(), displayList, new AdminProductAdapter.OnProductActionListener() {
            @Override
            public void onEdit(Product product) {
                Intent intent = new Intent(getActivity(), AddOrEditProductActivity.class);
                intent.putExtra("PRODUCT_DATA", product);
                startActivity(intent);
            }

            @Override
            public void onDelete(Product product) {
                confirmDelete(product);
            }
        });
        rcvAdminProducts.setLayoutManager(new LinearLayoutManager(getContext()));
        rcvAdminProducts.setAdapter(adapter);
    }

    // 3. Dùng DAO để lấy danh sách
    private void loadData() {
        productDAO.getAllProducts(new FirestoreCallback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> result) {
                productList.clear();
                productList.addAll(result);
                filter(edtSearchProduct.getText().toString()); // Lọc lại theo từ khóa đang nhập (nếu có)
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(getContext(), "Lỗi tải dữ liệu", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void confirmDelete(Product product) {
        new AlertDialog.Builder(getContext())
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc muốn xóa '" + product.getProductName() + "'?")
                .setPositiveButton("Xóa", (dialog, which) -> {

                    // Gọi DAO để xóa trên Firebase
                    productDAO.deleteProduct(product.getId(), new FirestoreCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            Toast.makeText(getContext(), "Đã xóa thành công!", Toast.LENGTH_SHORT).show();
                            loadData(); // Load lại danh sách để mất dòng đó đi
                        }

                        @Override
                        public void onFailure(Exception e) {
                            Toast.makeText(getContext(), "Xóa thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });

                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void initListeners() {
        btnBack.setOnClickListener(v -> {
            if (getActivity() != null) getActivity().getOnBackPressedDispatcher().onBackPressed();
        });

        btnAddProduct.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), AddOrEditProductActivity.class));
        });

        edtSearchProduct.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { filter(s.toString()); }
        });
    }

    private void filter(String text) {
        displayList.clear();
        if (text == null || text.isEmpty()) {
            displayList.addAll(productList);
        } else {
            String query = text.toLowerCase();
            for (Product item : productList) {
                if ((item.getProductName() != null && item.getProductName().toLowerCase().contains(query)) ||
                        (item.getBrand() != null && item.getBrand().toLowerCase().contains(query))) {
                    displayList.add(item);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }
}