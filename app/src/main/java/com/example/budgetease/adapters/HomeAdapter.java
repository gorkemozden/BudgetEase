package com.example.budgetease.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.budgetease.R;
import com.example.budgetease.models.Home;
import java.util.List;

public class HomeAdapter extends RecyclerView.Adapter<HomeAdapter.HomeViewHolder> {

    private List<Home> homeList;

    public HomeAdapter(List<Home> homeList) {
        this.homeList = homeList;
    }

    @NonNull
    @Override
    public HomeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_home, parent, false);
        return new HomeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HomeViewHolder holder, int position) {
        Home item = homeList.get(position);

        holder.tvName.setText(item.getCategoryName());
        holder.tvAmount.setText(item.getTotalAmount() + "₺");

        try {
            holder.viewColor.setCardBackgroundColor(Color.parseColor(item.getColorCode()));
        } catch (Exception e) {
            holder.viewColor.setCardBackgroundColor(Color.GRAY);
        }
    }

    @Override
    public int getItemCount() {
        return homeList.size();
    }

    public static class HomeViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAmount;
        CardView viewColor;

        public HomeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_home_name);
            tvAmount = itemView.findViewById(R.id.tv_home_amount);
            viewColor = itemView.findViewById(R.id.view_home_color);
        }
    }
}