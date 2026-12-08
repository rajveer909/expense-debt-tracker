package com.example.expensetracker;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class AddDebtActivity extends AppCompatActivity {

    private MaterialButtonToggleGroup toggleGroupDebtType;
    private AutoCompleteTextView etFriendName;
    private TextInputEditText etAmount;
    private TextInputEditText etDescription;
    private TextView tvSplitHint;

    private final List<Friend> existingFriends = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_debt);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Add Debt");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toggleGroupDebtType = findViewById(R.id.toggleGroupDebtType);
        etFriendName = findViewById(R.id.etFriendName);
        etAmount = findViewById(R.id.etAmount);
        etDescription = findViewById(R.id.etDescription);
        tvSplitHint = findViewById(R.id.tvSplitHint);
        MaterialButton btnSaveDebt = findViewById(R.id.btnSaveDebt);

        toggleGroupDebtType.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btnSplitBill) {
                    tvSplitHint.setVisibility(View.VISIBLE);
                } else {
                    tvSplitHint.setVisibility(View.GONE);
                }
            }
        });

        loadFriends();

        btnSaveDebt.setOnClickListener(v -> saveDebt());
    }

    private void loadFriends() {
        ApiClient.getFriends(new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    try {
                        JSONArray array = new JSONArray(response);
                        existingFriends.clear();
                        List<String> names = new ArrayList<>();
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);
                            Friend f = Friend.fromJSONObject(obj);
                            existingFriends.add(f);
                            names.add(f.getName());
                        }
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(AddDebtActivity.this, android.R.layout.simple_dropdown_item_1line, names);
                        etFriendName.setAdapter(adapter);
                        etFriendName.setOnClickListener(v -> etFriendName.showDropDown());
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                });
            }
            @Override
            public void onError(String error) {}
        });
    }

    private void saveDebt() {
        String name = etFriendName.getText().toString().trim();
        String amountStr = etAmount.getText() != null ? etAmount.getText().toString().trim() : "";
        String desc = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";

        if (name.isEmpty() || amountStr.isEmpty() || desc.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
            return;
        }

        // Find or create friend
        Friend selectedFriend = null;
        for (Friend f : existingFriends) {
            if (f.getName().equalsIgnoreCase(name)) {
                selectedFriend = f;
                break;
            }
        }

        if (selectedFriend == null) {
            // Create friend first
            try {
                JSONObject json = new JSONObject();
                json.put("name", name);
                ApiClient.addFriend(json, new ApiClient.ApiCallback() {
                    @Override
                    public void onSuccess(String response) {
                        try {
                            JSONObject friendJson = new JSONObject(response);
                            Friend newFriend = Friend.fromJSONObject(friendJson);
                            runOnUiThread(() -> createDebtRecords(newFriend, amount, desc));
                        } catch (JSONException e) { e.printStackTrace(); }
                    }
                    @Override
                    public void onError(String error) {
                        runOnUiThread(() -> Toast.makeText(AddDebtActivity.this, "Failed to create friend", Toast.LENGTH_SHORT).show());
                    }
                });
            } catch (JSONException e) { e.printStackTrace(); }
        } else {
            createDebtRecords(selectedFriend, amount, desc);
        }
    }

    private void createDebtRecords(Friend friend, double totalAmount, String desc) {
        int checkedId = toggleGroupDebtType.getCheckedButtonId();
        
        try {
            if (checkedId == R.id.btnSplitBill) {
                // Split bill logic: Half is personal expense, half is lent
                double half = totalAmount / 2.0;
                
                // 1. Log Personal Expense
                JSONObject expenseJson = new JSONObject();
                expenseJson.put("title", desc + " (Your Half)");
                expenseJson.put("amount", half);
                expenseJson.put("type", "EXPENSE");
                expenseJson.put("category", "Split Bills");
                expenseJson.put("date", DateUtils.getCurrentDate());
                ApiClient.addTransaction(expenseJson, new ApiClient.ApiCallback() {
                    @Override public void onSuccess(String response) {}
                    @Override public void onError(String error) {}
                });

                // 2. Log Debt (Lent)
                postDebt(friend.getId(), half, "LENT", desc + " (Their Half)");
                
            } else if (checkedId == R.id.btnLent) {
                postDebt(friend.getId(), totalAmount, "LENT", desc);
            } else if (checkedId == R.id.btnBorrowed) {
                postDebt(friend.getId(), totalAmount, "BORROWED", desc);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void postDebt(String friendId, double amount, String type, String desc) {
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
                        Toast.makeText(AddDebtActivity.this, "Saved successfully", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                }
                @Override
                public void onError(String error) {
                    runOnUiThread(() -> Toast.makeText(AddDebtActivity.this, "Failed to save debt", Toast.LENGTH_SHORT).show());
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
