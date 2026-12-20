package com.example.smarthome.data;

import com.example.smarthome.model.Device;

import java.util.ArrayList;
import java.util.List;

public class DeviceRepository {

    /**
     * Возвращает список устройств умного дома.
     * Позже источник можно заменить на SQLite/Room или сеть —
     * ViewModel и Activity при этом менять не придётся.
     */
    public List<Device> getDevices() {
        List<Device> devices = new ArrayList<>();

        devices.add(new Device("Умная лампа",     "Гостиная",      "Включено",   true));
        devices.add(new Device("Термостат",       "Спальня",       "22°C",       true));
        devices.add(new Device("Умная розетка",   "Кухня",         "Выключено",  true));
        devices.add(new Device("Датчик движения", "Прихожая",      "Нет связи",  false));
        devices.add(new Device("Умный замок",     "Входная дверь", "Закрыто",    true));
        devices.add(new Device("Камера",          "Двор",          "Онлайн",     true));
        devices.add(new Device("Датчик дыма",     "Кухня",         "Норма",      true));
        devices.add(new Device("Умные шторы",     "Спальня",       "Открыто",    true));

        return devices;
    }
}