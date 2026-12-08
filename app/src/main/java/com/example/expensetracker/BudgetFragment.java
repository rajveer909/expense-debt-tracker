package com.example.expensetracker;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class BudgetFragment extends Fragment {

    private TextView tvOverallBudgetStatus;
    private LinearProgressIndicator progressOverall;
    private BudgetAdapter adapter;

    private final Map<String, Double> categoryExpenseMap = new HashMap<>();
    private final List<CategoryBudgetInfo> budgetList = new ArrayList<>();

    // Default categories to suggest
    private final String[] defaultCategories = new String[]{"Food", "Travel", "Grocery", "Stationary", "Utilities", "Entertainment", "Medical", "Savings"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_budget, container, false);

        tvOverallBudgetStatus = view.findViewById(R.id.tvOverallBudgetStatus);
        progressOverall = view.findViewById(R.id.progressOverall);
        RecyclerView rvCategoryBudgets = view.findViewById(R.id.rvCategoryBudgets);
        MaterialButton btnAddCategoryBudget = view.findViewById(R.id.btnAddCategoryBudget);

        adapter = new BudgetAdapter(this::showSetBudgetDialog);
        rvCategoryBudgets.setAdapter(adapter);

        btnAddCategoryBudget.setOnClickListener(v -> showSetBudgetDialog(null));

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadBudgetData();
    }

    private void loadBudgetData() {
        if (getActivity() == null) return;

        // Fetch transactions to calculate actual spending per category
        ApiClient.getTransactions(new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    try {
                        JSONArray array = new JSONArray(response);
                        categoryExpenseMap.clear();
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);
                            Transaction t = Transaction.fromJSONObject(obj);
                            if ("EXPENSE".equalsIgnoreCase(t.getType())) {
                                String cat = (t.getCategory() != null && !t.getCategory().isEmpty()) ? t.getCategory() : "Uncategorized";
                                categoryExpenseMap.put(cat, categoryExpenseMap.getOrDefault(cat, 0.0) + t.getAmount());
                            }
                        }
                        fetchSavedBudgets();
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                });
            }

            @Override
            public void onError(String error) {}
        });
    }

    private void fetchSavedBudgets() {
        ApiClient.getBudgets(new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    try {
                        JSONArray array = new JSONArray(response);
                        budgetList.clear();
                        Map<String, JSONObject> savedMap = new HashMap<>();

                        for (int i = 0; i < array.length(); i++) {
                            JSONObject b = array.getJSONObject(i);
                            String catName = b.optString("categoryName", "");
                            if (!catName.isEmpty()) {
                                savedMap.put(catName.toLowerCase(), b);
                            }
                        }

                        // 1. Add default categories
                        for (String cat : defaultCategories) {
                            JSONObject saved = savedMap.get(cat.toLowerCase());
                            double limit = saved != null ? saved.optDouble("amount", 2000.0) : 2000.0;
                            double spent = categoryExpenseMap.getOrDefault(cat, 0.0);
                            String id = saved != null ? saved.optString("id", null) : null;
                            budgetList.add(new CategoryBudgetInfo(id, cat, limit, spent));
                        }

                        // 2. Add custom saved categories from MongoDB
                        for (Map.Entry<String, JSONObject> entry : savedMap.entrySet()) {
                            String catName = entry.getValue().optString("categoryName", "");
                            boolean isDefault = false;
                            for (String d : defaultCategories) {
                                if (d.equalsIgnoreCase(catName)) { isDefault = true; break; }
                            }
                            if (!isDefault) {
                                double limit = entry.getValue().optDouble("amount", 2000.0);
                                double spent = categoryExpenseMap.getOrDefault(catName, 0.0);
                                String id = entry.getValue().optString("id", null);
                                budgetList.add(new CategoryBudgetInfo(id, catName, limit, spent));
                            }
                        }

                        adapter.setBudgets(budgetList);
                        updateOverallSummary();

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                });
            }

            @Override
            public void onError(String error) {}
        });
    }

    private void updateOverallSummary() {
        double totalSpent = 0;
        double totalLimit = 0;

        for (CategoryBudgetInfo info : budgetList) {
            totalSpent += info.getSpent();
            totalLimit += info.getLimit();
        }

        tvOverallBudgetStatus.setText(String.format(Locale.US, "₹%,.0f / ₹%,.0f", totalSpent, totalLimit));
        int progress = totalLimit > 0 ? (int) Math.min(100, Math.round((totalSpent / totalLimit) * 100)) : 0;
        progressOverall.setProgress(progress);
    }

    private void showSetBudgetDialog(@Nullable CategoryBudgetInfo item) {
        if (getContext() == null) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_set_budget, null);
        builder.setView(dialogView);

        AutoCompleteTextView etCategory = dialogView.findViewById(R.id.etDialogCategory);
        TextInputEditText etLimit = dialogView.findViewById(R.id.etDialogLimit);

        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_dropdown_item_1line, defaultCategories);
        etCategory.setAdapter(catAdapter);

        if (item != null) {
            etCategory.setText(item.getCategoryName());
            etCategory.setEnabled(false); // Edit limit mode
            etLimit.setText(String.format(Locale.US, "%.0f", item.getLimit()));
        } else {
            etCategory.setOnClickListener(v -> etCategory.showDropDown());
        }

        builder.setTitle(item != null ? "Edit Category Budget" : "Set Custom Budget Category")
               .setPositiveButton("Save", (dialog, which) -> {
                   String cat = etCategory.getText().toString().trim();
                   String limitStr = etLimit.getText() != null ? etLimit.getText().toString().trim() : "";

                   if (cat.isEmpty() || limitStr.isEmpty()) {
                       Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                       return;
                   }

                   try {
                       double limit = Double.parseDouble(limitStr);
                       saveBudgetToBackend(cat, limit);
                   } catch (NumberFormatException e) {
                       Toast.makeText(getContext(), "Invalid amount", Toast.LENGTH_SHORT).show();
                   }
               })
               .setNegativeButton("Cancel", null)
               .show();
    }

    private void saveBudgetToBackend(String categoryName, double amount) {
        try {
            JSONObject json = new JSONObject();
            json.put("categoryName", categoryName);
            json.put("amount", amount);
            json.put("monthYear", "current");

            ApiClient.addBudget(json, new ApiClient.ApiCallback() {
                @Override
                public void onSuccess(String response) {
                    if (getActivity() == null) return;
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Budget updated!", Toast.LENGTH_SHORT).show();
                        loadBudgetData();
                    });
                }

                @Override
                public void onError(String error) {
                    if (getActivity() == null) return;
                    getActivity().runOnUiThread(() -> 
                        Toast.makeText(getContext(), "Failed to save budget: " + error, Toast.LENGTH_SHORT).show()
                    );
                }
            });
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
