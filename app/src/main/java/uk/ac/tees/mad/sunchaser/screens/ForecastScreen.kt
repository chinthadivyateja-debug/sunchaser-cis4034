package uk.ac.tees.mad.sunchaser.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uk.ac.tees.mad.sunchaser.data.DailyForecast
import uk.ac.tees.mad.sunchaser.view_models.ForecastState
import uk.ac.tees.mad.sunchaser.view_models.ForecastViewModel

@Composable
fun ForecastScreen(viewModel: ForecastViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val place by viewModel.place.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val askLocation = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) viewModel.fetchForecast() }

    LaunchedEffect(Unit) {
        val permission = Manifest.permission.ACCESS_COARSE_LOCATION
        if (ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
            askLocation.launch(permission)
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Forecast", fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Text(place, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(24.dp))

        when (val s = state) {
            is ForecastState.Loading -> Loading()
            is ForecastState.Success -> SuccessView(s.forecast, viewModel::fetchForecast)
            is ForecastState.Error   -> ErrorView(s.message, viewModel::fetchForecast)
        }
    }
}

@Composable
private fun Loading() {
    Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(Modifier.height(12.dp))
            Text("Fetching the forecast...", fontSize = 14.sp)
        }
    }
}

@Composable
private fun ErrorView(message: String, onRetry: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Could not load the forecast.", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
        Text(message, fontSize = 12.sp, textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry) { Text("Try again") }
    }
}

@Composable
private fun SuccessView(f: DailyForecast, onRefresh: () -> Unit) {
    DayCard("Today", f.todaySunrise(), f.todaySunset(), f.todaySunMinutes(), tipFor(f.todaySunMinutes(), today = true))
    Spacer(Modifier.height(16.dp))
    DayCard("Tomorrow", f.tomorrowSunrise(), f.tomorrowSunset(), f.tomorrowSunMinutes(), tipFor(f.tomorrowSunMinutes(), today = false))
    Spacer(Modifier.height(24.dp))
    Button(onClick = onRefresh) { Text("Refresh") }
}

@Composable
private fun DayCard(title: String, sunrise: String, sunset: String, minutes: Int, tip: String) {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Sunrise: $sunrise", fontSize = 16.sp)
            Text("Sunset:  $sunset", fontSize = 16.sp)
            Text("Sunshine: $minutes minutes", fontSize = 16.sp)
            Spacer(Modifier.height(8.dp))
            Text(tip, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        }
    }
}

private fun tipFor(minutes: Int, today: Boolean): String {
    val day = if (today) "today" else "tomorrow"
    return when {
        minutes >= 180 -> "Lots of sun $day — try to get outside for 30 minutes."
        minutes >= 60  -> "Some sun $day — a short walk will help."
        minutes >= 1   -> "Not much sun $day — step out when it shows."
        else           -> "Fully cloudy $day — a bright-light lamp or window helps."
    }
}
