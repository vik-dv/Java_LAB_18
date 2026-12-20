package com.example.smarthome.ui.schedule;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smarthome.ui.main.MainActivity;
import com.example.smarthome.R;

public class ScheduleActivity extends AppCompatActivity {

    private TextView tvScheduleInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_schedule);

        tvScheduleInfo = findViewById(R.id.tvScheduleInfo);

        // Кнопка "Задать расписание" → показываем DialogFragment
        Button btnSetSchedule = findViewById(R.id.btnSetSchedule);
        btnSetSchedule.setOnClickListener(v -> {
            Toast.makeText(this, "Открываем диалог расписания", Toast.LENGTH_SHORT).show();

            ScheduleDialogFragment dialog = new ScheduleDialogFragment();
            dialog.setOnScheduleSetListener((day, time) -> {
                tvScheduleInfo.setText("День: " + day + "\nВремя: " + time);
                Toast.makeText(ScheduleActivity.this,
                        "Расписание сохранено", Toast.LENGTH_SHORT).show();
            });
            dialog.show(getSupportFragmentManager(), "schedule_dialog");
        });

        // Кнопка "Главная"
        Button btnBack = findViewById(R.id.btnScheduleBack);
        btnBack.setOnClickListener(v -> {
            Toast.makeText(this, "Возврат на главный экран", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ScheduleActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }
}