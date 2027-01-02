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

## Legacy

The original Kotlin/Compose Android scaffold is still in the tree
(`app/`, `gradlew`, `.github/workflows/`) and untouched. It is not used by the
web app.
