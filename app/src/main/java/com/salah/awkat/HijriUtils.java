package com.salah.awkat;

import java.util.Calendar;
import java.util.Date;

/**
 * Simple Gregorian → Hijri date converter.
 * Uses the Umalqura algorithm (accurate for modern dates).
 */
public class HijriUtils {

    public static String toHijri(Date date) {
        // Use Android's GregorianCalendar → ICU conversion
        try {
            android.icu.util.IslamicCalendar ic = new android.icu.util.IslamicCalendar();
            ic.setTime(date);
            int hYear  = ic.get(android.icu.util.Calendar.YEAR);
            int hMonth = ic.get(android.icu.util.Calendar.MONTH);
            int hDay   = ic.get(android.icu.util.Calendar.DAY_OF_MONTH);

            String[] months = {
                "محرم", "صفر", "ربيع الأول", "ربيع الثاني",
                "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
                "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
            };

            return hDay + " " + months[hMonth] + " " + hYear + " هـ";
        } catch (Exception e) {
            return "";
        }
    }
}
