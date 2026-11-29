package uk.ac.tees.mad.sunchaser.data

data class ForecastResponse(val daily: DailyForecast)

data class DailyForecast(
    val time: List<String>,
    val sunrise: List<String>,
    val sunset: List<String>,
    val sunshine_duration: List<Double>,
    val uv_index_max: List<Double>
) {
    fun todaySunrise()    = sunrise.getOrElse(0) { "" }.timePart()
    fun todaySunset()     = sunset.getOrElse(0) { "" }.timePart()
    fun tomorrowSunrise() = sunrise.getOrElse(1) { "" }.timePart()
    fun tomorrowSunset()  = sunset.getOrElse(1) { "" }.timePart()
    fun todaySunMinutes()    = (sunshine_duration.getOrElse(0) { 0.0 } / 60).toInt()
    fun tomorrowSunMinutes() = (sunshine_duration.getOrElse(1) { 0.0 } / 60).toInt()
}

private fun String.timePart() = if (contains("T")) substringAfter("T") else this
