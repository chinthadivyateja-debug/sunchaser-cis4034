// =============================================================
// ForecastData.kt
//
// Data classes used by Retrofit + Gson to turn the JSON response
// from Open-Meteo into Kotlin objects.
//
// The JSON looks like:
// {
//   "daily": {
//     "time":              ["2026-11-16", "2026-11-17"],
//     "sunrise":           ["2026-11-16T07:36", "2026-11-17T07:38"],
//     "sunset":            ["2026-11-16T16:01", "2026-11-17T16:00"],
//     "sunshine_duration": [7200.0, 0.0],
//     "uv_index_max":      [0.4, 0.15]
//   }
// }
// =============================================================

package uk.ac.tees.mad.sunchaser.data

// Top-level response from Open-Meteo.
// We only care about the 'daily' block.
data class ForecastResponse(
    val daily: DailyForecast
)

// The 'daily' block holds five parallel arrays.
// Position [0] is today, position [1] is tomorrow.
data class DailyForecast(
    val time: List<String>,                 // "2026-11-16"
    val sunrise: List<String>,              // "2026-11-16T07:36"
    val sunset: List<String>,               // "2026-11-16T16:01"
    val sunshine_duration: List<Double>,    // seconds
    val uv_index_max: List<Double>          // 0.0 to ~11
) {
    // Small helpers so the UI code stays simple.

    fun todaySunriseTime(): String = sunrise.getOrElse(0) { "" }.takeTime()
    fun todaySunsetTime(): String = sunset.getOrElse(0) { "" }.takeTime()
    fun tomorrowSunriseTime(): String = sunrise.getOrElse(1) { "" }.takeTime()
    fun tomorrowSunsetTime(): String = sunset.getOrElse(1) { "" }.takeTime()

    fun todaySunshineMinutes(): Int =
        ((sunshine_duration.getOrElse(0) { 0.0 }) / 60.0).toInt()

    fun tomorrowSunshineMinutes(): Int =
        ((sunshine_duration.getOrElse(1) { 0.0 }) / 60.0).toInt()

    fun tomorrowUvIndex(): Double = uv_index_max.getOrElse(1) { 0.0 }
}

// Returns the "HH:MM" bit from an ISO date-time string like "2026-11-16T07:36".
private fun String.takeTime(): String =
    if (contains("T")) substringAfter("T") else this
