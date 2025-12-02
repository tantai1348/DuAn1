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

import com.bumptech.glide.Glide;
import com.example.duan1.R;
import com.example.duan1.CartManager; // Sử dụng CartManager đã được sửa đổi
import com.example.duan1.model.Product;
// Không cần import OrderItem nếu CartManager xử lý việc tạo nó
// import com.example.duan1.model.OrderItem;

import java.util.List;
import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {

    // Views
    private ImageView imgProductDetail, imgBack, imgFavorite, imgCart;
    private ImageView btnDecrease, btnIncrease;
    private TextView tvProductNameDetail, tvPrice, tvQuantity, tvDescription;
    private TextView tvBrand, tvOrigin;
    private TextView tvRatingScore, tvRatingCount, tvViewReviews;

    private Spinner spinnerSize;
    private CardView btnAddToCart, btnBuyNow;

    // Data
    private Product currentProduct;
    private int quantity = 1;
    private boolean isFavorite = false;

    // Quản lý Cart
    private CartManager cartManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        cartManager = CartManager.getInstance(); // Khởi tạo CartManager

        initViews();
        loadProductData();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Đảm bảo giỏ hàng được tải trước khi người dùng thêm sản phẩm
        cartManager.loadCart(this);
        updateRatingUI();
    }

    private void initViews() {
        imgProductDetail = findViewById(R.id.imgProductDetail);
        imgBack = findViewById(R.id.imgBack);
        imgFavorite = findViewById(R.id.imgFavorite);
        imgCart = findViewById(R.id.imgCart);

        btnDecrease = findViewById(R.id.btnDecrease);
        btnIncrease = findViewById(R.id.btnIncrease);

        tvProductNameDetail = findViewById(R.id.tvProductNameDetail);
        tvPrice = findViewById(R.id.tvPrice);
        tvQuantity = findViewById(R.id.tvQuantity);
        tvDescription = findViewById(R.id.tvDescription);

        tvBrand = findViewById(R.id.tvBrand);
        tvOrigin = findViewById(R.id.tvOrigin);
        tvRatingScore = findViewById(R.id.tvRatingScore);
        tvRatingCount = findViewById(R.id.tvRatingCount);
        tvViewReviews = findViewById(R.id.tvViewReviews);

        spinnerSize = findViewById(R.id.spinnerSize);

        btnAddToCart = findViewById(R.id.btnAddToCart);
        btnBuyNow = findViewById(R.id.btnBuyNow);
    }

    private void loadProductData() {
        currentProduct = (Product) getIntent().getSerializableExtra("PRODUCT_DETAIL");

        if (currentProduct == null) {
            Toast.makeText(this, "Lỗi: Không tìm thấy sản phẩm", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (currentProduct.getImageUrl() != null && !currentProduct.getImageUrl().isEmpty()) {
            Glide.with(this).load(currentProduct.getImageUrl()).into(imgProductDetail);
        } else {
            imgProductDetail.setImageResource(R.drawable.nuochoa_nu);
        }

        tvProductNameDetail.setText(currentProduct.getProductName());
        tvDescription.setText(currentProduct.getDescription());
        tvBrand.setText(currentProduct.getBrand());

        tvOrigin.setText(currentProduct.getOrigin() != null ? currentProduct.getOrigin() : "N/A");

        updatePrice();
        updateRatingUI();
        setupSizeSpinner(currentProduct.getAvailableSizes());
    }

    private void updateRatingUI() {
        if (currentProduct == null) return;
        tvRatingScore.setText(String.format(Locale.US, "⭐ %.1f", currentProduct.getRating()));
        tvRatingCount.setText(String.format(Locale.US, "(%d)", currentProduct.getReviewCount()));
    }

    private void updatePrice() {
        if (currentProduct == null) return;
        double totalPrice = currentProduct.getPrice() * quantity;

        // Giả định bạn muốn hiển thị giá theo VND trong Cart, nhưng để giữ nguyên
        // giá trị USD như code gốc, tôi tạm giữ nguyên format.
        // Nếu muốn VND: formatCurrencyVND(totalPrice);
        tvPrice.setText(String.format(Locale.US, "Giá: $%.2f", totalPrice));
    }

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

        // Thêm/giảm số lượng
        btnIncrease.setOnClickListener(v -> {
            quantity++;
            tvQuantity.setText(String.valueOf(quantity));
            updatePrice();
        });
        btnDecrease.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                tvQuantity.setText(String.valueOf(quantity));
                updatePrice();
            }
        });

        // XEM DANH SÁCH ĐÁNH GIÁ
        tvViewReviews.setOnClickListener(v -> {
            if (currentProduct != null) {
                Intent intent = new Intent(ProductDetailActivity.this, MainActivity.class);
                intent.putExtra("NAVIGATE_TO", "REVIEWS_LIST");
                intent.putExtra("PRODUCT_DATA", currentProduct);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Không có dữ liệu sản phẩm", Toast.LENGTH_SHORT).show();
            }
        });

        // ✅ Xử lý Thêm vào giỏ hàng (Sử dụng CartManager mới)
        btnAddToCart.setOnClickListener(v -> {
            if (currentProduct == null) {
                Toast.makeText(this, "Không có dữ liệu sản phẩm", Toast.LENGTH_SHORT).show();
                return;
            }


            // ✅ SỬA: Gọi phương thức addItem của CartManager mới.
            // CartManager sẽ tự động kiểm tra sản phẩm đã tồn tại hay chưa, tạo OrderItem, và LƯU vào SharedPreferences.
            cartManager.addItem(currentProduct, quantity, this);


            Toast.makeText(this, "Đã thêm " + quantity + " sản phẩm vào giỏ", Toast.LENGTH_SHORT).show();

            // CHUYỂN ĐẾN MÀN HÌNH GIỎ HÀNG (CART)
            Intent intent = new Intent(ProductDetailActivity.this, MainActivity.class);
            intent.putExtra("NAVIGATE_TO", "CART");
            startActivity(intent);
        });

        // Listener cho icon Giỏ hàng
        imgCart.setOnClickListener(v -> {
            Intent intent = new Intent(ProductDetailActivity.this, MainActivity.class);
            intent.putExtra("NAVIGATE_TO", "CART");
            startActivity(intent);
        });

        // TODO: Xử lý btnBuyNow và imgFavorite
    }
}