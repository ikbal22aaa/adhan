const adhan = require('adhan');

const date = new Date(2026, 2, 28); // March 28, 2026
const coordinates = new adhan.Coordinates(35.189722, -0.630556); // Sidi Bel Abbes
const params = adhan.CalculationMethod.MuslimWorldLeague();
params.madhab = adhan.Madhab.Shafi;
const prayerTimes = new adhan.PrayerTimes(coordinates, date, params);

const format = (d) => {
    return d.toLocaleTimeString('en-GB', { hour: '2-digit', minute: '2-digit', timeZone: 'Africa/Algiers' });
};

// Offsets: Fajr +2, Sunrise +1, Dhuhr 0, Asr +1, Maghrib +4, Isha +1
const applyOffset = (d, min) => new Date(d.getTime() + (min * 60 * 1000));

const mosqueFajr = applyOffset(prayerTimes.fajr, 2);
const mosqueSunrise = applyOffset(prayerTimes.sunrise, 1);
const mosqueDhuhr = applyOffset(prayerTimes.dhuhr, 0);
const mosqueAsr = applyOffset(prayerTimes.asr, 1);
const mosqueMaghrib = applyOffset(prayerTimes.maghrib, 4);
const mosqueIsha = applyOffset(prayerTimes.isha, 1);

console.log("Mosque Moussaab Ibn Oumair (2026-03-28):");
console.log("Fajr: " + format(mosqueFajr) + " (Target: 05:31)");
console.log("Sunrise: " + format(mosqueSunrise) + " (Target: 06:56)");
console.log("Dhuhr: " + format(mosqueDhuhr) + " (Target: 13:09)");
console.log("Asr: " + format(mosqueAsr) + " (Target: 16:41)");
console.log("Maghrib: " + format(mosqueMaghrib) + " (Target: 19:25)");
console.log("Isha: " + format(mosqueIsha) + " (Target: 20:42)");
