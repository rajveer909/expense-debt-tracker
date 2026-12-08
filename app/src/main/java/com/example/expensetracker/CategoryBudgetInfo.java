package com.example.expensetracker;

public class CategoryBudgetInfo {
    private String id;
    private String categoryName;
    private double limit;
    private double spent;

    public CategoryBudgetInfo(String id, String categoryName, double limit, double spent) {
        this.id = id;
        this.categoryName = categoryName;
        this.limit = limit;
        this.spent = spent;
    }

    public String getId() { return id; }
    public String getCategoryName() { return categoryName; }
    public double getLimit() { return limit; }
    public double getSpent() { return spent; }

    public void setLimit(double limit) { this.limit = limit; }
    public void setSpent(double spent) { this.spent = spent; }
}
