package com.example.expensemanagement.data;

import android.os.Handler;
import android.os.Looper;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.expensemanagement.data.api.*;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MongoRepository {
    private ApiService apiService;
    private AppDatabase localDb;
    private ExecutorService executorService;
    private Handler mainHandler;

    public interface RepositoryCallback<T> {
        void onSuccess(T result);
        void onFailure(Exception error);
    }

    public MongoRepository(AppDatabase localDb) {
        this.apiService = RetrofitClient.getApiService();
        this.localDb = localDb;
        this.executorService = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public void register(String fullName, String phone, String email, String password, RepositoryCallback<String> callback) {
        RegisterRequest request = new RegisterRequest(fullName, phone, email, password);
        Call<ApiResponse<String>> call = apiService.register(request);
        
        call.enqueue(new Callback<ApiResponse<String>>() {
            @Override
            public void onResponse(Call<ApiResponse<String>> call, Response<ApiResponse<String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    mainHandler.post(() -> callback.onSuccess("Đăng ký thành công!"));
                } else {
                    String errorMsg = response.body() != null ? response.body().getError() : "Đăng ký thất bại";
                    mainHandler.post(() -> callback.onFailure(new Exception(errorMsg)));
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<String>> call, Throwable t) {
                mainHandler.post(() -> callback.onFailure(new Exception(t.getMessage())));
            }
        });
    }

    public void login(String email, String password, RepositoryCallback<UserResponse> callback) {
        LoginRequest request = new LoginRequest(email, password);
        Call<LoginResponse> call = apiService.login(request);
        
        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse loginResponse = response.body();
                    UserResponse userResponse = loginResponse.getUser();
                    
                    // Save to local database
                    executorService.execute(() -> {
                        try {
                            User user = new User(0, userResponse.getFullName(), userResponse.getPhone(), 
                                userResponse.getEmail(), password);
                            localDb.userDao().insertUser(user);
                            
                            mainHandler.post(() -> callback.onSuccess(userResponse));
                        } catch (Exception e) {
                            mainHandler.post(() -> callback.onFailure(e));
                        }
                    });
                } else {
                    String errorMessage;
                    if (response.code() == 401) {
                        errorMessage = "Email hoặc mật khẩu không đúng";
                    } else if (response.code() == 404) {
                        errorMessage = "Không tìm thấy tài khoản";
                    } else {
                        errorMessage = "Đăng nhập thất bại";
                    }
                    mainHandler.post(() -> callback.onFailure(new Exception(errorMessage)));
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                mainHandler.post(() -> callback.onFailure(new Exception(t.getMessage())));
            }
        });
    }

    public void createExpense(String userId, String category, double amount, String description, 
                             String date, boolean isIncome, RepositoryCallback<String> callback) {
        CreateExpenseRequest request = new CreateExpenseRequest(userId, category, amount, description, date, isIncome);
        Call<ApiResponse<String>> call = apiService.createExpense(request);
        
        call.enqueue(new Callback<ApiResponse<String>>() {
            @Override
            public void onResponse(Call<ApiResponse<String>> call, Response<ApiResponse<String>> response) {
                if (response.isSuccessful()) {
                    // Save to local database
                    executorService.execute(() -> {
                        try {
                            Expense expense = new Expense(0, userId, category, amount, description, date, isIncome);
                            localDb.expenseDao().insertExpense(expense);
                            mainHandler.post(() -> callback.onSuccess("Thêm chi tiêu thành công!"));
                        } catch (Exception e) {
                            mainHandler.post(() -> callback.onFailure(e));
                        }
                    });
                } else {
                    String errorMsg = response.body() != null ? response.body().getError() : "Thêm chi tiêu thất bại";
                    mainHandler.post(() -> callback.onFailure(new Exception(errorMsg)));
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<String>> call, Throwable t) {
                mainHandler.post(() -> callback.onFailure(new Exception(t.getMessage())));
            }
        });
    }

    public LiveData<List<Expense>> getExpenses(String userId) {
        // Return LiveData from Room directly - it will automatically update when data changes
        LiveData<List<Expense>> liveData = localDb.expenseDao().getExpensesByUserId(userId);
        
        // Sync from API in background
        executorService.execute(() -> {
            Call<List<ExpenseResponse>> call = apiService.getExpensesByUser(userId);
            call.enqueue(new Callback<List<ExpenseResponse>>() {
                @Override
                public void onResponse(Call<List<ExpenseResponse>> call, Response<List<ExpenseResponse>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        executorService.execute(() -> {
                            try {
                                for (ExpenseResponse expenseResponse : response.body()) {
                                    Expense expense = new Expense(0, expenseResponse.getUserId(), 
                                        expenseResponse.getCategory(), expenseResponse.getAmount(),
                                        expenseResponse.getDescription(), expenseResponse.getDate(), 
                                        expenseResponse.isIncome());
                                    localDb.expenseDao().insertExpense(expense);
                                }
                                // LiveData will automatically update when data is inserted
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        });
                    }
                }

                @Override
                public void onFailure(Call<List<ExpenseResponse>> call, Throwable t) {
                    // If API fails, LiveData from Room will still show local data
                    t.printStackTrace();
                }
            });
        });
        
        return liveData;
    }

    public void updateExpense(String expenseId, String userId, String category, double amount, 
                             String description, String date, boolean isIncome, RepositoryCallback<String> callback) {
        UpdateExpenseRequest request = new UpdateExpenseRequest(userId, category, amount, description, date, isIncome);
        Call<ApiResponse<String>> call = apiService.updateExpense(expenseId, request);
        
        call.enqueue(new Callback<ApiResponse<String>>() {
            @Override
            public void onResponse(Call<ApiResponse<String>> call, Response<ApiResponse<String>> response) {
                if (response.isSuccessful()) {
                    mainHandler.post(() -> callback.onSuccess("Cập nhật thành công!"));
                } else {
                    String errorMsg = response.body() != null ? response.body().getError() : "Cập nhật thất bại";
                    mainHandler.post(() -> callback.onFailure(new Exception(errorMsg)));
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<String>> call, Throwable t) {
                mainHandler.post(() -> callback.onFailure(new Exception(t.getMessage())));
            }
        });
    }

    public void deleteExpense(String expenseId, String userId, RepositoryCallback<String> callback) {
        Call<ApiResponse<String>> call = apiService.deleteExpense(expenseId, userId);
        
        call.enqueue(new Callback<ApiResponse<String>>() {
            @Override
            public void onResponse(Call<ApiResponse<String>> call, Response<ApiResponse<String>> response) {
                if (response.isSuccessful()) {
                    mainHandler.post(() -> callback.onSuccess("Xóa thành công!"));
                } else {
                    String errorMsg = response.body() != null ? response.body().getError() : "Xóa thất bại";
                    mainHandler.post(() -> callback.onFailure(new Exception(errorMsg)));
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<String>> call, Throwable t) {
                mainHandler.post(() -> callback.onFailure(new Exception(t.getMessage())));
            }
        });
    }

    public LiveData<List<ExpenseCategory>> getCategories(String userId) {
        // Return LiveData from Room directly - it will automatically update when data changes
        LiveData<List<ExpenseCategory>> liveData = localDb.categoryDao().getAllCategories(userId);
        
        // Sync from API in background
        executorService.execute(() -> {
            Call<List<CategoryResponse>> call = apiService.getCategoriesByUser(userId);
            call.enqueue(new Callback<List<CategoryResponse>>() {
                @Override
                public void onResponse(Call<List<CategoryResponse>> call, Response<List<CategoryResponse>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        executorService.execute(() -> {
                            try {
                                for (CategoryResponse categoryResponse : response.body()) {
                                    ExpenseCategory category = new ExpenseCategory(0, categoryResponse.getUserId(),
                                        categoryResponse.getName(), categoryResponse.getType());
                                    localDb.categoryDao().insertCategory(category);
                                }
                                // LiveData will automatically update when data is inserted
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        });
                    }
                }

                @Override
                public void onFailure(Call<List<CategoryResponse>> call, Throwable t) {
                    // If API fails, LiveData from Room will still show local data
                    t.printStackTrace();
                }
            });
        });
        
        return liveData;
    }

    public void checkConnection(RepositoryCallback<Boolean> callback) {
        Call<ApiResponse<String>> call = apiService.healthCheck();
        
        call.enqueue(new Callback<ApiResponse<String>>() {
            @Override
            public void onResponse(Call<ApiResponse<String>> call, Response<ApiResponse<String>> response) {
                mainHandler.post(() -> callback.onSuccess(response.isSuccessful()));
            }

            @Override
            public void onFailure(Call<ApiResponse<String>> call, Throwable t) {
                mainHandler.post(() -> callback.onFailure(new Exception(t.getMessage())));
            }
        });
    }
}

