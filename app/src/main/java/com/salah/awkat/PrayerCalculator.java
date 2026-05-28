package com.salah.awkat;

import com.batoulapps.adhan.CalculationMethod;
import com.batoulapps.adhan.CalculationParameters;
import com.batoulapps.adhan.Coordinates;
import com.batoulapps.adhan.Madhab;
import com.batoulapps.adhan.PrayerTimes;
import com.batoulapps.adhan.data.DateComponents;

import java.util.Date;
import java.util.TimeZone;

/**
 * Wrapper around the Adhan library.
 * Calculates the 5 daily prayer times for Algerian cities.
 */
public class PrayerCalculator {

    // ─────────────────────────────────────────────────────────────
    // Cities
    // ─────────────────────────────────────────────────────────────
    public enum City {
        ALGIERS   ("الجزائر العاصمة",  36.737232,  3.086472),
        MOSQUE_MOSAAB ("مسجد مصعب بن عمير", 35.189722, -0.630556),
        ORAN      ("وهران",            35.697499, -0.630000),
        CONSTANTINE("قسنطينة",         36.365000,  6.614722),
        ANNABA    ("عنابة",            36.900000,  7.766667),
        BATNA     ("باتنة",            35.560556,  6.174167),
        SETIF     ("سطيف",             36.190556,  5.408333),
        SIDI_BELES("سيدي بلعباس",       35.189722, -0.630556),
        BISKRA    ("بسكرة",            34.850000,  5.733333),
        TLEMCEN   ("تلمسان",           34.878056, -1.315278),
        BEJAIA    ("بجاية",            36.756667,  5.084167),
        BLIDA     ("البليدة",           36.469722,  2.833056),
        MOSTAGANEM("مستغانم",          35.931389,  0.088611),
        JELFA     ("الجلفة",            34.673611,  3.263611),
        TIARET    ("تيارت",            35.370556,  1.321389),
        MSILa     ("المسيلة",          35.706111,  4.547778),
        GHARDAIA  ("غرداية",           32.490000,  3.673333),
        TAMANRASSET("تمنراست",          22.785278,  5.522500),
        OUARGLA   ("ورقلة",            31.955556,  5.347222),
        TINDOUF   ("تندوف",            27.674167, -8.140000),
        ADRAR     ("أدرار",            27.873611, -0.294444);

        public final String arabicName;
        public final double latitude;
        public final double longitude;

        City(String arabicName, double latitude, double longitude) {
            this.arabicName = arabicName;
            this.latitude   = latitude;
            this.longitude  = longitude;
        }

        @Override
        public String toString() { return arabicName; }
    }

    // ─────────────────────────────────────────────────────────────
    // Prayer names (Arabic)
    // ─────────────────────────────────────────────────────────────
    public static final String[] PRAYER_NAMES = {
        "الفجر", "الظهر", "العصر", "المغرب", "العشاء"
    };

    public static final String[] PRAYER_KEYS = {
        "fajr", "dhuhr", "asr", "maghrib", "isha"
    };

    // ─────────────────────────────────────────────────────────────
    // Calculate prayer times for a given city and date
    // ─────────────────────────────────────────────────────────────
    public static PrayerTimes getPrayerTimes(City city, Date date) {
        Coordinates coords = new Coordinates(city.latitude, city.longitude);
        DateComponents dateComponents = DateComponents.from(date);
        CalculationParameters params = CalculationMethod.MUSLIM_WORLD_LEAGUE.getParameters();
        params.madhab = Madhab.SHAFI;   // or HANAFI — both common in Algeria
        return new PrayerTimes(coords, dateComponents, params);
    }

    /**
     * Returns the 5 prayer times as an array of Date objects.
     * Order: fajr, dhuhr, asr, maghrib, isha
     */
    public static Date[] getPrayerTimesArray(City city, Date date) {
        PrayerTimes pt = getPrayerTimes(city, date);
        Date[] times = new Date[]{
            pt.fajr,
            pt.dhuhr,
            pt.asr,
            pt.maghrib,
            pt.isha
        };

        if (city == City.MOSQUE_MOSAAB) {
            // Apply mosque-specific offsets (minutes)
            int[] offsets = {2, 0, 1, 4, 1}; // fajr, dhuhr, asr, maghrib, isha
            for (int i = 0; i < 5; i++) {
                if (times[i] != null) {
                    times[i] = new Date(times[i].getTime() + (offsets[i] * 60 * 1000));
                }
            }
        }
        return times;
    }

    /**
     * Returns the sunrise time for a given city and date.
     */
    public static Date getSunriseTime(City city, Date date) {
        Date sunrise = getPrayerTimes(city, date).sunrise;
        if (city == City.MOSQUE_MOSAAB && sunrise != null) {
            sunrise = new Date(sunrise.getTime() + (1 * 60 * 1000));
        }
        return sunrise;
    }

    /**
     * Returns the time exactly 30 minutes before sunrise.
     */
    public static Date getPreSunriseTime(City city, Date date) {
        Date sunrise = getSunriseTime(city, date);
        if (sunrise == null) return null;
        return new Date(sunrise.getTime() - (30 * 60 * 1000));
    }
}
