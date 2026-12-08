package com.example.expensetracker;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FriendDetailActivity extends AppCompatActivity {

    private String friendId;
    private String friendName;
    private TextView tvDetailFriendName, tvDetailBalance;
    private DebtAdapter adapter;
    private double currentBalance = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_friend_detail);

        friendId = getIntent().getStringExtra("FRIEND_ID");
        friendName = getIntent().getStringExtra("FRIEND_NAME");

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Friend Details");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvDetailFriendName = findViewById(R.id.tvDetailFriendName);
        tvDetailBalance = findViewById(R.id.tvDetailBalance);
        RecyclerView rvFriendDebts = findViewById(R.id.rvFriendDebts);
        MaterialButton btnSettleUp = findViewById(R.id.btnSettleUp);
        MaterialButton btnRepayment = findViewById(R.id.btnRepayment);

        tvDetailFriendName.setText(friendName);

        adapter = new DebtAdapter();
        rvFriendDebts.setAdapter(adapter);

        loadDebts();

        btnSettleUp.setOnClickListener(v -> handleSettleUp());
        btnRepayment.setOnClickListener(v -> showRepaymentDialog());
    }

    private void loadDebts() {
        ApiClient.getDebts(friendId, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    try {
                        JSONArray array = new JSONArray(response);
                        List<Debt> debts = new ArrayList<>();
                        currentBalance = 0.0;
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);
                            Debt debt = Debt.fromJSONObject(obj);
                            debts.add(debt);

                            if (!debt.isSettled()) {
                                if ("LENT".equalsIgnoreCase(debt.getType()) || "REPAYMENT_SENT".equalsIgnoreCase(debt.getType())) {
                                    currentBalance += debt.getAmount();
                                } else if ("BORROWED".equalsIgnoreCase(debt.getType()) || "REPAYMENT_RECEIVED".equalsIgnoreCase(debt.getType())) {
                                    currentBalance -= debt.getAmount();
                                }
                            }
                        }
                        adapter.setDebts(debts);
                        updateBalanceUI();
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                });
            }
            @Override
            public void onError(String error) {}
        });
    }

    private void updateBalanceUI() {
        if (currentBalance > 0) {
            tvDetailBalance.setText(String.format(Locale.US, "%s owes you ₹%,.0f", friendName, currentBalance));
            tvDetailBalance.setTextColor(android.graphics.Color.parseColor("#10B981"));
        } else if (currentBalance < 0) {
            tvDetailBalance.setText(String.format(Locale.US, "You owe %s ₹%,.0f", friendName, Math.abs(currentBalance)));
            tvDetailBalance.setTextColor(android.graphics.Color.parseColor("#EF4444"));
        } else {
            tvDetailBalance.setText("Settled up");
            tvDetailBalance.setTextColor(android.graphics.Color.parseColor("#6B7280"));
        }
    }

    private void handleSettleUp() {
        if (currentBalance == 0) {
            Toast.makeText(this, "Already settled up", Toast.LENGTH_SHORT).show();
            return;
        }

        // To settle up, we just log a massive repayment matching the exact balance
        double amount = Math.abs(currentBalance);
        String type = currentBalance > 0 ? "REPAYMENT_RECEIVED" : "REPAYMENT_SENT";
        postRepayment(amount, type, "Settled up completely");
    }

    private void showRepaymentDialog() {
        if (currentBalance == 0) {
            Toast.makeText(this, "No pending balance", Toast.LENGTH_SHORT).show();
            return;
        }

        // Programmatically create the view for input since dialog_add_budget doesn't exist
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);
        
        TextInputEditText etAmount = new TextInputEditText(this);
        etAmount.setHint("Repayment Amount");
        etAmount.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(etAmount);

        new AlertDialog.Builder(this)
                .setTitle("Record Repayment")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {
                    String amountStr = etAmount.getText() != null ? etAmount.getText().toString() : "";
                    if (!amountStr.isEmpty()) {
                        double amount = Double.parseDouble(amountStr);
                        // If they owed me, I received repayment. If I owed them, I sent repayment.
                        String type = currentBalance > 0 ? "REPAYMENT_RECEIVED" : "REPAYMENT_SENT";
                        postRepayment(amount, type, "Partial Repayment");
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void postRepayment(double amount, String type, String desc) {
        try {
            JSONObject json = new JSONObject();
            json.put("friendId", friendId);
            json.put("amount", amount);
            json.put("type", type);
            json.put("description", desc);
            json.put("date", DateUtils.getCurrentDate());

            ApiClient.addDebt(json, new ApiClient.ApiCallback() {
                @Override
                public void onSuccess(String response) {
                    runOnUiThread(() -> {
                        Toast.makeText(FriendDetailActivity.this, "Repayment recorded", Toast.LENGTH_SHORT).show();
                        loadDebts(); // Reload to refresh list and balance
                    });
                }
                @Override
                public void onError(String error) {
                    runOnUiThread(() -> Toast.makeText(FriendDetailActivity.this, "Failed to record", Toast.LENGTH_SHORT).show());
                }
            });
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
