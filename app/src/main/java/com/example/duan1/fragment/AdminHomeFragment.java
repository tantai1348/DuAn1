package com.example.duan1.fragment.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.duan1.R;

public class AdminHomeFragment extends Fragment {

    private View mView;
    private LinearLayout llCategoryManagement, llInvoiceManagement, llStatsManagement;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate layout fragment_home_admin.xml
        mView = inflater.inflate(R.layout.fragment_home_admin, container, false);

        initUi();
        initListener();

        return mView;
    }

    private void initUi() {
        llCategoryManagement = mView.findViewById(R.id.llCategoryManagement);
        llInvoiceManagement = mView.findViewById(R.id.llInvoiceManagement);
        llStatsManagement = mView.findViewById(R.id.llStatsManagement);

        // Ánh xạ thêm RecyclerView sản phẩm gần đây nếu cần
    }

    private void initListener() {
        llCategoryManagement.setOnClickListener(v -> {
            Toast.makeText(getActivity(), "Mở quản lý danh mục", Toast.LENGTH_SHORT).show();
            // Điều hướng sang Fragment quản lý danh mục
        });

        llInvoiceManagement.setOnClickListener(v -> {
            Toast.makeText(getActivity(), "Mở quản lý hóa đơn", Toast.LENGTH_SHORT).show();
        });

        llStatsManagement.setOnClickListener(v -> {
            Toast.makeText(getActivity(), "Mở thống kê", Toast.LENGTH_SHORT).show();
        });
    }
}