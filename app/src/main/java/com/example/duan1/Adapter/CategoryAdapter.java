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
import com.example.duan1.model.Category;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {
    private Context context;
    private List<Category> list;
    private OnActionCallback callback;

    public interface OnActionCallback {
        void onEdit(Category category);
        void onDelete(Category category);
    }

    public CategoryAdapter(Context context, List<Category> list, OnActionCallback callback) {
        this.context = context;
        this.list = list;
        this.callback = callback;
    }

    // --- HÀM MỚI: Cập nhật dữ liệu khi tìm kiếm ---
    public void setData(List<Category> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.item_admin_category, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Category item = list.get(position);
        holder.tvName.setText(item.getName());

        if (item.getImageUrl() != null && !item.getImageUrl().isEmpty()) {
            Glide.with(context)
                    .load(item.getImageUrl())
                    .placeholder(R.drawable.product_1)
                    .error(R.drawable.product_1)
                    .into(holder.imgCategory);
        } else {
            holder.imgCategory.setImageResource(R.drawable.product_1);
        }

        holder.btnEdit.setOnClickListener(v -> callback.onEdit(item));
        holder.btnDelete.setOnClickListener(v -> callback.onDelete(item));
    }

    @Override public int getItemCount() { return list != null ? list.size() : 0; }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName;
        ImageView imgCategory, btnEdit, btnDelete;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCategoryName);
            imgCategory = itemView.findViewById(R.id.imgCategory);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}