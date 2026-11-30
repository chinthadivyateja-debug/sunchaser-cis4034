package uk.ac.tees.mad.sunchaser.api

import retrofit2.http.GET
import retrofit2.http.Query
import uk.ac.tees.mad.sunchaser.data.ForecastResponse

interface OpenMeteoService {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("daily") daily: String = "sunrise,sunset,sunshine_duration,uv_index_max",
        @Query("timezone") tz: String = "Europe/London",
        @Query("forecast_days") days: Int = 2
    ): ForecastResponse
}
