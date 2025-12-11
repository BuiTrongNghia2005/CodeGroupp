package com.example.expensemanagement;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import com.example.expensemanagement.data.AppDatabase;
import com.example.expensemanagement.data.Expense;
import com.example.expensemanagement.data.ExpenseDao;
import com.example.expensemanagement.data.SettingsRepository;
import com.example.expensemanagement.data.UserManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class ProfileActivity extends AppCompatActivity implements NavigationBarView.OnItemSelectedListener {
    private BottomNavigationView bottomNavigationView;
    private TextView userNameTextView;
    private TextView userEmailTextView;
    private TextView currentBalanceTextView;
    private TextView totalExpenditureTextView;
    private TextView totalIncomeTextView;
    private Button editProfileButton;
    private Button changePasswordButton;
    
    private AppDatabase database;
    private ExpenseDao expenseDao;
    private UserManager userManager;
    private SettingsRepository settingsRepository;
    
    private String userId = null;
    private List<Expense> expenses = new ArrayList<>();
    private double savingsPot = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        
        database = AppDatabase.getDatabase(this);
        expenseDao = database.expenseDao();
        userManager = new UserManager(this);
        settingsRepository = new SettingsRepository(this);
        
        initViews();
        setupListeners();
        observeData();
    }
    
    private void initViews() {
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        userNameTextView = findViewById(R.id.userNameTextView);
        userEmailTextView = findViewById(R.id.userEmailTextView);
        currentBalanceTextView = findViewById(R.id.currentBalanceTextView);
        totalExpenditureTextView = findViewById(R.id.totalExpenditureTextView);
        totalIncomeTextView = findViewById(R.id.totalIncomeTextView);
        editProfileButton = findViewById(R.id.editProfileButton);
        changePasswordButton = findViewById(R.id.changePasswordButton);
        
        bottomNavigationView.setOnItemSelectedListener(this);
    }
    
    private void setupListeners() {
        editProfileButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditProfileActivity.class);
            startActivity(intent);
        });
        
        changePasswordButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, ChangePasswordActivity.class);
            startActivity(intent);
        });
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
        
        userManager.getUserNameFlow().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String name) {
                userNameTextView.setText(name != null ? name : "Chưa đặt tên");
            }
        });
        
        userManager.getUserEmailFlow().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String email) {
                userEmailTextView.setText(email != null ? email : "");
            }
        });
        
        settingsRepository.getSavingsPotFlow().observe(this, new Observer<Double>() {
            @Override
            public void onChanged(Double pot) {
                savingsPot = pot != null ? pot : 0.0;
                updateUI();
            }
        });
    }
    
    private void loadExpenses() {
        if (userId == null) return;
        
        LiveData<List<Expense>> expensesLiveData = expenseDao.getExpensesByUserId(userId);
        expensesLiveData.observe(this, new Observer<List<Expense>>() {
            @Override
            public void onChanged(List<Expense> expenseList) {
                expenses = expenseList != null ? expenseList : new ArrayList<>();
                updateUI();
            }
        });
    }
    
    private void updateUI() {
        // Calculate totals (excluding "Hũ tiết kiệm")
        // When adding to savings pot, it's recorded as expense (isIncome=false) but excluded from baseBalance
        // So we need to subtract savings pot additions from baseBalance
        double totalExpense = expenses.stream()
            .filter(e -> !e.isIncome() && !e.getCategory().equals("Hũ tiết kiệm"))
            .mapToDouble(Expense::getAmount)
            .sum();
        
        double totalIncome = expenses.stream()
            .filter(e -> e.isIncome() && !e.getCategory().equals("Hũ tiết kiệm"))
            .mapToDouble(Expense::getAmount)
            .sum();
        
        double savingsPotAdditions = expenses.stream()
            .filter(e -> !e.isIncome() && e.getCategory().equals("Hũ tiết kiệm"))
            .mapToDouble(Expense::getAmount)
            .sum();
        
        double savingsPotWithdrawals = expenses.stream()
            .filter(e -> e.isIncome() && e.getCategory().equals("Hũ tiết kiệm"))
            .mapToDouble(Expense::getAmount)
            .sum();
        
        // Base balance = income - expense (excluding savings pot transactions)
        // But we need to subtract money that was added to savings pot from baseBalance
        double baseBalance = totalIncome - totalExpense - savingsPotAdditions + savingsPotWithdrawals;
        double currentBalance = baseBalance + savingsPot; // Same logic as WalletActivity
        
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.getDefault());
        currentBalanceTextView.setText(formatter.format(currentBalance) + " ₫");
        totalExpenditureTextView.setText(formatter.format(totalExpense) + " ₫");
        totalIncomeTextView.setText(formatter.format(totalIncome) + " ₫");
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
            Intent intent = new Intent(this, StatsActivity.class);
            startActivity(intent);
            finish();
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
