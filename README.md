# Ізде SDU

Ізде SDU helps visitors and new students find their way around the SDU campus in Kaskelen. Choose a destination on the map, save a note about the place, or follow a walking quest from the main gate. The weather widget shows current campus conditions before you set off.

## Features

- **Campus map.** Tap a pin or a destination card to find Block I, the medical center, canteen, lecture halls, library, dormitory or SDU Life gym. Each place lists nearby landmarks and the number of questions on its route.
- **Seven walking quests.** Follow the checkpoints in order. Each correct answer earns 10 points once. A wrong answer lets you retry with a hint. The finish screen shows completed checkpoints, route points and mistakes. Quest progress lives in memory during the app session.
- **Place notes.** Add, edit and delete notes for individual destinations. Room stores them on the device across launches.
- **Campus weather.** Open the map widget for current and hourly Open-Meteo conditions, wind, humidity and walking advice. Coil loads the weather icons. The screen also handles empty forecasts and offers a retry after a failed request.
- **Saved preferences.** Settings applies the light or dark theme throughout the app. Sort destination cards by name or by route length in either direction. Preferences DataStore restores the theme and ordering on the next launch.
- **Background weather updates.** Enable periodic updates or request one immediately. Settings shows the work status and last result. A successful update saves the temperature and condition and can post a notification. The weather screen can show the saved summary when a refresh fails.

## Screenshots

Captured on a Pixel 8 emulator running Android 14. Select a preview for the full-size capture.

| Campus map | Place notes | Quest route | Answered checkpoint |
| --- | --- | --- | --- |
| [![Campus map](docs/screenshots/01_map_light.png)](docs/screenshots/01_map_light.png) | [![Place notes](docs/screenshots/02_place_notes.png)](docs/screenshots/02_place_notes.png) | [![Quest route](docs/screenshots/03_route_checkpoints.png)](docs/screenshots/03_route_checkpoints.png) | [![Answered checkpoint](docs/screenshots/04_question_quiz.png)](docs/screenshots/04_question_quiz.png) |

| Hourly weather | Sync completed in Settings | Dark map sorted by name | Weather notification |
| --- | --- | --- | --- |
| [![Hourly weather](docs/screenshots/05_weather_screen.png)](docs/screenshots/05_weather_screen.png) | [![Sync completed in Settings](docs/screenshots/06_settings_dark_workmanager.png)](docs/screenshots/06_settings_dark_workmanager.png) | [![Dark map sorted by name](docs/screenshots/07_map_dark.png)](docs/screenshots/07_map_dark.png) | [![Weather notification](docs/screenshots/08_workmanager_notification.png)](docs/screenshots/08_workmanager_notification.png) |

## Architecture and technologies

The app uses Clean Architecture and MVVM. Compose screens observe state from ViewModels. ViewModels call domain use cases, and Koin supplies the repository implementations that read or write data.

```text
app/src/main/java/com/sdu/izdesdu/
├── MainActivity.kt, IzdeApp.kt    Compose host and Koin startup
├── presentation/                Map, place, route, question, weather and settings screens
│   ├── navigation/              Typed routes and IzdeNavHost
│   ├── components/              Shared Compose controls for maps, quests and notes
│   └── theme/                   Light and dark Material palettes
├── domain/
│   ├── model/                   Places, questions, scores, notes, weather and settings
│   ├── repository/              Contracts used by the domain
│   └── usecase/                 Answer validation, route progression, notes and sync
├── data/
│   ├── local/                   Campus data, session progress and Preferences DataStore
│   │   └── db/                  Room database, note entity and DAO
│   ├── remote/                  Open-Meteo API and DTOs
│   ├── mapper/                  Weather and note conversions
│   ├── repository/              Repository implementations
│   └── work/                    Weather worker, scheduler and notification helper
└── di/                          Five Koin modules
```

| Koin module | Responsibilities |
| --- | --- |
| `appModule` | Campus and quest data, Room notes, use cases and their screen ViewModels |
| `networkModule` | OkHttp, JSON serialization, Retrofit and the weather API |
| `weatherModule` | Weather repository, foreground weather use case and ViewModel |
| `settingsModule` | Theme and sort preferences, SettingsViewModel and MainViewModel |
| `workModule` | Sync DataStore, scheduling use cases, WorkManager, worker factory registration and notifications |

| Area | Versions used by the project |
| --- | --- |
| Build | Kotlin 2.2.10, Android Gradle Plugin 9.4.1, Gradle 9.6.0, daemon JDK 25 |
| Android | Minimum API 24, compile and target API 37 |
| UI and navigation | Compose BOM 2026.02.01, Material 3, Navigation Compose 2.8.9 |
| Dependency injection | Koin Android Compose and Koin WorkManager 4.1.1 |
| Local data | Room 2.8.5, KSP 2.3.12, Preferences DataStore 1.1.7 |
| Network and images | Retrofit 2.11.0, OkHttp 4.12.0, Kotlinx Serialization 1.8.0, Coil 2.7.0 |
| Background work and tests | WorkManager and Work Testing 2.10.1, JUnit 4.13.2, Coroutines Test 1.9.0 |

### How background sync works

Both work requests require a network connection. The periodic request uses a 15-minute interval and Android chooses its actual run time. The manual request starts unique one-time work. The coroutine worker fetches the forecast, saves the result to DataStore and posts a notification when permitted. Network and timeout failures can retry with exponential backoff.

## Team and contributions

| Member | Contributions across weeks 1–14 |
| --- | --- |
| Meiirzhan | Architecture, typed navigation, route and question screens, Koin integration, Open-Meteo networking and Coil weather UI. Implemented the background weather worker, network constraints, scheduling, notification delivery and worker tests. |
| Yerassyl | Interactive map, campus place data and details, Room notes and editing UI. Connected WorkManager to the weather and settings screens, handled notification permission and note editor restoration, and tested notes and sync UI state. |
| Zhanel | Reusable quest components, destination routes, checkpoint order, scoring and completion. Implemented theme and sorting preferences with DataStore, refined TalkBack navigation, tested domain and local data, and documented the final app with emulator screenshots. |

## Build and test

Use the project Gradle wrapper with Android SDK Platform 37 installed. Point Android Studio or `ANDROID_HOME` at the SDK. The wrapper configures a JDK 25 Gradle daemon.

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. Open `app/build/reports/tests/testDebugUnitTest/index.html` for the JVM test report. With an emulator or device connected, run `./gradlew connectedDebugAndroidTest` for the on-device tests, including `SettingsDataStoreTest`.

| JVM coverage | Test classes |
| --- | --- |
| Destinations, scoring and progress | `PlaceLocalDataSourceTest`, `RouteLocalDataSourceTest`, `CheckAnswerUseCaseTest`, `ProgressLocalDataSourceTest`, `RouteProgressTest`, `QuestionViewModelTest` |
| Room notes | `NoteMapperTest`, `NoteRepositoryImplTest`, `NoteUseCasesTest`, `PlaceViewModelTest` |
| Map order and preferences | `MapViewModelSortTest`, `SettingsViewModelTest` |
| Weather | `WeatherMapperTest`, `WeatherRepositoryImplTest`, `WeatherUiMappersTest`, `WeatherViewModelTest` |
| Background work | `WeatherSyncWorkerTest`, `WeatherSyncUseCasesTest`, `WorkInfoStateMapperTest` |

### Verify WorkManager on a device

1. Connect the device to the internet. In **Настройки**, enable **Обновлять погоду в фоне**. On Android 13 or later, allow notifications to see the weather alert.
2. Tap **Обновить погоду в фоне сейчас**. Wait for **Статус задачи: выполнена**, then check the last update time and temperature. Open the notification shade to see the campus weather alert.
3. In Android Studio, open **App Inspection → Background Task Inspector** for `com.sdu.izdesdu`. Locate `campus_weather_immediate_sync` and `campus_weather_periodic_sync`. Turn off automatic updates in the app to cancel periodic work.
