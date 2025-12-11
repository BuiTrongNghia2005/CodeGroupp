package com.example.expensemanagement.data.api;

public class UpdateExpenseRequest {
    private String userId;
    private String category;
    private double amount;
    private String description;
    private String date;
    private boolean isIncome;

    public UpdateExpenseRequest(String userId, String category, double amount, String description, String date, boolean isIncome) {
        this.userId = userId;
        this.category = category;
        this.amount = amount;
        this.description = description;
        this.date = date;
        this.isIncome = isIncome;
    }

    // Getters and setters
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
}

