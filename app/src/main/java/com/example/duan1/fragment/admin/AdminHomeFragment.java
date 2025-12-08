package com.example.duan1.fragment.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.duan1.R;
import com.example.duan1.activity.admin.AdminActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AdminHomeFragment extends Fragment {

    private View mView;
    private LinearLayout llCategoryManagement, llInvoiceManagement, llStatsManagement;
    private TextView tvSeeAllAdmin;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mView = inflater.inflate(R.layout.fragment_home_admin, container, false);
        initUi();
        initListener();
        return mView;
    }

    private void initUi() {
        llCategoryManagement = mView.findViewById(R.id.llCategoryManagement);
        llInvoiceManagement = mView.findViewById(R.id.llInvoiceManagement);
        llStatsManagement = mView.findViewById(R.id.llStatsManagement);
        tvSeeAllAdmin = mView.findViewById(R.id.tvSeeAllAdmin);
    }

    private void initListener() {
        // 1. SỬA LỖI: Click vào Quản lý danh mục -> Chuyển sang AdminCategoryFragment
        llCategoryManagement.setOnClickListener(v -> {
            AdminCategoryFragment categoryFragment = new AdminCategoryFragment();
            // Gọi hàm replaceFragmentWithBackStack từ AdminActivity để có thể ấn Back quay lại
            if (getActivity() instanceof AdminActivity) {
                ((AdminActivity) getActivity()).replaceFragmentWithBackStack(categoryFragment);
            }
        });

        // 2. Click vào Quản lý hóa đơn
        llInvoiceManagement.setOnClickListener(v -> {
            AdminInvoiceFragment invoiceFragment = new AdminInvoiceFragment();
            if (getActivity() instanceof AdminActivity) {
                ((AdminActivity) getActivity()).replaceFragmentWithBackStack(invoiceFragment);
            }
        });

        // 3. Click vào Thống kê (Hiện tại chưa có màn hình này nên để Toast)
        llStatsManagement.setOnClickListener(v -> {
            Toast.makeText(getActivity(), "Chức năng thống kê đang phát triển", Toast.LENGTH_SHORT).show();
        });

        // 4. Click "Xem tất cả" -> Chuyển sang tab Quản lý Sản phẩm ở BottomNav
        tvSeeAllAdmin.setOnClickListener(v -> {
            if (getActivity() != null) {
                BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottomNavAdmin);
                if (bottomNav != null) {
                    bottomNav.setSelectedItemId(R.id.nav_admin_product);
                }
            }
        });
        llStatsManagement.setOnClickListener(v -> {
            AdminStatisticsFragment statsFragment = new AdminStatisticsFragment();
            if (getActivity() instanceof AdminActivity) {
                ((AdminActivity) getActivity()).replaceFragmentWithBackStack(statsFragment);
            }
        });
    }
}