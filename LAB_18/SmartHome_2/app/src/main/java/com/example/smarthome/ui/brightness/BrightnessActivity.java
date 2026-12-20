package com.example.smarthome.ui.brightness;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.smarthome.data.DatabaseHelper;
import com.example.smarthome.R;

public class BrightnessActivity extends AppCompatActivity {

    private static final String KEY_BRIGHTNESS  = "STATE_BRIGHTNESS";
    private static final String KEY_TEMPERATURE = "STATE_TEMPERATURE";

    private int brightness  = 70;   // %
    private int temperature = 22;   // °C

    private DatabaseHelper dbHelper;

    private TextView tvBrightnessValue;
    private TextView tvTemperatureValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_brightness);

        dbHelper = new DatabaseHelper(this);

        // --- Восстанавливаем состояние ---
        if (savedInstanceState != null) {
            // Поворот экрана — берём значения из Bundle
            brightness  = savedInstanceState.getInt(KEY_BRIGHTNESS, dbHelper.getBrightness());
            temperature = savedInstanceState.getInt(KEY_TEMPERATURE, dbHelper.getTemperature());
        } else {
            // Первый запуск — читаем последние значения из SQLite
            brightness  = dbHelper.getBrightness();
            temperature = dbHelper.getTemperature();
        }

        tvBrightnessValue  = findViewById(R.id.tvBrightnessValue);
        tvTemperatureValue = findViewById(R.id.tvTemperatureValue);

        Button btnMore     = findViewById(R.id.btnMore);
        Button btnLess     = findViewById(R.id.btnLess);
        Button btnTempUp   = findViewById(R.id.btnTempUp);
        Button btnTempDown = findViewById(R.id.btnTempDown);
        Button btnBack     = findViewById(R.id.btnBack);

        updateBrightnessUI();
        updateTemperatureUI();

        // --- Больше (яркость +10) ---
        btnMore.setOnClickListener(v -> {
            if (brightness < 100) {
                brightness += 10;
                updateBrightnessUI();
                dbHelper.saveBrightness(brightness);
                Toast.makeText(this, "Яркость: " + brightness + "%", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Максимум 100%", Toast.LENGTH_SHORT).show();
            }
        });

        // --- Меньше (яркость −10) ---
        btnLess.setOnClickListener(v -> {
            if (brightness > 0) {
                brightness -= 10;
                updateBrightnessUI();
                dbHelper.saveBrightness(brightness);
                Toast.makeText(this, "Яркость: " + brightness + "%", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Минимум 0%", Toast.LENGTH_SHORT).show();
            }
        });

        // --- + Градус ---
        btnTempUp.setOnClickListener(v -> {
            if (temperature < 35) {
                temperature++;
                updateTemperatureUI();
                dbHelper.saveTemperature(temperature);
                Toast.makeText(this, "Температура: " + temperature + "°C", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Максимум 35°C", Toast.LENGTH_SHORT).show();
            }
        });

        // --- − Градус ---
        btnTempDown.setOnClickListener(v -> {
            if (temperature > 10) {
                temperature--;
                updateTemperatureUI();
                dbHelper.saveTemperature(temperature);
                Toast.makeText(this, "Температура: " + temperature + "°C", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Минимум 10°C", Toast.LENGTH_SHORT).show();
            }
        });

        // --- Back ---
        btnBack.setOnClickListener(v -> {
            Intent result = new Intent();
            result.putExtra("BRIGHTNESS", brightness);
            result.putExtra("TEMPERATURE", temperature);
            setResult(RESULT_OK, result);
            finish();
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_BRIGHTNESS, brightness);
        outState.putInt(KEY_TEMPERATURE, temperature);
    }

    private void updateBrightnessUI() {
        tvBrightnessValue.setText(brightness + "%");
    }

    private void updateTemperatureUI() {
        tvTemperatureValue.setText(temperature + "°C");
    }
}