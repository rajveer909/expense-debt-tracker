package com.example.expensebackend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Document(collection = "debts")
public class Debt {

    @Id
    private String id;

    @NotBlank(message = "Friend ID is required")
    private String friendId;

    private String userId;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be greater than zero")
    private Double amount;

    // "LENT", "BORROWED", "REPAYMENT_RECEIVED", "REPAYMENT_SENT"
    @NotBlank(message = "Type is required")
    private String type;

    private String description;
    private String date;
    
    // Status flag if this specific debt is fully settled (useful for history)
    private boolean isSettled = false;

    public Debt() {}

    public Debt(String id, String friendId, String userId, Double amount, String type, String description, String date) {
        this.id = id;
        this.friendId = friendId;
        this.userId = userId;
        this.amount = amount;
        this.type = type != null ? type.toUpperCase() : null;
        this.description = description;
        this.date = date;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getFriendId() { return friendId; }
    public void setFriendId(String friendId) { this.friendId = friendId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type != null ? type.toUpperCase() : null; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public boolean isSettled() { return isSettled; }
    public void setSettled(boolean settled) { isSettled = settled; }
}
