package com.example.smarthome.data;

import android.content.Context;
import com.example.smarthome.data.DatabaseHelper;

public class SettingsRepository {

    private final DatabaseHelper dbHelper;

    public SettingsRepository(Context context) {
        this.dbHelper = new DatabaseHelper(context.getApplicationContext());
    }

    public int getBrightness() {
        return dbHelper.getBrightness();
    }

    public int getTemperature() {
        return dbHelper.getTemperature();
    }

    public void saveBrightness(int value) {
        dbHelper.saveBrightness(value);
    }

    public void saveTemperature(int value) {
        dbHelper.saveTemperature(value);
    }

    public void resetSettings() {
        dbHelper.resetSettings();
    }
}