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
import com.example.duan1.dao.ReviewDAO;
import com.example.duan1.dao.FirestoreCallback;
import com.example.duan1.model.ProductReview;
import com.bumptech.glide.Glide; // Import Glide
import com.example.duan1.R;
import com.example.duan1.model.Product;
import com.example.duan1.model.OrderItem;

import java.util.List;
import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {
    private ImageView imgProductDetail, imgBack, imgFavorite, imgCart;
    private ImageView btnDecrease, btnIncrease;
    private TextView tvProductNameDetail, tvPrice, tvQuantity, tvDescription;
    private TextView tvBrand, tvOrigin; // Bỏ bớt rating nếu Product mới chưa có
    private Spinner spinnerSize;
    private CardView btnAddToCart, btnBuyNow;
    private ReviewDAO reviewDAO;
    private TextView tvRatingScore, tvRatingCount, tvViewReviews;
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
    @Override
    protected void onResume() {
        super.onResume();
        // Tải lại đánh giá để cập nhật điểm số mới nhất
        loadReviewsAndCalculateRating();
    }
    private void initViews() {
        // --- Ánh xạ các View cơ bản ---
        imgProductDetail = findViewById(R.id.imgProductDetail);
        tvProductNameDetail = findViewById(R.id.tvProductNameDetail);
        tvPrice = findViewById(R.id.tvPrice);
        tvDescription = findViewById(R.id.tvDescription);
        tvBrand = findViewById(R.id.tvBrand);
        //  Cần ánh xạ tvOrigin nếu bạn có dùng trong layout
        // tvOrigin = findViewById(R.id.tvOrigin);

        spinnerSize = findViewById(R.id.spinnerSize);
        btnAddToCart = findViewById(R.id.btnAddToCart);
        btnBuyNow = findViewById(R.id.btnBuyNow); // Đảm bảo ánh xạ cả nút BuyNow nếu có

        imgBack = findViewById(R.id.imgBack);
        imgCart = findViewById(R.id.imgCart);
        btnDecrease = findViewById(R.id.btnDecrease);
        btnIncrease = findViewById(R.id.btnIncrease);
        tvQuantity = findViewById(R.id.tvQuantity);

        //  KHẮC PHỤC LỖI: Ánh xạ các TextView ĐÁNH GIÁ
        tvRatingScore = findViewById(R.id.tvRatingScore);
        tvRatingCount = findViewById(R.id.tvRatingCount);
        tvViewReviews = findViewById(R.id.tvViewReviews);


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

        // Logic tăng giảm số lượng ở màn hình chi tiết
        btnDecrease.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                tvQuantity.setText(String.valueOf(quantity));
                updatePrice();
            }
        });

        btnIncrease.setOnClickListener(v -> {
            quantity++;
            tvQuantity.setText(String.valueOf(quantity));
            updatePrice();
        });

        // --- NÚT THÊM VÀO GIỎ HÀNG (ĐÃ CẬP NHẬT) ---
        btnAddToCart.setOnClickListener(v -> {
            // 1. Lấy size người dùng chọn (Nếu có spinner)
            String selectedSize = "N/A";
            if (spinnerSize.getVisibility() == View.VISIBLE && spinnerSize.getSelectedItem() != null) {
                selectedSize = spinnerSize.getSelectedItem().toString();
            }

            // 2. Gọi CartManager để xử lý logic thêm/gộp
            CartManager.addToCart(currentProduct, quantity, selectedSize);

            Toast.makeText(this, "Đã thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show();
        });

        // Nút đi đến giỏ hàng
        imgCart.setOnClickListener(v -> {
            Intent intent = new Intent(ProductDetailActivity.this, MainActivity.class);
            intent.putExtra("NAVIGATE_TO", "CART");
            startActivity(intent);
        });
    }
    private void loadReviewsAndCalculateRating() {
        reviewDAO = new ReviewDAO();

        // Gọi DAO lấy danh sách review theo productId
        reviewDAO.getReviewsByProduct(currentProduct.getId(), new FirestoreCallback<List<ProductReview>>() {
            @Override
            public void onSuccess(List<ProductReview> reviews) {
                if (reviews == null || reviews.isEmpty()) {
                    tvRatingScore.setText("0.0");
                    tvRatingCount.setText("(0 đánh giá)");
                    return;
                }

                double totalRating = 0;
                for (ProductReview review : reviews) {
                    totalRating += review.getRating();
                }

                // Tính trung bình
                double average = totalRating / reviews.size();

                // Làm tròn 1 chữ số thập phân (VD: 4.5)
                String avgString = String.format(Locale.US, "%.1f", average);

                // Hiển thị lên UI
                tvRatingScore.setText("⭐ " + avgString);
                tvRatingCount.setText("(" + reviews.size() + " đánh giá)");
            }

            @Override
            public void onFailure(Exception e) {
                // Lỗi thì thôi, để mặc định
            }
        });
        tvViewReviews.setOnClickListener(v -> {
            // Mở màn hình Xem danh sách đánh giá
            Intent intent = new Intent(ProductDetailActivity.this, ReviewListActivity.class);
            intent.putExtra("PRODUCT_ID", currentProduct.getId());
            startActivity(intent);
        });

    }
}