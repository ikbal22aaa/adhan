package com.salah.awkat;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

/**
 * Settings screen: choose city + toggle per-prayer alarms.
 */
public class SettingsActivity extends AppCompatActivity {

    private static final String PREFS = "prayer_prefs";

    private Spinner spinnerCity;
    private SwitchCompat[] switches = new SwitchCompat[5];
    private SwitchCompat switchPreSunrise;

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        // Back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("الإعدادات");
        }

        // City spinner
        spinnerCity = findViewById(R.id.spinnerCity);
        PrayerCalculator.City[] cities = PrayerCalculator.City.values();
        String[] names = new String[cities.length];
        for (int i = 0; i < cities.length; i++)
            names[i] = cities[i].arabicName;

        ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, names);
        cityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCity.setAdapter(cityAdapter);
        spinnerCity.setSelection(prefs.getInt("city_index", 0));

        // Prayer alarm switches
        switches[0] = findViewById(R.id.switchFajr);
        switches[1] = findViewById(R.id.switchDhuhr);
        switches[2] = findViewById(R.id.switchAsr);
        switches[3] = findViewById(R.id.switchMaghrib);
        switches[4] = findViewById(R.id.switchIsha);

        for (int i = 0; i < 5; i++) {
            switches[i].setChecked(prefs.getBoolean("alarm_" + PrayerCalculator.PRAYER_KEYS[i], true));
        }

        switchPreSunrise = findViewById(R.id.switchPreSunrise);
        switchPreSunrise.setChecked(prefs.getBoolean("alarm_pre_sunrise", false));

        // Save button
        findViewById(R.id.btnSave).setOnClickListener(v -> saveSettings());
    }

    private void saveSettings() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("city_index", spinnerCity.getSelectedItemPosition());
        for (int i = 0; i < 5; i++) {
            editor.putBoolean("alarm_" + PrayerCalculator.PRAYER_KEYS[i], switches[i].isChecked());
        }
        editor.putBoolean("alarm_pre_sunrise", switchPreSunrise.isChecked());
        editor.apply();

        // Reschedule alarms with new settings
        AlarmScheduler.scheduleAllPrayers(this);

        Toast.makeText(this, "تم حفظ الإعدادات ✓", Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}