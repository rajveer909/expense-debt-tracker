package com.example.expensetracker;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.Serializable;

public class Transaction implements Serializable {

    private String id;
    private String title;
    private double amount;
    private String type; // INCOME or EXPENSE
    private String category;
    private String date;
    private String note;

    public Transaction() {
    }

    public Transaction(String id, String title, double amount, String type, String category, String date, String note) {
        this.id = id;
        this.title = title;
        this.amount = amount;
        this.type = type != null ? type.toUpperCase() : "EXPENSE";
        this.category = category;
        this.date = date;
        this.note = note;
    }

    public static Transaction fromJSONObject(JSONObject json) {
        Transaction t = new Transaction();
        t.setId(json.optString("id", null));
        t.setTitle(json.optString("title", ""));
        t.setAmount(json.optDouble("amount", 0.0));
        t.setType(json.optString("type", "EXPENSE"));
        t.setCategory(json.optString("category", "Uncategorized"));
        t.setDate(json.optString("date", ""));
        t.setNote(json.optString("note", ""));
        return t;
    }

    public JSONObject toJSONObject() throws JSONException {
        JSONObject json = new JSONObject();
        if (id != null && !id.isEmpty()) {
            json.put("id", id);
        }
        json.put("title", title);
        json.put("amount", amount);
        json.put("type", type);
        json.put("category", category);
        json.put("date", date);
        json.put("note", note);
        return json;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type != null ? type.toUpperCase() : "EXPENSE";
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
