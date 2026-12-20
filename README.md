# Prism Launcher

An Android home screen launcher inspired by Apple's **iOS 27** Liquid Glass design language, built with **Kotlin** and **Jetpack Compose**.

## Features (v0.1.0)
- **Home Screen Replacement:** Registered with Android's `HOME` intent filter and transparent wallpaper theme.
- **Liquid Glass UI:** Translucent frosted surfaces with top-lit specular borders over your live system wallpaper.
- **Clock Hero Widget:** Glassmorphic clock and date widget at the top of the first home page.
- **Floating Dock:** Bottom 4-app glass dock with smart defaults (Phone, Messages, Browser, Camera, etc.).
- **Paged App Grid:** Smooth `HorizontalPager` with page indicator dots and iOS-style squircle icons.
- **Jiggle / Edit Mode:** Long-press the home screen or any icon to toggle jiggle animation.
- **App Library:** Swipe past the last home page to browse installed apps automatically grouped into categories.
- **Spotlight Search:** Tap the Search pill to instantly filter and launch any installed app.

## Tech Stack
- Kotlin 2.0 + Jetpack Compose (Material 3)
- `minSdk` 26 (Android 8.0+) / `targetSdk` 35
- Android `PackageManager` for app discovery & launching

## Build
```bash
gradle assembleDebug
```
The debug APK will be generated at `app/build/outputs/apk/debug/app-debug.apk`.