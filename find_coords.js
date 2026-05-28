const adhan = require('adhan');

const date = new Date(2026, 2, 28); // Month is 0-indexed, so 2 is March
const params = adhan.CalculationMethod.MuslimWorldLeague();
params.madhab = adhan.Madhab.Shafi;

const format = (d) => {
    return d.toLocaleTimeString('en-GB', { hour: '2-digit', minute: '2-digit', timeZone: 'Africa/Algiers' });
};

const target = {
    fajr: "05:31",
    sunrise: "06:56",
    dhuhr: "13:09",
    asr: "16:41",
    maghrib: "19:25",
    isha: "20:42"
};

console.log("Searching for best matching coordinates...");

let bestScore = Infinity;
let bestCoords = null;

// Search around Algeria (Lat: 19 to 37, Lng: -8 to 12)
// For a faster search, let's start with a sparse grid, then refine
for (let lat = 19; lat <= 38; lat += 0.5) {
    for (let lng = -8; lng <= 12; lng += 0.5) {
        const pt = new adhan.PrayerTimes(new adhan.Coordinates(lat, lng), date, params);
        
        let score = 0;
        const diff = (actual, expected) => {
            const [ah, am] = actual.split(':').map(Number);
            const [eh, em] = expected.split(':').map(Number);
            return Math.abs((ah * 60 + am) - (eh * 60 + em));
        };
        
        score += diff(format(pt.fajr), target.fajr);
        score += diff(format(pt.sunrise), target.sunrise);
        score += diff(format(pt.dhuhr), target.dhuhr);
        score += diff(format(pt.asr), target.asr);
        score += diff(format(pt.maghrib), target.maghrib);
        score += diff(format(pt.isha), target.isha);
        
        if (score < bestScore) {
            bestScore = score;
            bestCoords = {lat, lng};
        }
    }
}

console.log(`Phase 1 Best: Lat ${bestCoords.lat}, Lng ${bestCoords.lng} with score ${bestScore}`);

// Refine search
const bestLat = bestCoords.lat;
const bestLng = bestCoords.lng;
bestScore = Infinity;

for (let lat = bestLat - 1; lat <= bestLat + 1; lat += 0.01) {
    for (let lng = bestLng - 1; lng <= bestLng + 1; lng += 0.01) {
        const pt = new adhan.PrayerTimes(new adhan.Coordinates(lat, lng), date, params);
        let score = 0;
        const diff = (actual, expected) => {
            const [ah, am] = actual.split(':').map(Number);
            const [eh, em] = expected.split(':').map(Number);
            return Math.abs((ah * 60 + am) - (eh * 60 + em));
        };
        
        score += diff(format(pt.fajr), target.fajr);
        score += diff(format(pt.sunrise), target.sunrise);
        score += diff(format(pt.dhuhr), target.dhuhr);
        score += diff(format(pt.asr), target.asr);
        score += diff(format(pt.maghrib), target.maghrib);
        score += diff(format(pt.isha), target.isha);
        
        if (score < bestScore) {
            bestScore = score;
            bestCoords = {lat, lng};
        }
    }
}

console.log(`Phase 2 Best: Lat ${bestCoords.lat}, Lng ${bestCoords.lng} with score ${bestScore}`);

const finalPt = new adhan.PrayerTimes(new adhan.Coordinates(bestCoords.lat, bestCoords.lng), date, params);
console.log("Fajr: " + format(finalPt.fajr));
console.log("Sunrise: " + format(finalPt.sunrise));
console.log("Dhuhr: " + format(finalPt.dhuhr));
console.log("Asr: " + format(finalPt.asr));
console.log("Maghrib: " + format(finalPt.maghrib));
console.log("Isha: " + format(finalPt.isha));
