package com.example.duan1.fragment;

import android.content.Intent;
import android.os.Bundle;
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
import com.example.duan1.Adapter.ProductToReviewAdapter;
import com.example.duan1.model.Product;
import com.example.duan1.model.DBManager; // Import DBManager để tải data từ DB

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Fragment hiển thị danh sách các sản phẩm mà người dùng đã mua nhưng chưa đánh giá.
 */
public class ProductListToReviewFragment extends Fragment implements ProductToReviewAdapter.OnItemClickListener {

    private ImageView imgBack;
    private TextView tvTieuDe;
    private RecyclerView recyclerViewProductsToReview;
    private static final int FRAGMENT_CONTAINER_ID = R.id.frame_layout;

    private List<Product> productsToReview;
    private ProductToReviewAdapter adapter;
    private String currentCustomerId;

    // HẰNG SỐ QUAN TRỌNG ĐỂ KHỞI TẠO REVIEWFRAGMENT
    private static final String MOCK_INVOICE_ID = "INV_FOR_REVIEW_MOCK";
    private static final String DEFAULT_CUSTOMER_ID = "CUST_KH_123";

    public static ProductListToReviewFragment newInstance() {
        return new ProductListToReviewFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_product_list_review, container, false);
        initViews(view);
        getCustomerIDFromIntent();
        loadData(); // PHƯƠNG THỨC NÀY TẢI DỮ LIỆU VÀ CÀI ĐẶT ADAPTER
        setupListeners();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData(); // Tải lại dữ liệu khi quay lại (sau khi đánh giá xong)
    }

    private void initViews(View view) {
        imgBack = view.findViewById(R.id.imgBack);
        tvTieuDe = view.findViewById(R.id.tvTieuDe);
        recyclerViewProductsToReview = view.findViewById(R.id.recyclerViewProductsToReview);
        if (tvTieuDe != null) {
            tvTieuDe.setText("Sản phẩm chờ đánh giá");
        }
    }

    private void getCustomerIDFromIntent() {
        if (getActivity() != null) {
            currentCustomerId = getActivity().getIntent().getStringExtra("CUSTOMER_ID");
            getActivity().getIntent().removeExtra("CUSTOMER_ID");
        }
        if (currentCustomerId == null) {
            currentCustomerId = DEFAULT_CUSTOMER_ID;
        }
    }

    // --- PHƯƠNG THỨC TẢI DỮ LIỆU (BỊ THIẾU TRONG CODE CŨ) ---
    private void loadData() {
        List<Product> productsFromDB = null;

        // 1. Tải dữ liệu từ DB (Sử dụng Customer ID)
        if (currentCustomerId != null) {
            productsFromDB = DBManager.getInstance().getProductsToReview(currentCustomerId);
        }

        // 2. Cập nhật danh sách
        if (productsFromDB != null) {
            productsToReview = productsFromDB;
        } else {
            // Dùng dữ liệu giả định nếu DB trả về null (Chỉ trong trường hợp thử nghiệm)
            productsToReview = new ArrayList<>();
        }

        if (productsToReview.isEmpty()) {
            // Nếu không có sản phẩm nào chờ đánh giá (Kể cả sản phẩm vừa mua)
            Toast.makeText(getContext(), "Không có sản phẩm nào chờ đánh giá.", Toast.LENGTH_LONG).show();
        }

        // 3. Thiết lập/Cập nhật RecyclerView
        if (recyclerViewProductsToReview != null && getContext() != null) {
            if (adapter == null) {
                recyclerViewProductsToReview.setLayoutManager(new LinearLayoutManager(getContext()));
                adapter = new ProductToReviewAdapter(getContext(), productsToReview, this);
                recyclerViewProductsToReview.setAdapter(adapter);
            } else {
                // Giả định ProductToReviewAdapter có phương thức updateDataAndNotify()
                adapter.updateDataAndNotify(productsToReview);
            }
        }
    }

    private void setupListeners() {
        imgBack.setOnClickListener(v -> {
            if (getParentFragmentManager() != null) {
                getParentFragmentManager().popBackStack();
            }
        });
    }

    // --- PHƯƠNG THỨC XỬ LÝ CLICK (Quan trọng để mở màn hình đánh giá) ---
    @Override
    public void onReviewButtonClick(Product product) {
        openReviewFragment(product);
    }

    private void openReviewFragment(Product product) {
        if (getParentFragmentManager() != null) {

            String finalCustomerId = (currentCustomerId != null) ? currentCustomerId : DEFAULT_CUSTOMER_ID;

            ReviewFragment reviewFragment = ReviewFragment.newInstance(
                    product,
                    MOCK_INVOICE_ID, // MaHD giả định
                    finalCustomerId
            );

            getParentFragmentManager().beginTransaction()
                    .replace(FRAGMENT_CONTAINER_ID, reviewFragment)
                    .addToBackStack("ReviewFragment")
                    .commit();
        }
    }
}