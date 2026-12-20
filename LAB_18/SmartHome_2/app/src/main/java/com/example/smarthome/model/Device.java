package com.example.smarthome.model;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smarthome.R;

public class Device {

    private final String name;
    private final String room;
    private final String status;
    private final boolean online;

    public Device(String name, String room, String status, boolean online) {
        this.name = name;
        this.room = room;
        this.status = status;
        this.online = online;
    }

    public String getName()   { return name; }
    public String getRoom()   { return room; }
    public String getStatus() { return status; }
    public boolean isOnline() { return online; }

    public static class AboutActivity extends AppCompatActivity {

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_about);

            // Кнопка "Назад"
            Button btnBack = findViewById(R.id.btnAboutBack);
            btnBack.setOnClickListener(v -> {
                Toast.makeText(this, "Возврат на главный экран", Toast.LENGTH_SHORT).show();
                finish();
            });
        }
    }
}