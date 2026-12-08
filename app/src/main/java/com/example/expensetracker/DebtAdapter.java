package com.example.expensetracker;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DebtAdapter extends RecyclerView.Adapter<DebtAdapter.DebtViewHolder> {

    private List<Debt> debtList = new ArrayList<>();

    public void setDebts(List<Debt> list) {
        this.debtList = list;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DebtViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_debt, parent, false);
        return new DebtViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DebtViewHolder holder, int position) {
        holder.bind(debtList.get(position));
    }

    @Override
    public int getItemCount() {
        return debtList.size();
    }

    static class DebtViewHolder extends RecyclerView.ViewHolder {
        TextView tvDebtDescription, tvDebtDate, tvDebtAmount, tvDebtType;

        public DebtViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDebtDescription = itemView.findViewById(R.id.tvDebtDescription);
            tvDebtDate = itemView.findViewById(R.id.tvDebtDate);
            tvDebtAmount = itemView.findViewById(R.id.tvDebtAmount);
            tvDebtType = itemView.findViewById(R.id.tvDebtType);
        }

        public void bind(Debt debt) {
            tvDebtDescription.setText(debt.getDescription());
            tvDebtDate.setText(debt.getDate());
            tvDebtAmount.setText(String.format(Locale.US, "₹%,.2f", debt.getAmount()));
            tvDebtType.setText(debt.getType());

            if ("LENT".equalsIgnoreCase(debt.getType()) || "REPAYMENT_SENT".equalsIgnoreCase(debt.getType())) {
                tvDebtAmount.setTextColor(Color.parseColor("#10B981")); // green
            } else {
                tvDebtAmount.setTextColor(Color.parseColor("#EF4444")); // red
            }
        }
    }
}
