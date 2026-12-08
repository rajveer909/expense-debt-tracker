package com.example.expensebackend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.NotBlank;

@Document(collection = "friends")
public class Friend {

    @Id
    private String id;

    @NotBlank(message = "Name is required")
    private String name;

    private String contact; // Optional Phone/Email
    
    private String userId; // The owner of this friend record

    // Transient or calculated on the fly, but we can store it for quick access if needed.
    // Positive = They owe user. Negative = User owes them.
    private Double balance = 0.0;

    public Friend() {}

    public Friend(String id, String name, String contact, String userId) {
        this.id = id;
        this.name = name;
        this.contact = contact;
        this.userId = userId;
        this.balance = 0.0;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public Double getBalance() { return balance; }
    public void setBalance(Double balance) { this.balance = balance; }
}
