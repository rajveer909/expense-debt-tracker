package com.example.expensebackend.dto;

public class CategoryData {
    private String category;
    private double amount;

    public CategoryData() {}

    public CategoryData(String category, double amount) {
        this.category = category;
        this.amount = amount;
    }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
}
