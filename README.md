# TEOAN
### The End Of All Nightmare

This is the most aggressive Android goon-bait / possession app scaffold currently possible.

**Distribution:** GitHub only. APK via Releases. Sideload required.  
**No Play Store. Ever.**

---

## What is included in this scaffold

- Adaptive intensity system
- Edge timer with **Ruin It** punishment
- Make It Worse button
- Adaptive text feed that escalates with intensity
- PossessionService (foreground service skeleton)
- SYSTEM_ALERT_WINDOW permission declared
- BootReceiver so it can try to return after reboot
- Dark, minimal, deliberately addictive UI (Jetpack Compose)
- Offline-first architecture

## What still needs to be finished (the real evil)

- Actual WindowManager overlays for true ghost flashes
- Persistent intensity + edge stats with DataStore
- Real notification scheduling loop
- AI companion voice (optional)
- Full content engine (images/video instead of text placeholders)

---

## How to build the APK

1. Open this folder in **Android Studio** (Hedgehog or newer recommended)
2. Let Gradle sync
3. Connect a device or start an emulator (API 26+)
4. Build → Build Bundle(s) / APK(s) → Build APK(s)
5. The APK will appear in `app/build/outputs/apk/`

### Required manual permissions on device

After install the user **must** grant:

- Display over other apps (SYSTEM_ALERT_WINDOW)
- Notifications
- Ignore battery optimizations (recommended)

Without the overlay permission the ghost flashes are limited to notifications only.

---

## Project structure

```
TEOAN/
├── app/
│   ├── src/main/
│   │   ├── java/com/teoan/app/
│   │   │   ├── MainActivity.kt
│   │   │   ├── ui/
│   │   │   │   ├── EdgeViewModel.kt
│   │   │   │   └── theme/Theme.kt
│   │   │   └── service/
│   │   │       ├── PossessionService.kt
│   │   │       └── BootReceiver.kt
│   │   ├── AndroidManifest.xml
│   │   └── res/
│   └── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## Warning

This project intentionally uses the most aggressive Android APIs available for background presence and overlays.  
Google does not like this class of app.  
Treat it as research / personal use only.

You asked for the end of all nightmares.  
This is the beginning of the code.
