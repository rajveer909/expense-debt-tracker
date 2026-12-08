package com.example.expensetracker;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Locale;

public class TransactionAdapter extends ListAdapter<Transaction, TransactionAdapter.TransactionViewHolder> {

    private final OnItemLongClickListener longClickListener;

    public interface OnItemLongClickListener {
        void onItemLongClick(Transaction transaction);
    }

    public TransactionAdapter(OnItemLongClickListener longClickListener) {
        super(new DiffUtil.ItemCallback<Transaction>() {
            @Override
            public boolean areItemsTheSame(@NonNull Transaction oldItem, @NonNull Transaction newItem) {
                return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull Transaction oldItem, @NonNull Transaction newItem) {
                return oldItem.getTitle().equals(newItem.getTitle()) &&
                        oldItem.getAmount() == newItem.getAmount() &&
                        oldItem.getType().equals(newItem.getType());
            }
        });
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class TransactionViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCatDate, tvNote, tvAmount, tvTypeTag;

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTxTitle);
            tvCatDate = itemView.findViewById(R.id.tvTxCategoryDate);
            tvNote = itemView.findViewById(R.id.tvTxNote);
            tvAmount = itemView.findViewById(R.id.tvTxAmount);
            tvTypeTag = itemView.findViewById(R.id.tvTxTypeTag);
            
            itemView.setOnLongClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && longClickListener != null) {
                    longClickListener.onItemLongClick(getItem(pos));
                    return true;
                }
                return false;
            });
        }

        public void bind(Transaction t) {
            tvTitle.setText(t.getTitle());
            tvCatDate.setText(String.format("%s • %s", t.getCategory(), t.getDate()));

            if (t.getNote() != null && !t.getNote().isEmpty()) {
                tvNote.setText(t.getNote());
                tvNote.setVisibility(View.VISIBLE);
            } else {
                tvNote.setVisibility(View.GONE);
            }

            boolean isIncome = "INCOME".equalsIgnoreCase(t.getType());
            String amountText = String.format(Locale.US, "%s₹%.2f", isIncome ? "+" : "-", t.getAmount());
            tvAmount.setText(amountText);
            tvAmount.setTextColor(isIncome ? 0xFF10B981 : 0xFFEF4444);

            tvTypeTag.setText(t.getType());
        }
    }
}