package com.example.expensemanagement.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {User.class, Expense.class, ExpenseCategory.class, IncomeSource.class}, version = 10)
public abstract class AppDatabase extends RoomDatabase {

    public abstract UserDao userDao();
    public abstract ExpenseDao expenseDao();
    public abstract CategoryDao categoryDao();
    public abstract IncomeSourceDao incomeSourceDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getDatabase(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                        context.getApplicationContext(),
                        AppDatabase.class,
                        "expense_db"
                    )
                    .fallbackToDestructiveMigration()
                    .build();
                }
            }
        }
        return INSTANCE;
    }
}

