package com.salah.awkat;

import android.app.KeyguardManager;
import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AdhanActivity extends AppCompatActivity {

    private MediaPlayer mediaPlayer;
    public static final String EXTRA_PRAYER = "prayer_name";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Show on lock screen and turn on screen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
            KeyguardManager keyguardManager = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
            if (keyguardManager != null) {
                keyguardManager.requestDismissKeyguard(this, null);
            }
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
                    | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                    | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_adhan);

        String prayerName = getIntent().getStringExtra(EXTRA_PRAYER);
        if (prayerName == null) {
            prayerName = "الصلاة";
        }

        TextView tvPrayerName = findViewById(R.id.tvPrayerName);
        tvPrayerName.setText("حان وقت صلاة " + prayerName);

        Button btnStop = findViewById(R.id.btnStopAdhan);
        btnStop.setOnClickListener(v -> {
            stopAdhan();
            finish();
        });

        playAdhan();
    }

    private void playAdhan() {
        try {
            mediaPlayer = MediaPlayer.create(this, R.raw.adhan);
            if (mediaPlayer != null) {
                // Use USAGE_ALARM to ensure it plays on the Alarm volume channel
                AudioAttributes audioAttributes = new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build();
                mediaPlayer.setAudioAttributes(audioAttributes);
                
                // Set volume to max for the alarm stream (optional, but good for alarms)
                mediaPlayer.setLooping(false);
                mediaPlayer.setOnCompletionListener(mp -> {
                    finish();
                });
                mediaPlayer.start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void stopAdhan() {
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
            } catch (IllegalStateException e) {
                // Already stopped
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopAdhan();
    }
}
