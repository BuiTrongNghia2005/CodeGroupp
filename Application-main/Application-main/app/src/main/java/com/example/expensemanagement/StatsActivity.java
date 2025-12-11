package com.example.expensemanagement;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import com.example.expensemanagement.data.AppDatabase;
import com.example.expensemanagement.data.Expense;
import com.example.expensemanagement.data.ExpenseDao;
import com.example.expensemanagement.data.UserManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class StatsActivity extends AppCompatActivity implements NavigationBarView.OnItemSelectedListener {
    private BottomNavigationView bottomNavigationView;
    
    private AppDatabase database;
    private ExpenseDao expenseDao;
    private UserManager userManager;
    
    private String userId = null;
    private List<Expense> expenses = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);
        
        database = AppDatabase.getDatabase(this);
        expenseDao = database.expenseDao();
        userManager = new UserManager(this);
        
        initViews();
        observeData();
    }
    
    private void initViews() {
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setOnItemSelectedListener(this);
        bottomNavigationView.setSelectedItemId(R.id.nav_stats);
    }
    
    private void observeData() {
        userManager.getUserIdFlow().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String id) {
                userId = id;
                if (id != null) {
                    loadExpenses();
                }
            }
        });
    }
    
    private void loadExpenses() {
        if (userId == null) return;
        
        LiveData<List<Expense>> expensesLiveData = expenseDao.getExpensesByUserId(userId);
        expensesLiveData.observe(this, new Observer<List<Expense>>() {
            @Override
            public void onChanged(List<Expense> expenseList) {
                // Filter out "Hũ tiết kiệm" and income, only show expenses for current month
                YearMonth currentMonth = YearMonth.now();
                expenses = expenseList != null ? 
                    expenseList.stream()
                        .filter(e -> !e.getCategory().equals("Hũ tiết kiệm"))
                        .filter(e -> !e.isIncome())
                        .filter(e -> {
                            try {
                                LocalDate date = LocalDate.parse(e.getDate());
                                return YearMonth.from(date).equals(currentMonth);
                            } catch (Exception ex) {
                                return false;
                            }
                        })
                        .collect(Collectors.toList()) : new ArrayList<>();
                // TODO: Update chart/statistics UI
            }
        });
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        
        if (itemId == R.id.nav_home) {
            Intent intent = new Intent(this, HomeActivity.class);
            startActivity(intent);
            finish();
            return true;
        } else if (itemId == R.id.nav_calendar) {
            Intent intent = new Intent(this, CalendarActivity.class);
            startActivity(intent);
            finish();
            return true;
        } else if (itemId == R.id.nav_stats) {
            return true;
        } else if (itemId == R.id.nav_wallet) {
            Intent intent = new Intent(this, WalletActivity.class);
            startActivity(intent);
            finish();
            return true;
        } else if (itemId == R.id.nav_settings) {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
            finish();
            return true;
        }
        
        return false;
    }
}
