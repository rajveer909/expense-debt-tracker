package com.example.expensetracker;

import org.json.JSONObject;

public class Debt {
    private String id;
    private String friendId;
    private double amount;
    private String type; // LENT, BORROWED, REPAYMENT_RECEIVED, REPAYMENT_SENT
    private String description;
    private String date;
    private boolean isSettled;

    public Debt(String id, String friendId, double amount, String type, String description, String date, boolean isSettled) {
        this.id = id;
        this.friendId = friendId;
        this.amount = amount;
        this.type = type;
        this.description = description;
        this.date = date;
        this.isSettled = isSettled;
    }

    public static Debt fromJSONObject(JSONObject obj) {
        return new Debt(
                obj.optString("id", null),
                obj.optString("friendId", null),
                obj.optDouble("amount", 0.0),
                obj.optString("type", "LENT"),
                obj.optString("description", ""),
                obj.optString("date", ""),
                obj.optBoolean("isSettled", false)
        );
    }

    public JSONObject toJSONObject() {
        JSONObject obj = new JSONObject();
        try {
            if (id != null) obj.put("id", id);
            obj.put("friendId", friendId);
            obj.put("amount", amount);
            obj.put("type", type);
            obj.put("description", description);
            obj.put("date", date);
            obj.put("isSettled", isSettled);
        } catch (Exception ignored) {}
        return obj;
    }

    public String getId() { return id; }
    public String getFriendId() { return friendId; }
    public double getAmount() { return amount; }
    public String getType() { return type; }
    public String getDescription() { return description; }
    public String getDate() { return date; }
    public boolean isSettled() { return isSettled; }
}
