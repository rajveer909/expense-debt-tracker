package com.example.expensetracker;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Locale;

public class BudgetActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "ExpenseTrackerBudget";
    private static final String KEY_BUDGET_LIMIT = "budget_limit";

    private TextInputEditText etBudgetLimit;
    private TextView tvBudgetSpent;
    private ProgressBar pbBudgetUsage;
    private TextView tvBudgetStatus;

    private double currentBudgetLimit = 1000.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Budget Planner");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etBudgetLimit = findViewById(R.id.etBudgetLimit);
        tvBudgetSpent = findViewById(R.id.tvBudgetSpent);
        pbBudgetUsage = findViewById(R.id.pbBudgetUsage);
        tvBudgetStatus = findViewById(R.id.tvBudgetStatus);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        currentBudgetLimit = Double.longBitsToDouble(prefs.getLong(KEY_BUDGET_LIMIT, Double.doubleToLongBits(1000.0)));
        etBudgetLimit.setText(String.format(Locale.US, "%.2f", currentBudgetLimit));

        Button btnSaveBudget = findViewById(R.id.btnSaveBudget);
        btnSaveBudget.setOnClickListener(v -> saveBudgetLimit());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBudgetData();
    }

    private void saveBudgetLimit() {
        String input = etBudgetLimit.getText() != null ? etBudgetLimit.getText().toString().trim() : "";
        try {
            double newLimit = Double.parseDouble(input);
            if (newLimit <= 0) {
                etBudgetLimit.setError("Budget limit must be greater than zero");
                return;
            }
            currentBudgetLimit = newLimit;

            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            prefs.edit().putLong(KEY_BUDGET_LIMIT, Double.doubleToLongBits(currentBudgetLimit)).apply();

            Toast.makeText(this, "Budget limit updated!", Toast.LENGTH_SHORT).show();
            loadBudgetData();
        } catch (NumberFormatException e) {
            etBudgetLimit.setError("Invalid number format");
        }
    }

    private void loadBudgetData() {
        ApiClient.getSummary(new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        double totalExpense = json.optDouble("totalExpense", 0.0);

                        tvBudgetSpent.setText(String.format(Locale.US, "Spent: $%.2f / $%.2f", totalExpense, currentBudgetLimit));

                        int progress = currentBudgetLimit > 0 ? (int) Math.min(100, Math.round((totalExpense / currentBudgetLimit) * 100)) : 0;
                        pbBudgetUsage.setProgress(progress);

                        if (totalExpense > currentBudgetLimit) {
                            tvBudgetStatus.setText(String.format(Locale.US, "WARNING: You exceeded your budget by $%.2f!", totalExpense - currentBudgetLimit));
                            tvBudgetStatus.setTextColor(0xFFE53E3E); // Red
                        } else {
                            tvBudgetStatus.setText(String.format(Locale.US, "Good job! You have $%.2f remaining.", currentBudgetLimit - totalExpense));
                            tvBudgetStatus.setTextColor(0xFF38A169); // Green
                        }

                    } catch (JSONException e) {
                        Toast.makeText(BudgetActivity.this, "Error parsing budget data", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() ->
                        Toast.makeText(BudgetActivity.this, "Error loading budget data: " + error, Toast.LENGTH_SHORT).show());
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
