# TEOAN

This repo holds two unrelated apps. Read whichever line you came for.

| | What | Where |
|---|---|---|
| **Fanout** | Android app. One video, sent to YouTube / TikTok / Instagram. | `app/` |
| **Undertow** | Web app. Urge log + 3-minute surf timer. | `docs/index.html` |

---

# Fanout — Android

Cross-post one video without touching a single API key, developer account,
OAuth client or access token. You pick the video once, then hand it to each
app's own upload screen.

## Why it works this way

There is no way to "just sign in" and have an app post for you. Every platform
requires a registered developer application before it will accept an upload,
and the reviews behind them have hard limits:

| Platform | What an app must have | What happens without review |
|---|---|---|
| YouTube | Google Cloud project + OAuth client, `youtube.upload` scope | Works, but a consent screen left in *Testing* expires refresh tokens every 7 days |
| TikTok | Registered client + app review for `video.publish`, **then** a separate Content Posting audit | Posts forced to `SELF_ONLY`, account must be private, max 5 users / 24h |
| Instagram | Instagram **professional** account (not personal) + Meta app review | Nothing — personal accounts have no publishing path at all, and Meta fetches the video from a public URL |

TikTok also states its API clients must serve a wide audience rather than
private or internal use, so a personal cross-poster cannot pass that audit.
Anyone claiming a keyless one-tap cross-poster is either doing this via
registered apps they own, or automating a logged-in web session — which breaks
every platform's terms and gets accounts limited.

So Fanout does the one thing that needs no credentials at all: it uses Android
intents to open each platform's real upload screen with the video already
attached.

## What it does

- Pick a video once (system photo picker — no storage permission)
- Type a caption once, copy it to the clipboard with one tap
- YouTube / TikTok / Instagram rows show whether each app is installed
- Tap a row and that app opens on its upload screen with the video attached
- Accepts videos shared *into* it from the gallery, too
- Nothing is uploaded by Fanout. It never touches the network.

## What it cannot do

- Post for you. You confirm in each app — that is the whole trade-off.
- Fill in the caption for you. Captions are passed as `EXTRA_TEXT`, which many
  apps ignore, so the copy button exists as the reliable path.
- Queue posts or schedule them.

## Get the APK

Actions → **Build Android APK** → latest green run → **fanout-debug** artifact.
Open it on the phone, allow install from unknown sources.

## Build

```bash
export ANDROID_HOME=/path/to/android-sdk
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest     # intent + target-resolution tests
```

`app/src/main/java/com/fanout/app/Targets.kt` holds the platform table and the
intent builder. Adding another destination is one line in `Targets.all`.

---

# Undertow — web

**Log the pull. Ride it out.**

A single-file offline app for tracking urges: when they hit, how strong, what
was around them, and whether you rode it out. Dark, minimal, deliberately
unpersuasive — no streaks, no notifications, no nudges.

Open `docs/index.html`, or deploy it:

1. Repo → **Settings → Pages**
2. Source: **GitHub Actions** (or *Deploy from a branch* → `main` → `/docs`)
3. Live at `https://<user>.github.io/TEOAN/`

Data lives in `localStorage['undertow.v1']`. No server, no sync by design.

---

## Legacy

`App/` (capital A) is the original TEOAN scaffold. It is not in the Gradle
build — `settings.gradle.kts` includes `:app`, which is Fanout. The scaffold has
never compiled: its paths were mangled by uploading through the GitHub web UI
(`src/Main/` instead of `src/main/`, and a directory literally named `values `
with a trailing space). Left in place, unused.
