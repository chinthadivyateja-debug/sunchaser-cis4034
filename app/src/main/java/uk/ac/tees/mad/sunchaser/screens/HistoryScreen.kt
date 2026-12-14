package uk.ac.tees.mad.sunchaser.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uk.ac.tees.mad.sunchaser.data.GOAL_MINUTES
import uk.ac.tees.mad.sunchaser.view_models.DayBar
import uk.ac.tees.mad.sunchaser.view_models.HistoryViewModel

@Composable
fun HistoryScreen(viewModel: HistoryViewModel) {
    val days by viewModel.lastSeven.collectAsStateWithLifecycle()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("History", fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text("Last 7 days of bright light (minutes)",
            fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(24.dp))

        if (days.isEmpty()) {
            Text("No data yet. Spend some time in bright light and come back!",
                fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            BarChart(days.reversed())   // oldest day on the left
            Spacer(Modifier.height(8.dp))
            Text("Dashed line = $GOAL_MINUTES min goal. Green = goal reached.",
                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(16.dp))
            Column(horizontalAlignment = Alignment.Start) {
                days.forEach { d ->
                    Text("${d.label}  —  ${d.minutes} min", fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun BarChart(days: List<DayBar>) {
    val maxMinutes = (days.maxOfOrNull { it.minutes } ?: 1).coerceAtLeast(GOAL_MINUTES)
    val orange = Color(0xFFFF9800)
    val green = Color(0xFF388E3C)

    Box(Modifier.fillMaxWidth().height(220.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            val chartW = size.width
            val chartH = size.height
            val slot = chartW / days.size
            val barW = slot * 0.6f

            days.forEachIndexed { i, d ->
                val h = (d.minutes / maxMinutes.toFloat()) * chartH
                drawRect(
                    color = if (d.minutes >= GOAL_MINUTES) green else orange,
                    topLeft = Offset(i * slot + (slot - barW) / 2f, chartH - h),
                    size = Size(barW, h)
                )
            }

            val goalY = chartH - (GOAL_MINUTES / maxMinutes.toFloat()) * chartH
            drawLine(
                color = Color.Gray,
                start = Offset(0f, goalY),
                end = Offset(chartW, goalY),
                strokeWidth = 3f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f))
            )
        }
    }
}
