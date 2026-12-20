package com.example.smarthome;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.motion.widget.MotionLayout;
import androidx.core.splashscreen.SplashScreen;

public class SplashActivity extends AppCompatActivity {

    private boolean navigated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Флаг: запущен ли Splash из MainActivity (а не как стартовый экран)
        boolean fromMain = getIntent().getBooleanExtra("FROM_MAIN", false);

        MotionLayout motionLayout = findViewById(R.id.motionLayout);

        motionLayout.addTransitionListener(new MotionLayout.TransitionListener() {
            @Override
            public void onTransitionCompleted(MotionLayout ml, int currentId) {
                if (navigated) return;
                navigated = true;

                if (fromMain) {
                    // Возврат на MainActivity — просто закрываем Splash
                    finish();
                    overridePendingTransition(0, 0);
                } else {
                    // Стартовый запуск — идём на LoginActivity
                    startActivity(new Intent(SplashActivity.this, LoginActivity.class));
                    finish();
                    overridePendingTransition(0, 0);
                }
            }

            @Override public void onTransitionStarted(MotionLayout ml, int s, int e) {}
            @Override public void onTransitionChange(MotionLayout ml, int s, int e, float p) {}
            @Override public void onTransitionTrigger(MotionLayout ml, int t, boolean pos, float p) {}
        });
    }
}