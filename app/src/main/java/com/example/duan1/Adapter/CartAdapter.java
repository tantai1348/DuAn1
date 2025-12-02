package com.example.duan1.Adapter;

import android.content.Context;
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
import com.example.duan1.model.OrderItem;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private final List<OrderItem> cartList;
    private final Runnable onUpdateTotal;

    // Định dạng tiền tệ VND (Việt Nam Đồng)
    private final NumberFormat currencyFormatterVND = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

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
        final int currentPosition = holder.getBindingAdapterPosition();
        Context currentContext = holder.itemView.getContext();

        // Load ảnh bằng Glide
        String imageUrl = item.getImageUrl();
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(currentContext)
                    .load(imageUrl)
                    .placeholder(R.drawable.nuochoa_nu)
                    .error(R.drawable.nuochoa_nu)
                    .into(holder.imgProduct);
        } else {
            holder.imgProduct.setImageResource(R.drawable.nuochoa_nu);
        }

        holder.tvName.setText(item.getProductName());
        holder.tvVolume.setText(item.getVolume());

        // ✅ SỬA: HIỂN THỊ TỔNG GIÁ ITEM BẰNG VND
        holder.tvPrice.setText(currencyFormatterVND.format(item.getTotalPrice()));

        holder.tvQuantity.setText(String.valueOf(item.getQuantity()));

        // --- Nút Xóa Sản phẩm ---
        if (holder.tvDelete != null) {
            holder.tvDelete.setOnClickListener(v -> {
                if (currentPosition != RecyclerView.NO_POSITION) {
                    cartList.remove(currentPosition);
                    notifyItemRemoved(currentPosition);
                    // Gọi callback để cập nhật tổng tiền VÀ LƯU VÀO SHARED PREFERENCES
                    onUpdateTotal.run();
                    Toast.makeText(currentContext, "Đã xóa sản phẩm: " + item.getProductName(), Toast.LENGTH_SHORT).show();
                }
            });
        }

        // --- Nút Giảm số lượng ---
        if (holder.btnDecrease != null) {
            holder.btnDecrease.setOnClickListener(v -> {
                if (item.getQuantity() > 1) {
                    item.decreaseQuantity();
                    holder.tvQuantity.setText(String.valueOf(item.getQuantity()));
                    holder.tvPrice.setText(currencyFormatterVND.format(item.getTotalPrice()));
                    // Gọi callback để LƯU VÀO SHARED PREFERENCES
                    onUpdateTotal.run();
                } else {
                    Toast.makeText(currentContext, "Số lượng tối thiểu là 1", Toast.LENGTH_SHORT).show();
                }
            });
        }

        // --- Nút Tăng số lượng ---
        if (holder.btnIncrease != null) {
            holder.btnIncrease.setOnClickListener(v -> {
                item.increaseQuantity();
                holder.tvQuantity.setText(String.valueOf(item.getQuantity()));
                holder.tvPrice.setText(currencyFormatterVND.format(item.getTotalPrice()));
                // Gọi callback để LƯU VÀO SHARED PREFERENCES
                onUpdateTotal.run();
            });
        }
    }

    @Override
    public int getItemCount() {
        return cartList.size();
    }

    // ✅ ĐÃ XÓA PHƯƠNG THỨC formatCurrencyUSD() KHÔNG CẦN THIẾT NỮA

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