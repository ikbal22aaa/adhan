package com.salah.awkat;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * Main screen showing today's 5 prayer times + countdown to next prayer.
 */
public class MainActivity extends AppCompatActivity {

    private static final String PREFS = "prayer_prefs";

    private TextView tvDate, tvHijriDate, tvCity, tvCountdownLabel, tvCountdown;
    private RecyclerView recyclerView;
    private PrayerAdapter adapter;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable countdownRunnable;

    private Date[] prayerTimes;
    private PrayerCalculator.City currentCity;

    private final ActivityResultLauncher<String> notifPermLauncher =
        registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
            if (granted) {
                AlarmScheduler.scheduleAllPrayers(this);
            }
        });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvDate         = findViewById(R.id.tvDate);
        tvHijriDate    = findViewById(R.id.tvHijriDate);
        tvCity         = findViewById(R.id.tvCity);
        tvCountdownLabel = findViewById(R.id.tvCountdownLabel);
        tvCountdown    = findViewById(R.id.tvCountdown);
        recyclerView   = findViewById(R.id.recyclerView);

        ImageButton btnSettings = findViewById(R.id.btnSettings);
        btnSettings.setOnClickListener(v ->
            startActivity(new Intent(this, SettingsActivity.class)));

        ImageButton btnMedications = findViewById(R.id.btnMedications);
        btnMedications.setOnClickListener(v ->
            startActivity(new Intent(this, MedicationManagerActivity.class)));

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        requestNotificationPermission();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAndDisplay();
        startCountdown();
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(countdownRunnable);
    }

    // ── Load prayer times & update UI ──────────────────────────────
    private void loadAndDisplay() {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        int cityIndex = prefs.getInt("city_index", 0);
        currentCity = PrayerCalculator.City.values()[cityIndex];

        Date today = new Date();
        prayerTimes = PrayerCalculator.getPrayerTimesArray(currentCity, today);

        // Date header
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE، d MMMM yyyy", new Locale("ar"));
        tvDate.setText(sdf.format(today));
        tvHijriDate.setText(HijriUtils.toHijri(today));
        tvCity.setText(currentCity.arabicName);

        // Prayer list
        adapter = new PrayerAdapter(this, prayerTimes, prefs);
        recyclerView.setAdapter(adapter);
    }

    // ── Countdown timer ───────────────────────────────────────────
    private void startCountdown() {
        countdownRunnable = new Runnable() {
            @Override
            public void run() {
                if (prayerTimes == null) return;
                long now = System.currentTimeMillis();
                int nextIndex = -1;
                long minDiff = Long.MAX_VALUE;
                for (int i = 0; i < prayerTimes.length; i++) {
                    long diff = prayerTimes[i].getTime() - now;
                    if (diff > 0 && diff < minDiff) {
                        minDiff = diff;
                        nextIndex = i;
                    }
                }
                if (nextIndex >= 0) {
                    String name = PrayerCalculator.PRAYER_NAMES[nextIndex];
                    tvCountdownLabel.setText("الوقت المتبقي لصلاة " + name);
                    tvCountdown.setText(formatCountdown(minDiff));
                } else {
                    tvCountdownLabel.setText("انتهت صلوات اليوم");
                    tvCountdown.setText("--:--:--");
                }
                handler.postDelayed(this, 1000);
            }
        };
        handler.post(countdownRunnable);
    }

    private String formatCountdown(long millis) {
        long hours   = TimeUnit.MILLISECONDS.toHours(millis);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60;
        long seconds = TimeUnit.MILLISECONDS.toSeconds(millis) % 60;
        return String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds);
    }

    // ── Notification permission (Android 13+) ─────────────────────
    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
                return;
            }
        }
        AlarmScheduler.scheduleAllPrayers(this);
    }
}
