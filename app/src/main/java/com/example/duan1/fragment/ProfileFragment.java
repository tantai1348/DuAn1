package com.example.duan1.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.duan1.R;
import com.example.duan1.activity.DangNhapActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileFragment extends Fragment {

    private View mView;
    private TextView tvUserName, tvUserEmail;

    // Khai báo Views cho các mục menu
    private LinearLayout layoutEditProfile, layoutOrderHistory, layoutFavorites,
            layoutRatings, layoutSettings, layoutLogout;
    private ImageView btnBack;

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    // Giả định ID của FrameLayout container trong Activity chính của bạn
    private static final int FRAGMENT_CONTAINER_ID = com.example.duan1.R.id.frame_layout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mView = inflater.inflate(R.layout.fragment_profile, container, false);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initUi();
        getUserInfo();
        initListener();

        return mView;
    }

    // --- Khởi tạo Views và Dữ liệu ---

    private void initUi() {
        tvUserName = mView.findViewById(R.id.tvUserName);
        tvUserEmail = mView.findViewById(R.id.tvUserEmail);

        // Ánh xạ tất cả các mục menu
        layoutEditProfile = mView.findViewById(R.id.layoutEditProfile);
        layoutOrderHistory = mView.findViewById(R.id.layoutOrderHistory);
        layoutFavorites = mView.findViewById(R.id.layoutFavorites);
        layoutRatings = mView.findViewById(R.id.layoutRatings);
        layoutSettings = mView.findViewById(R.id.layoutSettings);
        layoutLogout = mView.findViewById(R.id.layoutLogout);
        btnBack = mView.findViewById(R.id.btnBack);
    }

    private void getUserInfo() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            tvUserName.setText("Khách");
            tvUserEmail.setText("Chưa đăng nhập");
            return;
        }

        tvUserEmail.setText(user.getEmail());

        db.collection("user").document(user.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String name = documentSnapshot.getString("name");
                        tvUserName.setText(name != null ? name : "Người dùng");
                    } else {
                        tvUserName.setText("Người dùng");
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getActivity(), "Lỗi tải thông tin!", Toast.LENGTH_SHORT).show();
                    tvUserName.setText("Người dùng");
                });
    }

    // --- Logic Chuyển Fragment ---

    /**
     * Phương thức chung để chuyển sang Fragment mới.
     * @param fragment Fragment mới cần hiển thị
     * @param tag Tag (tên) của Fragment để thêm vào Back Stack
     */
    private void navigateToFragment(Fragment fragment, String tag) {
        if (getParentFragmentManager() != null) {
            getParentFragmentManager().beginTransaction()
                    .replace(FRAGMENT_CONTAINER_ID, fragment)
                    .addToBackStack(tag)
                    .commit();
        }
    }

    private void initListener() {
        // Nút Back (Chỉ hoạt động nếu ProfileFragment được push vào stack)
        btnBack.setOnClickListener(v -> {
            if (getParentFragmentManager() != null) {
                // Quay lại Fragment trước đó
                getParentFragmentManager().popBackStack();
            }
        });

        // 1. Sửa thông tin
        layoutEditProfile.setOnClickListener(v -> {
            // Thay thế bằng EditProfileFragment.newInstance() nếu có
            Toast.makeText(getActivity(), "Chuyển đến màn hình Sửa thông tin", Toast.LENGTH_SHORT).show();
        });

        // 2. ✅ Lịch sử mua hàng (HÓA ĐƠN)
        layoutOrderHistory.setOnClickListener(v -> {
            // Gọi InvoiceFragment đã tạo
            navigateToFragment(new fragment_invoice(), "fragment_invoice");
        });

        // 3. Sản phẩm yêu thích
        layoutFavorites.setOnClickListener(v -> {
            // Thay thế bằng FavoritesFragment.newInstance() nếu có
            Toast.makeText(getActivity(), "Chuyển đến màn hình Sản phẩm yêu thích", Toast.LENGTH_SHORT).show();
        });

        // 4. ✅ Đánh giá sản phẩm (DANH SÁCH CHỜ ĐÁNH GIÁ)
        layoutRatings.setOnClickListener(v -> {
            // Gọi ProductListToReviewFragment đã tạo
            navigateToFragment(new ProductListToReviewFragment(), "ProductListToReview");
        });

        // 5. Cài Đặt
        layoutSettings.setOnClickListener(v -> {
            // Thay thế bằng SettingsFragment.newInstance() nếu có
            Toast.makeText(getActivity(), "Chuyển đến màn hình Cài Đặt", Toast.LENGTH_SHORT).show();
        });

        // 6. Đăng xuất
        layoutLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(getActivity(), DangNhapActivity.class);
            // Xóa tất cả các Activity khỏi stack và bắt đầu Activity mới
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            if (getActivity() != null) {
                getActivity().finish();
            }
        });
    }
}