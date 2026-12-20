# LendRecord

Personal item lending & borrowing manager for Android (Kotlin + Jetpack Compose + Room).

> "Know what you've lent. Know what you've borrowed. Never lose track."

## Status

This is a working first slice of the full spec, not the finished app. See
**IMPLEMENTATION_STATUS.md** for exactly what's built, what's stubbed, and
what's still to do — read that before assuming any feature exists.

## Opening the project

1. Open this folder in a current Android Studio (Ladybug/Narwhal-era or newer).
2. Let Gradle sync. **This project was written without a live Android SDK/Studio
   to sync against** (the build environment it was authored in has no Android
   SDK installed). Android Studio's own "Upgrade Assistant" / sync process is
   expected to true up the exact AGP/Gradle/Compose BOM patch versions in
   `gradle/libs.versions.toml` — treat the pinned versions there as a close
   starting point, not gospel.
3. Run on an emulator or device at API 26+. Tony tests on a Samsung Galaxy S25 FE.

## Module map

```
app/                   App shell: Application class, MainActivity, navigation graph
core/designsystem/     Colours, typography, shapes, theme, the LendRecord logo mark
core/database/         Room entities, DAOs, the LendRecordDatabase
domain/                Plain Kotlin models, repository interfaces, use cases
data/                  Repository implementations + the AppContainer composition root
feature/home/          Dashboard
feature/lent/          "Items I Have Lent" list, search, filter, sort
feature/borrowed/      "Items I Have Borrowed" list, search
feature/people/        People directory
feature/records/       Add Record (lend/borrow), Record Detail, Return workflow
feature/settings/      Settings shell
```

## Package ID

Provisional: `com.carlyonapps.lendrecord`, matching the `com.carlyonapps.<appname>`
convention already used across your other apps. **Confirm this before your first
Play Console upload** — it cannot be changed afterwards (Part 30.1 of the spec).

## Design decisions worth knowing about

- **Manual DI (`AppContainer`), not Hilt.** A deliberate simplification for a
  project this size — swap it for Hilt later if the module graph grows.
- **Status is derived, not stored.** `DisplayLoanStatus` (due soon / overdue) is
  computed from dates at read time, never written to the database, so it can
  never go stale.
- **People are archived, never hard-deleted**, so their lending history is
  never silently lost (Part 10).
