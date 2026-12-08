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

public class FriendAdapter extends RecyclerView.Adapter<FriendAdapter.FriendViewHolder> {

    private List<Friend> friendList = new ArrayList<>();
    private final OnFriendClickListener clickListener;

    public interface OnFriendClickListener {
        void onFriendClick(Friend friend);
    }

    public FriendAdapter(OnFriendClickListener clickListener) {
        this.clickListener = clickListener;
    }

    public void setFriends(List<Friend> list) {
        this.friendList = list;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FriendViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_friend, parent, false);
        return new FriendViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FriendViewHolder holder, int position) {
        holder.bind(friendList.get(position));
    }

    @Override
    public int getItemCount() {
        return friendList.size();
    }

    class FriendViewHolder extends RecyclerView.ViewHolder {
        TextView tvFriendName, tvFriendBalance;

        public FriendViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFriendName = itemView.findViewById(R.id.tvFriendName);
            tvFriendBalance = itemView.findViewById(R.id.tvFriendBalance);

            itemView.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && clickListener != null) {
                    clickListener.onFriendClick(friendList.get(pos));
                }
            });
        }

        public void bind(Friend friend) {
            tvFriendName.setText(friend.getName());
            
            if (friend.getBalance() > 0) {
                // They owe user
                tvFriendBalance.setText(String.format(Locale.US, "Owes you ₹%,.0f", friend.getBalance()));
                tvFriendBalance.setTextColor(Color.parseColor("#10B981")); // income_green
            } else if (friend.getBalance() < 0) {
                // User owes them
                tvFriendBalance.setText(String.format(Locale.US, "You owe ₹%,.0f", Math.abs(friend.getBalance())));
                tvFriendBalance.setTextColor(Color.parseColor("#EF4444")); // expense_red
            } else {
                tvFriendBalance.setText("Settled up");
                tvFriendBalance.setTextColor(Color.parseColor("#6B7280")); // text_secondary
            }
        }
    }
}
