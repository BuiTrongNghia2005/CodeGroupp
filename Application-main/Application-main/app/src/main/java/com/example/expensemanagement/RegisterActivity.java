package com.example.expensemanagement;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.expensemanagement.data.AppDatabase;
import com.example.expensemanagement.data.MongoRepository;
import com.example.expensemanagement.data.SettingsRepository;

public class RegisterActivity extends AppCompatActivity {
    private EditText nameEditText;
    private EditText phoneEditText;
    private EditText emailEditText;
    private EditText passwordEditText;
    private EditText confirmPasswordEditText;
    private Button registerButton;
    private TextView loginLink;
    private ImageButton languageButton;
    private ImageButton passwordVisibilityButton;
    private ImageButton confirmPasswordVisibilityButton;
    private boolean passwordVisible = false;
    private boolean confirmPasswordVisible = false;
    
    private MongoRepository mongoRepository;
    private SettingsRepository settingsRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        
        AppDatabase db = AppDatabase.getDatabase(this);
        mongoRepository = new MongoRepository(db);
        settingsRepository = new SettingsRepository(this);
        
        initViews();
        setupListeners();
    }
    
    private void initViews() {
        nameEditText = findViewById(R.id.nameEditText);
        phoneEditText = findViewById(R.id.phoneEditText);
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        registerButton = findViewById(R.id.registerButton);
        loginLink = findViewById(R.id.loginLink);
        languageButton = findViewById(R.id.languageButton);
        passwordVisibilityButton = findViewById(R.id.passwordVisibilityButton);
        confirmPasswordVisibilityButton = findViewById(R.id.confirmPasswordVisibilityButton);
    }
    
    private void setupListeners() {
        registerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = nameEditText.getText().toString().trim();
                String phone = phoneEditText.getText().toString().trim();
                String email = emailEditText.getText().toString().trim();
                String password = passwordEditText.getText().toString().trim();
                String confirmPassword = confirmPasswordEditText.getText().toString().trim();
                
                if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                    Toast.makeText(RegisterActivity.this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                if (!password.equals(confirmPassword)) {
                    Toast.makeText(RegisterActivity.this, "Mật khẩu xác nhận không khớp", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                mongoRepository.register(name, phone, email, password, new MongoRepository.RepositoryCallback<String>() {
                    @Override
                    public void onSuccess(String result) {
                        Toast.makeText(RegisterActivity.this, result, Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                        startActivity(intent);
                        finish();
                    }

                    @Override
                    public void onFailure(Exception error) {
                        String errorMessage = error.getMessage();
                        if (errorMessage != null && errorMessage.toLowerCase().contains("already exists")) {
                            errorMessage = "Email đã tồn tại";
                        }
                        Toast.makeText(RegisterActivity.this, 
                            errorMessage != null ? errorMessage : "Đăng ký thất bại",
                            Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
        
        loginLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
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
        
        confirmPasswordVisibilityButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmPasswordVisible = !confirmPasswordVisible;
                if (confirmPasswordVisible) {
                    confirmPasswordEditText.setInputType(InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                } else {
                    confirmPasswordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                }
                confirmPasswordEditText.setSelection(confirmPasswordEditText.getText().length());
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

