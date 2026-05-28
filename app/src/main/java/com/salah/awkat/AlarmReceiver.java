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
 * BroadcastReceiver that fires when an AlarmManager alarm goes off at prayer
 * time.
 * Displays a heads-up notification with the prayer name.
 */
public class AlarmReceiver extends BroadcastReceiver {

        public static final String PRAYER_CHANNEL = "prayer_channel_adhan2";
        public static final String REMINDER_CHANNEL = "reminder_channel2";
        public static final String EXTRA_PRAYER = "prayer_name";
        public static final String EXTRA_INDEX = "prayer_index";

        @Override
        public void onReceive(Context context, Intent intent) {
                String prayerName = intent.getStringExtra(EXTRA_PRAYER);
                int prayerIndex = intent.getIntExtra(EXTRA_INDEX, 0);

                if (prayerName == null)
                        return;

                boolean isPreSunrise = (prayerIndex == 5);
                String channelId = isPreSunrise ? REMINDER_CHANNEL : PRAYER_CHANNEL;

                createNotificationChannels(context);

                // Open MainActivity when notification tapped
                Intent openApp = new Intent(context, MainActivity.class);
                openApp.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                PendingIntent pendingIntent = PendingIntent.getActivity(
                                context, prayerIndex, openApp, PendingIntent.FLAG_IMMUTABLE);

                // Full Screen Intent for Android 10+
                Intent fullScreenIntent = new Intent(context, AdhanActivity.class);
                fullScreenIntent.putExtra(AdhanActivity.EXTRA_PRAYER, prayerName);
                fullScreenIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                PendingIntent fullScreenPendingIntent = PendingIntent.getActivity(
                                context, prayerIndex + 200, fullScreenIntent, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

                Uri soundUri = isPreSunrise
                                ? RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                                : null; // No sound on the notification itself for Adhan, handled by AdhanActivity

                NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                                .setSmallIcon(R.drawable.ic_mosque)
                                .setContentTitle(isPreSunrise ? "تنبيه الاستيقاظ 🌅" : "وقت الصلاة 🕌")
                                .setContentText(isPreSunrise ? "حان موعد التنبيه (30 دقيقة قبل الشروق)"
                                                : "حان وقت صلاة " + prayerName)
                                .setStyle(new NotificationCompat.BigTextStyle()
                                                .bigText(isPreSunrise
                                                                ? "حان موعد التنبيه.\nبقي 30 دقيقة على شروق الشمس."
                                                                : "حان وقت صلاة " + prayerName
                                                                                + "\nاللهم اجعلنا من المصلين"))
                                .setPriority(NotificationCompat.PRIORITY_HIGH)
                                .setCategory(NotificationCompat.CATEGORY_ALARM)
                                .setVibrate(new long[] { 0, 500, 300, 500 })
                                .setAutoCancel(true)
                                .setContentIntent(pendingIntent);

                if (isPreSunrise) {
                        builder.setSound(soundUri);
                } else {
                        builder.setFullScreenIntent(fullScreenPendingIntent, true);
                }

                NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
                if (nm != null) {
                        nm.notify(prayerIndex + 100, builder.build());
                }

                // Reschedule tomorrow's alarm for this prayer
                AlarmScheduler.scheduleNextPrayer(context, prayerIndex);
        }

        private void createNotificationChannels(Context context) {
                NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
                if (nm == null)
                        return;

                AudioAttributes audioAttrs = new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build();

                // 1. Prayer Channel (Without Notification Sound, played by AdhanActivity)
                NotificationChannel prayerChannel = new NotificationChannel(
                                PRAYER_CHANNEL,
                                "تنبيهات الأذان",
                                NotificationManager.IMPORTANCE_HIGH);
                prayerChannel.setDescription("إشعارات مواقيت الصلاة");
                prayerChannel.setSound(null, null);
                prayerChannel.enableVibration(true);
                nm.createNotificationChannel(prayerChannel);

                // 2. Reminder Channel (Default Notification Sound)
                Uri defaultUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
                NotificationChannel reminderChannel = new NotificationChannel(
                                REMINDER_CHANNEL,
                                "تنبيهات أخرى",
                                NotificationManager.IMPORTANCE_HIGH);
                reminderChannel.setDescription("تنبيهات ما قبل الشروق وغيرها");
                reminderChannel.setSound(defaultUri, audioAttrs);
                reminderChannel.enableVibration(true);
                nm.createNotificationChannel(reminderChannel);
        }
}
