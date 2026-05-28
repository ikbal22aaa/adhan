package com.salah.awkat;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import java.util.Date;

/**
 * Manages scheduling and cancelling of AlarmManager alarms for prayer times.
 */
public class AlarmScheduler {

    private static final String PREFS = "prayer_prefs";

    /**
     * Schedule all 5 prayers for today (or tomorrow if the time has already
     * passed).
     */
    public static void scheduleAllPrayers(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        int cityIndex = prefs.getInt("city_index", 0);
        PrayerCalculator.City city = PrayerCalculator.City.values()[cityIndex];
        Date[] times = PrayerCalculator.getPrayerTimesArray(city, new Date());

        for (int i = 0; i < times.length; i++) {
            boolean enabled = prefs.getBoolean("alarm_" + PrayerCalculator.PRAYER_KEYS[i], true);
            if (enabled) {
                if (times[i].getTime() < System.currentTimeMillis()) {
                    // Passed today, schedule for tomorrow
                    java.util.Calendar cal = java.util.Calendar.getInstance();
                    cal.add(java.util.Calendar.DAY_OF_YEAR, 1);
                    Date[] tmrTimes = PrayerCalculator.getPrayerTimesArray(city, cal.getTime());
                    schedulePrayer(context, i, tmrTimes[i]);
                } else {
                    schedulePrayer(context, i, times[i]);
                }
            }
        }

        // Schedule Pre-Sunrise Alarm
        boolean preSunriseEnabled = prefs.getBoolean("alarm_pre_sunrise", false);
        if (preSunriseEnabled) {
            Date preSunriseTime = PrayerCalculator.getPreSunriseTime(city, new Date());
            if (preSunriseTime != null) {
                if (preSunriseTime.getTime() < System.currentTimeMillis()) {
                    java.util.Calendar cal = java.util.Calendar.getInstance();
                    cal.add(java.util.Calendar.DAY_OF_YEAR, 1);
                    Date tmrPreSunrise = PrayerCalculator.getPreSunriseTime(city, cal.getTime());
                    if (tmrPreSunrise != null) {
                        schedulePrayer(context, 5, tmrPreSunrise);
                    }
                } else {
                    schedulePrayer(context, 5, preSunriseTime);
                }
            }
        }

        // Schedule Medication Alarms
        MedicationScheduler.scheduleMedications(context);
    }

    /**
     * Schedule a single prayer alarm. If the time has already passed today, skip to
     * tomorrow.
     */
    public static void schedulePrayer(Context context, int prayerIndex, Date prayerTime) {
        long triggerAt = prayerTime.getTime();
        if (triggerAt < System.currentTimeMillis()) {
            // Already passed today — skip (will be rescheduled tomorrow by AlarmReceiver)
            return;
        }

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null)
            return;

        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.setAction("com.salah.awkat.PRAYER_ALARM");

        String name;
        if (prayerIndex == 5) {
            name = "تنبيه قبل الشروق";
        } else {
            name = PrayerCalculator.PRAYER_NAMES[prayerIndex];
        }

        intent.putExtra(AlarmReceiver.EXTRA_PRAYER, name);
        intent.putExtra(AlarmReceiver.EXTRA_INDEX, prayerIndex);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                prayerIndex,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        try {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
        } catch (SecurityException e) {
            // SCHEDULE_EXACT_ALARM permission not granted — fall back to inexact
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
        }
    }

    /**
     * Reschedule a single prayer for tomorrow (called from AlarmReceiver after
     * firing).
     */
    public static void scheduleNextPrayer(Context context, int prayerIndex) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        boolean enabled = prefs.getBoolean("alarm_" + PrayerCalculator.PRAYER_KEYS[prayerIndex], true);
        if (!enabled)
            return;

        int cityIndex = prefs.getInt("city_index", 0);
        PrayerCalculator.City city = PrayerCalculator.City.values()[cityIndex];

        // Get prayer time for tomorrow
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.add(java.util.Calendar.DAY_OF_YEAR, 1);

        if (prayerIndex == 5) {
            Date preSunrise = PrayerCalculator.getPreSunriseTime(city, cal.getTime());
            if (preSunrise != null) {
                schedulePrayer(context, 5, preSunrise);
            }
        } else {
            Date[] times = PrayerCalculator.getPrayerTimesArray(city, cal.getTime());
            schedulePrayer(context, prayerIndex, times[prayerIndex]);
        }
    }

    /**
     * Cancel a single prayer alarm.
     */
    public static void cancelPrayer(Context context, int prayerIndex) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null)
            return;

        Intent intent = new Intent(context, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                prayerIndex,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        alarmManager.cancel(pendingIntent);
    }
}