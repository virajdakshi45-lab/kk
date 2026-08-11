# MyLauncher

A native Android home-screen launcher written in Kotlin + Jetpack Compose.
100% offline: no account, no login, no server, no cloud database — only
standard Android system APIs (PackageManager/LauncherApps, DataStore for
local persistence, WallpaperManager).

## Project layout

```
MyLauncher/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradle/wrapper/gradle-wrapper.properties
└── app/
    ├── build.gradle.kts
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/example/mylauncher/
        │   ├── MainActivity.kt
        │   ├── LauncherApplication.kt
        │   ├── data/            (AppRepository, SettingsRepository, LayoutRepository, AppInfo)
        │   ├── ui/home/          (HomeScreen, HomeViewModel)
        │   ├── ui/drawer/        (AppDrawer, AppDrawerViewModel)
        │   ├── ui/settings/      (SettingsScreen, SettingsViewModel)
        │   ├── ui/components/    (ClockWidget, Dock, AppIconTile)
        │   ├── ui/theme/         (Color, Type, Theme)
        │   ├── widget/           (future AppWidget hosting architecture)
        │   └── util/             (IconCache, ViewModel factory)
        └── res/
            ├── values, values-night   (themes, strings, colors)
            ├── mipmap-anydpi-v26      (adaptive launcher icon)
            ├── drawable               (icon foreground/background)
            └── xml                    (backup rules)
```

## ⚠️ One important note before you build

This project was generated in a sandbox that has **no Android SDK and no
network access to Google's/Maven's servers**, so it could not be compiled
or turned into an APK in that environment — there was no way to actually
run `./gradlew assembleDebug` there. Everything below is real, complete
source (no TODOs, no placeholder methods), but you should treat it the way
you'd treat a fresh checkout from a teammate: open it, let Gradle sync, and
fix anything your specific Android Studio/AGP/Kotlin version flags. Given
the code uses only stable, well-documented AndroidX/Compose APIs, expect
this to be minor (if anything) rather than structural.

The Gradle wrapper **jar** (`gradle/wrapper/gradle-wrapper.jar`) is a binary
file and isn't included — `gradle-wrapper.properties` is, though, so Android
Studio will offer to regenerate the jar automatically the first time you
open the project (accept the prompt), or you can run `gradle wrapper` once
yourself if you have Gradle installed locally.

## 1. Open the project in Android Studio

1. Android Studio → **File → Open** → select the `MyLauncher` folder (the
   one containing `settings.gradle.kts`).
2. Let Gradle sync. If prompted to regenerate the Gradle wrapper, accept.
3. Android Studio should recognize the `:app` module automatically (there is
   a single module, declared in `settings.gradle.kts`). If the Run
   Configuration dropdown ever shows `<no module>`, open
   **Run → Edit Configurations…** and set Module to `MyLauncher.app`.

## 2. Build the APK

- **From the IDE:** `Build → Build App Bundle(s) / APK(s) → Build APK(s)`.
- **From the command line**, once the wrapper jar exists:
  ```
  ./gradlew assembleDebug
  ```
- Output location:
  ```
  app/build/outputs/apk/debug/app-debug.apk
  ```
- For a release build: `./gradlew assembleRelease` (uses the ProGuard rules
  in `app/proguard-rules.pro`; you'll need to configure a signing config
  before this produces an installable release APK).

## 3. Install it on your Redmi Note 10 Pro

1. On the phone: **Settings → About phone**, tap "MIUI version" 7 times to
   enable Developer options, then **Settings → Additional settings →
   Developer options → USB debugging** → on.
2. Connect the phone via USB, accept the debugging prompt.
3. In Android Studio, select your device from the device dropdown and hit
   **Run ▶**. (Or copy `app-debug.apk` to the phone and open it with a file
   manager — MIUI will ask you to allow installs from that source once.)

## 4. Set MyLauncher as the default launcher

1. Press the phone's **Home** button.
2. MIUI will show a chooser (since more than one Home app is now
   installed) — pick **MyLauncher**, then choose **"Always"** rather than
   "Just once".
3. If MIUI doesn't prompt automatically: **Settings → Apps → Default apps
   → Home app → MyLauncher**.

To switch back to MIUI's launcher later, use that same **Default apps →
Home app** setting.

## Features implemented in this version

Home screen (clock, date, wallpaper pass-through, paged icon grid, dock,
page indicator) · app drawer with instant on-device search · real installed-app
discovery via `LauncherApps` (no hard-coded package names anywhere) · icon
caching · long-press context menus (add/remove dock, add/remove home, app
info, uninstall) · persistent layout via DataStore (survives reboot) ·
light/dark/system theme · configurable icon size, grid size (4×5 / 4×6 / 5×5
/ 5×6), and drawer columns · swipe-up to open drawer, swipe-down/back to
close · minSdk 26, targetSdk 34 (Android 13+ compatible).

## Known v1 limitations (by design, per the spec)

- Widget hosting is architected (`widget/WidgetHostArchitecture.kt`) but not
  wired up yet — no fake widgets are implemented, only real ones are worth
  shipping.
- Home-screen drag-and-drop re-ordering is not yet pixel-precise (tapping
  "Add to home screen" places an icon at the first free-ish slot); full
  drag gestures are a natural Version 2 addition on top of the existing
  `LayoutRepository` persistence layer.
- No icon packs yet (Version 2, per the spec's roadmap).
