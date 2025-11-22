package com.example.duan1.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.duan1.model.Product; // Đã đổi sang model Product
import com.example.duan1.R;

import java.util.List;

// Đổi tên từ trangchu_productAdapter thành ProductAdapter
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<Product> productList; // Sử dụng model Product mới
    private OnItemClickListener listener;

    // Interface cho click listener
    public interface OnItemClickListener {
        void onItemClick(Product product, int position); // Trả về đối tượng Product
    }

    // Constructor
    public ProductAdapter(List<Product> productList) {
        this.productList = productList;
    }

    // Setter cho listener
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate layout cho mỗi item
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_trangchu_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        // Lấy sản phẩm tại vị trí position
        Product product = productList.get(position);

        // Set hình ảnh sản phẩm (Khi dùng Firebase, bạn sẽ dùng Glide/Picasso ở đây)
        holder.imgProduct.setImageResource(product.getImageResource());

        // Set tên sản phẩm
        holder.tvProductName.setText(product.getName());

        // Set màu nền cho phần tên (nếu có)
        if (product.getBackgroundColor() != 0) {
            holder.tvProductName.setBackgroundColor(product.getBackgroundColor());
        }

        // Xử lý sự kiện click
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(product, position);
            }
        });
    }

    @Override
    public int getItemCount() {
        // Trả về số lượng sản phẩm
        return productList != null ? productList.size() : 0;
    }

    // ViewHolder class
    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct;
        TextView tvProductName;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            tvProductName = itemView.findViewById(R.id.tvProductName);
        }
    }

    // Method để cập nhật danh sách sản phẩm (hữu ích khi dùng Firebase)
    public void updateData(List<Product> newProductList) {
        this.productList = newProductList;
        notifyDataSetChanged();
    }
}