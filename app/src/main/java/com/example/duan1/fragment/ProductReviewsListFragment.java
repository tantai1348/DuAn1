package com.example.duan1.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.duan1.R;
import com.example.duan1.Adapter.ProductReviewAdapter;
import com.example.duan1.model.Product;
import com.example.duan1.model.Review;
import com.example.duan1.model.DBManager;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Fragment hiển thị danh sách các đánh giá (Reviews) đã có của MỘT sản phẩm cụ thể.
 */
public class ProductReviewsListFragment extends Fragment {

    private static final String TAG = "ReviewsListFragment";
    private static final String ARG_PRODUCT = "PRODUCT_DATA";

    private ImageView imgBack;
    private TextView tvProductNameHeader;
    private RecyclerView recyclerViewReviews;

    private Product product;
    private ProductReviewAdapter reviewAdapter;

    public static ProductReviewsListFragment newInstance(Product product) {
        ProductReviewsListFragment fragment = new ProductReviewsListFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_PRODUCT, product);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            product = (Product) getArguments().getSerializable(ARG_PRODUCT);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_product_list_review, container, false);

        initViews(view);

        if (product != null) {
            loadReviewsData(product);
        } else {
            Toast.makeText(getContext(), "Không tìm thấy thông tin sản phẩm!", Toast.LENGTH_LONG).show();
            Log.e(TAG, "Lỗi: Product data is null.");
        }

        setupListeners();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (product != null) {
            // Tải lại dữ liệu khi Fragment được tiếp tục (để hiển thị đánh giá mới nhất)
            loadReviewsData(product);
        }
    }

    private void initViews(View view) {
        imgBack = view.findViewById(R.id.imgBack);
        tvProductNameHeader = view.findViewById(R.id.tvTieuDe);
        recyclerViewReviews = view.findViewById(R.id.recyclerViewProductsToReview);

        if (tvProductNameHeader != null && product != null) {
            tvProductNameHeader.setText("Đánh giá: " + product.getProductName());
        } else if (tvProductNameHeader != null) {
            tvProductNameHeader.setText("Danh sách đánh giá");
        }
    }

    private void loadReviewsData(Product product) {
        List<Review> reviewsList = new ArrayList<>();

        if (product != null) {
            reviewsList = DBManager.getInstance().getReviewsForProduct(product.getId());
        }

        Log.d(TAG, "Số lượng đánh giá đã tải: " + reviewsList.size());

        if (recyclerViewReviews != null && getContext() != null) {
            recyclerViewReviews.setLayoutManager(new LinearLayoutManager(getContext()));

            if (reviewAdapter == null) {
                reviewAdapter = new ProductReviewAdapter(reviewsList);
                recyclerViewReviews.setAdapter(reviewAdapter);
            } else {
                // Giả định Adapter không có phương thức updateData riêng, dùng notifyDataSetChanged()
                // Cần đảm bảo list bên trong Adapter được cập nhật nếu muốn dùng notify
                // Nếu không, bạn cần tạo phương thức updateData(List<Review> newReviews) trong ProductReviewAdapter
                // TẠM DÙNG:
                reviewAdapter = new ProductReviewAdapter(reviewsList);
                recyclerViewReviews.setAdapter(reviewAdapter);
            }

            if (reviewsList.isEmpty()) {
                Toast.makeText(getContext(), "Sản phẩm chưa có đánh giá nào.", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void setupListeners() {
        if (imgBack != null) {
            imgBack.setOnClickListener(v -> {
                if (getParentFragmentManager() != null) {
                    // Kiểm tra nếu có Fragment nào trong Back Stack để quay lại nội bộ
                    if (getParentFragmentManager().getBackStackEntryCount() > 0) {
                        getParentFragmentManager().popBackStack();
                    } else if (getActivity() != null) {
                        // ✅ Nếu không còn Fragment nào để pop, đóng Activity hiện tại (MainActivity)
                        getActivity().finish();
                    }
                }
            });
        }
    }
}