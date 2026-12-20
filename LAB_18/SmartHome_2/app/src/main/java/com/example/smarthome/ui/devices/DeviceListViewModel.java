package com.example.smarthome.ui.devices;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.smarthome.data.DeviceRepository;
import com.example.smarthome.model.Device;

import java.util.List;

public class DeviceListViewModel extends AndroidViewModel {

    private final DeviceRepository repository;
    private final MutableLiveData<List<Device>> devices = new MutableLiveData<>();

    public DeviceListViewModel(@NonNull Application application) {
        super(application);
        repository = new DeviceRepository();

        // Загружаем список устройств из репозитория
        devices.setValue(repository.getDevices());
    }

    /** LiveData со списком устройств для наблюдения из Activity. */
    public LiveData<List<Device>> getDevices() {
        return devices;
    }

    /** Обновить список (например, после изменения состояния устройства). */
    public void refresh() {
        devices.setValue(repository.getDevices());
    }
}