package com.example.duan1.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.duan1.R;
import com.example.duan1.model.Product;
import com.example.duan1.model.Review;
import com.example.duan1.model.DBManager;
import com.bumptech.glide.Glide;

import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

public class ReviewFragment extends Fragment {

    private static final String ARG_PRODUCT = "product";
    private static final String ARG_INVOICE_ID = "invoice_id";
    private static final String ARG_CUSTOMER_ID = "customer_id";

    private Product product;
    private String invoiceId;
    private String customerId;

    private ImageView imgProduct;
    private TextView tvProductName;
    private RatingBar ratingBar;
    private EditText etReviewText;
    private Button btnSubmit;
    private ImageView imgBack;
    private TextView tvRatingStatus;

    public static ReviewFragment newInstance(Product product, String invoiceId, String customerId) {
        ReviewFragment fragment = new ReviewFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_PRODUCT, product);
        args.putString(ARG_INVOICE_ID, invoiceId);
        args.putString(ARG_CUSTOMER_ID, customerId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            product = (Product) getArguments().getSerializable(ARG_PRODUCT);
            invoiceId = getArguments().getString(ARG_INVOICE_ID);
            customerId = getArguments().getString(ARG_CUSTOMER_ID);

            if (invoiceId == null) invoiceId = "INV_DEFAULT_MOCK";
            if (customerId == null) customerId = "USER_DEFAULT_MOCK";
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_review, container, false);
        initViews(view);
        setupProductInfo();
        setupListeners();
        return view;
    }

    private void initViews(View view) {
        imgBack = view.findViewById(R.id.imgBack);
        imgProduct = view.findViewById(R.id.imgProductReview);
        tvProductName = view.findViewById(R.id.tvProductName);
        ratingBar = view.findViewById(R.id.ratingBarProduct);
        tvRatingStatus = view.findViewById(R.id.tvRatingStatus);
        etReviewText = view.findViewById(R.id.etReviewText);
        btnSubmit = view.findViewById(R.id.btnSubmitReview);

        if (tvRatingStatus != null) {
            tvRatingStatus.setText("(Vui lòng chọn sao)");
        }
    }

    private void setupProductInfo() {
        if (product != null && getContext() != null) {
            tvProductName.setText(product.getProductName());

            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                Glide.with(getContext())
                        .load(product.getImageUrl())
                        .placeholder(R.drawable.nuochoa_nu)
                        .error(R.drawable.nuochoa_nu)
                        .into(imgProduct);
            } else {
                imgProduct.setImageResource(R.drawable.nuochoa_nu);
            }
        }
    }


    private void setupListeners() {
        imgBack.setOnClickListener(v -> {
            if (getParentFragmentManager() != null) {
                getParentFragmentManager().popBackStack();
            }
        });

        if (ratingBar != null && tvRatingStatus != null) {
            // ✅ Sửa logic hiển thị status để tương thích với điểm lẻ (float)
            ratingBar.setOnRatingBarChangeListener((ratingBar, rating, fromUser) -> {
                String status;
                if (rating <= 1.0) status = "Rất tệ";
                else if (rating <= 2.0) status = "Tệ";
                else if (rating <= 3.0) status = "Bình thường";
                else if (rating <= 4.0) status = "Tốt";
                else if (rating > 4.0) status = "Tuyệt vời"; // Dùng > 4.0 cho 4.5 và 5.0
                else status = "(Vui lòng chọn sao)";

                // Thêm hiển thị điểm chính xác (ví dụ: "Tuyệt vời (4.5 sao)")
                tvRatingStatus.setText(status + " (" + String.format("%.1f", rating) + " sao)");
            });
        }

        btnSubmit.setOnClickListener(v -> handleSubmitReview());
    }

    private void handleSubmitReview() {
        if (product == null || getContext() == null) {
            Toast.makeText(getContext(), "Lỗi: Không tìm thấy sản phẩm.", Toast.LENGTH_SHORT).show();
            return;
        }

        // ✅ KHÔNG ÉP KIỂU INT NỮA
        float ratingScore = ratingBar.getRating();
        String reviewText = etReviewText.getText().toString().trim();

        if (ratingScore == 0) {
            Toast.makeText(getContext(), "Vui lòng chọn số sao đánh giá.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Tạo đối tượng Review (ratingScore là float/double)
        Review newReview = new Review(
                UUID.randomUUID().toString(),
                product.getId(),
                customerId,
                customerId,
                ratingScore, // ✅ TRUYỀN GIÁ TRỊ FLOAT/DOUBLE
                reviewText,
                new Date()
        );

        boolean saveSuccess = DBManager.getInstance().saveReview(newReview);

        if (saveSuccess) {
            boolean markSuccess = DBManager.getInstance().markProductAsReviewed(invoiceId, product.getId());

            if (markSuccess) {
                Toast.makeText(getContext(), "Đánh giá đã được gửi thành công!", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(getContext(), "Đánh giá đã lưu nhưng không đánh dấu trạng thái.", Toast.LENGTH_LONG).show();
            }

            if (getParentFragmentManager() != null) {
                getParentFragmentManager().popBackStack();
            }
        } else {
            Toast.makeText(getContext(), "Lỗi khi lưu đánh giá. Vui lòng thử lại.", Toast.LENGTH_LONG).show();
        }
    }
}