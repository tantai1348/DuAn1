package com.example.duan1.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.duan1.R;
import com.example.duan1.model.Review;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class ProductReviewAdapter extends RecyclerView.Adapter<ProductReviewAdapter.ReviewViewHolder> {

    private List<Review> reviewList;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    public ProductReviewAdapter(List<Review> reviewList) {
        this.reviewList = reviewList;
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // ✅ Sử dụng layout item_review.xml
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_review, parent, false);
        return new ReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        Review review = reviewList.get(position);

        holder.tvReviewerName.setText(review.getUserName() != null ? review.getUserName() : "Người dùng");

        // ✅ KHẮC PHỤC LỖI: Ép kiểu double sang float
        // RatingBar.setRating() yêu cầu float, nhưng Review.getRating() trả về double.
        holder.ratingBarItem.setRating((float) review.getRating());

        holder.tvReviewContent.setText(review.getContent());

        if (review.getDate() != null) {
            holder.tvReviewDate.setText(dateFormat.format(review.getDate()));
        } else {
            holder.tvReviewDate.setText("");
        }
    }

    @Override
    public int getItemCount() {
        return reviewList.size();
    }

    public static class ReviewViewHolder extends RecyclerView.ViewHolder {
        TextView tvReviewerName;
        RatingBar ratingBarItem;
        TextView tvReviewContent;
        TextView tvReviewDate;

        public ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            tvReviewerName = itemView.findViewById(R.id.tvReviewerName);
            ratingBarItem = itemView.findViewById(R.id.ratingBarItem);
            tvReviewContent = itemView.findViewById(R.id.tvReviewContent);
            tvReviewDate = itemView.findViewById(R.id.tvReviewDate);
        }
    }
}