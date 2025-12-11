package com.example.expensemanagement;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import com.example.expensemanagement.data.AppDatabase;
import com.example.expensemanagement.data.SettingsRepository;
import com.example.expensemanagement.data.UserManager;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.textfield.TextInputLayout;
import java.text.NumberFormat;
import java.util.Locale;

public class SettingsActivity extends AppCompatActivity implements NavigationBarView.OnItemSelectedListener {
    private BottomNavigationView bottomNavigationView;
    private TextView expenseLimitTextView;
    private Button editLimitButton;
    private Button resetDataButton;
    
    private SettingsRepository settingsRepository;
    private UserManager userManager;
    private AppDatabase database;
    private ExecutorService executorService;
    private double expenseLimit = SettingsRepository.DEFAULT_EXPENSE_LIMIT;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        
        settingsRepository = new SettingsRepository(this);
        userManager = new UserManager(this);
        database = AppDatabase.getDatabase(this);
        executorService = Executors.newSingleThreadExecutor();
        
        initViews();
        setupListeners();
        observeData();
    }
    
    private void initViews() {
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        expenseLimitTextView = findViewById(R.id.expenseLimitTextView);
        editLimitButton = findViewById(R.id.editLimitButton);
        resetDataButton = findViewById(R.id.resetDataButton);
        
        bottomNavigationView.setOnItemSelectedListener(this);
        bottomNavigationView.setSelectedItemId(R.id.nav_settings);
    }
    
    private void setupListeners() {
        editLimitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEditLimitDialog();
            }
        });
        
        resetDataButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showResetDataDialog();
            }
        });
    }
    
    private void observeData() {
        settingsRepository.getExpenseLimitFlow().observe(this, new Observer<Double>() {
            @Override
            public void onChanged(Double limit) {
                expenseLimit = limit != null ? limit : SettingsRepository.DEFAULT_EXPENSE_LIMIT;
                updateUI();
            }
        });
    }
    
    private void updateUI() {
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.getDefault());
        expenseLimitTextView.setText(formatter.format(expenseLimit) + " ₫");
    }
    
    private void showEditLimitDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Chỉnh sửa hạn mức chi tiêu");
        
        TextInputLayout inputLayout = new TextInputLayout(this);
        inputLayout.setPadding(
            getResources().getDimensionPixelSize(android.R.dimen.dialog_min_width_major) / 4,
            0,
            getResources().getDimensionPixelSize(android.R.dimen.dialog_min_width_major) / 4,
            0
        );
        
        final EditText input = new EditText(this);
        input.setHint("Hạn mức chi tiêu");
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setText(String.valueOf((long)expenseLimit));
        inputLayout.addView(input);
        builder.setView(inputLayout);
        
        builder.setPositiveButton("Lưu", new android.content.DialogInterface.OnClickListener() {
            @Override
            public void onClick(android.content.DialogInterface dialog, int which) {
                String limitText = input.getText().toString().trim().replace(",", "");
                if (TextUtils.isEmpty(limitText)) {
                    return;
                }
                
                try {
                    double limit = Double.parseDouble(limitText);
                    if (limit < 0) {
                        return;
                    }
                    settingsRepository.updateExpenseLimit(limit);
                } catch (NumberFormatException e) {
                    // Ignore
                }
            }
        });
        
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }
    
    private void showResetDataDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Đặt lại dữ liệu");
        builder.setMessage("Bạn có chắc muốn đặt lại tất cả dữ liệu? Hành động này không thể hoàn tác.");
        
        builder.setPositiveButton("Đặt lại", new android.content.DialogInterface.OnClickListener() {
            @Override
            public void onClick(android.content.DialogInterface dialog, int which) {
                String userId = userManager.getUserId();
                if (userId != null) {
                    executorService.execute(() -> {
                        try {
                            // Clear all expenses and categories
                            database.expenseDao().deleteAllExpensesByUserId(userId);
                            database.categoryDao().deleteAllCategoriesByUserId(userId);
                            
                            // Reset settings
                            runOnUiThread(() -> {
                                settingsRepository.resetAllSettings();
                                android.widget.Toast.makeText(SettingsActivity.this, "Đã đặt lại tất cả dữ liệu", android.widget.Toast.LENGTH_SHORT).show();
                            });
                        } catch (Exception e) {
                            runOnUiThread(() -> {
                                android.widget.Toast.makeText(SettingsActivity.this, "Lỗi: " + e.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
                            });
                        }
                    });
                } else {
                    settingsRepository.resetAllSettings();
                    android.widget.Toast.makeText(SettingsActivity.this, "Đã đặt lại cài đặt", android.widget.Toast.LENGTH_SHORT).show();
                }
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
            Intent intent = new Intent(this, WalletActivity.class);
            startActivity(intent);
            finish();
            return true;
        } else if (itemId == R.id.nav_settings) {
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
