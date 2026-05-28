package com.salah.awkat;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import java.util.Date;
import java.util.Calendar;

/**
 * Manages scheduling for medication alarms based on prayer times.
 */
public class MedicationScheduler {

    private static final String PREFS = "prayer_prefs";

    /**
     * Schedules all manual medication alarms for today/tomorrow based on prayer times.
     */
    public static void scheduleMedications(Context context) {
        // First cancel any existing alarms (optional, but good practice if IDs might conflict, though we use fixed IDs in a range)
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        int cityIndex = prefs.getInt("city_index", 0);
        PrayerCalculator.City city = PrayerCalculator.City.values()[cityIndex];
        
        Date today = new Date();
        Date[] todayPrayers = PrayerCalculator.getPrayerTimesArray(city, today);
        
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTime(today);
        cal.add(java.util.Calendar.DAY_OF_YEAR, 1);
        Date tomorrow = cal.getTime();
        Date[] tomorrowPrayers = PrayerCalculator.getPrayerTimesArray(city, tomorrow);

        SharedPreferences medPrefs = context.getSharedPreferences("manual_meds.json", Context.MODE_PRIVATE);
        String jsonStr = medPrefs.getString("medications_list", "[]");
        try {
            org.json.JSONArray arr = new org.json.JSONArray(jsonStr);
            for (int i = 0; i < arr.length(); i++) {
                org.json.JSONObject obj = arr.getJSONObject(i);
                String name = obj.getString("name");
                int prayerIndex = obj.getInt("prayerIndex");
                int offsetMinutes = obj.getInt("offsetMinutes");

                scheduleMed(context, i, todayPrayers[prayerIndex], offsetMinutes, name, tomorrowPrayers[prayerIndex]);
            }
        } catch (org.json.JSONException e) {
            e.printStackTrace();
        }
    }


    private static void scheduleMed(Context context, int index, Date baseTime, int offsetMinutes, String meds, Date tomorrowBaseTime) {
        if (baseTime == null) return;
        
        long triggerAt = baseTime.getTime() + (offsetMinutes * 60 * 1000);
        
        if (triggerAt < System.currentTimeMillis()) {
            // Already passed today, schedule for tomorrow
            if (tomorrowBaseTime != null) {
                triggerAt = tomorrowBaseTime.getTime() + (offsetMinutes * 60 * 1000);
            } else {
                return;
            }
        }

        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        Intent intent = new Intent(context, MedicationAlarmReceiver.class);
        intent.setAction(MedicationAlarmReceiver.ACTION_MED_ALARM);
        intent.putExtra(MedicationAlarmReceiver.EXTRA_MEDICATIONS, meds);
        intent.putExtra(MedicationAlarmReceiver.EXTRA_MED_INDEX, index);

        PendingIntent pi = PendingIntent.getBroadcast(
                context,
                index + 500, // Unique request code
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        try {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
        } catch (SecurityException e) {
            am.set(AlarmManager.RTC_WAKEUP, triggerAt, pi);
        }
    }

    public static void rescheduleForTomorrow(Context context, int medIndex) {
        // Just call scheduleMedications again, it will handle picking tomorrow's time
        scheduleMedications(context);
    }
}
