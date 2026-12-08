package com.example.expensetracker;

import org.json.JSONObject;

public class Friend {
    private String id;
    private String name;
    private String contact;
    private double balance;

    public Friend(String id, String name, String contact, double balance) {
        this.id = id;
        this.name = name;
        this.contact = contact;
        this.balance = balance;
    }

    public static Friend fromJSONObject(JSONObject obj) {
        return new Friend(
                obj.optString("id", null),
                obj.optString("name", "Unknown"),
                obj.optString("contact", ""),
                obj.optDouble("balance", 0.0)
        );
    }

    public JSONObject toJSONObject() {
        JSONObject obj = new JSONObject();
        try {
            obj.put("id", id);
            obj.put("name", name);
            obj.put("contact", contact);
        } catch (Exception ignored) {}
        return obj;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getContact() { return contact; }
    public double getBalance() { return balance; }
}
