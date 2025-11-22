package com.example.duan1.activity;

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
import com.example.duan1.model.Product; // Import model Product

import java.util.List;
import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {

    // Views
    private ImageView imgProductDetail, imgBack, imgFavorite, imgCart;
    private ImageView btnDecrease, btnIncrease;
    private TextView tvProductNameDetail, tvPrice, tvQuantity, tvDescription;
    private TextView tvRatingScore, tvRatingCount, tvBrand, tvOrigin;
    private Spinner spinnerSize;
    private CardView btnAddToCart, btnBuyNow;

    // Data
    private Product currentProduct; // Lưu sản phẩm hiện tại
    private int quantity = 1;
    private boolean isFavorite = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        // Ánh xạ views
        initViews();

        // Nhận dữ liệu từ Intent và hiển thị
        loadProductData();

        // Setup listeners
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

        // Ánh xạ các TextView mới
        tvRatingScore = findViewById(R.id.tvRatingScore);
        tvRatingCount = findViewById(R.id.tvRatingCount);
        tvBrand = findViewById(R.id.tvBrand);
        tvOrigin = findViewById(R.id.tvOrigin);

        spinnerSize = findViewById(R.id.spinnerSize);
        btnAddToCart = findViewById(R.id.btnAddToCart);
        btnBuyNow = findViewById(R.id.btnBuyNow);
    }


    private void loadProductData() {
        // Nhận đối tượng Product từ Intent
        currentProduct = (Product) getIntent().getSerializableExtra("PRODUCT_DETAIL");

        if (currentProduct == null) {
            // Xử lý lỗi nếu không nhận được dữ liệu
            Toast.makeText(this, "Lỗi: Không tìm thấy sản phẩm", Toast.LENGTH_SHORT).show();
            finish(); // Đóng activity
            return;
        }

        // --- Bắt đầu gán dữ liệu thật (KHÔNG CÒN HARDCODE) ---

        // Khi dùng Firebase, bạn sẽ dùng Glide/Picasso ở đây để load ảnh từ URL
        // Glide.with(this).load(currentProduct.getImageUrl()).into(imgProductDetail);
        imgProductDetail.setImageResource(currentProduct.getImageResource()); // Tạm thời dùng local

        tvProductNameDetail.setText(currentProduct.getName());
        tvDescription.setText(currentProduct.getDescription());

        // Hiển thị giá ban đầu (cho số lượng 1)
        updatePrice();

        // Gán dữ liệu cho các trường mới
        tvRatingScore.setText(String.format(Locale.US, "⭐ %.1f", currentProduct.getRating()));
        tvRatingCount.setText(String.format(Locale.US, "(%d)", currentProduct.getRatingCount()));
        tvBrand.setText(currentProduct.getBrand());
        tvOrigin.setText(currentProduct.getOrigin());

        // Setup spinner với danh sách size của sản phẩm này
        setupSizeSpinner(currentProduct.getAvailableSizes());
    }

    /**
     * Tính toán và cập nhật TextView giá tiền dựa trên số lượng hiện tại
     */
    private void updatePrice() {
        if (currentProduct == null) {
            return; // An toàn, tránh lỗi
        }

        // Lấy giá gốc
        double basePrice = currentProduct.getPrice();

        // Tính giá tổng
        double totalPrice = basePrice * quantity;

        // Cập nhật TextView
        tvPrice.setText(String.format(Locale.US, "Giá: $%.2f", totalPrice));
    }

    private void setupSizeSpinner(List<String> sizes) {
        // Kiểm tra xem sản phẩm có size không
        if (sizes == null || sizes.isEmpty()) {
            // Nếu không có, ẩn cả khu vực chọn size đi
            findViewById(R.id.spinnerSize).setVisibility(View.GONE);
            // (Bạn có thể ẩn cả layout cha của nó)
            return;
        }

        // Tạo adapter cho spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                sizes // Sử dụng danh sách size từ đối tượng Product
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        // Set adapter cho spinner
        spinnerSize.setAdapter(adapter);
    }

    private void setupListeners() {
        // Nút back
        imgBack.setOnClickListener(v -> finish());

        // Nút favorite
        imgFavorite.setOnClickListener(v -> {
            isFavorite = !isFavorite;
            // TODO: Cập nhật icon favorite (từ trái tim rỗng sang đặc)
            Toast.makeText(this,
                    isFavorite ? "Đã thêm vào yêu thích" : "Đã xóa khỏi yêu thích",
                    Toast.LENGTH_SHORT).show();
            // TODO: Lưu trạng thái favorite này vào Firebase
        });

        // Nút giỏ hàng
        imgCart.setOnClickListener(v -> {
            // TODO: Chuyển đến màn hình giỏ hàng
            Toast.makeText(this, "Xem giỏ hàng", Toast.LENGTH_SHORT).show();
        });

        // Giảm số lượng
        btnDecrease.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                tvQuantity.setText(String.valueOf(quantity));
                updatePrice(); // Gọi hàm cập nhật giá
            }
        });

        // Tăng số lượng
        btnIncrease.setOnClickListener(v -> {
            if (quantity < 99) { // Giới hạn số lượng
                quantity++;
                tvQuantity.setText(String.valueOf(quantity));
                updatePrice(); // Gọi hàm cập nhật giá
            }
        });

        // Nút thêm vào giỏ hàng
        btnAddToCart.setOnClickListener(v -> {
            String selectedSize = "N/A";
            if(spinnerSize.getSelectedItem() != null) {
                selectedSize = spinnerSize.getSelectedItem().toString();
            }

            Toast.makeText(this,
                    "Đã thêm " + quantity + " " + currentProduct.getName() + " (" + selectedSize + ") vào giỏ hàng",
                    Toast.LENGTH_SHORT).show();

            // TODO: Tạo đối tượng CartItem và thêm vào Firebase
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
            // TODO: Chuyển đến màn hình thanh toán
        });
    }
}