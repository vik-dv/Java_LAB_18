package com.example.smarthome.ui.brightness;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.smarthome.data.SettingsRepository;

public class BrightnessViewModel extends AndroidViewModel {

    private static final int MIN_BRIGHTNESS = 0;
    private static final int MAX_BRIGHTNESS = 100;
    private static final int BRIGHTNESS_STEP = 10;

    private static final int MIN_TEMPERATURE = 10;
    private static final int MAX_TEMPERATURE = 35;

    private final SettingsRepository repository;

    private final MutableLiveData<Integer> brightness = new MutableLiveData<>();
    private final MutableLiveData<Integer> temperature = new MutableLiveData<>();

    public BrightnessViewModel(@NonNull Application application) {
        super(application);
        repository = new SettingsRepository(application);

        // При старте читаем последние значения из SQLite
        brightness.setValue(repository.getBrightness());
        temperature.setValue(repository.getTemperature());
    }

    public LiveData<Integer> getBrightness() {
        return brightness;
    }

    public LiveData<Integer> getTemperature() {
        return temperature;
    }

    /** Увеличить яркость на шаг. Возвращает новое значение или null, если достигнут максимум. */
    public Integer increaseBrightness() {
        Integer current = brightness.getValue();
        if (current == null) return null;

        if (current >= MAX_BRIGHTNESS) return null;

        int next = Math.min(current + BRIGHTNESS_STEP, MAX_BRIGHTNESS);
        brightness.setValue(next);
        repository.saveBrightness(next);
        return next;
    }

    /** Уменьшить яркость на шаг. Возвращает новое значение или null, если достигнут минимум. */
    public Integer decreaseBrightness() {
        Integer current = brightness.getValue();
        if (current == null) return null;

        if (current <= MIN_BRIGHTNESS) return null;

        int next = Math.max(current - BRIGHTNESS_STEP, MIN_BRIGHTNESS);
        brightness.setValue(next);
        repository.saveBrightness(next);
        return next;
    }

    /** Увеличить температуру на 1°C. Возвращает новое значение или null, если достигнут максимум. */
    public Integer increaseTemperature() {
        Integer current = temperature.getValue();
        if (current == null) return null;

        if (current >= MAX_TEMPERATURE) return null;

        int next = current + 1;
        temperature.setValue(next);
        repository.saveTemperature(next);
        return next;
    }

    /** Уменьшить температуру на 1°C. Возвращает новое значение или null, если достигнут минимум. */
    public Integer decreaseTemperature() {
        Integer current = temperature.getValue();
        if (current == null) return null;

        if (current <= MIN_TEMPERATURE) return null;

        int next = current - 1;
        temperature.setValue(next);
        repository.saveTemperature(next);
        return next;
    }
}