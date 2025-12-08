package com.example.duan1.activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.duan1.R;
import com.example.duan1.dao.FirestoreCallback;
import com.example.duan1.dao.ReviewDAO;
import com.example.duan1.model.Product;
import com.example.duan1.model.ProductReview;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class WriteReviewActivity extends AppCompatActivity {

    private ImageView imgProduct, btnBack;
    private TextView tvProductName, tvBrand, tvUserName;
    private RatingBar ratingBar;
    private EditText edtComment;
    private Button btnSubmit;

    private Product product; // Sản phẩm đang được đánh giá
    private ReviewDAO reviewDAO;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_write_review);

        // 1. Nhận dữ liệu sản phẩm từ Intent
        product = (Product) getIntent().getSerializableExtra("PRODUCT_TO_REVIEW");
        if (product == null) {
            finish(); // Nếu không có sản phẩm thì đóng
            return;
        }

        mAuth = FirebaseAuth.getInstance();
        reviewDAO = new ReviewDAO();

        initUi();
        loadData();

        btnSubmit.setOnClickListener(v -> submitReview());
        btnBack.setOnClickListener(v -> finish());
    }

    private void initUi() {
        imgProduct = findViewById(R.id.imgProduct);
        btnBack = findViewById(R.id.btnBack);
        tvProductName = findViewById(R.id.tvProductName);
        tvBrand = findViewById(R.id.tvBrand);
        tvUserName = findViewById(R.id.tvUserName);
        ratingBar = findViewById(R.id.ratingBar);
        edtComment = findViewById(R.id.edtComment);
        btnSubmit = findViewById(R.id.btnSubmit);
    }

    private void loadData() {
        // Hiển thị thông tin sản phẩm
        tvProductName.setText(product.getProductName());
        tvBrand.setText(product.getBrand());
        if (product.getImageUrl() != null) {
            Glide.with(this).load(product.getImageUrl()).into(imgProduct);
        }

        // Hiển thị tên người dùng hiện tại
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            // Nếu bạn lưu tên user trong Firestore thì cần gọi UserDAO để lấy tên
            // Ở đây tạm thời lấy email hoặc tên mặc định
            String displayName = user.getDisplayName();
            tvUserName.setText(displayName != null && !displayName.isEmpty() ? displayName : user.getEmail());
        }
    }

    private void submitReview() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để đánh giá", Toast.LENGTH_SHORT).show();
            return;
        }

        float rating = ratingBar.getRating();
        String comment = edtComment.getText().toString().trim();

        if (rating == 0) {
            Toast.makeText(this, "Vui lòng chọn số sao!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (comment.isEmpty()) {
            Toast.makeText(this, "Vui lòng viết cảm nhận của bạn", Toast.LENGTH_SHORT).show();
            return;
        }

        // Tạo object Review
        ProductReview review = new ProductReview(
                product.getId(),
                user.getUid(),
                user.getEmail(), // Hoặc user name
                rating,
                comment
        );

        // Gửi lên Firebase
        reviewDAO.addReview(review, new FirestoreCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                Toast.makeText(WriteReviewActivity.this, "Cảm ơn bạn đã đánh giá!", Toast.LENGTH_SHORT).show();
                finish(); // Đóng màn hình
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(WriteReviewActivity.this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}