package com.example.expensetracker;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BudgetAdapter extends RecyclerView.Adapter<BudgetAdapter.BudgetViewHolder> {

    private List<CategoryBudgetInfo> budgetList = new ArrayList<>();
    private final OnBudgetClickListener clickListener;

    public interface OnBudgetClickListener {
        void onBudgetClick(CategoryBudgetInfo item);
    }

    public BudgetAdapter(OnBudgetClickListener clickListener) {
        this.clickListener = clickListener;
    }

    public void setBudgets(List<CategoryBudgetInfo> list) {
        this.budgetList = list;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BudgetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_budget_category, parent, false);
        return new BudgetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BudgetViewHolder holder, int position) {
        holder.bind(budgetList.get(position));
    }

    @Override
    public int getItemCount() {
        return budgetList.size();
    }

    class BudgetViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoryName, tvBudgetAmounts, tvOverbudgetWarning;
        LinearProgressIndicator progressBudget;

        public BudgetViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
            tvBudgetAmounts = itemView.findViewById(R.id.tvBudgetAmounts);
            tvOverbudgetWarning = itemView.findViewById(R.id.tvOverbudgetWarning);
            progressBudget = itemView.findViewById(R.id.progressBudget);

            itemView.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && clickListener != null) {
                    clickListener.onBudgetClick(budgetList.get(pos));
                }
            });
        }

        public void bind(CategoryBudgetInfo item) {
            tvCategoryName.setText(item.getCategoryName());
            tvBudgetAmounts.setText(String.format(Locale.US, "₹%,.0f / ₹%,.0f", item.getSpent(), item.getLimit()));

            int progress = item.getLimit() > 0 ? (int) Math.min(100, Math.round((item.getSpent() / item.getLimit()) * 100)) : 0;
            progressBudget.setProgress(progress);

            if (item.getSpent() > item.getLimit()) {
                // RED overbudget warning!
                progressBudget.setIndicatorColor(Color.parseColor("#EF4444")); // expense_red
                double overBy = item.getSpent() - item.getLimit();
                tvOverbudgetWarning.setText(String.format(Locale.US, "⚠️ Exceeded limit by ₹%,.0f!", overBy));
                tvOverbudgetWarning.setVisibility(View.VISIBLE);
            } else {
                // Green indicator
                progressBudget.setIndicatorColor(Color.parseColor("#10B981")); // income_green
                tvOverbudgetWarning.setVisibility(View.GONE);
            }
        }
    }
}
