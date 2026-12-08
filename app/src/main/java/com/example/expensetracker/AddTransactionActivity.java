package com.example.expensetracker;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.datepicker.MaterialDatePicker;

import org.json.JSONException;

import java.util.Date;

public class AddTransactionActivity extends AppCompatActivity {

    private TextInputEditText etTitle;
    private TextInputEditText etAmount;
    private MaterialButtonToggleGroup toggleGroupType;
    private AutoCompleteTextView etCategory;
    private TextInputEditText etDate;
    private TextInputEditText etNote;

    private final String[] incomeCategories = new String[]{
            "Salary", "Freelance", "Investment", "Gift", "Other Income"
    };

    private final String[] expenseCategories = new String[]{
            "Food", "Travel", "Grocery", "Stationary", "Housing",
            "Transportation", "Utilities", "Insurance", "Medical",
            "Savings", "Personal", "Entertainment", "Other Expense"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Add Transaction");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etTitle = findViewById(R.id.etTitle);
        etAmount = findViewById(R.id.etAmount);
        toggleGroupType = findViewById(R.id.toggleGroupType);
        etCategory = findViewById(R.id.etCategory);
        etDate = findViewById(R.id.etDate);
        etNote = findViewById(R.id.etNote);

        MaterialButton btnSaveTransaction = findViewById(R.id.btnSaveTransaction);

        // Pre-fill date with current date
        etDate.setText(DateUtils.getCurrentDate());
        etDate.setOnClickListener(v -> showDatePicker());

        // Default to Expense categories
        updateCategoryOptions(expenseCategories);

        // Listen for type toggle change (Expense vs Income)
        toggleGroupType.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btnIncome) {
                    updateCategoryOptions(incomeCategories);
                } else {
                    updateCategoryOptions(expenseCategories);
                }
            }
        });

        // Make category show dropdown options on tap
        etCategory.setOnClickListener(v -> etCategory.showDropDown());

        btnSaveTransaction.setOnClickListener(v -> saveTransaction());
    }

    private void updateCategoryOptions(String[] categories) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, categories);
        etCategory.setAdapter(adapter);
        if (categories.length > 0) {
            etCategory.setText(categories[0], false); // Pre-select first category option
        }
    }

    private void showDatePicker() {
        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Select date")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build();

        datePicker.addOnPositiveButtonClickListener(selection -> {
            etDate.setText(DateUtils.formatDate(new Date(selection)));
        });

        datePicker.show(getSupportFragmentManager(), "DATE_PICKER");
    }

    private void saveTransaction() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String amountStr = etAmount.getText() != null ? etAmount.getText().toString().trim() : "";
        String category = etCategory.getText() != null ? etCategory.getText().toString().trim() : "";
        String date = etDate.getText() != null ? etDate.getText().toString().trim() : "";
        String note = etNote.getText() != null ? etNote.getText().toString().trim() : "";

        if (title.isEmpty()) {
            etTitle.setError("Description is required");
            etTitle.requestFocus();
            return;
        }

        if (amountStr.isEmpty()) {
            etAmount.setError("Amount is required");
            etAmount.requestFocus();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                etAmount.setError("Amount must be greater than zero");
                etAmount.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            etAmount.setError("Invalid amount format");
            etAmount.requestFocus();
            return;
        }

        String type = (toggleGroupType.getCheckedButtonId() == R.id.btnExpense) ? "EXPENSE" : "INCOME";
        if (category.isEmpty()) {
            category = "Uncategorized";
        }
        if (date.isEmpty()) {
            date = DateUtils.getCurrentDate();
        }

        Transaction transaction = new Transaction(null, title, amount, type, category, date, note);

        try {
            ApiClient.addTransaction(transaction.toJSONObject(), new ApiClient.ApiCallback() {
                @Override
                public void onSuccess(String response) {
                    runOnUiThread(() -> {
                        Toast.makeText(AddTransactionActivity.this, "Transaction saved successfully!", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                }

                @Override
                public void onError(String error) {
                    runOnUiThread(() ->
                            Toast.makeText(AddTransactionActivity.this, "Failed to save: " + error, Toast.LENGTH_LONG).show());
                }
            });
        } catch (JSONException e) {
            Toast.makeText(this, "Error preparing transaction data", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
