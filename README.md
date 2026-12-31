# Vehicle Dashboard

## Build and run
1. Open the folder in Android Studio (JDK 17+, Android SDK 35) and let Gradle sync.
2. Run the `app` configuration on a device or emulator (API 24+).
3. Tests: right-click `app/src/test` and choose Run.

## Architecture
Single module, three layers: `presentation -> domain <- data`.
- `domain`: model, typed errors, repository interface (plain Kotlin).
- `data`: Retrofit API, DTO mapping, error translation, mock interceptor.
- `presentation`: Compose screens and a ViewModel exposing `StateFlow<UiState>`.

No use cases, since they would only forward calls. Dependencies are wired by hand.

## Assumptions and limitations
- The API is mocked; every 4th request fails on purpose.
- Units are km and km/h. Missing values show as a dash.
- No caching, DI framework or UI tests. Refresh is manual.
