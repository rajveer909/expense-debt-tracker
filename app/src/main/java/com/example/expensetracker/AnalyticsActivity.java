package com.example.expensetracker;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

public class AnalyticsActivity extends AppCompatActivity {

    private TextView tvAnalyticsRatio;
    private ProgressBar pbAnalyticsRatio;
    private TextView tvAnalyticsCategories;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Analytics");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvAnalyticsRatio = findViewById(R.id.tvAnalyticsRatio);
        pbAnalyticsRatio = findViewById(R.id.pbAnalyticsRatio);
        tvAnalyticsCategories = findViewById(R.id.tvAnalyticsCategories);

        Button btnRefreshAnalytics = findViewById(R.id.btnRefreshAnalytics);
        btnRefreshAnalytics.setOnClickListener(v -> loadAnalyticsData());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAnalyticsData();
    }

    private void loadAnalyticsData() {
        ApiClient.getTransactions(new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    try {
                        JSONArray array = new JSONArray(response);
                        double totalIncome = 0.0;
                        double totalExpense = 0.0;
                        Map<String, Double> categoryExpenseMap = new HashMap<>();

                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);
                            Transaction t = Transaction.fromJSONObject(obj);

                            if ("INCOME".equalsIgnoreCase(t.getType())) {
                                totalIncome += t.getAmount();
                            } else {
                                totalExpense += t.getAmount();
                                String cat = t.getCategory() != null && !t.getCategory().isEmpty() ? t.getCategory() : "General";
                                categoryExpenseMap.put(cat, categoryExpenseMap.getOrDefault(cat, 0.0) + t.getAmount());
                            }
                        }

                        tvAnalyticsRatio.setText(String.format(Locale.US, "Income: $%.2f  |  Expenses: $%.2f", totalIncome, totalExpense));

                        double totalSum = totalIncome + totalExpense;
                        int expensePercentage = totalSum > 0 ? (int) Math.round((totalExpense / totalSum) * 100) : 0;
                        pbAnalyticsRatio.setProgress(expensePercentage);

                        if (categoryExpenseMap.isEmpty()) {
                            tvAnalyticsCategories.setText("No expense data available for category analysis.");
                        } else {
                            StringBuilder sb = new StringBuilder();
                            for (Map.Entry<String, Double> entry : categoryExpenseMap.entrySet()) {
                                double catPercent = totalExpense > 0 ? (entry.getValue() / totalExpense) * 100 : 0;
                                sb.append(String.format(Locale.US, "• %s: $%.2f (%.1f%%)\n", entry.getKey(), entry.getValue(), catPercent));
                            }
                            tvAnalyticsCategories.setText(sb.toString().trim());
                        }

                    } catch (JSONException e) {
                        Toast.makeText(AnalyticsActivity.this, "Error parsing analytics data", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() ->
                        Toast.makeText(AnalyticsActivity.this, "Error loading analytics: " + error, Toast.LENGTH_SHORT).show());
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
