package com.example.duan1.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.duan1.R;

import com.example.duan1.model.InvoiceDetail;
import com.example.duan1.model.Product;
import com.example.duan1.model.DBManager;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class InvoiceDetailAdapter extends RecyclerView.Adapter<InvoiceDetailAdapter.InvoiceDetailViewHolder> {

    private final List<InvoiceDetail> detailList;
    private final Context context;

    // Sử dụng Locale Việt Nam để định dạng tiền tệ (VND)
    private final NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

    public InvoiceDetailAdapter(Context context, List<InvoiceDetail> detailList) {
        this.context = context;
        this.detailList = detailList;
    }

    @NonNull
    @Override
    public InvoiceDetailViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_invoice_detail, parent, false);
        return new InvoiceDetailViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InvoiceDetailViewHolder holder, int position) {
        InvoiceDetail detail = detailList.get(position);

        // 1. Lấy thông tin chi tiết sản phẩm từ DB (dùng MaSP)
        Product product = DBManager.getInstance().getProductById(detail.getProductId());

        if (product != null) {
            // Hiển thị Tên sản phẩm
            holder.tvProductNameDetail.setText(product.getProductName());

            // Xử lý hiển thị Dung tích/Kích thước
            // ✅ SỬA LỖI: Gọi getAvailableSizes()
            List<String> sizes = product.getAvailableSizes();
            String sizeText = "Dung tích: ";
            if (sizes != null && !sizes.isEmpty()) {
                sizeText += sizes.get(0); // Lấy kích thước đầu tiên để hiển thị
            } else {
                sizeText += "N/A";
            }
            holder.tvProductVolume.setText(sizeText);

            // Tải ảnh bằng Glide
            String imageUrl = product.getImageUrl();
            if (context != null && imageUrl != null && !imageUrl.isEmpty()) {
                Glide.with(context)
                        .load(imageUrl)
                        .placeholder(R.drawable.nuochoa_nu)
                        .error(R.drawable.nuochoa_nu)
                        .into(holder.imgProductDetail);
            } else {
                holder.imgProductDetail.setImageResource(R.drawable.nuochoa_nu);
            }
        } else {
            // Trường hợp không tìm thấy Product
            holder.tvProductNameDetail.setText("Sản phẩm #" + detail.getProductId() + " (Lỗi)");
            holder.tvProductVolume.setText("Dung tích: Lỗi dữ liệu");
            holder.imgProductDetail.setImageResource(R.drawable.nuochoa_nu);
        }

        // 2. Thông tin từ ChiTietHoaDon
        holder.tvDetailQuantity.setText("Số lượng: " + detail.getQuantity());
        holder.tvDetailUnitPrice.setText("Đơn giá: " + currencyFormatter.format(detail.getUnitPrice()));

        // Tính toán và hiển thị Tổng phụ (SubTotal)
        double subTotal = detail.getQuantity() * detail.getUnitPrice();
        holder.tvDetailSubTotal.setText("Tổng: " + currencyFormatter.format(subTotal));
    }

    @Override
    public int getItemCount() {
        return detailList.size();
    }

    public static class InvoiceDetailViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProductDetail;
        TextView tvProductNameDetail;
        TextView tvProductVolume;
        TextView tvDetailQuantity;
        TextView tvDetailUnitPrice;
        TextView tvDetailSubTotal;

        public InvoiceDetailViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProductDetail = itemView.findViewById(R.id.imgProductDetail);
            tvProductNameDetail = itemView.findViewById(R.id.tvProductNameDetail);
            tvProductVolume = itemView.findViewById(R.id.tvProductVolume);
            tvDetailQuantity = itemView.findViewById(R.id.tvDetailQuantity);
            tvDetailUnitPrice = itemView.findViewById(R.id.tvDetailUnitPrice);
            tvDetailSubTotal = itemView.findViewById(R.id.tvDetailSubTotal);
        }
    }
}