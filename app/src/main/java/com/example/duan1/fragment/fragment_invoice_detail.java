package com.example.duan1.fragment;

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
import androidx.appcompat.app.AlertDialog;

import com.example.duan1.R;
import com.example.duan1.Adapter.InvoiceDetailAdapter;
import com.example.duan1.model.Invoice;
import com.example.duan1.model.InvoiceDetail;
import com.example.duan1.model.DBManager;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class fragment_invoice_detail extends Fragment {

    private static final String ARG_INVOICE = "invoice_data";

    private Invoice invoice;

    private ImageView imgBack;
    // Đã bỏ imgEdit
    private ImageView imgDelete;

    private TextView tvDetailInvoiceId;
    private TextView tvDetailInvoiceDate;
    private TextView tvDetailInvoiceStatus;
    private TextView tvDetailTotalAmount;
    private RecyclerView recyclerViewInvoiceDetails;

    private InvoiceDetailAdapter adapter;
    private List<InvoiceDetail> detailList;

    private final NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());


    public static fragment_invoice_detail newInstance(Invoice invoice) {
        fragment_invoice_detail fragment = new fragment_invoice_detail();
        Bundle args = new Bundle();
        args.putSerializable(ARG_INVOICE, invoice);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            invoice = (Invoice) getArguments().getSerializable(ARG_INVOICE);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_invoice_detail, container, false);

        if (invoice == null) {
            Toast.makeText(getContext(), "Không tìm thấy thông tin hóa đơn.", Toast.LENGTH_LONG).show();
            if (getParentFragmentManager() != null) {
                getParentFragmentManager().popBackStack();
            }
            return view;
        }

        initViews(view);
        displayInvoiceInfo();
        loadInvoiceDetails();
        setupRecyclerView();
        setupListeners();

        return view;
    }

    private void initViews(View view) {
        imgBack = view.findViewById(R.id.imgBack);
        // Đã bỏ ánh xạ imgEdit
        imgDelete = view.findViewById(R.id.imgDelete);

        tvDetailInvoiceId = view.findViewById(R.id.tvDetailInvoiceId);
        tvDetailInvoiceDate = view.findViewById(R.id.tvDetailInvoiceDate);
        tvDetailInvoiceStatus = view.findViewById(R.id.tvDetailInvoiceStatus);
        tvDetailTotalAmount = view.findViewById(R.id.tvDetailTotalAmount);
        recyclerViewInvoiceDetails = view.findViewById(R.id.recyclerViewInvoiceDetails);
    }

    private void displayInvoiceInfo() {
        tvDetailInvoiceId.setText("Mã HD: #" + invoice.getInvoiceId());

        if (invoice.getInvoiceDate() != null) {
            tvDetailInvoiceDate.setText("Ngày lập: " + dateFormat.format(invoice.getInvoiceDate()));
        } else {
            tvDetailInvoiceDate.setText("Ngày lập: Không rõ");
        }

        tvDetailInvoiceStatus.setText("Trạng thái: " + invoice.getStatus());
        tvDetailTotalAmount.setText(currencyFormatter.format(invoice.getTotalAmount()));
    }

    private void loadInvoiceDetails() {
        detailList = DBManager.getInstance().getInvoiceDetails(invoice.getInvoiceId());

        if (detailList == null || detailList.isEmpty()) {
            detailList = new ArrayList<>(); // ✅ ĐẢM BẢO DANH SÁCH LÀ TRỐNG NẾU KHÔNG CÓ DỮ LIỆU
            Toast.makeText(getContext(), "Không tìm thấy chi tiết hóa đơn.", Toast.LENGTH_SHORT).show();
        }
    }

    // ✅ ĐÃ XÓA HÀM createFakeDetails()

    private void setupRecyclerView() {
        if (recyclerViewInvoiceDetails != null && getContext() != null) {
            recyclerViewInvoiceDetails.setLayoutManager(new LinearLayoutManager(getContext()));
            adapter = new InvoiceDetailAdapter(getContext(), detailList);
            recyclerViewInvoiceDetails.setAdapter(adapter);
        }
    }

    private void setupListeners() {
        imgBack.setOnClickListener(v -> {
            if (getParentFragmentManager() != null) {
                getParentFragmentManager().popBackStack();
            }
        });

        // LISTENER CHO ICON XÓA
        if (imgDelete != null) {
            imgDelete.setOnClickListener(v -> showDeleteConfirmationDialog());
        }
    }

    // LOGIC XỬ LÝ XÓA HÓA ĐƠN
    private void showDeleteConfirmationDialog() {
        if (getContext() == null || invoice == null) return;

        new AlertDialog.Builder(getContext())
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc chắn muốn xóa hóa đơn #" + invoice.getInvoiceId() + " không? Thao tác này sẽ xóa cả chi tiết và không thể hoàn tác.")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    if (DBManager.getInstance().deleteInvoice(invoice.getInvoiceId())) {
                        Toast.makeText(getContext(), "Đã xóa thành công hóa đơn: " + invoice.getInvoiceId(), Toast.LENGTH_SHORT).show();
                        if (getParentFragmentManager() != null) {
                            getParentFragmentManager().popBackStack();
                        }
                    } else {
                        Toast.makeText(getContext(), "Lỗi: Không thể xóa hóa đơn.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    // ĐÃ XÓA TOÀN BỘ CÁC HÀM LIÊN QUAN ĐẾN SỬA TRẠNG THÁI
}