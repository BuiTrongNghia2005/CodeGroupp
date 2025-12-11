package com.example.expensemanagement.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Dao
public interface IncomeSourceDao {
    @Insert
    long insertIncomeSource(IncomeSource incomeSource);

    @Update
    void updateIncomeSource(IncomeSource incomeSource);

    @Delete
    void deleteIncomeSource(IncomeSource incomeSource);

    @Query("SELECT * FROM income_sources WHERE userId = :userId ORDER BY id ASC")
    LiveData<List<IncomeSource>> getIncomeSourcesByUserId(String userId);

    @Deprecated
    @Query("SELECT * FROM income_sources ORDER BY id ASC")
    LiveData<List<IncomeSource>> getAllIncomeSources();

    @Query("SELECT * FROM income_sources WHERE id = :id LIMIT 1")
    IncomeSource getIncomeSourceById(int id);
}

