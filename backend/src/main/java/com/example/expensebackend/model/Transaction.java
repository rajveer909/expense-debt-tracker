package com.example.expensebackend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

@Document(collection = "transactions")
public class Transaction {

    @Id
    private String id;

    @NotBlank(message = "Title is required and cannot be blank")
    private String title;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be greater than zero")
    private Double amount;

    @NotBlank(message = "Transaction type is required")
    @Pattern(regexp = "(?i)INCOME|EXPENSE", message = "Type must be either INCOME or EXPENSE")
    private String type;

    private String category;
    private String date;
    private String note;
    private String userId;

    public Transaction() {
    }

    public Transaction(String id, String title, Double amount, String type, String category, String date, String note, String userId) {
        this.id = id;
        this.title = title;
        this.amount = amount;
        this.type = type != null ? type.toUpperCase() : null;
        this.category = category;
        this.date = date;
        this.note = note;
        this.userId = userId;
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

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type != null ? type.toUpperCase() : null;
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

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
