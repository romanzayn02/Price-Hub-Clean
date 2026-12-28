# Price Hub (Material 3)

A clean, authentic Material 3 redesign of [romanzayn02/Price-Hub](https://github.com/romanzayn02/Price-Hub) — an Android phone and accessory price manager with Google Docs sync.

## What Changed

- **Authentic Material 3**: Replaced custom glass gradients, blurred aurora backgrounds, and per-brand rainbow cards with native Material 3 components (`TopAppBar`, `SingleChoiceSegmentedButtonRow`, `ExtendedFloatingActionButton`, `ModalBottomSheet`, `FilterChip`, `SnackbarHost`).
- **Dynamic Color (Material You)**: Uses Android 12+ wallpaper-derived color schemes by default, with `System` / `Light` / `Dark` theme modes and five restrained static fallback palettes (`Blue`, `Teal`, `Indigo`, `Terracotta`, `Slate`).
- **Typography & Numerals**: Uses system Roboto typography with native `৳` glyph support and tabular numerals (`tnum`) so price columns align cleanly.
- **Uncluttered Hierarchy**: Brand cards use calm tonal monogram avatars (`SA`, `GD`, `5S`), and product rows show crisp title/price alignment across 1-column list and 2-column grid layouts.
- **Full Feature Parity**: Keeps Room persistence, margin/rounding rules, bulk price recalculation, offline read-only guards, cost privacy reveal, JSON import/export, and two-way Google Docs sync.

## Build & Test

Prerequisites: JDK 17+ (JDK 21 supported) and Android SDK 36.

```bash
# Run unit & Robolectric UI tests
./gradlew testDebugUnitTest

# Build debug APK (copies output to apk/PriceHub.apk)
./gradlew assembleDebug
```

> **Note:** `app/build.gradle.kts` signs debug builds with `debug.keystore` in the project root (gitignored). Generate one locally with `keytool` if needed:
> ```bash
> keytool -genkeypair -keystore debug.keystore -storepass android \
>   -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 \
>   -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
> ```

## Google Docs Sync Setup

1. Create or open a Google Cloud / Firebase project with the Google Docs API and Drive API enabled.
2. Register your Android package name (`com.rzlabs.pricehub`) and signing SHA-1 (viewable inside **Settings → Google Docs sync & data → OAuth setup info**).
3. Link any Google Doc URL or ID directly in Settings, or create a new Doc from the app after authorizing.

## Upstream History

This repository preserves the full git history from [`romanzayn02/Price-Hub`](https://github.com/romanzayn02/Price-Hub).
