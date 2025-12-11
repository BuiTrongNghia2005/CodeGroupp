package com.example.expensemanagement;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.expensemanagement.data.AppDatabase;
import com.example.expensemanagement.data.Expense;
import com.example.expensemanagement.data.ExpenseDao;
import com.example.expensemanagement.data.UserManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class CalendarActivity extends AppCompatActivity implements NavigationBarView.OnItemSelectedListener {
    private BottomNavigationView bottomNavigationView;
    private RecyclerView expensesRecyclerView;
    
    private AppDatabase database;
    private ExpenseDao expenseDao;
    private UserManager userManager;
    
    private String userId = null;
    private List<Expense> expenses = new ArrayList<>();
    private ExpenseAdapter expenseAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);
        
        database = AppDatabase.getDatabase(this);
        expenseDao = database.expenseDao();
        userManager = new UserManager(this);
        
        initViews();
        observeData();
    }
    
    private void initViews() {
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        expensesRecyclerView = findViewById(R.id.expensesRecyclerView);
        
        expensesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        expenseAdapter = new ExpenseAdapter();
        expensesRecyclerView.setAdapter(expenseAdapter);
        
        bottomNavigationView.setOnItemSelectedListener(this);
        bottomNavigationView.setSelectedItemId(R.id.nav_calendar);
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
                // Filter out "Hũ tiết kiệm" category
                expenses = expenseList != null ? 
                    expenseList.stream()
                        .filter(e -> !e.getCategory().equals("Hũ tiết kiệm"))
                        .collect(Collectors.toList()) : new ArrayList<>();
                expenseAdapter.notifyDataSetChanged();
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
    
    private class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {
        @NonNull
        @Override
        public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2, parent, false);
            return new ExpenseViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
            Expense expense = expenses.get(position);
            NumberFormat formatter = NumberFormat.getNumberInstance(Locale.getDefault());
            String amount = formatter.format(expense.getAmount()) + " ₫";
            String category = expense.getCategory();
            String date = expense.getDate();
            String type = expense.isIncome() ? "Thu nhập" : "Chi tiêu";
            
            holder.text1.setText(category + " - " + type);
            holder.text2.setText(amount + " • " + date);
        }

        @Override
        public int getItemCount() {
            return expenses.size();
        }
        
        class ExpenseViewHolder extends RecyclerView.ViewHolder {
            TextView text1;
            TextView text2;
            
            ExpenseViewHolder(View itemView) {
                super(itemView);
                text1 = itemView.findViewById(android.R.id.text1);
                text2 = itemView.findViewById(android.R.id.text2);
            }
        }
    }
}
