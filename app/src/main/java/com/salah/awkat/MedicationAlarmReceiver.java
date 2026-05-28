package com.salah.awkat;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import androidx.core.app.NotificationCompat;

/**
 * BroadcastReceiver that fires for medication reminders.
 * Wakes the screen and launches MedicationActivity to show medication names.
 */
public class MedicationAlarmReceiver extends BroadcastReceiver {

        public static final String MED_CHANNEL = "medication_channel_v2";
        public static final String EXTRA_MEDICATIONS = "medication_names";
        public static final String EXTRA_MED_INDEX = "medication_index";
        public static final String ACTION_MED_ALARM = "com.salah.awkat.MEDICATION_ALARM";

        @Override
        public void onReceive(Context context, Intent intent) {
                String medications = intent.getStringExtra(EXTRA_MEDICATIONS);
                int medIndex = intent.getIntExtra(EXTRA_MED_INDEX, 50);

                if (medications == null)
                        return;

                createMedicationChannel(context);

                // Full-screen Intent to wake screen and show medication activity
                Intent fullScreenIntent = new Intent(context, MedicationActivity.class);
                fullScreenIntent.putExtra(MedicationActivity.EXTRA_MEDICATIONS, medications);
                fullScreenIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                PendingIntent fullScreenPendingIntent = PendingIntent.getActivity(
                                context,
                                medIndex + 300,
                                fullScreenIntent,
                                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

                // Tap intent (same as full screen)
                Intent openIntent = new Intent(context, MedicationActivity.class);
                openIntent.putExtra(MedicationActivity.EXTRA_MEDICATIONS, medications);
                openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                PendingIntent pendingIntent = PendingIntent.getActivity(
                                context,
                                medIndex + 400,
                                openIntent,
                                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

                Uri soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);

                NotificationCompat.Builder builder = new NotificationCompat.Builder(context, MED_CHANNEL)
                                .setSmallIcon(R.drawable.ic_mosque)
                                .setContentTitle("💊 تذكير الدواء")
                                .setContentText("حان موعد أخذ: " + medications)
                                .setStyle(new NotificationCompat.BigTextStyle()
                                                .bigText("💊 حان موعد أخذ:\n" + medications))
                                .setPriority(NotificationCompat.PRIORITY_MAX)
                                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                                .setVibrate(new long[] { 0, 500, 300, 500, 300, 500 })
                                .setAutoCancel(true)
                                .setSound(soundUri)
                                .setContentIntent(pendingIntent)
                                .setFullScreenIntent(fullScreenPendingIntent, true);

                NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
                if (nm != null) {
                        nm.notify(medIndex + 500, builder.build());
                }

                // Reschedule for tomorrow
                MedicationScheduler.rescheduleForTomorrow(context, medIndex);
        }

        private void createMedicationChannel(Context context) {
                NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
                if (nm == null)
                        return;

                AudioAttributes audioAttrs = new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_ALARM)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build();

                Uri alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);

                NotificationChannel channel = new NotificationChannel(
                                MED_CHANNEL,
                                "تذكيرات الدواء",
                                NotificationManager.IMPORTANCE_HIGH);
                channel.setDescription("تذكيرات مواعيد الأدوية اليومية");
                channel.setSound(alarmUri, audioAttrs);
                channel.enableVibration(true);
                nm.createNotificationChannel(channel);
        }
}