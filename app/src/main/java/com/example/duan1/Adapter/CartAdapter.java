package com.example.duan1.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide; // Nhớ thêm import Glide
import com.example.duan1.R;
import com.example.duan1.model.OrderItem;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private List<OrderItem> cartList;
    private Runnable onUpdateTotal;

    public CartAdapter(List<OrderItem> cartList, Runnable onUpdateTotal) {
        this.cartList = cartList;
        this.onUpdateTotal = onUpdateTotal;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        final OrderItem item = cartList.get(position);
        final int currentPosition = holder.getAbsoluteAdapterPosition();

        // --- 1. SỬA ĐỔI: Load ảnh bằng Glide ---
        // Kiểm tra nếu có link ảnh thì dùng Glide, không thì dùng ảnh mặc định
        if (item.getImageUrl() != null && !item.getImageUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(item.getImageUrl())
                    .placeholder(R.drawable.product_1) // Ảnh chờ khi đang tải
                    .error(R.drawable.product_1)       // Ảnh lỗi nếu link hỏng
                    .into(holder.imgProduct);
        } else {
            holder.imgProduct.setImageResource(R.drawable.product_1);
        }

        holder.tvName.setText(item.getProductName());
        holder.tvVolume.setText(item.getVolume());

        // Hiển thị TỔNG GIÁ item đã được format theo Đô la Mỹ
        holder.tvPrice.setText(formatCurrency(item.getTotalPrice()));

        holder.tvQuantity.setText(String.valueOf(item.getQuantity()));

        // --- Nút Xóa Sản phẩm (tvDelete) ---
        if (holder.tvDelete != null) {
            holder.tvDelete.setOnClickListener(v -> {
                if (currentPosition != RecyclerView.NO_POSITION) {
                    cartList.remove(currentPosition);
                    notifyItemRemoved(currentPosition);
                    notifyItemRangeChanged(currentPosition, cartList.size());
                    onUpdateTotal.run();
                    Toast.makeText(v.getContext(), "Đã xóa sản phẩm", Toast.LENGTH_SHORT).show();
                }
            });
        }

        // --- Nút Giảm số lượng (btnDecrease) ---
        if (holder.btnDecrease != null) {
            holder.btnDecrease.setOnClickListener(v -> {
                if (item.getQuantity() > 1) {
                    item.decreaseQuantity();
                    holder.tvQuantity.setText(String.valueOf(item.getQuantity()));

                    // CẬP NHẬT TỔNG GIÁ ITEM
                    holder.tvPrice.setText(formatCurrency(item.getTotalPrice()));

                    onUpdateTotal.run();
                } else {
                    Toast.makeText(v.getContext(), "Số lượng tối thiểu là 1", Toast.LENGTH_SHORT).show();
                }
            });
        }

        // --- Nút Tăng số lượng (btnIncrease) ---
        if (holder.btnIncrease != null) {
            holder.btnIncrease.setOnClickListener(v -> {
                item.increaseQuantity();
                holder.tvQuantity.setText(String.valueOf(item.getQuantity()));

                // CẬP NHẬT TỔNG GIÁ ITEM
                holder.tvPrice.setText(formatCurrency(item.getTotalPrice()));

                onUpdateTotal.run();
            });
        }
    }

    @Override
    public int getItemCount() {
        return cartList.size();
    }

    // --- Phương thức hỗ trợ định dạng tiền tệ Đô la Mỹ ($) ---
    private String formatCurrency(double amount) {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);
        format.setMaximumFractionDigits(2);
        format.setMinimumFractionDigits(2);
        return format.format(amount);
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct;
        TextView tvName, tvVolume, tvPrice, tvQuantity;
        ImageView tvDelete;
        ImageView btnDecrease, btnIncrease;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            tvName = itemView.findViewById(R.id.tvName);
            tvVolume = itemView.findViewById(R.id.tvVolume);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvDelete = itemView.findViewById(R.id.tvDelete);
            btnDecrease = itemView.findViewById(R.id.btnDecrease);
            btnIncrease = itemView.findViewById(R.id.btnIncrease);
        }
    }
}