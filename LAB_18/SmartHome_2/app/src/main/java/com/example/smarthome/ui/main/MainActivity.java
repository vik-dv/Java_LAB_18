package com.example.smarthome.ui.main;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;

import com.example.smarthome.R;
import com.example.smarthome.SplashActivity;
import com.example.smarthome.ui.about.AboutActivity;
import com.example.smarthome.ui.brightness.BrightnessActivity;
import com.example.smarthome.ui.devices.DeviceListActivity;
import com.example.smarthome.ui.schedule.ScheduleActivity;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {

    // ---------- Уведомления ----------
    private static final String CHANNEL_ID = "smarthome_notifications";
    private static final int NOTIFICATION_ID = 1;
    private ActivityResultLauncher<String> notificationPermissionLauncher;

    // ---------- Custom permission ----------
    private static final String CUSTOM_PERMISSION =
            "com.example.smarthome.permission.SMART_HOME_ACCESS";
    private ActivityResultLauncher<String> permissionsLauncher;

    // ---------- Прочее ----------
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private TextView tvHint;
    private MainViewModel viewModel;
    private ActivityResultLauncher<Intent> brightnessLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ---------- ViewModel (MVVM) ----------
        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        // ---------- Имя пользователя из Intent ----------
        String userName = getIntent().getStringExtra("USER_NAME");

        TextView tvScreenTitle = findViewById(R.id.tvScreenTitle);
        TextView tvDeviceStatus = findViewById(R.id.tvDeviceStatus);
        tvHint = findViewById(R.id.tvHint);

        if (userName != null && !userName.isEmpty()) {
            tvScreenTitle.setText("Привет, " + userName + "!");
            tvDeviceStatus.setText("Подключено · Гостиная · " + userName);
        }

        // ---------- Подписка на состояние из ViewModel ----------
        viewModel.getHintText().observe(this, text -> tvHint.setText(text));

        // ---------- Toolbar + Drawer ----------
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("SmartHome");
        }

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                android.R.string.ok, android.R.string.cancel);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // ---------- Header: подставляем имя пользователя ----------
        if (userName != null && !userName.isEmpty()) {
            TextView tvHeaderName = navigationView.getHeaderView(0)
                    .findViewById(R.id.tvHeaderName);
            if (tvHeaderName != null) {
                tvHeaderName.setText(userName);
            }
        }

        // ---------- Пункты бокового меню ----------
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                Toast.makeText(this, "Главная", Toast.LENGTH_SHORT).show();

            } else if (id == R.id.nav_brightness) {
                Toast.makeText(this, "Настройка яркости", Toast.LENGTH_SHORT).show();
                brightnessLauncher.launch(
                        new Intent(MainActivity.this, BrightnessActivity.class));

            } else if (id == R.id.nav_about) {
                Toast.makeText(this, "О приложении", Toast.LENGTH_SHORT).show();
                openAbout();
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // ---------- Лаунчер для BrightnessActivity ----------
        brightnessLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();
                        int brightness = data.getIntExtra("BRIGHTNESS", 70);
                        int temperature = data.getIntExtra("TEMPERATURE", 22);
                        viewModel.updateFromBrightnessResult(brightness, temperature);
                    }
                });

        // ---------- Кнопки главного экрана ----------
        Button btnDeviceList = findViewById(R.id.btnDeviceList);
        btnDeviceList.setOnClickListener(v -> {
            Toast.makeText(this, "Открываем список устройств", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(MainActivity.this, DeviceListActivity.class));
        });

        Button btnBrightness = findViewById(R.id.btnBrightness);
        btnBrightness.setOnClickListener(v -> {
            Toast.makeText(this, "Открываем настройки яркости", Toast.LENGTH_SHORT).show();
            brightnessLauncher.launch(
                    new Intent(MainActivity.this, BrightnessActivity.class));
        });

        Button btnSchedule = findViewById(R.id.btnSchedule);
        btnSchedule.setOnClickListener(v -> {
            Toast.makeText(this, "Открываем расписание", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(MainActivity.this, ScheduleActivity.class));
        });

        Button btnReset = findViewById(R.id.btnReset);
        btnReset.setOnClickListener(v -> showResetDialog());
        //
        Button btnNotify = findViewById(R.id.btnNotify);
        btnNotify.setOnClickListener(v -> showNotifyDialog());
        //
        Button btnPermissions = findViewById(R.id.btnPermissions);
        btnPermissions.setOnClickListener(v -> showPermissionsDialog());
        //

        Button btnSplash = findViewById(R.id.btnSplash);
        btnSplash.setOnClickListener(v -> {
            Toast.makeText(this, "Показываем SplashScreen", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, SplashActivity.class);
            intent.putExtra("FROM_MAIN", true);
            startActivity(intent);
        });

        // ---------- Уведомления: канал + разрешение ----------
        createNotificationChannel();

        notificationPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    if (!granted) {
                        Toast.makeText(this, "Уведомления запрещены",
                                Toast.LENGTH_SHORT).show();
                    }
                });

        // ---------- Лаунчер для кнопки «Разрешения» ----------
        permissionsLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    boolean customGranted = ContextCompat.checkSelfPermission(
                            this, CUSTOM_PERMISSION) == PackageManager.PERMISSION_GRANTED;
                    String msg = "POST_NOTIFICATIONS: "
                            + (granted ? "разрешено" : "запрещено")
                            + "\nSMART_HOME_ACCESS: "
                            + (customGranted ? "разрешено" : "запрещено");
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                });

        requestNotificationPermissionIfNeeded();

        // ---------- Обработка жеста возврата ----------
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    // ================== Переход на «О приложении» ==================
    private void openAbout() {
        try {
            startActivity(new Intent(MainActivity.this, AboutActivity.class));
        } catch (Exception e) {
            Toast.makeText(this,
                    "Не удалось открыть экран «О приложении»: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    // ================== Сброс настроек (AlertDialog) ==================
    private void showResetDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Сбросить настройки?")
                .setMessage("Яркость и температура будут возвращены к значениям "
                        + "по умолчанию (70% и 22°C).")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("Да, сбросить", (dialog, which) -> {
                    viewModel.resetSettings();
                    Toast.makeText(MainActivity.this,
                            "Настройки сброшены", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Отмена", (dialog, which) -> {
                    Toast.makeText(MainActivity.this,
                            "Сброс отменён", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                })
                .show();
    }

    //===========
    private void showNotifyDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Уведомление")
                .setMessage("Хотите показать системное уведомление в шторке?")
                .setIcon(android.R.drawable.ic_dialog_info)
                .setPositiveButton("Закрыть", (dialog, which) -> {
                    Toast.makeText(MainActivity.this,
                            "Диалог закрыт", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                })
                .setNeutralButton("Показать уведомление", (dialog, which) -> {
                    showNotification();   // существующий метод
                    dialog.dismiss();
                })
                .show();
    }
//======
private void showPermissionsDialog() {
    // --- Статус custom-разрешения ---
    boolean customGranted = ContextCompat.checkSelfPermission(
            this, CUSTOM_PERMISSION) == PackageManager.PERMISSION_GRANTED;

    // --- Статус POST_NOTIFICATIONS (Android 13+) ---
    String notifStatus;
    boolean notifGranted = true;
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        notifGranted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
        notifStatus = notifGranted ? "✅ разрешено" : "❌ запрещено";
    } else {
        notifStatus = "✅ не требуется (Android < 13)";
    }

    String customStatus = customGranted ? "✅ разрешено" : "❌ не выдано";

    String message = "Состояние разрешений:\n\n"
            + "• POST_NOTIFICATIONS\n   " + notifStatus + "\n\n"
            + "• SMART_HOME_ACCESS (custom)\n   " + customStatus;

    AlertDialog.Builder builder = new AlertDialog.Builder(this)
            .setTitle("Разрешения приложения")
            .setIcon(android.R.drawable.ic_dialog_info)
            .setMessage(message)
            .setPositiveButton("Закрыть", (dialog, which) -> {
                Toast.makeText(MainActivity.this,
                        "Диалог закрыт", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            });

    // Кнопка "Запросить" — только если POST_NOTIFICATIONS ещё не выдано
    if (!notifGranted) {
        builder.setNeutralButton("Запросить", (dialog, which) -> {
            dialog.dismiss();
            permissionsLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        });
    }

    builder.show();
}
    // ================== Уведомления ==================
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Уведомления SmartHome";
            String description = "Уведомления о состоянии устройств";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;

            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager =
                    getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(
                        Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    private void showNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Сначала разрешите уведомления",
                        Toast.LENGTH_SHORT).show();
                requestNotificationPermissionIfNeeded();
                return;
            }
        }

        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, CHANNEL_ID)
                        .setSmallIcon(android.R.drawable.ic_dialog_info)
                        .setContentTitle("SmartHome")
                        .setContentText("Устройство «Умная лампа» включено")
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .setContentIntent(pendingIntent)
                        .setAutoCancel(true);

        NotificationManagerCompat notificationManager =
                NotificationManagerCompat.from(this);
        notificationManager.notify(NOTIFICATION_ID, builder.build());
    }

    // ================== Разрешения ==================
    private void checkAndRequestPermissions() {
        boolean customGranted = ContextCompat.checkSelfPermission(
                this, CUSTOM_PERMISSION) == PackageManager.PERMISSION_GRANTED;

        boolean notifGranted = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifGranted = ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
        }

        if (customGranted && notifGranted) {
            Toast.makeText(this,
                    "Все разрешения уже выданы:\n"
                            + "• SMART_HOME_ACCESS — да\n"
                            + "• POST_NOTIFICATIONS — да",
                    Toast.LENGTH_LONG).show();
            return;
        }

        if (!notifGranted) {
            Toast.makeText(this,
                    "Запрашиваем POST_NOTIFICATIONS...",
                    Toast.LENGTH_SHORT).show();
            permissionsLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        } else if (!customGranted) {
            Toast.makeText(this,
                    "SMART_HOME_ACCESS не выдано.\n"
                            + "Это custom-разрешение с protectionLevel=normal — "
                            + "оно должно выдаваться автоматически при установке. "
                            + "Проверьте манифест и переустановите приложение.",
                    Toast.LENGTH_LONG).show();
        }
    }
}