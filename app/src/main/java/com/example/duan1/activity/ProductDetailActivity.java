package com.example.duan1.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.bumptech.glide.Glide; // Import Glide
import com.example.duan1.R;
import com.example.duan1.model.Product;
import com.example.duan1.model.OrderItem;

import java.util.List;
import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {

    // ... (Giữ nguyên khai báo View: imgProductDetail, tvProductNameDetail...)
    private ImageView imgProductDetail, imgBack, imgFavorite, imgCart;
    private ImageView btnDecrease, btnIncrease;
    private TextView tvProductNameDetail, tvPrice, tvQuantity, tvDescription;
    private TextView tvBrand, tvOrigin; // Bỏ bớt rating nếu Product mới chưa có
    private Spinner spinnerSize;
    private CardView btnAddToCart, btnBuyNow;

    private Product currentProduct;
    private int quantity = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);
        initViews();
        loadProductData();
        setupListeners();
    }

    private void initViews() {
        // ... (Ánh xạ ID giữ nguyên như code cũ của bạn)
        imgProductDetail = findViewById(R.id.imgProductDetail);
        tvProductNameDetail = findViewById(R.id.tvProductNameDetail);
        tvPrice = findViewById(R.id.tvPrice);
        tvDescription = findViewById(R.id.tvDescription);
        tvBrand = findViewById(R.id.tvBrand);
        spinnerSize = findViewById(R.id.spinnerSize);
        btnAddToCart = findViewById(R.id.btnAddToCart);
        // ... các view khác
        imgBack = findViewById(R.id.imgBack);
        imgCart = findViewById(R.id.imgCart);
        btnDecrease = findViewById(R.id.btnDecrease);
        btnIncrease = findViewById(R.id.btnIncrease);
        tvQuantity = findViewById(R.id.tvQuantity);
    }

    private void loadProductData() {
        currentProduct = (Product) getIntent().getSerializableExtra("PRODUCT_DETAIL");

        if (currentProduct == null) {
            finish(); return;
        }

        //  SỬA: Load ảnh bằng Glide (vì imageUrl là String)
        if (currentProduct.getImageUrl() != null && !currentProduct.getImageUrl().isEmpty()) {
            Glide.with(this).load(currentProduct.getImageUrl()).into(imgProductDetail);
        } else {
            imgProductDetail.setImageResource(R.drawable.product_1); // Ảnh mặc định
        }

        //  SỬA: getName() -> getProductName()
        tvProductNameDetail.setText(currentProduct.getProductName());
        tvDescription.setText(currentProduct.getDescription());
        tvBrand.setText(currentProduct.getBrand());

        updatePrice();
        setupSizeSpinner(currentProduct.getAvailableSizes());
    }

    private void updatePrice() {
        if (currentProduct == null) return;
        double totalPrice = currentProduct.getPrice() * quantity;
        tvPrice.setText(String.format(Locale.US, "Giá: $%.2f", totalPrice));
    }

    // ... (Hàm setupSizeSpinner giữ nguyên)
    private void setupSizeSpinner(List<String> sizes) {
        if (sizes == null || sizes.isEmpty()) {
            spinnerSize.setVisibility(View.GONE);
            return;
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, sizes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSize.setAdapter(adapter);
    }

    private void setupListeners() {
        imgBack.setOnClickListener(v -> finish());

        // ... (Các nút tăng giảm số lượng giữ nguyên)
        btnDecrease.setOnClickListener(v -> {
            if (quantity > 1) { quantity--; tvQuantity.setText(String.valueOf(quantity)); updatePrice(); }
        });
        btnIncrease.setOnClickListener(v -> {
            quantity++; tvQuantity.setText(String.valueOf(quantity)); updatePrice();
        });

        //  Nút thêm vào giỏ: Code logic vẫn đúng vì OrderItem đã sửa constructor
        btnAddToCart.setOnClickListener(v -> {
            String selectedSize = (spinnerSize.getSelectedItem() != null) ? spinnerSize.getSelectedItem().toString() : "N/A";

            OrderItem newItem = new OrderItem(
                    currentProduct,
                    quantity,
                    selectedSize,
                    currentProduct.getPrice() * quantity
            );

            CartManager.cartList.add(newItem);
            Toast.makeText(this, "Đã thêm vào giỏ", Toast.LENGTH_SHORT).show();
        });

        // Nút Giỏ hàng
        imgCart.setOnClickListener(v -> {
            Intent intent = new Intent(ProductDetailActivity.this, MainActivity.class);
            intent.putExtra("NAVIGATE_TO", "CART");
            startActivity(intent);
        });
    }
}