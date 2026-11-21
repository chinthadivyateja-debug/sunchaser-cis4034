// =============================================================
// OpenMeteoService.kt
//
// Retrofit interface for the Open-Meteo forecast endpoint.
// Same pattern as the StarWars Census demo in Julien's
// "Let's build an app" lecture.
// =============================================================

package uk.ac.tees.mad.sunchaser.api

import retrofit2.http.GET
import retrofit2.http.Query
import uk.ac.tees.mad.sunchaser.data.ForecastResponse

interface OpenMeteoService {

    // GET https://api.open-meteo.com/v1/forecast
    //     ?latitude=54.5742
    //     &longitude=-1.2349
    //     &daily=sunrise,sunset,sunshine_duration,uv_index_max
    //     &timezone=Europe/London
    //     &forecast_days=2
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("daily") daily: String =
            "sunrise,sunset,sunshine_duration,uv_index_max",
        @Query("timezone") timezone: String = "Europe/London",
        @Query("forecast_days") forecastDays: Int = 2
    ): ForecastResponse
}
