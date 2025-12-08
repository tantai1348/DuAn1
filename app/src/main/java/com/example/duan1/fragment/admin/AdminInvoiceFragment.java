package com.example.duan1.fragment.admin;

import android.content.Intent; // Nhớ import Intent
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.duan1.Adapter.AdminInvoiceAdapter;
import com.example.duan1.R;
import com.example.duan1.activity.InvoiceDetailActivity; // Import màn hình chi tiết mới
import com.example.duan1.dao.FirestoreCallback;
import com.example.duan1.dao.InvoiceDAO;
import com.example.duan1.model.Invoice;

import java.io.Serializable; // Import để ép kiểu dữ liệu gửi đi
import java.util.ArrayList;
import java.util.List;

public class AdminInvoiceFragment extends Fragment {

    private View mView;
    private RecyclerView rcvInvoices;
    private ImageView btnBack;

    private AdminInvoiceAdapter adapter;
    private List<Invoice> invoiceList;
    private InvoiceDAO invoiceDAO;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mView = inflater.inflate(R.layout.fragment_admin_invoice, container, false);

        initUi();
        invoiceDAO = new InvoiceDAO();
        invoiceList = new ArrayList<>();

        setupRecyclerView();

        // Gọi loadData trong onResume để khi từ màn hình Chi tiết quay lại,
        // trạng thái (status) của đơn hàng được cập nhật mới nhất
        return mView;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    private void initUi() {
        rcvInvoices = mView.findViewById(R.id.rcvInvoices);
        btnBack = mView.findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> {
            if (getActivity() != null) getActivity().onBackPressed();
        });
    }

    private void setupRecyclerView() {
        adapter = new AdminInvoiceAdapter(getContext(), invoiceList, invoice -> {
            // Thay vì hiện Dialog, ta chuyển sang màn hình Chi tiết
            Intent intent = new Intent(getContext(), InvoiceDetailActivity.class);
            // Truyền object Invoice sang (Yêu cầu Invoice phải implements Serializable)
            intent.putExtra("INVOICE_DATA", (Serializable) invoice);

            startActivity(intent);
        });

        rcvInvoices.setLayoutManager(new LinearLayoutManager(getContext()));
        rcvInvoices.setAdapter(adapter);
    }

    private void loadData() {
        invoiceDAO.getAllInvoices(new FirestoreCallback<List<Invoice>>() {
            @Override
            public void onSuccess(List<Invoice> result) {
                invoiceList.clear();
                invoiceList.addAll(result);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(Exception e) {
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Lỗi tải hóa đơn: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}