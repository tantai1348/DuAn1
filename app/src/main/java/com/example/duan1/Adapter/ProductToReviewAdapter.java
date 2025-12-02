package com.example.duan1.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.duan1.R;
import com.example.duan1.model.Product;

import java.util.List;

public class ProductToReviewAdapter extends RecyclerView.Adapter<ProductToReviewAdapter.ProductToReviewViewHolder> {

    private final List<Product> productList;
    private final Context context;
    // Interface để xử lý sự kiện click
    private final OnItemClickListener listener;

    // Interface để truyền sự kiện click về Fragment
    public interface OnItemClickListener {
        void onReviewButtonClick(Product product);
    }

    public ProductToReviewAdapter(Context context, List<Product> productList, OnItemClickListener listener) {
        this.context = context;
        this.productList = productList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductToReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Sử dụng layout item_product_to_review.xml
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product_to_review, parent, false);
        return new ProductToReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductToReviewViewHolder holder, int position) {
        Product product = productList.get(position);

        holder.tvProductName.setText(product.getProductName());
        holder.tvProductBrand.setText("Thương hiệu: " + product.getBrand());

        // Load ảnh sản phẩm bằng Glide
        if (product.getImageUrl() != null && context != null) {
            Glide.with(context)
                    .load(product.getImageUrl())
                    .placeholder(R.drawable.nuochoa_nu) // Sử dụng placeholder
                    .error(R.drawable.nuochoa_nu) // Sử dụng ảnh lỗi
                    .into(holder.imgProductItem);
        } else if (holder.imgProductItem != null) {
            // Đặt ảnh mặc định nếu không có context hoặc URL ảnh
            holder.imgProductItem.setImageResource(R.drawable.nuochoa_nu);
        }

        // Xử lý sự kiện khi bấm nút Đánh giá
        holder.btnReviewNow.setOnClickListener(v -> {
            if (listener != null) {
                // Truyền đối tượng Product về Fragment để mở màn hình ReviewFragment
                listener.onReviewButtonClick(product);
            }
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    // =========================================================
    // ✅ PHƯƠNG THỨC THÊM VÀO ĐỂ SỬA LỖI: updateDataAndNotify
    // =========================================================

    /**
     * Cập nhật danh sách dữ liệu và thông báo cho RecyclerView làm mới.
     * Phương thức này cần thiết khi quay lại Fragment (onResume) để loại bỏ sản phẩm đã đánh giá.
     * * @param newProductList Danh sách sản phẩm mới (chỉ chứa các sản phẩm CHƯA được đánh giá).
     */
    public void updateDataAndNotify(List<Product> newProductList) {
        // Dọn dẹp dữ liệu cũ an toàn
        this.productList.clear();

        // Thêm tất cả dữ liệu mới
        if (newProductList != null) {
            this.productList.addAll(newProductList);
        }

        // Thông báo cho Adapter vẽ lại toàn bộ danh sách
        notifyDataSetChanged();
    }

    public static class ProductToReviewViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProductItem;
        TextView tvProductName;
        TextView tvProductBrand;
        Button btnReviewNow;

        public ProductToReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProductItem = itemView.findViewById(R.id.imgProductItem);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvProductBrand = itemView.findViewById(R.id.tvProductBrand);
            btnReviewNow = itemView.findViewById(R.id.btnReviewNow);
        }
    }
}