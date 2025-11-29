package com.example.duan1.Adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide; // Đừng quên import Glide
import com.example.duan1.R;
import com.example.duan1.model.Product;

import java.util.List;
import java.util.Locale;

public class AdminProductAdapter extends RecyclerView.Adapter<AdminProductAdapter.AdminProductViewHolder> {

    private Context context;
    private List<Product> productList;
    private final OnProductActionListener listener;

    // Interface để gửi tín hiệu Sửa/Xóa về Fragment
    public interface OnProductActionListener {
        void onEdit(Product product);
        void onDelete(Product product);
    }

    public AdminProductAdapter(Context context, List<Product> productList, OnProductActionListener listener) {
        this.context = context;
        this.productList = productList;
        this.listener = listener;
    }

    // Hàm cập nhật danh sách khi tìm kiếm
    public void updateList(List<Product> newList) {
        this.productList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AdminProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_product, parent, false);
        return new AdminProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdminProductViewHolder holder, int position) {
        Product product = productList.get(position);
        if (product == null) return;

        // 1. Hiển thị thông tin cơ bản
        holder.tvProductName.setText(product.getProductName()); // Dùng getProductName()

        // Kiểm tra null cho Brand
        if (product.getBrand() != null) {
            holder.tvBrand.setText(product.getBrand());
        } else {
            holder.tvBrand.setText("No Brand");
        }

        // Định dạng giá tiền
        holder.tvPrice.setText(String.format(Locale.US, "$%.2f", product.getPrice()));

        // 2. Xử lý trạng thái kho hàng
        if (product.getQuantity() > 0) {
            holder.tvStockStatus.setText("In Stock (" + product.getQuantity() + ")");
            holder.tvStockStatus.setTextColor(Color.parseColor("#4CAF50")); // Màu Xanh lá
        } else {
            holder.tvStockStatus.setText("Out of Stock");
            holder.tvStockStatus.setTextColor(Color.parseColor("#F44336")); // Màu Đỏ
        }

        // 3. Xử lý hình ảnh bằng Glide
        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            Glide.with(context)
                    .load(product.getImageUrl())
                    .placeholder(R.drawable.product_1) // Ảnh chờ (nhớ thay bằng ảnh có sẵn trong project)
                    .error(R.drawable.product_1)       // Ảnh lỗi
                    .into(holder.imgProduct);
        } else {
            holder.imgProduct.setImageResource(R.drawable.product_1);
        }

        // 4. BẮT SỰ KIỆN CLICK (QUAN TRỌNG NHẤT)

        // Nút Sửa
        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEdit(product);
            }
        });

        // Nút Xóa
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDelete(product);
            }
        });
    }

    @Override
    public int getItemCount() {
        return productList != null ? productList.size() : 0;
    }

    // ViewHolder ánh xạ các View từ XML
    public static class AdminProductViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct, btnEdit, btnDelete;
        TextView tvBrand, tvProductName, tvPrice, tvStockStatus;
        CardView cvImageContainer;

        public AdminProductViewHolder(@NonNull View itemView) {
            super(itemView);
            // Các ID này phải khớp với file item_admin_product.xml
            imgProduct = itemView.findViewById(R.id.imgProduct);
            tvBrand = itemView.findViewById(R.id.tvBrand);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvStockStatus = itemView.findViewById(R.id.tvStockStatus);

            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            cvImageContainer = itemView.findViewById(R.id.cvImageContainer);
        }
    }
}