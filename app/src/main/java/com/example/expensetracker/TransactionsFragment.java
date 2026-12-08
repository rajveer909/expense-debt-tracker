package com.example.expensetracker;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class TransactionsFragment extends Fragment {

    private RecyclerView rvTransactions;
    private LinearLayout emptyStateLayout;
    private TextInputEditText etSearch;
    private ChipGroup chipGroupFilters;

    private TransactionAdapter adapter;
    private List<Transaction> allTransactions = new ArrayList<>();
    private String currentFilter = "All";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_transactions, container, false);

        rvTransactions = view.findViewById(R.id.rvTransactions);
        emptyStateLayout = view.findViewById(R.id.emptyStateLayout);
        etSearch = view.findViewById(R.id.etSearch);
        chipGroupFilters = view.findViewById(R.id.chipGroupFilters);

        adapter = new TransactionAdapter(this::showDeleteDialog);
        rvTransactions.setAdapter(adapter);
        
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
        
        chipGroupFilters.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int checkedId = checkedIds.get(0);
            if (checkedId == R.id.chipIncome) {
                currentFilter = "INCOME";
            } else if (checkedId == R.id.chipExpense) {
                currentFilter = "EXPENSE";
            } else {
                currentFilter = "All";
            }
            applyFilters();
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadTransactions();
    }

    private void loadTransactions() {
        if (getActivity() == null) return;
        ApiClient.getTransactions(new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    try {
                        JSONArray array = new JSONArray(response);
                        allTransactions.clear();
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);
                            allTransactions.add(Transaction.fromJSONObject(obj));
                        }
                        applyFilters();
                    } catch (JSONException e) {
                        Toast.makeText(getContext(), "Error parsing transactions", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(String error) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() ->
                        Toast.makeText(getContext(), "Error loading transactions: " + error, Toast.LENGTH_SHORT).show());
            }
        });
    }
    
    private void applyFilters() {
        String query = etSearch.getText() != null ? etSearch.getText().toString().trim().toLowerCase() : "";
        
        List<Transaction> filtered = allTransactions.stream().filter(t -> {
            boolean matchesType = currentFilter.equals("All") || currentFilter.equalsIgnoreCase(t.getType());
            boolean matchesQuery = query.isEmpty() || t.getTitle().toLowerCase().contains(query) || t.getCategory().toLowerCase().contains(query);
            return matchesType && matchesQuery;
        }).collect(Collectors.toList());
        
        adapter.submitList(filtered);

        if (filtered.isEmpty()) {
            emptyStateLayout.setVisibility(View.VISIBLE);
            rvTransactions.setVisibility(View.GONE);
        } else {
            emptyStateLayout.setVisibility(View.GONE);
            rvTransactions.setVisibility(View.VISIBLE);
        }
    }

    private void showDeleteDialog(Transaction transaction) {
        if (transaction.getId() == null || getContext() == null) return;

        new AlertDialog.Builder(getContext())
                .setTitle("Delete Transaction")
                .setMessage("Are you sure you want to delete '" + transaction.getTitle() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> deleteTransaction(transaction.getId()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteTransaction(String transactionId) {
        ApiClient.deleteTransaction(transactionId, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Transaction deleted", Toast.LENGTH_SHORT).show();
                    loadTransactions();
                });
            }

            @Override
            public void onError(String error) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() ->
                        Toast.makeText(getContext(), "Failed to delete: " + error, Toast.LENGTH_SHORT).show());
            }
        });
    }
}
