package com.example.expensemanagement.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "income_sources")
public class IncomeSource {
    @PrimaryKey(autoGenerate = true)
    private int id = 0;
    
    private String userId = "";
    private String name;
    private double amount;

    public IncomeSource() {
    }

    public IncomeSource(int id, String userId, String name, double amount) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.amount = amount;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }
}

