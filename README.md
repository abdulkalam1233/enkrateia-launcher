# Enkrateia

Enkrateia (Greek for self-control) is a text-only Android home-screen launcher with screen-time tools. Kotlin + Jetpack Compose, single `:app` module, no network except the weather lookup.

## Screenshots

<table>
  <tr>
    <td><img src="docs/screenshots/home.png" width="200" alt="Home screen with text favourites and quick buttons"></td>
    <td><img src="docs/screenshots/drawer.png" width="200" alt="App drawer search"></td>
    <td><img src="docs/screenshots/screen-time.png" width="200" alt="Screen time for today and the last 7 days"></td>
    <td><img src="docs/screenshots/lock-screen.png" width="200" alt="Lock screen with a quote and today's screen time"></td>
  </tr>
  <tr>
    <td align="center">Home</td>
    <td align="center">App search</td>
    <td align="center">Screen time</td>
    <td align="center">Lock screen</td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/guide.png" width="200" alt="First-run guide"></td>
    <td><img src="docs/screenshots/quotes.png" width="200" alt="Quotes sheet"></td>
    <td><img src="docs/screenshots/settings.png" width="200" alt="Settings"></td>
    <td><img src="docs/screenshots/timer.png" width="200" alt="Timer"></td>
  </tr>
  <tr>
    <td align="center">First-run guide</td>
    <td align="center">Quotes</td>
    <td align="center">Settings</td>
    <td align="center">Timer</td>
  </tr>
</table>

## Install

1. On the phone, open the [latest release](https://github.com/abdulkalam1233/enkrateia-launcher/releases/latest) and download the `.apk` file.
2. Open the downloaded file. If Android asks, allow your browser or file manager to install unknown apps, then tap **Install**.
3. Press Home and choose **Enkrateia**, then **Always**. To change it later: Settings → Apps → Default apps → Home app.
4. Follow the first-run screens to grant the permissions you want:
   - **Usage access:** screen time, daily limits and the lock-screen screen-time line.
   - **Notifications:** limit, session and water reminders.
   - **Notification access:** the notification filter and digest.
   - **Accessibility:** double-tap to lock, strict mode and the Shorts and Reels blocker. On Android 13+ the switch may be greyed out; see [Known limits](#known-limits).
5. Optional: run the [one-time adb grant](#optional-let-the-app-switch-settings-for-you) so the app can switch ad blocking and keep double-tap to lock working after updates.

To update, download the newer APK and install it over the old one. Your settings are kept. Releases are signed with a personal debug key, so if an update ever refuses to install, back up your settings (Settings → Backup), uninstall, and install again.

## Build from source

Everything installs inside this folder (`.toolchain/`, git-ignored). No Android Studio or system packages needed.

```
tools/setup.sh                  # one time: JDK 21, Android SDK, Gradle wrapper (~2 GB of downloads and caches)
source tools/env.sh             # each new terminal
./gradlew installRelease        # build an optimised APK and install it on the connected phone (USB debugging on)
```

The APK is also written to `app/build/outputs/apk/release/app-release.apk`.

Press Home on the phone and choose **Enkrateia** as the default launcher.

To remove things:

```
tools/uninstall.sh --app        # remove the app from the phone
tools/uninstall.sh --toolchain  # delete .toolchain and build output
tools/uninstall.sh --all        # both
```

## Features

- **Home:** clock, date, weather, next calendar event, favourite apps as text.
- **Gestures:** swipe up = app drawer, down = notification shade, left/right = chosen apps, long-press = settings.
- **Drawer:** search, launch, and long-press to add to home, rename, set a daily limit, add a pause before opening, hide, view app info or uninstall.
- **Screen time:** today's total, last 7 days, top apps.
- **Daily limits:** a reminder screen when you open an app past its limit, plus a notification when the limit is reached.
- **Mindful pause:** a countdown before chosen apps open.
- **Today list:** up to 10 open tasks on the home screen, scrollable when they don't fit. Tap the circle to tick a task off (tap again to undo) and tap the text to edit it in place. While editing, tap ✕, or backspace past the last character, to delete it. Ticked tasks stay crossed out until midnight, then clear. Unticked ones stay until you tick them. Screen time shows how many you finished each day for the last week, plus your streak. Turn it on in Settings → Home screen.
- **Focus schedules:** block chosen apps and silence notifications during set hours.
- **Notification filter:** only allowed apps can notify you. Everything else is moved to an in-app digest stored on the phone.
- **Grayscale and bedtime:** Settings → Wellbeing opens Digital Wellbeing, where Android itself switches the screen to grayscale on a schedule. On phones without Digital Wellbeing it opens Color correction instead.
- **Lock-screen wallpaper:** a generated plain wallpaper with your intention text, a random quote from 100+ built-in discipline and minimalist quotes (a new one each time the screen turns off; add your own, delete one or all, or restore the defaults in Settings) and today's screen time. Android's own lock screen and PIN stay in place.
- **Water reminder:** a notification every 30 to 120 minutes within the active hours you choose.
- **Double-tap to lock:** double-tap an empty part of the home screen. Needs accessibility access.
- **Strict mode:** limits and focus blocks also apply when an app is opened from a notification or the recents screen. Needs accessibility access.
- **Shorts and Reels blocker:** leaves the YouTube Shorts and Instagram Reels feeds as soon as they open. Needs accessibility access.
- **Time-spent clock:** a small clock in the corner that counts up while you use an app. Turn it on for every app, or only for chosen apps (Settings, or long-press in the drawer).
- **Time limit on open:** chosen apps ask for 5, 10, 15 or 30 minutes before opening, show a countdown, then send you home when time is up.
- **Ad blocking:** switches the phone's Private DNS to an ad-blocking DNS (AdGuard, Mullvad, or a custom one such as NextDNS), which blocks ads in every app and browser.
- **Quick buttons:** icons at the bottom of home for camera, flashlight, stopwatch, timer, phone and alarms. Choose which ones and their order in Settings → Home screen → Quick buttons. Camera, phone and alarms open with no pause.
- **First-run guide:** a short visual walkthrough of gestures and features, shown once and available again in Settings → General.
- **Backup and restore:** settings saved to a JSON file.

## Optional: let the app switch settings for you

The launcher works without this. Android only lets an app change Private DNS or accessibility services after a grant from a computer. With the grant, the app can:

- switch ad blocking (Private DNS) on and off
- turn its accessibility service back on after an update, which keeps double-tap to lock working

To grant it, enable USB debugging, connect the phone and run:

```
adb shell pm grant com.minimal.launcher android.permission.WRITE_SECURE_SETTINGS
```

This permission lets the app change any secure system setting, not just these two. To take it back, run `adb shell pm revoke com.minimal.launcher android.permission.WRITE_SECURE_SETTINGS` or uninstall the app.

Without the grant, set these up yourself once:

- **Ad blocking:** Settings → Network & internet → Private DNS → enter the DNS hostname. Tapping Block ads in the app shows the hostname with a Copy button.
- **Double-tap to lock:** turn on the app's accessibility service in Settings → Accessibility. If it stops working after an update, turn it on again there.

## Known limits

- Pauses and "how long" prompts also apply when an app is opened from a notification, recents or another app, as long as accessibility access is on. After you choose to open an app, it is not paused again for 15 minutes.
- Without strict mode, daily limits and focus blocks apply only when an app is opened from this launcher.
- Accessibility access on Android 13+: because the app is installed outside the Play Store, Android may grey out the switch. Open App info for Enkrateia, tap the ⋮ menu, choose **Allow restricted settings**, then try again.
- The Shorts and Reels blocker relies on YouTube and Instagram screen IDs (`ShortFormVideo` in `domain/Guard.kt`). If an app update changes them, the blocker stops working until the IDs are updated.
- Ad blocking is DNS-based. It doesn't block ads that come from the same servers as the content, such as YouTube video ads.
- Swipe down uses a hidden Android method and may do nothing on some phones.
- Weather uses Open-Meteo (no key). The city name is sent to their servers; nothing else leaves the phone.

## License

MIT. See [LICENSE](LICENSE).
