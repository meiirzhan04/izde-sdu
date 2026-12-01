# Ізде SDU

Ізде SDU helps visitors and new students find their way around the SDU campus in Kaskelen. Choose a destination on the map, save a note about the place, or follow a walking quest from the main gate. The weather widget shows current campus conditions before you set off.

## Features

- **Campus map.** Tap a pin or a destination card to find Block I, the medical center, canteen, lecture halls, library, dormitory or SDU Life gym. Each place lists nearby landmarks and the number of questions on its route.
- **Seven walking quests.** Follow the checkpoints in order. Each correct answer earns 10 points once. A wrong answer lets you retry with a hint. The finish screen shows completed checkpoints, route points and mistakes. Quest progress lives in memory during the app session.
- **Place notes.** Add, edit and delete notes for individual destinations. Room stores them on the device across launches.
- **Campus weather.** Open the map widget for current and hourly Open-Meteo conditions, wind, humidity and walking advice. Coil loads the weather icons. The screen also handles empty forecasts and offers a retry after a failed request.
- **Saved preferences.** Settings applies the light or dark theme throughout the app. Sort destination cards by name or by route length in either direction. Preferences DataStore restores the theme and ordering on the next launch.
- **Background weather updates.** Enable periodic updates or request one immediately. Settings shows the work status and last result. A successful update saves the temperature and condition and can post a notification. The weather screen can show the saved summary when a refresh fails.

## Team & Contributions

- **Meiirzhan (`meirzhan`)** — Clean Architecture + MVVM setup, manual DI (`AppContainer`, `IzdeApp`), Type-Safe Navigation (`Routes`, `IzdeNavHost`), route checkpoint and question screens (`RouteScreen`, `QuestionScreen`, `RouteMapPreview`, `RouteViewModel`, `QuestionViewModel`).
- **Yerasyl (`yeeerosh`)** — interactive campus map (`CampusMap`, `MapScreen`, `MapViewModel`), campus location models and data (`Place`, `PlaceRepository`, `PlaceLocalDataSource`), place details screen (`PlaceScreen`, `PlaceViewModel`), `PlaceCard` and `PlacePin` components.
- **Zhanel (`zhanel`)** — reusable UI components (`CheckpointRow`, `AnswerOption`, `QuestionCard`), complete quest routes for all 7 destinations (`RouteLocalDataSource`), step progression and validation logic (`SubmitRouteAnswerUseCase`, `CompleteRouteUseCase`, `RouteProgress`, `CheckpointProgress`), unit tests.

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

## Build & Tests

```bash
# Build debug APK
./gradlew assembleDebug

# Run unit tests (QuestionViewModelTest, RouteProgressTest, RouteLocalDataSourceTest)
./gradlew testDebugUnitTest
```
