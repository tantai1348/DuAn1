package com.example.duan1.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar; // ✅ Import RatingBar
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.duan1.R;
import com.example.duan1.model.Product;

import java.util.Locale;

public class ReviewFragment extends Fragment {

    // Views
    private ImageView imgBack;
    private TextView tvProductName, tvProductBrand, tvRatingStatus;
    private EditText etReviewText;
    private Button btnSubmitReview;
    private ImageView imgProductReview;
    private RatingBar ratingBarProduct; // ✅ Khai báo RatingBar mới

    // Data
    private int currentRating = 0; // Số sao đã chọn (từ 1 đến 5)
    private Product productToReview;

    private static final String ARG_PRODUCT = "PRODUCT_DATA";

    public ReviewFragment() {
        // Cần có constructor rỗng
    }

    public static ReviewFragment newInstance(Product product) {
        ReviewFragment fragment = new ReviewFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_PRODUCT, product);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Sử dụng layout fragment_review (đã được cập nhật RatingBar)
        return inflater.inflate(R.layout.fragment_review, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        loadProductData();
        setupRatingLogic();
        setupListeners();
        updateRatingStatus(currentRating); // Hiển thị trạng thái ban đầu
    }

    private void initViews(View view) {
        imgBack = view.findViewById(R.id.imgBack);
        tvProductName = view.findViewById(R.id.tvProductName);
        tvProductBrand = view.findViewById(R.id.tvProductBrand);
        tvRatingStatus = view.findViewById(R.id.tvRatingStatus);
        etReviewText = view.findViewById(R.id.etReviewText);
        btnSubmitReview = view.findViewById(R.id.btnSubmitReview);
        imgProductReview = view.findViewById(R.id.imgProductReview);

        // ✅ Ánh xạ RatingBar mới
        ratingBarProduct = view.findViewById(R.id.ratingBarProduct);

        // ❌ Loại bỏ: starList = new ArrayList<>(); (Không cần quản lý 5 ImageView nữa)
    }

    private void loadProductData() {
        if (getArguments() != null) {
            productToReview = (Product) getArguments().getSerializable(ARG_PRODUCT);

            if (productToReview != null) {
                tvProductName.setText(productToReview.getName());
                tvProductBrand.setText(productToReview.getBrand());
                // ✅ Load ảnh (Giả định R.drawable.product_placeholder đã có)
                imgProductReview.setImageResource(productToReview.getImageResource());
            }
        }
    }

    /**
     * ✅ LOGIC MỚI: Sử dụng RatingBar.setOnRatingBarChangeListener để bắt sự kiện chọn sao.
     * Bỏ logic lặp qua 5 ImageView cũ.
     */
    private void setupRatingLogic() {
        ratingBarProduct.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            @Override
            public void onRatingChanged(RatingBar ratingBar, float rating, boolean fromUser) {
                if (fromUser) {
                    // RatingBar trả về float, ta lấy phần nguyên
                    currentRating = (int) rating;
                    updateRatingStatus(currentRating);
                }
            }
        });
    }

    /**
     * ✅ HÀM CẬP NHẬT TRẠNG THÁI TEXT (Thay thế phần switch trong updateStarUI cũ)
     */
    private void updateRatingStatus(int rating) {
        switch (rating) {
            case 1: tvRatingStatus.setText("Tệ (1/5)"); break;
            case 2: tvRatingStatus.setText("Không hài lòng (2/5)"); break;
            case 3: tvRatingStatus.setText("Bình thường (3/5)"); break;
            case 4: tvRatingStatus.setText("Hài lòng (4/5)"); break;
            case 5: tvRatingStatus.setText("Tuyệt vời (5/5)"); break;
            default: tvRatingStatus.setText("(Vui lòng chọn sao)"); break;
        }
    }

    private void setupListeners() {
        // Nút Back
        imgBack.setOnClickListener(v -> {
            if (getParentFragmentManager() != null) {
                // Quay lại màn hình trước (ProductDetailActivity)
                getParentFragmentManager().popBackStack();
            }
        });

        // Nút Gửi đánh giá
        btnSubmitReview.setOnClickListener(v -> {
            String reviewContent = etReviewText.getText().toString().trim();

            if (currentRating == 0) {
                Toast.makeText(getContext(), "Vui lòng chọn số sao trước khi gửi!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (productToReview != null) {
                // 1. Cập nhật đánh giá vào Model (Giữ lại đánh giá trước)
                productToReview.addReview(currentRating);

                // 2. TODO: Gửi dữ liệu lên Server/Firebase/DB tại đây

                Toast.makeText(getContext(),
                        "Đã gửi đánh giá thành công! Điểm trung bình mới: "
                                + String.format(Locale.US, "%.1f", productToReview.getRating()),
                        Toast.LENGTH_LONG).show();
            }

            // 3. Quay lại màn hình chi tiết sản phẩm
            if (getParentFragmentManager() != null) {
                getParentFragmentManager().popBackStack();
            }
        });
    }
}