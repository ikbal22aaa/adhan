package com.salah.awkat;

import com.batoulapps.adhan.CalculationMethod;
import com.batoulapps.adhan.CalculationParameters;
import com.batoulapps.adhan.Coordinates;
import com.batoulapps.adhan.Madhab;
import com.batoulapps.adhan.PrayerTimes;
import com.batoulapps.adhan.data.DateComponents;
import org.junit.Test;
import java.util.TimeZone;
import java.util.Date;
import java.util.Calendar;
import java.text.SimpleDateFormat;

public class TestOffsets {
    @Test
    public void test() {
        // Algiers coordinates
        Coordinates coords = new Coordinates(36.737232, 3.086472);
        DateComponents comp = new DateComponents(2026, 3, 28);
        CalculationParameters params = CalculationMethod.MUSLIM_WORLD_LEAGUE.getParameters();
        params.madhab = Madhab.SHAFI;

        PrayerTimes pt = new PrayerTimes(coords, comp, params);

        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
        sdf.setTimeZone(TimeZone.getTimeZone("Africa/Algiers"));

        System.out.println("Base (Algiers):");
        System.out.println("Fajr: " + sdf.format(pt.fajr));
        System.out.println("Sunrise: " + sdf.format(pt.sunrise));
        System.out.println("Dhuhr: " + sdf.format(pt.dhuhr));
        System.out.println("Asr: " + sdf.format(pt.asr));
        System.out.println("Maghrib: " + sdf.format(pt.maghrib));
        System.out.println("Isha: " + sdf.format(pt.isha));

        System.out.println("\nTarget:");
        System.out.println("Fajr: 05:31");
        System.out.println("Sunrise: 06:56");
        System.out.println("Dhur: 13:09");
        System.out.println("Asr: 16:41");
        System.out.println("Maghrib: 19:25");
        System.out.println("Isha: 20:42");
    }
}
