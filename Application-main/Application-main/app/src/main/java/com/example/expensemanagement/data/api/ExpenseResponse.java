package com.example.expensemanagement.data.api;

public class ExpenseResponse {
    private String _id;
    private String userId;
    private String category;
    private double amount;
    private String description;
    private String date;
    private boolean isIncome;
    private String createdAt;

    public ExpenseResponse() {
    }

    // Getters and setters
    public String get_id() { return _id; }
    public void set_id(String _id) { this._id = _id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public boolean isIncome() { return isIncome; }
    public void setIncome(boolean income) { isIncome = income; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}

