package com.example.duan1.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.duan1.R;
import com.example.duan1.activity.CartManager; // Import CartManager
import com.example.duan1.model.OrderItem;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private List<OrderItem> cartList;
    private Runnable onUpdateTotal; // Callback để báo Fragment tính lại tiền

    public CartAdapter(List<OrderItem> cartList, Runnable onUpdateTotal) {
        this.cartList = cartList;
        this.onUpdateTotal = onUpdateTotal;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        OrderItem item = cartList.get(position);

        // Load ảnh bằng Glide
        if (item.getImageUrl() != null && !item.getImageUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(item.getImageUrl())
                    .placeholder(R.drawable.product_1)
                    .error(R.drawable.product_1)
                    .into(holder.imgProduct);
        } else {
            holder.imgProduct.setImageResource(R.drawable.product_1);
        }

        holder.tvName.setText(item.getProductName());
        holder.tvVolume.setText(item.getVolume());
        holder.tvPrice.setText(formatCurrency(item.getTotalPrice()));
        holder.tvQuantity.setText(String.valueOf(item.getQuantity()));

        // --- NÚT XÓA (GỌI MANAGER) ---
        holder.tvDelete.setOnClickListener(v -> {
            int actualPos = holder.getBindingAdapterPosition();
            if (actualPos != RecyclerView.NO_POSITION) {
                // Xóa khỏi dữ liệu nguồn
                CartManager.removeFromCart(actualPos);

                // Cập nhật giao diện
                notifyItemRemoved(actualPos);
                notifyItemRangeChanged(actualPos, cartList.size());

                // Tính lại tổng tiền
                onUpdateTotal.run();
                Toast.makeText(v.getContext(), "Đã xóa sản phẩm", Toast.LENGTH_SHORT).show();
            }
        });

        // --- NÚT GIẢM ---
        holder.btnDecrease.setOnClickListener(v -> {
            if (item.getQuantity() > 1) {
                item.decreaseQuantity();
                // Cập nhật giao diện item này
                holder.tvQuantity.setText(String.valueOf(item.getQuantity()));
                holder.tvPrice.setText(formatCurrency(item.getTotalPrice()));
                // Tính lại tổng tiền cả giỏ
                onUpdateTotal.run();
            } else {
                Toast.makeText(v.getContext(), "Số lượng tối thiểu là 1", Toast.LENGTH_SHORT).show();
            }
        });

        // --- NÚT TĂNG ---
        holder.btnIncrease.setOnClickListener(v -> {
            item.increaseQuantity();
            holder.tvQuantity.setText(String.valueOf(item.getQuantity()));
            holder.tvPrice.setText(formatCurrency(item.getTotalPrice()));
            onUpdateTotal.run();
        });
    }

    @Override
    public int getItemCount() {
        return cartList.size();
    }

    private String formatCurrency(double amount) {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);
        format.setMaximumFractionDigits(2);
        format.setMinimumFractionDigits(2);
        return format.format(amount);
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct, tvDelete, btnDecrease, btnIncrease;
        TextView tvName, tvVolume, tvPrice, tvQuantity;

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