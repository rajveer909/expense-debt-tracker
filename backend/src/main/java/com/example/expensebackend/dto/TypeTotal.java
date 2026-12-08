package com.example.expensebackend.dto;

public class TypeTotal {
    private String _id; // type (INCOME or EXPENSE)
    private double total;

    public String get_id() {
        return _id;
    }

    public void set_id(String _id) {
        this._id = _id;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }
}