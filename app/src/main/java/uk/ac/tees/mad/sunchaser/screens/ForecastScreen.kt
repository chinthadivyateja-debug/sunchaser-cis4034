// =============================================================
// ForecastScreen.kt
//
// Sprint 2: shows tomorrow's sunrise, sunset, sunshine minutes
// and UV index, fetched from Open-Meteo for Middlesbrough.
//
// The screen handles three states:
//   - Loading (spinner)
//   - Success (data card + refresh button)
//   - Error   (error message + retry button)
// =============================================================

package uk.ac.tees.mad.sunchaser.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import uk.ac.tees.mad.sunchaser.data.DailyForecast
import uk.ac.tees.mad.sunchaser.view_models.ForecastState
import uk.ac.tees.mad.sunchaser.view_models.ForecastViewModel

@Composable
fun ForecastScreen(
    viewModel: ForecastViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {

        Text(
            text = "Forecast",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Middlesbrough",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(24.dp))

        when (val s = state) {

            is ForecastState.Loading -> LoadingView()

            is ForecastState.Success -> ForecastContent(
                forecast = s.forecast,
                onRefresh = { viewModel.fetchForecast() }
            )

            is ForecastState.Error -> ErrorView(
                message = s.message,
                onRetry = { viewModel.fetchForecast() }
            )
        }
    }
}

@Composable
private fun LoadingView() {
    Box(
        modifier = Modifier.fillMaxWidth().height(200.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(12.dp))
            Text("Fetching the forecast...", fontSize = 14.sp)
        }
    }
}

@Composable
private fun ErrorView(message: String, onRetry: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Could not load the forecast.",
            color = MaterialTheme.colorScheme.error,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = message,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) { Text("Try again") }
    }
}

@Composable
private fun ForecastContent(forecast: DailyForecast, onRefresh: () -> Unit) {

    DayCard(
        title = "Today",
        sunrise = forecast.todaySunriseTime(),
        sunset = forecast.todaySunsetTime(),
        sunshineMinutes = forecast.todaySunshineMinutes(),
        tipLine = todayTip(forecast.todaySunshineMinutes())
    )

    Spacer(modifier = Modifier.height(16.dp))

    DayCard(
        title = "Tomorrow",
        sunrise = forecast.tomorrowSunriseTime(),
        sunset = forecast.tomorrowSunsetTime(),
        sunshineMinutes = forecast.tomorrowSunshineMinutes(),
        tipLine = tomorrowTip(forecast.tomorrowSunshineMinutes())
    )

    Spacer(modifier = Modifier.height(24.dp))

    Button(onClick = onRefresh) {
        Text("Refresh")
    }
}

@Composable
private fun DayCard(
    title: String,
    sunrise: String,
    sunset: String,
    sunshineMinutes: Int,
    tipLine: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text("Sunrise: $sunrise", fontSize = 16.sp)
            Text("Sunset:  $sunset", fontSize = 16.sp)
            Text("Sunshine: $sunshineMinutes minutes", fontSize = 16.sp)

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = tipLine,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private fun todayTip(minutes: Int): String = when {
    minutes >= 180 -> "Lots of sun today — try to get outside for 30 minutes."
    minutes >= 60  -> "Some sun today — a short walk will help."
    minutes >= 1   -> "Not much sun today — step out when it shows."
    else           -> "Fully cloudy today — a bright-light lamp or window helps."
}

private fun tomorrowTip(minutes: Int): String = when {
    minutes >= 180 -> "Tomorrow looks bright — plan a longer walk."
    minutes >= 60  -> "Tomorrow has some sun — plan a short walk."
    minutes >= 1   -> "Tomorrow is mostly cloudy — catch any break in the clouds."
    else           -> "Tomorrow looks fully cloudy — plan indoor bright light."
}
