package com.example.expensemanagement.data;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

public class SettingsRepository {
    private static final String PREF_NAME = "user_settings";
    private static final String KEY_EXPENSE_LIMIT = "expense_limit";
    private static final String KEY_LANGUAGE = "language";
    private static final String KEY_SPENDING_POT = "spending_pot";
    private static final String KEY_SAVINGS_POT = "savings_pot";
    
    public static final double DEFAULT_EXPENSE_LIMIT = 5000000.0;
    public static final String DEFAULT_LANGUAGE = "English";
    public static final double DEFAULT_POT_AMOUNT = 0.0;
    
    private final SharedPreferences sharedPreferences;
    private final MutableLiveData<Double> expenseLimitLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> languageLiveData = new MutableLiveData<>();
    private final MutableLiveData<Double> spendingPotLiveData = new MutableLiveData<>();
    private final MutableLiveData<Double> savingsPotLiveData = new MutableLiveData<>();

    public SettingsRepository(Context context) {
        this.sharedPreferences = context.getApplicationContext()
            .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        loadSettings();
    }

    private void loadSettings() {
        expenseLimitLiveData.setValue((double) sharedPreferences.getFloat(KEY_EXPENSE_LIMIT, (float) DEFAULT_EXPENSE_LIMIT));
        languageLiveData.setValue(sharedPreferences.getString(KEY_LANGUAGE, DEFAULT_LANGUAGE));
        spendingPotLiveData.setValue((double) sharedPreferences.getFloat(KEY_SPENDING_POT, (float) DEFAULT_POT_AMOUNT));
        savingsPotLiveData.setValue((double) sharedPreferences.getFloat(KEY_SAVINGS_POT, (float) DEFAULT_POT_AMOUNT));
    }

    public LiveData<Double> getExpenseLimitFlow() {
        return expenseLimitLiveData;
    }

    public LiveData<String> getLanguageFlow() {
        return languageLiveData;
    }

    public LiveData<Double> getSpendingPotFlow() {
        return spendingPotLiveData;
    }

    public LiveData<Double> getSavingsPotFlow() {
        return savingsPotLiveData;
    }

    public void updateExpenseLimit(double limit) {
        sharedPreferences.edit().putFloat(KEY_EXPENSE_LIMIT, (float) limit).apply();
        expenseLimitLiveData.setValue(limit);
    }

    public void updateLanguage(String language) {
        sharedPreferences.edit().putString(KEY_LANGUAGE, language).apply();
        languageLiveData.setValue(language);
    }

    public void updateSpendingPot(double amount) {
        sharedPreferences.edit().putFloat(KEY_SPENDING_POT, (float) amount).apply();
        spendingPotLiveData.setValue(amount);
    }

    public void updateSavingsPot(double amount) {
        sharedPreferences.edit().putFloat(KEY_SAVINGS_POT, (float) amount).apply();
        savingsPotLiveData.setValue(amount);
    }

    public void resetAllSettings() {
        sharedPreferences.edit().clear().apply();
        expenseLimitLiveData.setValue(DEFAULT_EXPENSE_LIMIT);
        languageLiveData.setValue(DEFAULT_LANGUAGE);
        spendingPotLiveData.setValue(DEFAULT_POT_AMOUNT);
        savingsPotLiveData.setValue(DEFAULT_POT_AMOUNT);
    }
}

