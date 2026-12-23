# BGM Android

Native personal Android app, written in Kotlin with Jetpack Compose and Room over SQLite. This project will replace the browser frontend and Django runtime for day-to-day use.

## Planned domain

- Board games, categories, and local collection
- GameSpaces, players, and locations
- Matches, participants, lifecycle, results, and placements
- User preferences stored locally; no account or sign-in flow

The existing backend database and media files are the source for a one-time import. Images will be copied into app-private storage and referenced by relative path from Room entities.
