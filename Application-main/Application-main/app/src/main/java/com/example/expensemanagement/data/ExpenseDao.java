package com.example.expensemanagement.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface ExpenseDao {
    @Insert
    void insertExpense(Expense expense);

    @Query("SELECT * FROM expenses WHERE userId = :userId ORDER BY id DESC")
    LiveData<List<Expense>> getExpensesByUserId(String userId);

    @Deprecated
    @Query("SELECT * FROM expenses ORDER BY id DESC")
    LiveData<List<Expense>> getAllExpenses();

    @Query("SELECT IFNULL(SUM(amount), 0) FROM expenses " +
           "WHERE userId = :userId AND isIncome = 0 AND strftime('%Y-%m', date) = :yearMonth")
    Double getMonthlyExpenseTotal(String userId, String yearMonth);

    @Delete
    void deleteExpense(Expense expense);

    @Query("DELETE FROM expenses WHERE userId = :userId")
    void deleteAllExpensesByUserId(String userId);
}

