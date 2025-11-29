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

import com.example.duan1.activity.MainActivity; // ✅ Cần import MainActivity
import com.example.duan1.R;
import com.example.duan1.model.Product;
import com.example.duan1.model.OrderItem;
import com.example.duan1.activity.CartManager;

import java.util.List;
import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {

    // Views
    private ImageView imgProductDetail, imgBack, imgFavorite, imgCart;
    private ImageView btnDecrease, btnIncrease;
    private TextView tvProductNameDetail, tvPrice, tvQuantity, tvDescription;
    private TextView tvRatingScore, tvRatingCount, tvBrand, tvOrigin, tvViewReviews;
    private Spinner spinnerSize;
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

    /**
     * Phương thức quan trọng để cập nhật điểm đánh giá sau khi quay lại từ ReviewFragment.
     * Vì ProductDetailActivity và ReviewFragment cùng chia sẻ một đối tượng Product (currentProduct),
     * các thay đổi trong ReviewFragment sẽ được phản ánh tại đây.
     */
    @Override
    protected void onResume() {
        super.onResume();
        updateRatingUI(); // ✅ Cập nhật lại điểm đánh giá và số lượng sau khi quay lại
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

        // Ánh xạ các thành phần liên quan đến Rating
        tvRatingScore = findViewById(R.id.tvRatingScore);
        tvRatingCount = findViewById(R.id.tvRatingCount);
        tvBrand = findViewById(R.id.tvBrand);
        tvOrigin = findViewById(R.id.tvOrigin);
        tvViewReviews = findViewById(R.id.tvViewReviews); // Nút chuyển sang đánh giá

        spinnerSize = findViewById(R.id.spinnerSize);

        btnAddToCart = findViewById(R.id.btnAddToCart);
        btnBuyNow = findViewById(R.id.btnBuyNow);
    }


    private void loadProductData() {
        // Lấy dữ liệu sản phẩm từ Intent
        currentProduct = (Product) getIntent().getSerializableExtra("PRODUCT_DETAIL");

        if (currentProduct == null) {
            Toast.makeText(this, "Lỗi: Không tìm thấy sản phẩm", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        imgProductDetail.setImageResource(currentProduct.getImageResource());
        tvProductNameDetail.setText(currentProduct.getName());
        tvDescription.setText(currentProduct.getDescription());

        // Cập nhật UI lần đầu
        updatePrice();
        updateRatingUI(); // Hiển thị điểm rating ban đầu

        tvBrand.setText(currentProduct.getBrand());
        tvOrigin.setText(currentProduct.getOrigin());

        setupSizeSpinner(currentProduct.getAvailableSizes());
    }

    /**
     * Hàm riêng biệt để cập nhật điểm đánh giá và số lượng đánh giá.
     */
    private void updateRatingUI() {
        if (currentProduct == null) {
            return;
        }
        // Hiển thị điểm rating (làm tròn 1 chữ số thập phân)
        tvRatingScore.setText(String.format(Locale.US, "⭐ %.1f", currentProduct.getRating()));
        // Hiển thị số lượng đánh giá
        tvRatingCount.setText(String.format(Locale.US, "(%d)", currentProduct.getRatingCount()));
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
            // Ẩn Spinner nếu không có size
            View parent = (View) spinnerSize.getParent();
            if (parent != null) {
                parent.setVisibility(View.GONE);
            }
            spinnerSize.setVisibility(View.GONE);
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

        // Nút favorite (Chưa có logic lưu trữ)
        imgFavorite.setOnClickListener(v -> {
            isFavorite = !isFavorite;
            // TODO: Cập nhật UI icon favorite và lưu vào DB/Shared Preferences
            Toast.makeText(this,
                    isFavorite ? "Đã thêm vào yêu thích" : "Đã xóa khỏi yêu thích",
                    Toast.LENGTH_SHORT).show();
        });

        // Nút giỏ hàng: CHUYỂN QUA MAINACTIVITY MỞ CARTFRAGMENT
        imgCart.setOnClickListener(v -> {
            Intent intent = new Intent(ProductDetailActivity.this, MainActivity.class);
            intent.putExtra("NAVIGATE_TO", "CART");
            startActivity(intent);
        });

        /**
         * ✅ Nút Xem đánh giá: CHUYỂN QUA MAINACTIVITY MỞ REVIEWFRAGMENT
         * Truyền đối tượng Product để ReviewFragment có thể cập nhật điểm đánh giá.
         */
        tvViewReviews.setOnClickListener(v -> {
            if (currentProduct != null) {
                Intent intent = new Intent(ProductDetailActivity.this, MainActivity.class);
                intent.putExtra("NAVIGATE_TO", "REVIEW");
                intent.putExtra("PRODUCT_DATA", currentProduct);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Không có dữ liệu sản phẩm để đánh giá", Toast.LENGTH_SHORT).show();
            }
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
            if (quantity < 99) { // Giới hạn 99
                quantity++;
                tvQuantity.setText(String.valueOf(quantity));
                updatePrice();
            }
        });

        // Nút thêm vào giỏ hàng
        btnAddToCart.setOnClickListener(v -> {
            String selectedSize = "N/A";
            if(spinnerSize.getSelectedItem() != null) {
                selectedSize = spinnerSize.getSelectedItem().toString();
            }

            OrderItem newItem = new OrderItem(
                    currentProduct,
                    quantity,
                    selectedSize,
                    currentProduct.getPrice() * quantity
            );

            // TODO: Thay thế CartManager tĩnh bằng DB/ViewModel cho ứng dụng lớn hơn
            CartManager.cartList.add(newItem);

            Toast.makeText(this,
                    "Đã thêm " + quantity + " " + currentProduct.getName() + " (" + selectedSize + ") vào giỏ hàng",
                    Toast.LENGTH_SHORT).show();
        });

        // Nút mua ngay
        btnBuyNow.setOnClickListener(v -> {
            String selectedSize = "N/A";
            if(spinnerSize.getSelectedItem() != null) {
                selectedSize = spinnerSize.getSelectedItem().toString();
            }

            Toast.makeText(this,
                    "Mua ngay " + quantity + " sản phẩm (" + selectedSize + ")",
                    Toast.LENGTH_SHORT).show();
            // TODO: Bắt đầu quy trình thanh toán (Checkout Activity)
        });
    }
}