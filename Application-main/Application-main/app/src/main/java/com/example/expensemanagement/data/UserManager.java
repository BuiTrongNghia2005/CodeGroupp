package com.example.expensemanagement.data;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

public class UserManager {
    private static final String PREF_NAME = "user_session";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_NAME = "user_name";
    
    private final SharedPreferences sharedPreferences;
    private final MutableLiveData<String> userIdLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> userEmailLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> userNameLiveData = new MutableLiveData<>();

    public UserManager(Context context) {
        this.sharedPreferences = context.getApplicationContext()
            .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        loadUser();
    }

    private void loadUser() {
        userIdLiveData.setValue(sharedPreferences.getString(KEY_USER_ID, null));
        userEmailLiveData.setValue(sharedPreferences.getString(KEY_USER_EMAIL, null));
        userNameLiveData.setValue(sharedPreferences.getString(KEY_USER_NAME, null));
    }

    public LiveData<String> getUserIdFlow() {
        return userIdLiveData;
    }

    public LiveData<String> getUserEmailFlow() {
        return userEmailLiveData;
    }

    public LiveData<String> getUserNameFlow() {
        return userNameLiveData;
    }

    public void saveUser(String userId, String email, String name) {
        sharedPreferences.edit()
            .putString(KEY_USER_ID, userId)
            .putString(KEY_USER_EMAIL, email)
            .putString(KEY_USER_NAME, name)
            .apply();
        userIdLiveData.setValue(userId);
        userEmailLiveData.setValue(email);
        userNameLiveData.setValue(name);
    }

    public void clearUser() {
        sharedPreferences.edit()
            .remove(KEY_USER_ID)
            .remove(KEY_USER_EMAIL)
            .remove(KEY_USER_NAME)
            .apply();
        userIdLiveData.setValue(null);
        userEmailLiveData.setValue(null);
        userNameLiveData.setValue(null);
    }

    public String getUserId() {
        return sharedPreferences.getString(KEY_USER_ID, null);
    }
}

