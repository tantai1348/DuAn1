package com.example.duan1.fragment;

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

import com.example.duan1.R;
import com.example.duan1.Adapter.InvoiceAdapter;
import com.example.duan1.model.Invoice;
import com.example.duan1.model.DBManager;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class fragment_invoice extends Fragment implements InvoiceAdapter.OnItemClickListener {

    private RecyclerView recyclerView;
    private InvoiceAdapter adapter;
    private List<Invoice> invoiceList;
    private String currentCustomerId = "CUST_KH_123"; // ID khách hàng giả định
    private static final int FRAGMENT_CONTAINER_ID = R.id.frame_layout; // ID container trong Activity

    public static fragment_invoice newInstance() {
        return new fragment_invoice();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_invoice, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewInvoices);

        loadInvoices();

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new InvoiceAdapter(invoiceList, this);
        recyclerView.setAdapter(adapter);

        // Gắn listener cho các icon (nếu cần)
        view.findViewById(R.id.imgProfile).setOnClickListener(v -> Toast.makeText(getContext(), "Mở Profile", Toast.LENGTH_SHORT).show());

        // Cần đảm bảo rằng sau khi thanh toán, adapter được thông báo (notifyDataSetChanged) nếu fragment vẫn còn tồn tại.

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Tải lại dữ liệu mỗi khi fragment hiển thị lại (để cập nhật sau khi thanh toán hoặc xóa)
        loadInvoices();
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private void loadInvoices() {
        // 1. Tải dữ liệu từ DB (theo MaKH)
        invoiceList = DBManager.getInstance().getInvoices(currentCustomerId);

        // 2. KHÔNG CÓ BƯỚC TẠO DỮ LIỆU GIẢ LẬP NỮA
        if (invoiceList == null) {
            invoiceList = new ArrayList<>();
        }

        if (invoiceList.isEmpty()) {
            Toast.makeText(getContext(), "Không có hóa đơn nào.", Toast.LENGTH_LONG).show();
        }
    }

    // ✅ ĐÃ XÓA PHƯƠNG THỨC createFakeInvoices() VÀ LOGIC GỌI NÓ.

    // Xử lý sự kiện click vào một item Hóa đơn
    @Override
    public void onInvoiceClick(Invoice invoice) {
        // Chuyển đến Fragment Chi tiết Hóa đơn
        if (getParentFragmentManager() != null) {
            fragment_invoice_detail detailFragment = fragment_invoice_detail.newInstance(invoice);

            getParentFragmentManager().beginTransaction()
                    .replace(FRAGMENT_CONTAINER_ID, detailFragment)
                    .addToBackStack(fragment_invoice_detail.class.getSimpleName()) // Thêm vào Back Stack
                    .commit();
        }
    }
}