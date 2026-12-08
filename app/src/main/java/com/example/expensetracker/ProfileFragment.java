package com.example.expensetracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import androidx.appcompat.app.AppCompatDelegate;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Locale;

public class ProfileFragment extends Fragment {

    private TextView tvProfileEmail;
    private TextView tvProfileIncome;
    private TextView tvProfileExpenses;
    private TextView tvProfileBalance;

    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        if (getContext() != null) {
            sessionManager = new SessionManager(getContext());
        }

        tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        tvProfileIncome = view.findViewById(R.id.tvProfileIncome);
        tvProfileExpenses = view.findViewById(R.id.tvProfileExpenses);
        tvProfileBalance = view.findViewById(R.id.tvProfileBalance);
        MaterialButton btnLogout = view.findViewById(R.id.btnLogout);
        SwitchMaterial switchDarkMode = view.findViewById(R.id.switchDarkMode);

        if (sessionManager != null) {
            tvProfileEmail.setText(sessionManager.getEmail());
            switchDarkMode.setChecked(sessionManager.isDarkMode());
        }

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (sessionManager != null) {
                sessionManager.setDarkMode(isChecked);
                if (isChecked) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                } else {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                }
            }
        });

        btnLogout.setOnClickListener(v -> performLogout());

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadFinancialSnapshot();
    }

    private void loadFinancialSnapshot() {
        if (getActivity() == null) return;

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

                        tvProfileIncome.setText(String.format(Locale.US, "₹%,.2f", income));
                        tvProfileExpenses.setText(String.format(Locale.US, "₹%,.2f", expense));
                        tvProfileBalance.setText(String.format(Locale.US, "₹%,.2f", balance));
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                });
            }

            @Override
            public void onError(String error) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> 
                    Toast.makeText(getContext(), "Error loading profile data: " + error, Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    private void performLogout() {
        if (sessionManager != null) {
            sessionManager.clearToken();
        }
        ApiClient.setAuthToken(null);

        if (getActivity() != null) {
            Toast.makeText(getContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            getActivity().finish();
        }
    }
}
