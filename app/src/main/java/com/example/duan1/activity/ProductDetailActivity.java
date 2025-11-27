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

import com.example.duan1.R;
import com.example.duan1.model.Product;
import com.example.duan1.model.OrderItem; // Cần import OrderItem
 import com.example.duan1.activity.CartManager;// ✅ Đã thêm import CartManager

import java.util.List;
import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {

    // Views
    private ImageView imgProductDetail, imgBack, imgFavorite, imgCart;
    private ImageView btnDecrease, btnIncrease;
    private TextView tvProductNameDetail, tvPrice, tvQuantity, tvDescription;
    private TextView tvRatingScore, tvRatingCount, tvBrand, tvOrigin, tvViewReviews;
    private Spinner spinnerSize;

    // THÊM CARDVIEW CHO CÁC NÚT Ở DƯỚI
    private CardView btnAddToCart, btnBuyNow;

    // Data
    private Product currentProduct;
    private int quantity = 1;
    private boolean isFavorite = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        initViews();
        loadProductData();
        setupListeners();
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

        tvRatingScore = findViewById(R.id.tvRatingScore);
        tvRatingCount = findViewById(R.id.tvRatingCount);
        tvBrand = findViewById(R.id.tvBrand);
        tvOrigin = findViewById(R.id.tvOrigin);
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

        imgProductDetail.setImageResource(currentProduct.getImageResource());

        tvProductNameDetail.setText(currentProduct.getName());
        tvDescription.setText(currentProduct.getDescription());

        updatePrice();

        tvRatingScore.setText(String.format(Locale.US, "⭐ %.1f", currentProduct.getRating()));
        tvRatingCount.setText(String.format(Locale.US, "(%d)", currentProduct.getRatingCount()));
        tvBrand.setText(currentProduct.getBrand());
        tvOrigin.setText(currentProduct.getOrigin());

        setupSizeSpinner(currentProduct.getAvailableSizes());
    }

    private void updatePrice() {
        if (currentProduct == null) {
            return;
        }

        double basePrice = currentProduct.getPrice();
        double totalPrice = basePrice * quantity;

        tvPrice.setText(String.format(Locale.US, "Giá: $%.2f", totalPrice));
    }

    private void setupSizeSpinner(List<String> sizes) {
        if (sizes == null || sizes.isEmpty()) {
            if (spinnerSize.getParent() instanceof View) {
                ((View) spinnerSize.getParent()).setVisibility(View.GONE);
            } else {
                spinnerSize.setVisibility(View.GONE);
            }
            return;
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                sizes
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinnerSize.setAdapter(adapter);
    }

    private void setupListeners() {
        // Nút back
        imgBack.setOnClickListener(v -> finish());

        // Nút favorite
        imgFavorite.setOnClickListener(v -> {
            isFavorite = !isFavorite;
            Toast.makeText(this,
                    isFavorite ? "Đã thêm vào yêu thích" : "Đã xóa khỏi yêu thích",
                    Toast.LENGTH_SHORT).show();
        });

        // ✅ Nút giỏ hàng: CHUYỂN QUA MAINACTIVITY
        imgCart.setOnClickListener(v -> {
            Intent intent = new Intent(ProductDetailActivity.this, MainActivity.class);
            intent.putExtra("NAVIGATE_TO", "CART");
            startActivity(intent);
        });

        // Nút Xem đánh giá
        tvViewReviews.setOnClickListener(v -> {
            Toast.makeText(this, "Mở màn hình đánh giá", Toast.LENGTH_SHORT).show();
        });

        // Giảm số lượng
        btnDecrease.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                tvQuantity.setText(String.valueOf(quantity));
                updatePrice();
            }
        });

        // Tăng số lượng
        btnIncrease.setOnClickListener(v -> {
            if (quantity < 99) {
                quantity++;
                tvQuantity.setText(String.valueOf(quantity));
                updatePrice();
            }
        });

        // ✅ Nút thêm vào giỏ hàng (CardView) - LƯU DỮ LIỆU VÀO CARTMANAGER
        btnAddToCart.setOnClickListener(v -> {
            String selectedSize = "N/A";
            if(spinnerSize.getSelectedItem() != null) {
                selectedSize = spinnerSize.getSelectedItem().toString();
            }

            // 1. TẠO ĐỐI TƯỢNG ORDERITEM
            OrderItem newItem = new OrderItem(
                    currentProduct,
                    quantity,
                    selectedSize,
                    currentProduct.getPrice() * quantity
            );

            // 2. LƯU VÀO CARTMANAGER STATIC
            CartManager.cartList.add(newItem);

            Toast.makeText(this,
                    "Đã thêm " + quantity + " " + currentProduct.getName() + " (" + selectedSize + ") vào giỏ hàng",
                    Toast.LENGTH_SHORT).show();
        });

        // Nút mua ngay (CardView)
        btnBuyNow.setOnClickListener(v -> {
            String selectedSize = "N/A";
            if(spinnerSize.getSelectedItem() != null) {
                selectedSize = spinnerSize.getSelectedItem().toString();
            }

            Toast.makeText(this,
                    "Mua ngay " + quantity + " sản phẩm (" + selectedSize + ")",
                    Toast.LENGTH_SHORT).show();
        });
    }
}