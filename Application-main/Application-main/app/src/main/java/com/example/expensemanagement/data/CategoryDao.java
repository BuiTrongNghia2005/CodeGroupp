package com.example.expensemanagement.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import java.util.List;

@Dao
public interface CategoryDao {
    @Query("SELECT * FROM categories WHERE userId = :userId AND type = :type ORDER BY name ASC")
    LiveData<List<ExpenseCategory>> getCategoriesByType(String userId, String type);

    @Query("SELECT * FROM categories WHERE userId = :userId ORDER BY name ASC")
    LiveData<List<ExpenseCategory>> getAllCategories(String userId);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertCategory(ExpenseCategory category);

    @Delete
    void deleteCategory(ExpenseCategory category);

    @Query("SELECT EXISTS(SELECT 1 FROM categories WHERE userId = :userId AND LOWER(name) = LOWER(:name) AND type = :type)")
    Boolean categoryExists(String userId, String name, String type);

    @Query("DELETE FROM categories WHERE userId = :userId")
    void deleteAllCategoriesByUserId(String userId);
}

