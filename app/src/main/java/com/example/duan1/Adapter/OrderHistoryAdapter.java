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

public class OrderHistoryAdapter extends RecyclerView.Adapter<OrderHistoryAdapter.ViewHolder> {

    private Context context;
    private List<Invoice> list;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onClick(Invoice invoice);
    }

    public OrderHistoryAdapter(Context context, List<Invoice> list, OnItemClickListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Invoice invoice = list.get(position);

        // Xử lý ID
        String id = invoice.getId();
        holder.tvInvoiceId.setText("Mã đơn: " + (id.length() > 8 ? id.substring(0,8)+"..." : id));

        holder.tvTotalAmount.setText(String.format(Locale.US, "$%.2f", invoice.getTotalAmount()));

        // Xử lý ngày
        if (invoice.getCreatedDate() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US);
            holder.tvDate.setText(sdf.format(invoice.getCreatedDate()));
        }

        // Xử lý trạng thái (Giống Admin)
        String status = invoice.getStatus();
        holder.tvStatus.setText(getStatusText(status));
        holder.tvStatus.setTextColor(getStatusColor(status));

        holder.itemView.setOnClickListener(v -> listener.onClick(invoice));
    }

    @Override public int getItemCount() { return list.size(); }

    private String getStatusText(String status) {
        if (status == null) return "...";
        switch (status) {
            case "pending": return "Chờ xác nhận";
            case "shipping": return "Đang vận chuyển";
            case "paid": return "Giao thành công";
            case "cancel": return "Đã hủy";
            default: return status;
        }
    }

    private int getStatusColor(String status) {
        if (status == null) return Color.GRAY;
        switch (status) {
            case "pending": return Color.parseColor("#FF9800");
            case "shipping": return Color.parseColor("#2196F3");
            case "paid": return Color.parseColor("#4CAF50");
            case "cancel": return Color.parseColor("#F44336");
            default: return Color.BLACK;
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvStatus, tvInvoiceId, tvTotalAmount;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvInvoiceId = itemView.findViewById(R.id.tvInvoiceId);
            tvTotalAmount = itemView.findViewById(R.id.tvTotalAmount);
        }
    }
}