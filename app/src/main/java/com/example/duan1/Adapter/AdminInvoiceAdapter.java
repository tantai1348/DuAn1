package com.example.duan1.Adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.duan1.R;
import com.example.duan1.model.Invoice;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class AdminInvoiceAdapter extends RecyclerView.Adapter<AdminInvoiceAdapter.InvoiceViewHolder> {

    private Context context;
    private List<Invoice> invoiceList;
    private OnInvoiceClickListener listener;

    public interface OnInvoiceClickListener {
        void onInvoiceClick(Invoice invoice);
    }

    public AdminInvoiceAdapter(Context context, List<Invoice> invoiceList, OnInvoiceClickListener listener) {
        this.context = context;
        this.invoiceList = invoiceList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public InvoiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_invoice, parent, false);
        return new InvoiceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InvoiceViewHolder holder, int position) {
        Invoice invoice = invoiceList.get(position);
        if (invoice == null) return;

        // 1. Hiển thị Mã đơn hàng (Đã sửa lỗi crash)
        String fullId = invoice.getId();
        if (fullId != null && fullId.length() >= 8) {
            // Nếu ID dài, cắt lấy 8 ký tự đầu + "..."
            holder.tvInvoiceId.setText("Mã: " + fullId.substring(0, 8) + "...");
        } else {
            // Nếu ID ngắn hoặc null, hiện nguyên gốc
            holder.tvInvoiceId.setText("Mã: " + (fullId != null ? fullId : "N/A"));
        }

        // 2. Hiển thị Tên khách hàng và Tổng tiền
        holder.tvCustomerName.setText("KH: " + invoice.getCustomerName());
        holder.tvTotalAmount.setText(String.format(Locale.US, "$%.2f", invoice.getTotalAmount()));

        // 3. Hiển thị ngày tháng
        if (invoice.getCreatedDate() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US);
            holder.tvDate.setText(sdf.format(invoice.getCreatedDate()));
        } else {
            holder.tvDate.setText("Vừa xong");
        }

        // 4. Xử lý trạng thái và màu sắc
        String status = invoice.getStatus();
        holder.tvStatus.setText(getStatusText(status));
        holder.tvStatus.setTextColor(getStatusColor(status));

        // 5. Sự kiện click vào item
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onInvoiceClick(invoice);
            }
        });
    }

    @Override
    public int getItemCount() {
        return invoiceList.size();
    }

    // Hàm chuyển đổi mã trạng thái sang tiếng Việt
    private String getStatusText(String status) {
        if (status == null) return "Không rõ";
        switch (status) {
            case "pending": return "Chờ xác nhận";
            case "shipping": return "Đang giao";
            case "paid": return "Đã giao/TT";
            case "cancel": return "Đã hủy";
            default: return status;
        }
    }

    // Hàm lấy màu sắc theo trạng thái
    private int getStatusColor(String status) {
        if (status == null) return Color.GRAY;
        switch (status) {
            case "pending": return Color.parseColor("#FF9800"); // Cam
            case "shipping": return Color.parseColor("#2196F3"); // Xanh dương
            case "paid": return Color.parseColor("#4CAF50"); // Xanh lá
            case "cancel": return Color.parseColor("#F44336"); // Đỏ
            default: return Color.BLACK;
        }
    }

    public static class InvoiceViewHolder extends RecyclerView.ViewHolder {
        TextView tvInvoiceId, tvDate, tvCustomerName, tvTotalAmount, tvStatus;

        public InvoiceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvInvoiceId = itemView.findViewById(R.id.tvInvoiceId);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvCustomerName = itemView.findViewById(R.id.tvCustomerName);
            tvTotalAmount = itemView.findViewById(R.id.tvTotalAmount);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}