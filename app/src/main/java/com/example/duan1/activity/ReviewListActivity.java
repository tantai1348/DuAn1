package com.example.duan1.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.duan1.Adapter.ReviewAdapter;
import com.example.duan1.R;
import com.example.duan1.dao.FirestoreCallback;
import com.example.duan1.dao.ReviewDAO;
import com.example.duan1.model.ProductReview;

import java.util.ArrayList;
import java.util.List;

public class ReviewListActivity extends AppCompatActivity {

    private RecyclerView rcvReviews;
    private TextView tvEmpty;
    private ProgressBar progressBar;
    private ImageView btnBack;

    private ReviewDAO reviewDAO;
    private ReviewAdapter adapter;
    private List<ProductReview> list;
    private String productId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_review_list);

        // 1. Nhận ProductId từ Intent
        productId = getIntent().getStringExtra("PRODUCT_ID");
        if (productId == null || productId.isEmpty()) {
            Toast.makeText(this, "Không tìm thấy sản phẩm", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initUi();

        // 2. Setup RecyclerView
        list = new ArrayList<>();
        adapter = new ReviewAdapter(list);
        rcvReviews.setLayoutManager(new LinearLayoutManager(this));
        rcvReviews.setAdapter(adapter);

        // 3. Load dữ liệu
        loadReviews();
    }

    private void initUi() {
        rcvReviews = findViewById(R.id.rcvReviews);
        tvEmpty = findViewById(R.id.tvEmpty);
        progressBar = findViewById(R.id.progressBar);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadReviews() {
        progressBar.setVisibility(View.VISIBLE);
        reviewDAO = new ReviewDAO();

        reviewDAO.getReviewsByProduct(productId, new FirestoreCallback<List<ProductReview>>() {
            @Override
            public void onSuccess(List<ProductReview> result) {
                progressBar.setVisibility(View.GONE);
                list.clear();

                if (result != null && !result.isEmpty()) {
                    list.addAll(result);
                    tvEmpty.setVisibility(View.GONE);
                    rcvReviews.setVisibility(View.VISIBLE);
                } else {
                    tvEmpty.setVisibility(View.VISIBLE);
                    rcvReviews.setVisibility(View.GONE);
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(Exception e) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ReviewListActivity.this, "Lỗi tải đánh giá: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}