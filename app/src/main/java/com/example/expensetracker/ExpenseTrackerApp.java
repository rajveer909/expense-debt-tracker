package com.example.expensetracker;

import android.app.Application;
import androidx.appcompat.app.AppCompatDelegate;

public class ExpenseTrackerApp extends Application {
    
    @Override
    public void onCreate() {
        super.onCreate();
        
        SessionManager sessionManager = new SessionManager(this);
        if (sessionManager.isDarkMode()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }
}
