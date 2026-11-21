// =============================================================
// OpenMeteoClient.kt
//
// Builds the Retrofit client for Open-Meteo.
// Kept as a singleton `object` so one instance is shared across
// the whole app and is created only when first used (`by lazy`).
// =============================================================

package uk.ac.tees.mad.sunchaser.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object OpenMeteoClient {

    private const val BASE_URL = "https://api.open-meteo.com/"

    // Lazy = Retrofit is only built the first time `service` is accessed.
    // Gson is the JSON-to-Kotlin converter — same as Lecture 7.
    val service: OpenMeteoService by lazy {
        Retrofit
            .Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenMeteoService::class.java)
    }
}
