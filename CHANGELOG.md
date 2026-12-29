# Changelog

All notable changes to **BGM Android** are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- Added `CHANGELOG.md`.
- Updated `README.md` with a full app description and example screenshots for the **Matches** and **Statistics** screens.

## [0.2.0] - 2026-12-29

### Added
- In the **Points over time** Cartesian chart, when two or more players overlap on a segment, the line is drawn dashed alternating the colors of all overlapping players (with a multi-color pie-slice marker on shared points).
- Completed missing Italian translations in `UiLocalization.kt` (including `Include in next game draw`, `Close`, `Min players`, `Max players`, `No completed games yet.`, `Unable to delete GameSpace`, `Organize your games and players in this space.`, `Details`, `No matches at this location.`, `Filters`, and `Podium`).

### Changed
- In **Statistics**, filtering by **GameSpace** now displays only the players belonging to the selected `GameSpace`.
- Bumped the app version to `0.2.0` (`VERSION_CODE=2`).
- Added `.idea/` to `.gitignore`.

## [0.1.0] - 2026-12-23

### Added
- Initial release of the native **BGM** Android app built with Kotlin, Jetpack Compose, and Room (SQLite), fully offline-first.
- Boardgame catalog, categories, and cover images stored in app-private storage.
- **GameSpaces**, players (with GameSpace membership), and locations management.
- Full **matches** lifecycle (scheduled, in progress, closed), participants, filters, and pagination.
- Result recording with **single winner** or **podium** (1st, 2nd, 3rd place) modes.
- **Statistics** screen with player leaderboard, points by player/game, matches played per game, and cumulative points over time chart.
- **Draw next game** feature excluding games played within a configurable recent period.
- Local settings: language (English/Italian), light/dark theme, number of recent matches shown on the Home screen.
- **Encrypted backup** and sync with conflict detection and difference preview.
- Adaptive navigation (bottom navigation on phones, navigation rail on tablets ≥ 600 dp).
- Unit test suite covering domain rules, filters, localization, and backup helpers.
