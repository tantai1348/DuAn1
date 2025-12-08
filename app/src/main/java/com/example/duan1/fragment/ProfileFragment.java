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

import com.example.duan1.R;
import com.example.duan1.activity.DangNhapActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileFragment extends Fragment {

    private View mView;
    private TextView tvUserName, tvUserEmail;
    // ⭐ ĐÃ THÊM layoutRatings
    private LinearLayout layoutEditProfile, layoutOrderHistory, layoutLogout, layoutRatings;
    private ImageView btnBack;

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate layout fragment_profile.xml
        mView = inflater.inflate(R.layout.fragment_profile, container, false);

        // Khởi tạo Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initUi();
        getUserInfo(); // Lấy thông tin người dùng từ Firestore
        initListener();

        return mView;
    }

    private void initUi() {
        tvUserName = mView.findViewById(R.id.tvUserName);
        tvUserEmail = mView.findViewById(R.id.tvUserEmail);
        layoutEditProfile = mView.findViewById(R.id.layoutEditProfile);
        layoutOrderHistory = mView.findViewById(R.id.layoutOrderHistory);
        layoutLogout = mView.findViewById(R.id.layoutLogout);
        btnBack = mView.findViewById(R.id.btnBack);

        // ⭐ ÁNH XẠ layoutRatings
        layoutRatings = mView.findViewById(R.id.layoutRatings);
    }

    private void getUserInfo() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            return; // Chưa đăng nhập
        }

        // Hiển thị email ngay lập tức từ Auth
        tvUserEmail.setText(user.getEmail());

        // Lấy tên từ Firestore (collection "user")
        // Cấu trúc dựa trên DangKyActivity
        db.collection("user").document(user.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String name = documentSnapshot.getString("name");
                        tvUserName.setText(name != null ? name : "Người dùng");
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getActivity(), "Lỗi tải thông tin!", Toast.LENGTH_SHORT).show();
                });
    }

    private void initListener() {
        // Xử lý Đăng xuất
        layoutLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(getActivity(), DangNhapActivity.class);
            // Xóa back stack để không thể quay lại bằng nút back
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        // Xử lý Sửa thông tin (Ví dụ)
        layoutEditProfile.setOnClickListener(v -> {
            Toast.makeText(getActivity(), "Chức năng đang phát triển", Toast.LENGTH_SHORT).show();
        });

        // Xử lý Lịch sử đơn hàng
        layoutOrderHistory.setOnClickListener(v -> {
            // Mở màn hình lịch sử
            Intent intent = new Intent(getActivity(), com.example.duan1.activity.OrderHistoryActivity.class);
            startActivity(intent);
        });

        // ⭐ LISTENER CHO ĐÁNH GIÁ SẢN PHẨM: Chuyển hướng đến màn hình Lịch sử Đơn hàng
        layoutRatings.setOnClickListener(v -> {
            // Mở màn hình lịch sử. Từ đó, người dùng có thể chọn đơn hàng đã mua để đánh giá
            Intent intent = new Intent(getActivity(), com.example.duan1.activity.OrderHistoryActivity.class);
            Toast.makeText(getActivity(), "Chọn đơn hàng đã mua để viết đánh giá", Toast.LENGTH_SHORT).show();
            startActivity(intent);
        });


        // Nút Back (Trong Fragment menu chính thì nút này thường ẩn hoặc không làm gì)
        btnBack.setOnClickListener(v -> {
            if (getActivity() != null) {
                // Quay về tab Home nếu muốn
                // ((MainActivity) getActivity()).switchToHome();
            }
        });
    }
}