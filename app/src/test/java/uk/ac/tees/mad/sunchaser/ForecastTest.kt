package uk.ac.tees.mad.sunchaser

import org.junit.Assert.assertEquals
import org.junit.Test
import uk.ac.tees.mad.sunchaser.data.DailyForecast
import uk.ac.tees.mad.sunchaser.view_models.roundCoordinate

class ForecastTest {

    private val forecast = DailyForecast(
        time = listOf("2026-12-14", "2026-12-15"),
        sunrise = listOf("2026-12-14T08:21", "2026-12-15T08:22"),
        sunset = listOf("2026-12-14T15:38", "2026-12-15T15:38"),
        sunshine_duration = listOf(7200.0, 600.0),
        uv_index_max = listOf(0.4, 0.3)
    )

    @Test
    fun sunshineSecondsBecomeMinutes() {
        assertEquals(120, forecast.todaySunMinutes())
        assertEquals(10, forecast.tomorrowSunMinutes())
    }

    @Test
    fun onlyTheTimeIsShownForSunriseAndSunset() {
        assertEquals("08:21", forecast.todaySunrise())
        assertEquals("15:38", forecast.tomorrowSunset())
    }

    @Test
    fun locationIsRoundedToTwoDecimals() {
        assertEquals(54.57, roundCoordinate(54.574213), 0.0001)
        assertEquals(-1.23, roundCoordinate(-1.234927), 0.0001)
    }
}
