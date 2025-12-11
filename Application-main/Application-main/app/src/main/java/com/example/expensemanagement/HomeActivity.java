package com.example.expensemanagement;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.expensemanagement.data.AppDatabase;
import com.example.expensemanagement.data.CategoryDao;
import com.example.expensemanagement.data.Expense;
import com.example.expensemanagement.data.ExpenseCategory;
import com.example.expensemanagement.data.ExpenseDao;
import com.example.expensemanagement.data.SettingsRepository;
import com.example.expensemanagement.data.UserManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.tabs.TabLayout;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HomeActivity extends AppCompatActivity implements NavigationBarView.OnItemSelectedListener {
    private BottomNavigationView bottomNavigationView;
    private TabLayout tabLayout;
    private RecyclerView categoryRecyclerView;
    private EditText amountEditText;
    private Button submitButton;
    private TextView warningTextView;
    private FloatingActionButton addCategoryFab;
    
    private String selectedTab = "EXPENSE";
    private ExpenseCategory selectedCategory = null;
    private CategoryAdapter categoryAdapter;
    
    private AppDatabase database;
    private ExpenseDao expenseDao;
    private CategoryDao categoryDao;
    private UserManager userManager;
    private SettingsRepository settingsRepository;
    private ExecutorService executorService;
    
    private String userId = null;
    private List<ExpenseCategory> categories = new ArrayList<>();
    private List<Expense> expenses = new ArrayList<>();
    private double expenseLimit = SettingsRepository.DEFAULT_EXPENSE_LIMIT;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        
        executorService = Executors.newSingleThreadExecutor();
        database = AppDatabase.getDatabase(this);
        expenseDao = database.expenseDao();
        categoryDao = database.categoryDao();
        userManager = new UserManager(this);
        settingsRepository = new SettingsRepository(this);
        
        initViews();
        setupListeners();
        observeData();
    }
    
    private void initViews() {
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        tabLayout = findViewById(R.id.tabLayout);
        categoryRecyclerView = findViewById(R.id.categoryRecyclerView);
        amountEditText = findViewById(R.id.amountEditText);
        submitButton = findViewById(R.id.submitButton);
        warningTextView = findViewById(R.id.warningTextView);
        addCategoryFab = findViewById(R.id.addCategoryFab);
        
        categoryRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        categoryAdapter = new CategoryAdapter();
        categoryRecyclerView.setAdapter(categoryAdapter);
        
        bottomNavigationView.setOnItemSelectedListener(this);
        bottomNavigationView.setSelectedItemId(R.id.nav_home);
    }
    
    private void setupListeners() {
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                selectedTab = tab.getPosition() == 0 ? "EXPENSE" : "INCOME";
                selectedCategory = null;
                categoryAdapter.notifyDataSetChanged();
                loadCategories();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
        
        submitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitTransaction();
            }
        });
        
        addCategoryFab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddCategoryDialog();
            }
        });
        
        // Add TextWatcher to check expense limit when typing amount
        amountEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                checkExpenseLimit();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
    
    private void observeData() {
        userManager.getUserIdFlow().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String id) {
                userId = id;
                if (id != null) {
                    loadCategories();
                    loadExpenses();
                }
            }
        });
        
        settingsRepository.getExpenseLimitFlow().observe(this, new Observer<Double>() {
            @Override
            public void onChanged(Double limit) {
                expenseLimit = limit;
                checkExpenseLimit();
            }
        });
    }
    
    private void loadCategories() {
        if (userId == null) return;
        
        LiveData<List<ExpenseCategory>> categoriesLiveData = categoryDao.getCategoriesByType(userId, selectedTab);
        categoriesLiveData.observe(this, new Observer<List<ExpenseCategory>>() {
            @Override
            public void onChanged(List<ExpenseCategory> categoryList) {
                categories = categoryList != null ? categoryList : new ArrayList<>();
                categoryAdapter.notifyDataSetChanged();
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
                checkExpenseLimit();
            }
        });
    }
    
    private void submitTransaction() {
        if (selectedCategory == null) {
            Toast.makeText(this, "Vui lòng chọn danh mục", Toast.LENGTH_SHORT).show();
            return;
        }
        
        String amountText = amountEditText.getText().toString().trim().replace(",", "");
        if (TextUtils.isEmpty(amountText)) {
            Toast.makeText(this, "Vui lòng nhập số tiền", Toast.LENGTH_SHORT).show();
            return;
        }
        
        double amount;
        try {
            amount = Double.parseDouble(amountText);
            if (amount <= 0) {
                Toast.makeText(this, "Số tiền phải lớn hơn 0", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Số tiền không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (userId == null) {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Check expense limit for EXPENSE tab (excluding "Hũ tiết kiệm")
        if (selectedTab.equals("EXPENSE") && !selectedCategory.getName().equals("Hũ tiết kiệm")) {
            checkAndWarnExpenseLimit(amount);
        }
        
        executorService.execute(() -> {
            try {
                String date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
                Expense expense = new Expense(0, userId, selectedCategory.getName(), amount, "", date, selectedTab.equals("INCOME"));
                expenseDao.insertExpense(expense);
                
                runOnUiThread(() -> {
                    Toast.makeText(this, "Đã thêm giao dịch thành công", Toast.LENGTH_SHORT).show();
                    amountEditText.setText("");
                    selectedCategory = null;
                    categoryAdapter.notifyDataSetChanged();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
    
    private void checkAndWarnExpenseLimit(double newAmount) {
        executorService.execute(() -> {
            try {
                String currentMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
                double monthlyTotal = 0.0;
                
                // Calculate monthly total from expenses (excluding "Hũ tiết kiệm")
                for (Expense expense : expenses) {
                    if (!expense.isIncome() && 
                        !expense.getCategory().equals("Hũ tiết kiệm") &&
                        expense.getDate().startsWith(currentMonth)) {
                        monthlyTotal += expense.getAmount();
                    }
                }
                
                double totalAfterAdd = monthlyTotal + newAmount;
                
                if (expenseLimit > 0 && totalAfterAdd > expenseLimit) {
                    runOnUiThread(() -> {
                        warningTextView.setVisibility(View.VISIBLE);
                        String message = String.format("Cảnh báo: Bạn đã vượt quá hạn mức chi tiêu tháng này! (%.0f / %.0f)", 
                            totalAfterAdd, expenseLimit);
                        warningTextView.setText(message);
                    });
                } else {
                    runOnUiThread(() -> {
                        warningTextView.setVisibility(View.GONE);
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
    
    private void checkExpenseLimit() {
        if (selectedTab.equals("EXPENSE") && selectedCategory != null && 
            !selectedCategory.getName().equals("Hũ tiết kiệm")) {
            String amountText = amountEditText.getText().toString().trim().replace(",", "");
            if (!TextUtils.isEmpty(amountText)) {
                try {
                    double amount = Double.parseDouble(amountText);
                    checkAndWarnExpenseLimit(amount);
                } catch (NumberFormatException e) {
                    // Ignore
                }
            }
        }
    }
    
    private void showAddCategoryDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Thêm danh mục mới");
        
        final EditText input = new EditText(this);
        input.setHint("Tên danh mục");
        builder.setView(input);
        
        builder.setPositiveButton("Thêm", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String categoryName = input.getText().toString().trim();
                if (TextUtils.isEmpty(categoryName)) {
                    Toast.makeText(HomeActivity.this, "Tên danh mục không được để trống", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                if (userId == null) {
                    Toast.makeText(HomeActivity.this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                executorService.execute(() -> {
                    try {
                        // Check if category exists
                        Boolean exists = categoryDao.categoryExists(userId, categoryName, selectedTab);
                        if (exists != null && exists) {
                            runOnUiThread(() -> {
                                Toast.makeText(HomeActivity.this, "Danh mục đã tồn tại", Toast.LENGTH_SHORT).show();
                            });
                            return;
                        }
                        
                        ExpenseCategory category = new ExpenseCategory(0, userId, categoryName, selectedTab);
                        categoryDao.insertCategory(category);
                        
                        runOnUiThread(() -> {
                            Toast.makeText(HomeActivity.this, "Đã thêm danh mục thành công", Toast.LENGTH_SHORT).show();
                        });
                    } catch (Exception e) {
                        runOnUiThread(() -> {
                            Toast.makeText(HomeActivity.this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
                    }
                });
            }
        });
        
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }
    
    private void showDeleteCategoryDialog(ExpenseCategory category) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Xóa danh mục");
        builder.setMessage("Bạn có chắc muốn xóa danh mục \"" + category.getName() + "\"?");
        
        builder.setPositiveButton("Xóa", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                executorService.execute(() -> {
                    try {
                        categoryDao.deleteCategory(category);
                        runOnUiThread(() -> {
                            Toast.makeText(HomeActivity.this, "Đã xóa danh mục", Toast.LENGTH_SHORT).show();
                        });
                    } catch (Exception e) {
                        runOnUiThread(() -> {
                            Toast.makeText(HomeActivity.this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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
            return true;
        } else if (itemId == R.id.nav_calendar) {
            Intent intent = new Intent(this, CalendarActivity.class);
            startActivity(intent);
            return true;
        } else if (itemId == R.id.nav_stats) {
            Intent intent = new Intent(this, StatsActivity.class);
            startActivity(intent);
            return true;
        } else if (itemId == R.id.nav_wallet) {
            Intent intent = new Intent(this, WalletActivity.class);
            startActivity(intent);
            return true;
        } else if (itemId == R.id.nav_settings) {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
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
    
    // Category Adapter
    private class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {
        @NonNull
        @Override
        public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false);
            return new CategoryViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
            ExpenseCategory category = categories.get(position);
            holder.categoryNameTextView.setText(category.getName());
            
            boolean isSelected = selectedCategory != null && selectedCategory.getId() == category.getId();
            holder.itemView.setSelected(isSelected);
            holder.itemView.setBackgroundResource(isSelected ? 
                android.R.color.holo_orange_light : android.R.color.transparent);
            
            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectedCategory = category;
                    notifyDataSetChanged();
                }
            });
            
            // Long press to delete
            holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    showDeleteCategoryDialog(category);
                    return true;
                }
            });
        }

        @Override
        public int getItemCount() {
            return categories.size();
        }
        
        class CategoryViewHolder extends RecyclerView.ViewHolder {
            TextView categoryNameTextView;
            ImageButton deleteCategoryButton;
            
            CategoryViewHolder(View itemView) {
                super(itemView);
                categoryNameTextView = itemView.findViewById(R.id.categoryNameTextView);
                deleteCategoryButton = itemView.findViewById(R.id.deleteCategoryButton);
            }
        }
    }
}
