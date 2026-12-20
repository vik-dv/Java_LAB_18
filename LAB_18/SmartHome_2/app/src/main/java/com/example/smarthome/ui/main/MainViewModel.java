package com.example.smarthome.ui.main;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.smarthome.data.SettingsRepository;

public class MainViewModel extends AndroidViewModel {

    private final SettingsRepository repository;
    private final MutableLiveData<String> hintText = new MutableLiveData<>();

    public MainViewModel(@NonNull Application application) {
        super(application);
        repository = new SettingsRepository(application);
        refreshHint();
    }

    public LiveData<String> getHintText() {
        return hintText;
    }

    public void refreshHint() {
        int b = repository.getBrightness();
        int t = repository.getTemperature();
        hintText.setValue("Яркость: " + b + "%   ·   Температура: " + t + "°C");
    }

    public void resetSettings() {
        repository.resetSettings();
        refreshHint();
    }

    public void updateFromBrightnessResult(int brightness, int temperature) {
        hintText.setValue("Яркость: " + brightness + "%   ·   Температура: "
                + temperature + "°C");
    }
}