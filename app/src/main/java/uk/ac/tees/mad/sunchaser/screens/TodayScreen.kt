package uk.ac.tees.mad.sunchaser.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uk.ac.tees.mad.sunchaser.BuildConfig
import uk.ac.tees.mad.sunchaser.data.GOAL_MINUTES
import uk.ac.tees.mad.sunchaser.data.goalProgress
import uk.ac.tees.mad.sunchaser.data.goalReached
import uk.ac.tees.mad.sunchaser.view_models.LightSensorState
import uk.ac.tees.mad.sunchaser.view_models.LightSensorViewModel

private const val BRIGHT = 1000f
private const val DIM = 500f

@Composable
fun TodayScreen(viewModel: LightSensorViewModel, sunMinutesToday: Int?) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val todaySeconds by viewModel.todaySeconds.collectAsStateWithLifecycle()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Today", fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        GoalProgress(todaySeconds)
        if (sunMinutesToday != null) {
            Spacer(Modifier.height(8.dp))
            Text("Forecast: $sunMinutesToday min of sunshine expected today",
                fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(24.dp))

        when (val s = state) {
            is LightSensorState.Unavailable -> {
                Text("This phone has no ambient light sensor.", color = MaterialTheme.colorScheme.error)
            }
            is LightSensorState.Reading -> {
                MeterCircle(s.lux)
                Spacer(Modifier.height(16.dp))
                Text("${s.lux.toInt()} lux", fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text(brightnessLabel(s.lux), color = MaterialTheme.colorScheme.onSurfaceVariant)

                if (s.isSimulated) {
                    Spacer(Modifier.height(8.dp))
                    Text("(Simulated — ${viewModel.secondsLeftInSimulation()} s left)",
                        fontSize = 14.sp, color = MaterialTheme.colorScheme.tertiary)
                }

                if (BuildConfig.DEBUG) {
                    Spacer(Modifier.height(32.dp))
                    Button(onClick = { viewModel.simulateDaylightForThirtySeconds() }) {
                        Text("Simulate Daylight (30 s)")
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalProgress(seconds: Int) {
    Text("${seconds / 60} of $GOAL_MINUTES min of bright light today", fontSize = 16.sp)
    Spacer(Modifier.height(8.dp))
    LinearProgressIndicator(
        progress = { goalProgress(seconds) },
        modifier = Modifier.fillMaxWidth().height(10.dp)
    )
    if (goalReached(seconds)) {
        Spacer(Modifier.height(8.dp))
        Text("Goal reached!", color = Color(0xFF388E3C), fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun MeterCircle(lux: Float) {
    val color = when {
        lux < DIM -> Color(0xFFD32F2F)
        lux < BRIGHT -> Color(0xFFFFA000)
        else -> Color(0xFF388E3C)
    }
    Box(Modifier.size(200.dp)) {
        Canvas(Modifier.fillMaxSize()) { drawCircle(color) }
    }
}

private fun brightnessLabel(lux: Float) = when {
    lux < DIM -> "Too dim — step closer to a window"
    lux < BRIGHT -> "Indoor light — some sunlight would help"
    else -> "Bright light — this counts as real daylight!"
}
