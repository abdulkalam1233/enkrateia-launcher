# Minimal Launcher

A text-only Android home-screen launcher with screen-time tools. Kotlin + Jetpack Compose, single `:app` module, no network except the weather lookup.

## Build

1. Open this folder in Android Studio and let Gradle sync. If it asks to create the Gradle wrapper or upgrade versions in `gradle/libs.versions.toml`, accept.
2. Run on a phone or emulator (Android 8.0+).
3. Press Home and choose **Minimal** as the default launcher.

## Features

- **Home:** clock, date, weather, next calendar event, favourite apps as text.
- **Gestures:** swipe up = app drawer, down = notification shade, left/right = chosen apps, long-press = settings.
- **Drawer:** search, launch, and long-press to add to home, rename, set a daily limit, add a pause before opening, hide, view app info or uninstall.
- **Screen time:** today's total, last 7 days, top apps.
- **Daily limits:** a reminder screen when you open an app past its limit, plus a notification when the limit is reached.
- **Mindful pause:** a countdown before chosen apps open.
- **Focus schedules:** block chosen apps, silence notifications and turn on grayscale during set hours.
- **Notification filter:** only allowed apps can notify you. Everything else is moved to an in-app digest stored on the phone.
- **Grayscale:** switch the whole screen to black and white.
- **Lock-screen wallpaper:** a generated plain wallpaper with your intention text and today's screen time, refreshed hourly. Android's own lock screen and PIN stay in place.
- **Backup and restore:** settings saved to a JSON file.

## One-time setup for grayscale

Android only lets apps switch grayscale after a grant from a computer. Enable USB debugging, connect the phone and run:

```
adb shell pm grant com.minimal.launcher android.permission.WRITE_SECURE_SETTINGS
```

## Known limits

- Limits, pauses and focus blocks apply only when an app is opened from this launcher, not from notifications or the recents screen.
- Swipe down uses a hidden Android method and may do nothing on some phones.
- Weather uses Open-Meteo (no key). The city name is sent to their servers; nothing else leaves the phone.
