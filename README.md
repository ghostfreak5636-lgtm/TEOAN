# Undertow

**Log the pull. Ride it out.**

A single-file offline web app for tracking urges: when they hit, how strong,
what was around them, and whether you rode it out. Dark, minimal, and
deliberately unpersuasive — no streaks, no notifications, no nudges. It only
reflects back what you logged.

## Use it

Open the app and add it to your home screen (Chrome: menu → *Add to Home
screen*). It runs offline after first load and stores everything in
`localStorage` on the device. Nothing is sent anywhere.

- **It's here** — log the pull. Rate strength, tag what's around it.
- **Start the surf** — a 3:00 breathing timer. When it ends, record how it went.
  "Still going" runs another block and keeps accumulating.
- **Patterns** — this week, rode-it-out rate, longest surf, peak hour, 14-day
  bars, hour-of-day distribution, top triggers.
- **History** — every entry, deletable, plus CSV export.

## Deploy (GitHub only, no build step)

The app is `docs/index.html` — one file, no dependencies, no build.

1. Repo → **Settings → Pages**
2. Source: **Deploy from a branch**, branch `main`, folder **/docs**
3. Save. It goes live at `https://<user>.github.io/TEOAN/`

To ship a change, edit `docs/index.html` and commit. No APK, no Gradle, no
computer required — you can do the whole thing from the GitHub web UI on a
phone.

## Data

Everything lives in `localStorage` under the key `undertow.v1`. Export to CSV
before clearing site data, since clearing browser storage deletes the log.
There is no server and no sync by design.

## Android

Same app, native, in `app/` (Kotlin + Jetpack Compose). It is not a wrapper —
it is the same logic written against Compose, storing to `SharedPreferences`
instead of `localStorage`.

### Get the APK

Every push that touches `app/` builds one:

1. **Actions → Build Android APK → latest green run**
2. Download the **undertow-debug** artifact
3. Open the `.apk` on the phone and allow install from unknown sources

No computer and no Android Studio needed. The build runs on GitHub's runners.

### Build locally

```bash
export ANDROID_HOME=/path/to/android-sdk
./gradlew :app:assembleDebug        # → app/build/outputs/apk/debug/
./gradlew :app:testDebugUnitTest    # stats logic
```

### Layout

```
app/src/main/java/com/undertow/app/
  Model.kt        Event, SharedPreferences store, stats
  Ui.kt           Compose screens
  MainActivity.kt app state and navigation
app/src/test/java/com/undertow/app/
  StatsTest.kt    pure logic tests
```

## Legacy

`App/` (capital A) is the original TEOAN scaffold. It is **not** part of the
Gradle build — `settings.gradle.kts` includes `:app`, which is this app. The
scaffold has never compiled: its paths were mangled by uploading through the
GitHub web UI (`src/Main/` instead of `src/main/`, a directory named
`values ` with a trailing space). Left in place, unused.
