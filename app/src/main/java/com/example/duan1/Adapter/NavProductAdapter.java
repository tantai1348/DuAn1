package com.example.duan1.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide; // Nhớ thêm import Glide
import com.example.duan1.R;
import com.example.duan1.model.Product;

import java.util.List;
import java.util.Locale;

public class NavProductAdapter extends RecyclerView.Adapter<NavProductAdapter.NavProductViewHolder> {

    private List<Product> productList;
    private OnItemClickListener listener;

    // Interface để xử lý click
    public interface OnItemClickListener {
        void onItemClick(Product product, int position);
    }

    // Setter cho listener
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    // Constructor
    public NavProductAdapter(List<Product> productList) {
        this.productList = productList;
    }

    @NonNull
    @Override
    public NavProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate layout item_navproduct.xml
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_navproduct, parent, false);
        return new NavProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NavProductViewHolder holder, int position) {
        Product product = productList.get(position);
        if (product == null) return;

        // 1. Gán Tên Hãng (Brand)
        if (product.getBrand() != null) {
            holder.tvBrandName.setText(product.getBrand());
        } else {
            holder.tvBrandName.setText("No Brand");
        }

        // 2. Gán Tên sản phẩm (SỬA: getName -> getProductName)
        holder.tvSubName.setText(product.getProductName());

        // 3. Gán Dung tích (Lấy size đầu tiên nếu có)
        if (product.getAvailableSizes() != null && !product.getAvailableSizes().isEmpty()) {
            holder.tvCapacity.setText(product.getAvailableSizes().get(0));
        } else {
            holder.tvCapacity.setText("N/A");
        }

        // 4. Gán Giá tiền
        holder.tvPriceRaw.setText(String.format(Locale.US, "$%.2f", product.getPrice()));

        // 5. Gán Hình ảnh (SỬA: Dùng Glide load URL)
        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(product.getImageUrl())
                    .placeholder(R.drawable.product_1) // Ảnh chờ
                    .error(R.drawable.product_1)       // Ảnh lỗi
                    .into(holder.imgProductRaw);
        } else {
            holder.imgProductRaw.setImageResource(R.drawable.product_1);
        }

        // Xử lý click vào toàn bộ item
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(product, position);
            }
        });

        // Xử lý click vào trái tim (Yêu thích)
        holder.imgHeartItem.setOnClickListener(v -> {
            // Ví dụ: đổi icon trái tim khi click
            holder.imgHeartItem.setImageResource(R.drawable.trai_tim);
        });
    }

    @Override
    public int getItemCount() {
        return productList != null ? productList.size() : 0;
    }

    // Phương thức updateData để hỗ trợ tìm kiếm/lọc

    public void updateData(List<Product> newProductList) {
        this.productList = newProductList;
        notifyDataSetChanged();
    }

    // ViewHolder ánh xạ các view trong item_navproduct.xml
    public static class NavProductViewHolder extends RecyclerView.ViewHolder {
        TextView tvBrandName, tvSubName, tvCapacity, tvPriceRaw;
        ImageView imgProductRaw, imgHeartItem;

        public NavProductViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBrandName = itemView.findViewById(R.id.tvBrandName);
            tvSubName = itemView.findViewById(R.id.tvSubName);
            tvCapacity = itemView.findViewById(R.id.tvCapacity);
            tvPriceRaw = itemView.findViewById(R.id.tvPriceRaw);
            imgProductRaw = itemView.findViewById(R.id.imgProductRaw);
            imgHeartItem = itemView.findViewById(R.id.imgHeartItem);
        }
    }

}