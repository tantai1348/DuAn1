package com.example.duan1.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.duan1.R;
import com.example.duan1.model.InvoiceDetail;
import java.util.List;
import java.util.Locale;

public class InvoiceDetailAdapter extends RecyclerView.Adapter<InvoiceDetailAdapter.ViewHolder> {
    private List<InvoiceDetail> list;

    // --- 1. THÊM INTERFACE VÀ BIẾN LISTENER ---
    public interface OnProductRateListener {
        void onRate(InvoiceDetail detail);
    }
    private OnProductRateListener rateListener;

    // --- 2. CẬP NHẬT CONSTRUCTOR ĐỂ NHẬN LISTENER ---
    public InvoiceDetailAdapter(List<InvoiceDetail> list, OnProductRateListener rateListener) {
        this.list = list;
        this.rateListener = rateListener;
    }

    // Nếu bạn vẫn còn dùng constructor cũ ở đâu đó, hãy giữ lại (hoặc xóa nếu không dùng)
    public InvoiceDetailAdapter(List<InvoiceDetail> list) {
        this.list = list;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_invoice_detail_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        InvoiceDetail item = list.get(position);
        holder.tvProductName.setText(item.getProductName());
        holder.tvVolume.setText("Size: " + (item.getVolume() != null ? item.getVolume() : "N/A"));
        holder.tvQuantity.setText("x" + item.getQuantity());
        holder.tvPrice.setText(String.format(Locale.US, "$%.2f", item.getTotalPrice()));

        // --- 3. XỬ LÝ SỰ KIỆN CLICK NÚT ĐÁNH GIÁ ---
        // Kiểm tra xem nút btnRate có tồn tại không (tránh lỗi null nếu chưa thêm vào XML)
        if (holder.btnRate != null) {
            holder.btnRate.setOnClickListener(v -> {
                if (rateListener != null) {
                    rateListener.onRate(item);
                }
            });
        }
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvProductName, tvVolume, tvQuantity, tvPrice;
        TextView btnRate; // --- 4. KHAI BÁO NÚT ĐÁNH GIÁ ---

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvVolume = itemView.findViewById(R.id.tvVolume);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvPrice = itemView.findViewById(R.id.tvPrice);

            // --- 5. ÁNH XẠ NÚT ĐÁNH GIÁ ---
            // Đảm bảo bạn đã thêm TextView có id btnRate vào file item_invoice_detail_product.xml
            btnRate = itemView.findViewById(R.id.btnRate);
        }
    }
}