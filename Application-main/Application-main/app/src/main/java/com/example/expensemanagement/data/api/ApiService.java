package com.example.expensemanagement.data.api;

import retrofit2.Call;
import retrofit2.http.*;

import java.util.List;
import java.util.Map;

public interface ApiService {
    
    @POST("api/users/register")
    Call<ApiResponse<String>> register(@Body RegisterRequest request);
    
    @POST("api/users/login")
    Call<LoginResponse> login(@Body LoginRequest request);
    
    @GET("api/users/{id}")
    Call<UserResponse> getUser(@Path("id") String userId);
    
    @POST("api/expenses")
    Call<ApiResponse<String>> createExpense(@Body CreateExpenseRequest request);
    
    @GET("api/expenses/user/{userId}")
    Call<List<ExpenseResponse>> getExpensesByUser(@Path("userId") String userId);
    
    @PUT("api/expenses/{id}")
    Call<ApiResponse<String>> updateExpense(
        @Path("id") String expenseId,
        @Body UpdateExpenseRequest request
    );
    
    @DELETE("api/expenses/{id}")
    Call<ApiResponse<String>> deleteExpense(
        @Path("id") String expenseId,
        @Query("userId") String userId
    );
    
    @GET("api/categories/user/{userId}")
    Call<List<CategoryResponse>> getCategoriesByUser(@Path("userId") String userId);
    
    @POST("api/categories")
    Call<ApiResponse<String>> createCategory(@Body Map<String, String> category);
    
    @GET("api/health")
    Call<ApiResponse<String>> healthCheck();
}

