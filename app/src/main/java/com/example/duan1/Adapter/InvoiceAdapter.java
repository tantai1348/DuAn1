package com.example.duan1.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.duan1.R;
import com.example.duan1.model.Invoice;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class InvoiceAdapter extends RecyclerView.Adapter<InvoiceAdapter.InvoiceViewHolder> {

    private final List<Invoice> invoiceList;
    private final OnItemClickListener listener;
    // Định dạng tiền tệ VND (Giả định)
    private final NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    // Interface để xử lý sự kiện click
    public interface OnItemClickListener {
        void onInvoiceClick(Invoice invoice);
    }

    public InvoiceAdapter(List<Invoice> invoiceList, OnItemClickListener listener) {
        this.invoiceList = invoiceList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public InvoiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_invoice, parent, false);
        return new InvoiceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InvoiceViewHolder holder, int position) {
        Invoice invoice = invoiceList.get(position);

        holder.tvInvoiceId.setText("Mã HD: #" + invoice.getInvoiceId());

        if (invoice.getInvoiceDate() != null) {
            holder.tvInvoiceDate.setText("Ngày lập: " + dateFormat.format(invoice.getInvoiceDate()));
        } else {
            holder.tvInvoiceDate.setText("Ngày lập: Không rõ");
        }

        holder.tvInvoiceTotal.setText("Tổng thanh toán: " + currencyFormatter.format(invoice.getTotalAmount()));
        holder.tvInvoiceStatus.setText("Trạng thái: " + invoice.getStatus());

        holder.invoiceItemLayout.setOnClickListener(v -> {
            if (listener != null) {
                listener.onInvoiceClick(invoice);
            }
        });
    }

    @Override
    public int getItemCount() {
        return invoiceList.size();
    }

    public static class InvoiceViewHolder extends RecyclerView.ViewHolder {
        LinearLayout invoiceItemLayout;
        TextView tvInvoiceId;
        TextView tvInvoiceDate;
        TextView tvInvoiceTotal;
        TextView tvInvoiceStatus;

        public InvoiceViewHolder(@NonNull View itemView) {
            super(itemView);
            invoiceItemLayout = itemView.findViewById(R.id.invoiceItemLayout);
            tvInvoiceId = itemView.findViewById(R.id.tvInvoiceId);
            tvInvoiceDate = itemView.findViewById(R.id.tvInvoiceDate);
            tvInvoiceTotal = itemView.findViewById(R.id.tvInvoiceTotal);
            tvInvoiceStatus = itemView.findViewById(R.id.tvInvoiceStatus);
        }
    }
}