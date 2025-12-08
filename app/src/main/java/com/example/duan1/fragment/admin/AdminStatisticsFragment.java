package com.example.duan1.fragment.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.duan1.Adapter.TopCustomerAdapter;
import com.example.duan1.Adapter.TopProductAdapter;
import com.example.duan1.R;
import com.example.duan1.dao.StatisticsDAO;
import com.example.duan1.model.TopCustomer;
import com.example.duan1.model.TopProduct;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminStatisticsFragment extends Fragment {

    private View mView;
    private TextView tvTotalRevenue, tvOrderCount;
    private ProgressBar progressBarRevenue;
    private RecyclerView rcvTopProducts, rcvTopCustomers;
    private ImageView btnBack;

    private StatisticsDAO statisticsDAO;
    private TopProductAdapter productAdapter;
    private TopCustomerAdapter customerAdapter;
    private List<TopProduct> productList = new ArrayList<>();
    private List<TopCustomer> customerList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mView = inflater.inflate(R.layout.fragment_admin_statistics, container, false);

        initUi();
        setupRecycler();
        loadData();

        return mView;
    }

    private void initUi() {
        tvTotalRevenue = mView.findViewById(R.id.tvTotalRevenue);
        tvOrderCount = mView.findViewById(R.id.tvOrderCount);
        progressBarRevenue = mView.findViewById(R.id.progressBarRevenue);
        rcvTopProducts = mView.findViewById(R.id.rcvTopProducts);
        rcvTopCustomers = mView.findViewById(R.id.rcvTopCustomers);
        btnBack = mView.findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> {
            if(getActivity() != null) getActivity().onBackPressed();
        });
    }

    private void setupRecycler() {
        productAdapter = new TopProductAdapter(productList);
        rcvTopProducts.setLayoutManager(new LinearLayoutManager(getContext()));
        rcvTopProducts.setAdapter(productAdapter);

        customerAdapter = new TopCustomerAdapter(customerList);
        rcvTopCustomers.setLayoutManager(new LinearLayoutManager(getContext()));
        rcvTopCustomers.setAdapter(customerAdapter);
    }

    private void loadData() {
        statisticsDAO = new StatisticsDAO();
        statisticsDAO.getStatistics(new StatisticsDAO.StatsCallback() {
            @Override
            public void onSuccess(double totalRevenue, int totalOrders, List<TopProduct> topProducts, List<TopCustomer> topCustomers) {
                if(getContext() == null) return;

                // 1. Cập nhật Doanh thu
                NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);
                tvTotalRevenue.setText(format.format(totalRevenue));
                tvOrderCount.setText(String.valueOf(totalOrders));

                // Cập nhật biểu đồ (Giả sử mục tiêu là $10,000)
                int progress = (int) ((totalRevenue / 10000) * 100);
                if(progress > 100) progress = 100;
                progressBarRevenue.setProgress(progress);

                // 2. Cập nhật Top Sản phẩm
                productList.clear();
                productList.addAll(topProducts);
                productAdapter.notifyDataSetChanged();

                // 3. Cập nhật Top Khách hàng
                customerList.clear();
                customerList.addAll(topCustomers);
                customerAdapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(Exception e) {
                if(getContext() != null)
                    Toast.makeText(getContext(), "Lỗi tải thống kê: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}