package com.example.expensemanagement;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import com.example.expensemanagement.data.AppDatabase;
import com.example.expensemanagement.data.MongoRepository;
import com.example.expensemanagement.data.SettingsRepository;
import com.example.expensemanagement.data.UserManager;
import com.example.expensemanagement.data.api.UserResponse;

public class LoginActivity extends AppCompatActivity {
    private EditText emailEditText;
    private EditText passwordEditText;
    private Button loginButton;
    private TextView registerLink;
    private ImageButton languageButton;
    private ImageButton passwordVisibilityButton;
    private boolean passwordVisible = false;
    
    private MongoRepository mongoRepository;
    private UserManager userManager;
    private SettingsRepository settingsRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        
        AppDatabase db = AppDatabase.getDatabase(this);
        mongoRepository = new MongoRepository(db);
        userManager = new UserManager(this);
        settingsRepository = new SettingsRepository(this);
        
        initViews();
        setupListeners();
    }
    
    private void initViews() {
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        registerLink = findViewById(R.id.registerLink);
        languageButton = findViewById(R.id.languageButton);
        passwordVisibilityButton = findViewById(R.id.passwordVisibilityButton);
    }
    
    private void setupListeners() {
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = emailEditText.getText().toString().trim();
                String password = passwordEditText.getText().toString().trim();
                
                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                mongoRepository.login(email, password, new MongoRepository.RepositoryCallback<UserResponse>() {
                    @Override
                    public void onSuccess(UserResponse userResponse) {
                        userManager.saveUser(userResponse.getId(), userResponse.getEmail(), userResponse.getFullName());
                        Toast.makeText(LoginActivity.this, "Đăng nhập thành công", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                        startActivity(intent);
                        finish();
                    }

                    @Override
                    public void onFailure(Exception error) {
                        Toast.makeText(LoginActivity.this, 
                            error.getMessage() != null ? error.getMessage() : "Thông tin đăng nhập không hợp lệ",
                            Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
        
        registerLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
        
        passwordVisibilityButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                passwordVisible = !passwordVisible;
                if (passwordVisible) {
                    passwordEditText.setInputType(InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                } else {
                    passwordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                }
                passwordEditText.setSelection(passwordEditText.getText().length());
            }
        });
        
        languageButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // TODO: Show language dialog
            }
        });
    }
}

