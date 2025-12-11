package com.example.expensemanagement.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "categories")
public class ExpenseCategory {
    @PrimaryKey(autoGenerate = true)
    private int id = 0;
    
    private String userId = "";
    private String name;
    private String type = "EXPENSE";

    public ExpenseCategory() {
    }

    public ExpenseCategory(int id, String userId, String name, String type) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.type = type;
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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}

