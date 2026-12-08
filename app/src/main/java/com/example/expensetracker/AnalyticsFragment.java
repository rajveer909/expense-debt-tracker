package com.example.expensetracker;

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
import com.google.android.material.progressindicator.LinearProgressIndicator;
import android.graphics.Color;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AnalyticsFragment extends Fragment {

    private TextView tvAnalyticsRatio;
    private LinearProgressIndicator pbAnalyticsRatio;
    private BudgetAdapter adapter;

    private final Map<String, Double> categoryExpenseMap = new HashMap<>();
    private final List<CategoryBudgetInfo> budgetList = new ArrayList<>();

    private final String[] defaultCategories = new String[]{"Food", "Travel", "Grocery", "Stationary", "Utilities", "Entertainment", "Medical", "Savings"};

    private LineChart lineChart;
    private PieChart pieChart;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_analytics, container, false);

        tvAnalyticsRatio = view.findViewById(R.id.tvAnalyticsRatio);
        pbAnalyticsRatio = view.findViewById(R.id.pbAnalyticsRatio);
        RecyclerView rvAnalyticsBudgets = view.findViewById(R.id.rvAnalyticsBudgets);
        
        lineChart = view.findViewById(R.id.lineChart);
        pieChart = view.findViewById(R.id.pieChart);

        adapter = new BudgetAdapter(null);
        rvAnalyticsBudgets.setAdapter(adapter);
        
        setupCharts();

        return view;
    }

    private void setupCharts() {
        // Line Chart Setup
        lineChart.getDescription().setEnabled(false);
        lineChart.setDrawGridBackground(false);
        lineChart.getAxisRight().setEnabled(false);
        
        // Hide left axis line but keep labels
        lineChart.getAxisLeft().setDrawAxisLine(false);
        lineChart.getAxisLeft().setDrawGridLines(true);
        lineChart.getAxisLeft().setGridColor(Color.parseColor("#33888888")); // Faint grid lines
        lineChart.getAxisLeft().setGridLineWidth(1f);
        lineChart.getAxisLeft().enableGridDashedLine(10f, 10f, 0f);

        lineChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        lineChart.getXAxis().setDrawGridLines(false);
        lineChart.getXAxis().setDrawAxisLine(false);
        
        // Add padding to the chart so curves don't clip at the top/bottom
        lineChart.setExtraOffsets(5f, 5f, 5f, 15f);
        
        // Pie Chart Setup
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.TRANSPARENT);
        pieChart.setDrawCenterText(true);
        pieChart.setCenterText("Expenses");
        pieChart.getLegend().setEnabled(false);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadAnalyticsData();
    }

    private void loadAnalyticsData() {
        if (getActivity() == null) return;

        ApiClient.getTransactions(new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    try {
                        JSONArray array = new JSONArray(response);
                        double totalIncome = 0.0;
                        double totalExpense = 0.0;
                        categoryExpenseMap.clear();

                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);
                            Transaction t = Transaction.fromJSONObject(obj);

                            if ("INCOME".equalsIgnoreCase(t.getType())) {
                                totalIncome += t.getAmount();
                            } else {
                                totalExpense += t.getAmount();
                                String cat = (t.getCategory() != null && !t.getCategory().isEmpty()) ? t.getCategory() : "Uncategorized";
                                categoryExpenseMap.put(cat, categoryExpenseMap.getOrDefault(cat, 0.0) + t.getAmount());
                            }
                        }

                        tvAnalyticsRatio.setText(String.format(Locale.US, "Income: ₹%,.0f  |  Expenses: ₹%,.0f", totalIncome, totalExpense));

                        double totalSum = totalIncome + totalExpense;
                        int expensePercentage = totalSum > 0 ? (int) Math.round((totalExpense / totalSum) * 100) : 0;
                        pbAnalyticsRatio.setProgress(expensePercentage);

                        fetchBudgetsForAnalytics();
                        loadChartData();

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                });
            }

            @Override
            public void onError(String error) {}
        });
    }

    private void loadChartData() {
        // Load Monthly Chart Data
        ApiClient.getMonthlyChartData(new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    try {
                        JSONArray array = new JSONArray(response);
                        List<Entry> incomeEntries = new ArrayList<>();
                        List<Entry> expenseEntries = new ArrayList<>();
                        List<String> xLabels = new ArrayList<>();
                        
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);
                            String month = obj.optString("month", "");
                            double income = obj.optDouble("income", 0.0);
                            double expense = obj.optDouble("expense", 0.0);
                            
                            String label = month;
                            if (month.contains("-")) {
                                String[] parts = month.split("-");
                                if (parts.length >= 2) {
                                    try {
                                        int m = Integer.parseInt(parts[1]);
                                        String[] monthNames = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
                                        if (m >= 1 && m <= 12) {
                                            label = monthNames[m - 1];
                                        }
                                    } catch (Exception ignored) {}
                                }
                            }

                            xLabels.add(label);
                            incomeEntries.add(new Entry(i, (float) income));
                            expenseEntries.add(new Entry(i, (float) expense));
                        }
                        
                        LineDataSet incomeSet = new LineDataSet(incomeEntries, "Income");
                        incomeSet.setColor(Color.parseColor("#10B981")); // income_green
                        incomeSet.setCircleColor(Color.parseColor("#10B981"));
                        incomeSet.setLineWidth(3f);
                        incomeSet.setMode(LineDataSet.Mode.CUBIC_BEZIER); // Spline curve
                        incomeSet.setCubicIntensity(0.2f);
                        incomeSet.setDrawFilled(true);
                        incomeSet.setFillDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.fade_green));
                        
                        LineDataSet expenseSet = new LineDataSet(expenseEntries, "Expense");
                        expenseSet.setColor(Color.parseColor("#EF4444")); // expense_red
                        expenseSet.setCircleColor(Color.parseColor("#EF4444"));
                        expenseSet.setLineWidth(3f);
                        expenseSet.setMode(LineDataSet.Mode.CUBIC_BEZIER); // Spline curve
                        expenseSet.setCubicIntensity(0.2f);
                        expenseSet.setDrawFilled(true);
                        expenseSet.setFillDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.fade_red));
                        
                        LineData lineData = new LineData(incomeSet, expenseSet);
                        lineChart.setData(lineData);
                        lineChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(xLabels));
                        lineChart.getXAxis().setGranularity(1f);
                        lineChart.getXAxis().setLabelCount(xLabels.size(), true);
                        lineChart.invalidate();
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                });
            }
            @Override
            public void onError(String error) {}
        });

        // Load Category Chart Data
        ApiClient.getCategoryChartData(new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    try {
                        JSONArray array = new JSONArray(response);
                        List<PieEntry> pieEntries = new ArrayList<>();
                        ArrayList<Integer> colors = new ArrayList<>();
                        
                        // Array of colors for chart
                        int[] colorPalette = {
                            Color.parseColor("#10B981"), // income_green
                            Color.parseColor("#EF4444"), // expense_red
                            Color.parseColor("#F59E0B"), // amber
                            Color.parseColor("#3B82F6"), // blue
                            Color.parseColor("#8B5CF6")  // violet
                        };
                        
                        double totalExpense = 0;
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);
                            String category = obj.optString("category", "Unknown");
                            double amount = obj.optDouble("amount", 0.0);
                            
                            if (amount > 0) {
                                pieEntries.add(new PieEntry((float) amount, category));
                                colors.add(colorPalette[i % colorPalette.length]);
                                totalExpense += amount;
                            }
                        }
                        
                        pieChart.setCenterText(String.format(Locale.US, "₹%,.0f\nSpent", totalExpense));
                        
                        if (!pieEntries.isEmpty()) {
                            PieDataSet dataSet = new PieDataSet(pieEntries, "");
                            dataSet.setColors(colors);
                            dataSet.setValueTextSize(12f);
                            dataSet.setValueTextColor(Color.WHITE);
                            
                            PieData pieData = new PieData(dataSet);
                            pieChart.setData(pieData);
                        } else {
                            pieChart.clear();
                        }
                        pieChart.invalidate();
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                });
            }
            @Override
            public void onError(String error) {}
        });
    }

    private void fetchBudgetsForAnalytics() {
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

                        // Filter to show ONLY exceeded limits
                        List<CategoryBudgetInfo> exceededBudgets = new ArrayList<>();
                        for (CategoryBudgetInfo info : budgetList) {
                            if (info.getSpent() > info.getLimit()) {
                                exceededBudgets.add(info);
                            }
                        }

                        adapter.setBudgets(exceededBudgets);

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
