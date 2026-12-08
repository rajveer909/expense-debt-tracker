package com.example.expensetracker;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import androidx.core.content.ContextCompat;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DashboardFragment extends Fragment {

    private TextView tvDashBalance;
    private TextView tvDashIncome;
    private TextView tvDashExpenses;
    
    private TextView tvFriendsOwedToYou;
    private TextView tvFriendsYouOwe;
    private RecyclerView rvFriendsDashboard;
    
    private TransactionAdapter adapter;
    private FriendAdapter friendAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        // UI Binding
        tvDashBalance = view.findViewById(R.id.tvDashBalance);
        tvDashIncome = view.findViewById(R.id.tvDashIncome);
        tvDashExpenses = view.findViewById(R.id.tvDashExpenses);
        RecyclerView rvDashTransactions = view.findViewById(R.id.rvDashTransactions);
        
        tvFriendsOwedToYou = view.findViewById(R.id.tvFriendsOwedToYou);
        tvFriendsYouOwe = view.findViewById(R.id.tvFriendsYouOwe);
        rvFriendsDashboard = view.findViewById(R.id.rvFriendsDashboard);

        ExtendedFloatingActionButton fabAddTransaction = view.findViewById(R.id.fabAddTransaction);
        MaterialButton btnSeeAllTransactions = view.findViewById(R.id.btnSeeAllTransactions);
        MaterialButton btnManageFriends = view.findViewById(R.id.btnManageFriends);
        
        if (fabAddTransaction != null) {
            fabAddTransaction.setVisibility(View.GONE); // We will use MainActivity's FAB instead
        }

        adapter = new TransactionAdapter(null);
        rvDashTransactions.setAdapter(adapter);
        
        friendAdapter = new FriendAdapter(friend -> {
            // Open Friend Details logic will go here
            Intent intent = new Intent(getActivity(), FriendDetailActivity.class);
            intent.putExtra("FRIEND_ID", friend.getId());
            intent.putExtra("FRIEND_NAME", friend.getName());
            startActivity(intent);
        });
        // Set layout manager to horizontal manually just in case
        rvFriendsDashboard.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(getContext(), RecyclerView.HORIZONTAL, false));
        rvFriendsDashboard.setAdapter(friendAdapter);

        if (btnSeeAllTransactions != null) {
            btnSeeAllTransactions.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).navigateToTransactions();
                }
            });
        }
        
        if (btnManageFriends != null) {
            btnManageFriends.setOnClickListener(v -> {
                startActivity(new Intent(getActivity(), AddDebtActivity.class));
            });
        }

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDashboardData();
    }

    private void loadDashboardData() {
        if (getActivity() == null) return;
        
        // 1. Load Summary
        ApiClient.getSummary(new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        double income = json.optDouble("totalIncome", 0.0);
                        double expense = json.optDouble("totalExpense", 0.0);
                        double balance = json.optDouble("balance", 0.0);

                        tvDashIncome.setText(String.format(Locale.US, "₹%,.2f", income));
                        tvDashExpenses.setText(String.format(Locale.US, "₹%,.2f", expense));
                        tvDashBalance.setText(String.format(Locale.US, "₹%,.2f", balance));
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                });
            }
            @Override
            public void onError(String error) {}
        });

        // 2. Load Transactions
        ApiClient.getTransactions(new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    try {
                        JSONArray array = new JSONArray(response);
                        List<Transaction> newList = new ArrayList<>();
                        int limit = Math.min(array.length(), 5); // Only show top 5 on dashboard
                        for (int i = 0; i < limit; i++) {
                            JSONObject obj = array.getJSONObject(i);
                            newList.add(Transaction.fromJSONObject(obj));
                        }
                        adapter.submitList(newList);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                });
            }
            @Override
            public void onError(String error) {}
        });
        
        // 3. Load Friends Summary
        ApiClient.getFriends(new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    try {
                        JSONArray array = new JSONArray(response);
                        List<Friend> friends = new ArrayList<>();
                        double totalOwedToYou = 0.0;
                        double totalYouOwe = 0.0;
                        
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);
                            Friend friend = Friend.fromJSONObject(obj);
                            friends.add(friend);
                            
                            if (friend.getBalance() > 0) {
                                totalOwedToYou += friend.getBalance();
                            } else if (friend.getBalance() < 0) {
                                totalYouOwe += Math.abs(friend.getBalance());
                            }
                        }
                        
                        friendAdapter.setFriends(friends);
                        
                        if (tvFriendsOwedToYou != null && tvFriendsYouOwe != null) {
                            tvFriendsOwedToYou.setText(String.format(Locale.US, "₹%,.0f", totalOwedToYou));
                            tvFriendsYouOwe.setText(String.format(Locale.US, "₹%,.0f", totalYouOwe));
                        }
                        
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                });
            }
            @Override
            public void onError(String error) {}
        });
    }
}