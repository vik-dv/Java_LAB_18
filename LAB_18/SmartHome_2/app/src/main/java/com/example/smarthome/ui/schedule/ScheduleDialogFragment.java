package com.example.smarthome.ui.schedule;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.example.smarthome.R;

public class ScheduleDialogFragment extends DialogFragment {

    public interface OnScheduleSetListener {
        void onScheduleSet(String day, String time);
    }

    private OnScheduleSetListener listener;

    public void setOnScheduleSetListener(OnScheduleSetListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {

        View view = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_schedule, null);

        Spinner spinnerDay = view.findViewById(R.id.spinnerDay);
        EditText etTime    = view.findViewById(R.id.etTime);

        String[] days = {"Понедельник", "Вторник", "Среда", "Четверг",
                "Пятница", "Суббота", "Воскресенье"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                days);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDay.setAdapter(adapter);

        return new AlertDialog.Builder(requireContext())
                .setTitle("Расписание")
                .setView(view)
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    String day  = spinnerDay.getSelectedItem().toString();
                    String time = etTime.getText().toString().trim();
                    if (time.isEmpty()) time = "не задано";
                    if (listener != null) listener.onScheduleSet(day, time);
                })
                .setNegativeButton("Отмена", (dialog, which) -> dismiss())
                .create();
    }
}