# BGM Android

A personal, **offline-first** Android app to organize boardgame nights, manage your collection, record matches, and track player statistics.

Built with **Kotlin**, **Jetpack Compose** (Material 3), and **Room** over **SQLite**. All data stays on your device — no account or external services required.

## Key Features

- **Games & Categories**: personal catalog with descriptions, player counts, minimum age, locally stored cover images, and draw eligibility toggles.
- **GameSpaces, Players & Locations**: separate play groups, player profiles linked to their GameSpaces, and saved locations.
- **Matches**: create, edit, start, and close matches with filters (game, date, GameSpace, location), pagination, and support for both **single winner** and **podium** (1st, 2nd, 3rd place) results.
- **Draw Next Game**: randomly picks the next game to play while skipping games played within a configurable recent period.
- **Statistics**: scoped by GameSpace (showing only players in the selected space), featuring player leaderboard, points by player/game, matches played per game (filtered by year, month, and location), and a cumulative points over time chart with **multi-color dashed lines** when players overlap.
- **Settings & Backup**: language selection (English / Italian), light/dark theme, number of recent matches on the Home screen, and **encrypted file backup** with conflict detection.
- **Adaptive Layout**: *bottom navigation* on phones and *navigation rail* on tablets (width ≥ 600 dp).

## Scoring System

- **Single winner**: 3 points to the winner.
- **Podium**: 3 points for 1st place, 2 points for 2nd place, 1 point for 3rd place.

## Screenshots

| Matches | Statistics | Points Over Time |
| :---: | :---: | :---: |
| ![Matches Screen](docs/screenshots/matches.png) | ![Statistics Screen](docs/screenshots/statistics.png) | ![Points Over Time Chart](docs/screenshots/statistics-chart.png) |

## Requirements & Build

- Android Studio / JDK compatible with the project's Gradle wrapper
- `minSdk`: 26 (Android 8.0)
- `targetSdk`: 36

```bash
# Build debug APK
./gradlew :app:assembleDebug

# Run unit tests
./gradlew :app:testDebugUnitTest
```

## Versioning & Changelog

The app version is centralized in [version.properties](version.properties).  
The change history is available in [CHANGELOG.md](CHANGELOG.md).
