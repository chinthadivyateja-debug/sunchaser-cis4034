package uk.ac.tees.mad.sunchaser

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import uk.ac.tees.mad.sunchaser.screens.*
import uk.ac.tees.mad.sunchaser.ui.theme.SunChaserTheme
import uk.ac.tees.mad.sunchaser.view_models.ForecastState
import uk.ac.tees.mad.sunchaser.view_models.ForecastViewModel
import uk.ac.tees.mad.sunchaser.view_models.HistoryViewModel
import uk.ac.tees.mad.sunchaser.view_models.LightSensorViewModel

object Routes {
    const val SPLASH = "splash"
    const val TODAY = "today"
    const val HISTORY = "history"
    const val FORECAST = "forecast"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SunChaserTheme { SunChaserApp() }
        }
    }
}

@Composable
fun SunChaserApp() {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route: String? = entry?.destination?.route

    val lightVm: LightSensorViewModel = viewModel()
    val forecastVm: ForecastViewModel = viewModel()
    val historyVm: HistoryViewModel = viewModel()

    val forecast by forecastVm.state.collectAsStateWithLifecycle()
    val sunToday = (forecast as? ForecastState.Success)?.forecast?.todaySunMinutes()

    val askNotifications = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            val r = route
            if (r != null && r != Routes.SPLASH) BottomBar(nav, r)
        }
    ) { padding ->
        NavHost(nav, startDestination = Routes.SPLASH, Modifier.padding(padding)) {
            composable(Routes.SPLASH) {
                SplashScreen {
                    nav.navigate(Routes.TODAY) { popUpTo(Routes.SPLASH) { inclusive = true } }
                }
            }
            composable(Routes.TODAY) { TodayScreen(lightVm, sunToday) }
            composable(Routes.HISTORY) { HistoryScreen(historyVm) }
            composable(Routes.FORECAST) { ForecastScreen(forecastVm) }
        }
    }
}

@Composable
fun BottomBar(nav: NavHostController, current: String) {
    NavigationBar {
        NavigationBarItem(
            selected = current == Routes.TODAY,
            onClick = { if (current != Routes.TODAY) nav.navigate(Routes.TODAY) { popUpTo(Routes.TODAY) { inclusive = true } } },
            icon = { Icon(Icons.Filled.Home, "Today") },
            label = { Text("Today") }
        )
        NavigationBarItem(
            selected = current == Routes.HISTORY,
            onClick = { if (current != Routes.HISTORY) nav.navigate(Routes.HISTORY) },
            icon = { Icon(Icons.Filled.DateRange, "History") },
            label = { Text("History") }
        )
        NavigationBarItem(
            selected = current == Routes.FORECAST,
            onClick = { if (current != Routes.FORECAST) nav.navigate(Routes.FORECAST) },
            icon = { Icon(Icons.Filled.Star, "Forecast") },
            label = { Text("Forecast") }
        )
    }
}
