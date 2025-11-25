package com.example.duan1.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.duan1.R;
import com.example.duan1.model.OrderItem;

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
        OrderItem item = cartList.get(position);
        holder.imgProduct.setImageResource(item.getImageRes());
        holder.tvName.setText(item.getProductName());
        holder.tvVolume.setText("Dung tích: " + item.getVolume());
        holder.tvPrice.setText(String.format(Locale.getDefault(), "Giá: %.0f₫", item.getUnitPrice()));
        holder.tvQuantity.setText("Số lượng: " + item.getQuantity());

        holder.tvDelete.setOnClickListener(v -> {
            cartList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, cartList.size());
            onUpdateTotal.run();
        });
    }

    @Override
    public int getItemCount() {
        return cartList.size();
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct;
        TextView tvName, tvVolume, tvPrice, tvQuantity, tvDelete;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            tvName = itemView.findViewById(R.id.tvName);
            tvVolume = itemView.findViewById(R.id.tvVolume);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvDelete = itemView.findViewById(R.id.tvDelete);
        }
    }
}
