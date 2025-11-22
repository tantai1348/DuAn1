package com.example.duan1.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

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

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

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

        // 1. Gán Tên Hãng (Brand)
        holder.tvBrandName.setText(product.getBrand());

        // 2. Gán Tên sản phẩm (SubName)
        holder.tvSubName.setText(product.getName());

        // 3. Gán Dung tích (Lấy size đầu tiên nếu có)
        if (product.getAvailableSizes() != null && !product.getAvailableSizes().isEmpty()) {
            holder.tvCapacity.setText(product.getAvailableSizes().get(0));
        } else {
            holder.tvCapacity.setText("N/A");
        }

        // 4. Gán Giá tiền
        holder.tvPriceRaw.setText(String.format(Locale.US, "$%.2f", product.getPrice()));

        // 5. Gán Hình ảnh (Lấy ảnh Raw)
        holder.imgProductRaw.setImageResource(product.getImageResource());

        // Xử lý click vào toàn bộ item
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(product, position);
            }
        });

        // Xử lý click vào trái tim (Yêu thích)
        holder.imgHeartItem.setOnClickListener(v -> {
            // Xử lý logic yêu thích tại đây (VD: đổi màu trái tim)
            holder.imgHeartItem.setImageResource(R.drawable.trai_tim); // Cần icon trái tim đỏ nếu muốn đổi
        });
    }

    @Override
    public int getItemCount() {
        return productList != null ? productList.size() : 0;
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