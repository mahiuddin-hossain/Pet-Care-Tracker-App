package com.suitexen.fluffly.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.suitexen.fluffly.R;
import java.util.ArrayList;
import java.util.List;

// Helper class for UI
public class ExpenseCategoryAdapter extends RecyclerView.Adapter<ExpenseCategoryAdapter.ViewHolder> {

    public static class CategoryData {
        String name;
        double amount;
        int color;
        int iconRes;
        int percentage;

        public CategoryData(String name, double amount, int color, int iconRes, int total) {
            this.name = name;
            this.amount = amount;
            this.color = color;
            this.iconRes = iconRes;
            this.percentage = (total > 0) ? (int)((amount / total) * 100) : 0;
        }
    }

    private List<CategoryData> list = new ArrayList<>();

    public void setData(List<CategoryData> list) {
        this.list = list;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_expense_category, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategoryData data = list.get(position);
        holder.tvName.setText(data.name);
        holder.tvAmount.setText(String.format("$%.2f", data.amount));
        holder.ivIcon.setImageResource(data.iconRes);
        holder.ivIcon.setColorFilter(data.color);
        holder.progressBar.setProgress(data.percentage);
        holder.progressBar.getProgressDrawable().setTint(data.color);
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAmount;
        ImageView ivIcon;
        ProgressBar progressBar;

        public ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCategoryName);
            tvAmount = itemView.findViewById(R.id.tvCategoryAmount);
            ivIcon = itemView.findViewById(R.id.ivCategoryIcon);
            progressBar = itemView.findViewById(R.id.progressBar);
        }
    }
}