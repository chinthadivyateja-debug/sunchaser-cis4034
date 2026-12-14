# SunChaser

SunChaser is an Android app that measures how much real daylight you get each day, using the ambient light sensor that is already inside the phone. It was built for people who spend dark UK winters indoors and want a simple way to see whether they are getting outside enough.

| Splash | Today | History | Forecast |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/1_splash.png" width="200"> | <img src="docs/screenshots/2_today.png" width="200"> | <img src="docs/screenshots/3_history.png" width="200"> | <img src="docs/screenshots/4_forecast.png" width="200"> |

*The four screens above are rendered from the app's Compose code with sample data.*

**Module:** CIS4034-N Mobile App Development, Teesside University
**Student:** Divya (S3558949)
**Tutor:** Julien Cordry

## What the app does

- **Today** reads the light sensor live and shows the value in lux with a red, amber or green circle. Time spent at 1000 lux or more counts as bright light. A progress bar shows today's minutes against a 60-minute goal.
- **Goal notification** is sent once a day when the 60-minute goal is reached.
- **History** shows the last 7 days as a bar chart drawn on a Compose `Canvas`. A dashed line marks the goal and days that reached it are green.
- **Forecast** shows sunrise, sunset and expected sunshine for today and tomorrow from the Open-Meteo API. It uses the phone's approximate location, or Middlesbrough if location is not allowed.
- Today's expected sunshine from the forecast is also shown on the Today screen.
- All screens scroll, so the app works in portrait and landscape.

## How it is built

| Area | What is used |
|---|---|
| Language and UI | Kotlin 2.0.21, Jetpack Compose, Material 3 |
| Navigation | Navigation Compose (`NavHost`) with a bottom bar |
| State | `ViewModel` + `StateFlow` |
| Mobile features | Ambient light sensor (`Sensor.TYPE_LIGHT`), approximate location, notifications |
| Local storage | Room 2.6.1 (one table: `daily_light`) |
| Web service | Open-Meteo forecast API through Retrofit 2.11.0 + Gson |
| Build | Gradle 8.9, Android Gradle Plugin 8.5.2, min SDK 26, target SDK 35 |

```
app/src/main/java/uk/ac/tees/mad/sunchaser/
├── MainActivity.kt          navigation, bottom bar, notification permission
├── GoalNotifier.kt          builds and shows the goal notification
├── api/                     Retrofit service and client for Open-Meteo
├── data/                    Room entity, DAO, database, goal and forecast models
├── screens/                 Splash, Today, History, Forecast
├── view_models/             LightSensor, History and Forecast view models
└── ui/theme/                colours, type and theme
```

## Setup

You need Android Studio Koala (2024.1.1) or newer and an emulator or phone running Android 8.0 (API 26) or above.

1. Clone the repository:
   ```
   git clone https://github.com/chinthadivyateja-debug/sunchaser-cis4034.git
   ```
2. In Android Studio choose **File > Open** and select the cloned folder.
3. Wait for the Gradle sync to finish. Android Studio creates `local.properties` with the SDK path by itself.
4. Pick an emulator or a connected phone and press **Run**.

From a terminal the same thing is:

```
./gradlew assembleDebug        # build the APK
./gradlew testDebugUnitTest    # run the unit tests
./gradlew installDebug         # install on a running emulator or phone
```

No API key or account is needed. Open-Meteo is free and does not need sign-up.

### Trying it on an emulator

An emulator reports 0 lux unless you change the virtual sensor. Debug builds therefore have a **Simulate Daylight (30 s)** button on the Today screen, which acts like 30 seconds of bright light and saves it to the database. The button is not included in release builds.

## Permissions and privacy

| Permission | Why it is needed |
|---|---|
| `INTERNET` | To call the Open-Meteo API over HTTPS |
| `ACCESS_COARSE_LOCATION` | So the forecast matches the user's area. The app works without it. |
| `POST_NOTIFICATIONS` | To show the daily goal notification on Android 13 and above. The app works without it. |

- There is no login and no account.
- Sunlight data stays in the app's private Room database on the phone and is removed when the app is uninstalled.
- The location is rounded to two decimal places (about 1 km), sent only to Open-Meteo to get the forecast, and never saved.
- The light sensor does not need a permission.

## Tests

Unit tests are in `app/src/test`:

- `GoalTest` checks the 60-minute goal calculation.
- `ForecastTest` checks the forecast model and the rounding of the location.

Run them with `./gradlew testDebugUnitTest`.

## Sprints

The project followed SCRUM with five one-week sprints. Work was done on `develop`, merged into `main` at the end of each sprint and tagged.

| Sprint | Tag | What was delivered |
|---|---|---|
| 1 | `sprint-1` | Project skeleton, splash screen, navigation, live light sensor |
| 2 | `sprint-2` | Forecast screen using the Open-Meteo API with Retrofit |
| 3 | `sprint-3` | Room database and the 7-day history bar chart |
| 4 | `sprint-4` | 60-minute daily goal, progress bar, goal notification |
| 5 | `sprint-5` | Location-based forecast, landscape support, app icon, final fixes |

## Known limits

- Light is only counted while the app is open. There is no background service, which keeps battery use low.
- The forecast needs an internet connection. If the call fails the screen shows an error with a **Try again** button.
- On an emulator the last known location is often empty, so the forecast falls back to Middlesbrough.

## Credits

- Weather data by [Open-Meteo](https://open-meteo.com/), licensed under CC BY 4.0.
- Built with AndroidX, Jetpack Compose, Room, Retrofit and Gson, all under the Apache License 2.0.
