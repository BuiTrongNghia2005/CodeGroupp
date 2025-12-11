package com.example.expensemanagement;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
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
import com.google.android.material.textfield.TextInputLayout;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WalletActivity extends AppCompatActivity implements NavigationBarView.OnItemSelectedListener {
    private BottomNavigationView bottomNavigationView;
    private TextView currentBalanceTextView;
    private TextView savingsPotTextView;
    private Button addToPotButton;
    private Button withdrawFromPotButton;
    
    private AppDatabase database;
    private ExpenseDao expenseDao;
    private UserManager userManager;
    private SettingsRepository settingsRepository;
    private ExecutorService executorService;
    
    private String userId = null;
    private List<Expense> expenses = new ArrayList<>();
    private double savingsPot = 0.0;
    private double currentBalance = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wallet);
        
        executorService = Executors.newSingleThreadExecutor();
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
        currentBalanceTextView = findViewById(R.id.currentBalanceTextView);
        savingsPotTextView = findViewById(R.id.savingsPotTextView);
        addToPotButton = findViewById(R.id.addToPotButton);
        withdrawFromPotButton = findViewById(R.id.withdrawFromPotButton);
        
        bottomNavigationView.setOnItemSelectedListener(this);
        bottomNavigationView.setSelectedItemId(R.id.nav_wallet);
    }
    
    private void setupListeners() {
        addToPotButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPotDialog(true);
            }
        });
        
        withdrawFromPotButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPotDialog(false);
            }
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
                calculateBalance();
                updateUI();
            }
        });
    }
    
    private void calculateBalance() {
        // Calculate base balance: totalIncome - totalExpense (excluding "Hũ tiết kiệm")
        // When adding to savings pot, it's recorded as expense (isIncome=false) but excluded from baseBalance
        // So we need to subtract savings pot additions from baseBalance
        double totalExpense = 0.0;
        double totalIncome = 0.0;
        double savingsPotAdditions = 0.0; // Money added to pot (recorded as expenses)
        double savingsPotWithdrawals = 0.0; // Money withdrawn from pot (recorded as income)
        
        for (Expense expense : expenses) {
            if (expense.getCategory().equals("Hũ tiết kiệm")) {
                // Track savings pot transactions separately
                if (expense.isIncome()) {
                    savingsPotWithdrawals += expense.getAmount();
                } else {
                    savingsPotAdditions += expense.getAmount();
                }
                continue; // Skip from base balance calculation
            }
            
            if (expense.isIncome()) {
                totalIncome += expense.getAmount();
            } else {
                totalExpense += expense.getAmount();
            }
        }
        
        // Base balance = income - expense (excluding savings pot transactions)
        // But we need to subtract money that was added to savings pot from baseBalance
        // because that money came from baseBalance
        double baseBalance = totalIncome - totalExpense - savingsPotAdditions + savingsPotWithdrawals;
        currentBalance = baseBalance + savingsPot; // Current balance = base balance + savings pot
    }
    
    private void updateUI() {
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.getDefault());
        currentBalanceTextView.setText(formatter.format(currentBalance) + " ₫");
        savingsPotTextView.setText(formatter.format(savingsPot) + " ₫");
    }
    
    private void showPotDialog(boolean isAdding) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(isAdding ? "Thêm vào hũ tiết kiệm" : "Rút từ hũ tiết kiệm");
        
        TextInputLayout inputLayout = new TextInputLayout(this);
        inputLayout.setPadding(
            getResources().getDimensionPixelSize(android.R.dimen.dialog_min_width_major) / 4,
            0,
            getResources().getDimensionPixelSize(android.R.dimen.dialog_min_width_major) / 4,
            0
        );
        
        final EditText input = new EditText(this);
        input.setHint("Số tiền");
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        inputLayout.addView(input);
        builder.setView(inputLayout);
        
        builder.setPositiveButton(isAdding ? "Thêm" : "Rút", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String amountText = input.getText().toString().trim().replace(",", "");
                if (TextUtils.isEmpty(amountText)) {
                    Toast.makeText(WalletActivity.this, "Vui lòng nhập số tiền", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                double amount;
                try {
                    amount = Double.parseDouble(amountText);
                    if (amount <= 0) {
                        Toast.makeText(WalletActivity.this, "Số tiền phải lớn hơn 0", Toast.LENGTH_SHORT).show();
                        return;
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(WalletActivity.this, "Số tiền không hợp lệ", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                if (userId == null) {
                    Toast.makeText(WalletActivity.this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                executorService.execute(() -> {
                    try {
                        double newPotAmount;
                        if (isAdding) {
                            newPotAmount = savingsPot + amount;
                        } else {
                            if (amount > savingsPot) {
                                runOnUiThread(() -> {
                                    Toast.makeText(WalletActivity.this, "Số tiền rút không được vượt quá số tiền trong hũ", Toast.LENGTH_SHORT).show();
                                });
                                return;
                            }
                            newPotAmount = savingsPot - amount;
                        }
                        
                        settingsRepository.updateSavingsPot(newPotAmount);
                        
                        // Create expense/income entry to reflect the transaction
                        String today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
                        Expense expense = new Expense(0, userId, "Hũ tiết kiệm", amount, 
                            isAdding ? "Thêm vào hũ tiết kiệm" : "Rút từ hũ tiết kiệm", 
                            today, !isAdding); // Adding to pot = expense, Withdrawing = income
                        expenseDao.insertExpense(expense);
                        
                        runOnUiThread(() -> {
                            Toast.makeText(WalletActivity.this, "Đã cập nhật hũ tiết kiệm", Toast.LENGTH_SHORT).show();
                        });
                    } catch (Exception e) {
                        runOnUiThread(() -> {
                            Toast.makeText(WalletActivity.this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
                    }
                });
            }
        });
        
        builder.setNegativeButton("Hủy", null);
        builder.show();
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
            return true;
        } else if (itemId == R.id.nav_settings) {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
            finish();
            return true;
        }
        
        return false;
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}
