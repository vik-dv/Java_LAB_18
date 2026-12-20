package com.example.smarthome.ui.devices;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smarthome.ui.main.MainActivity;
import com.example.smarthome.R;
import com.example.smarthome.SpacingItemDecoration;
import com.example.smarthome.model.Device;

import java.util.ArrayList;
import java.util.List;

public class DeviceListActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_device_list);

        RecyclerView recyclerView = findViewById(R.id.recyclerDevices);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Данные
        List<Device> devices = new ArrayList<>();
        devices.add(new Device("Умная лампа",    "Гостиная",    "Включено",   true));
        devices.add(new Device("Термостат",      "Спальня",     "22°C",       true));
        devices.add(new Device("Камера",         "Двор",        "Онлайн",     true));


        DeviceAdapter adapter = new DeviceAdapter(devices);
        recyclerView.setAdapter(adapter);

        // Кастомный ItemDecoration: отступ 8dp между карточками
        int spacingPx = Math.round(8 * getResources().getDisplayMetrics().density);
        recyclerView.addItemDecoration(new SpacingItemDecoration(spacingPx));

        // Кнопка "Главная"
        Button btnHome = findViewById(R.id.btnHome);
        btnHome.setOnClickListener(v -> {
            Toast.makeText(this, "Возврат на главный экран", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(DeviceListActivity.this, MainActivity.class);
            // Возвращаемся к уже существующей MainActivity, а не создаём новую
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }
}