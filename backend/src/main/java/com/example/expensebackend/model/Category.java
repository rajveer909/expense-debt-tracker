package com.example.expensebackend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Document(collection = "categories")
public class Category {

    @Id
    private String id;

    @NotBlank(message = "Category name is required")
    private String name;

    @NotBlank(message = "Transaction type is required")
    @Pattern(regexp = "(?i)INCOME|EXPENSE", message = "Type must be either INCOME or EXPENSE")
    private String type;

    private String icon;
    private String color;
    private String userId;

    public Category() {
    }

    public Category(String id, String name, String type, String icon, String color, String userId) {
        this.id = id;
        this.name = name;
        this.type = type != null ? type.toUpperCase() : null;
        this.icon = icon;
        this.color = color;
        this.userId = userId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type != null ? type.toUpperCase() : null;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
