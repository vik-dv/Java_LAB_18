package com.example.smarthome.ui.devices;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smarthome.R;
import com.example.smarthome.model.Device;

import java.util.List;

public class DeviceAdapter extends RecyclerView.Adapter<DeviceAdapter.DeviceViewHolder> {

    private final List<Device> devices;

    public DeviceAdapter(List<Device> devices) {
        this.devices = devices;
    }

    @NonNull
    @Override
    public DeviceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_device, parent, false);
        return new DeviceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DeviceViewHolder holder, int position) {
        Device device = devices.get(position);

        holder.tvName.setText(device.getName());
        holder.tvRoom.setText(device.getRoom());
        holder.tvStatus.setText(device.getStatus());

        // Цвет статуса в зависимости от online
        if (device.isOnline()) {
            holder.tvStatus.setTextColor(Color.parseColor("#10B981")); // зелёный
            holder.ivIcon.setAlpha(1f);
        } else {
            holder.tvStatus.setTextColor(Color.parseColor("#9CA3AF")); // серый
            holder.ivIcon.setAlpha(0.5f);
        }

        // Клик по карточке
        holder.itemView.setOnClickListener(v ->
                Toast.makeText(v.getContext(),
                        "Устройство: " + device.getName(),
                        Toast.LENGTH_SHORT).show());
    }

    @Override
    public int getItemCount() {
        return devices.size();
    }

    static class DeviceViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvName, tvRoom, tvStatus;

        DeviceViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon   = itemView.findViewById(R.id.ivDeviceIcon);
            tvName   = itemView.findViewById(R.id.tvDeviceName);
            tvRoom   = itemView.findViewById(R.id.tvDeviceRoom);
            tvStatus = itemView.findViewById(R.id.tvDeviceStatus);
        }
    }
}