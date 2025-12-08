package com.example.duan1.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.duan1.R;
import com.example.duan1.model.TopCustomer;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class TopCustomerAdapter extends RecyclerView.Adapter<TopCustomerAdapter.ViewHolder> {
    private List<TopCustomer> list;

    public TopCustomerAdapter(List<TopCustomer> list) {
        this.list = list;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_top_customer, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TopCustomer item = list.get(position);
        holder.tvRank.setText("#" + (position + 1));
        holder.tvCusName.setText(item.getName());

        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);
        holder.tvSpent.setText(format.format(item.getTotalSpent()));
    }

    @Override public int getItemCount() { return list.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRank, tvCusName, tvSpent;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRank = itemView.findViewById(R.id.tvRank);
            tvCusName = itemView.findViewById(R.id.tvCusName);
            tvSpent = itemView.findViewById(R.id.tvSpent);
        }
    }
}