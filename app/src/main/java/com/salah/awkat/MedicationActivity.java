package com.salah.awkat;

import android.app.KeyguardManager;
import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.RingtoneManager;
import android.media.Ringtone;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Full-screen activity that appears when a medication alarm fires.
 * Turns screen ON (even if locked), shows medication names, and plays alarm sound.
 */
public class MedicationActivity extends AppCompatActivity {

    public static final String EXTRA_MEDICATIONS = "medication_names";

    private Ringtone ringtone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // ─── Wake screen & show over lock screen ──────────────────
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
            KeyguardManager km = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
            if (km != null) {
                km.requestDismissKeyguard(this, null);
            }
        } else {
            getWindow().addFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
                    | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                    | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            );
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medication);

        String medications = getIntent().getStringExtra(EXTRA_MEDICATIONS);
        if (medications == null) medications = "الدواء";

        TextView tvMedicationName = findViewById(R.id.tvMedicationName);
        tvMedicationName.setText(medications);

        Button btnDismiss = findViewById(R.id.btnDismissMed);
        btnDismiss.setOnClickListener(v -> {
            stopAlarm();
            finish();
        });

        startAlarm();
    }

    private void startAlarm() {
        try {
            Uri alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (alarmUri == null) {
                alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            }
            ringtone = RingtoneManager.getRingtone(this, alarmUri);
            if (ringtone != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ringtone.setLooping(true); // Keep looping until user dismisses
                    ringtone.setVolume(1.0f);
                }
                // Use STREAM_ALARM
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
                    //noinspection deprecation
                    ringtone.setStreamType(AudioManager.STREAM_ALARM);
                } else {
                    AudioAttributes aa = new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build();
                    ringtone.setAudioAttributes(aa);
                }
                ringtone.play();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void stopAlarm() {
        if (ringtone != null && ringtone.isPlaying()) {
            ringtone.stop();
        }
        ringtone = null;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopAlarm();
    }
}
