# BGM Android Architecture

## Goal

BGM is transitioning to a personal, offline-first Android application. The desktop web application is deprecated. Android is the only supported runtime and keeps its data on the device.

## Stack

- Kotlin
- Jetpack Compose for the interface
- Room over SQLite for structured data and schema migrations
- App-private files for boardgame images; Room stores relative paths

Django is not part of the runtime app. It is retained temporarily as the source for a one-time data and image export/import.

## Local domain

The local database contains categories, catalog boardgames, collection membership, GameSpaces, players, player/GameSpace membership, locations, matches, match participants, results, result placements, and app settings. Account ownership and login are removed because this is a single-user personal app. A match belongs to one GameSpace, and its result contributes to that GameSpace's statistics.

## Migration

The initial import must preserve boardgame IDs or maintain an explicit old-to-new ID map, all match/result relationships, GameSpace defaults, collection membership, and image references. The import should be repeatable or reject a second run clearly. It must not delete the source SQLite volume or media directory.

## Persistence and backup

Room entities and DAOs are the source of truth. Schema changes use Room migrations. Images are stored under the app's private files directory, not as database blobs. A user-accessible archive export/import is planned so a device can be recovered or replaced.

## Structure

`android/` is the Android Studio project. It targets Android 26+, uses Compose, and adapts navigation at a 600 dp width so phones use bottom navigation and tablets use a navigation rail. Keep UI state and Compose screens separate from Room entities and DAOs. Repositories coordinate database operations; view models expose screen state and actions.
