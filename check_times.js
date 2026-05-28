const adhan = require('adhan');

const date = new Date(2026, 2, 28); // Month is 0-indexed, so 2 is March
const coordinates = new adhan.Coordinates(35.189722, -0.630556); // Sidi Bel Abbes
const params = adhan.CalculationMethod.MuslimWorldLeague();
params.madhab = adhan.Madhab.Shafi;
const prayerTimes = new adhan.PrayerTimes(coordinates, new Date(2026, 2, 28), params);

const format = (d) => {
    return d.toLocaleTimeString('en-GB', { hour: '2-digit', minute: '2-digit', timeZone: 'Africa/Algiers' });
};

console.log("Algiers (default) 2026-03-28:");
console.log("Fajr: " + format(prayerTimes.fajr));
console.log("Sunrise: " + format(prayerTimes.sunrise));
console.log("Dhuhr: " + format(prayerTimes.dhuhr));
console.log("Asr: " + format(prayerTimes.asr));
console.log("Maghrib: " + format(prayerTimes.maghrib));
console.log("Isha: " + format(prayerTimes.isha));

console.log("\nTarget (User):");
console.log("Fajr: 05:31");
console.log("Sunrise: 06:56");
console.log("Dhuhr: 13:09");
console.log("Asr: 16:41");
console.log("Maghrib: 19:25");
console.log("Isha: 20:42");