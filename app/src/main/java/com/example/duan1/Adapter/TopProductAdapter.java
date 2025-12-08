package com.example.duan1.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.duan1.R;
import com.example.duan1.model.TopProduct;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.List;

public class TopProductAdapter extends RecyclerView.Adapter<TopProductAdapter.ViewHolder> {
    private List<TopProduct> list;

    public TopProductAdapter(List<TopProduct> list) {
        this.list = list;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_top_product, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TopProduct item = list.get(position);
        holder.tvRank.setText("#" + (position + 1));
        holder.tvName.setText(item.getName());
        holder.tvSold.setText("Đã bán: " + item.getSoldQuantity());

        // Load ảnh sản phẩm từ ID
        FirebaseFirestore.getInstance().collection("products").document(item.getId())
                .get().addOnSuccessListener(doc -> {
                    if(doc.exists()) {
                        String url = doc.getString("imageUrl");
                        if(url != null) Glide.with(holder.itemView.getContext()).load(url).into(holder.imgProduct);
                    }
                });
    }

    @Override public int getItemCount() { return list.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRank, tvName, tvSold;
        ImageView imgProduct;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRank = itemView.findViewById(R.id.tvRank);
            tvName = itemView.findViewById(R.id.tvName);
            tvSold = itemView.findViewById(R.id.tvSold);
            imgProduct = itemView.findViewById(R.id.imgProduct);
        }
    }
}