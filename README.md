# Saga Auto

Android Auto on a car screen that only has CarbitLink (EasyConnection) or QDLink phone mirroring, wireless first. No dashboard, no YouTube, no browser.

**Status:** 0.1.0, not yet tested in a car.

## What differs from AA Bridge

This is a modified version of [AA Bridge](https://github.com/alimorgaan/AA-Bridge) 1.3.2 by Ali Morgan, changed on 2026-12-20:

- **Starts with the car's Bluetooth.** Pick the car in Settings. When the phone connects to it, the app looks for the screen for 3 minutes.
- **Typing locks while the car moves.** GPS speed above about 7 km/h tells Android Auto the car is moving; 5 seconds at a standstill unlocks it. Voice always stays on. Without GPS access it stays locked.
- **Finds more screens.** It tries the port the car advertises, then 10930, then 10931.
- **New look:** Material 3, cable first, colours from your wallpaper on Android 12 and later.
- **Removed:** update checks against AA Bridge, and all donation prompts.

## First drive

1. Pair the phone with the car's Bluetooth. Sound plays through it.
2. In Android Auto's settings, tap Version 10 times, then ⋮ → Start head unit server. Repeat this step after a phone restart.
3. Open the phone-link page on the car screen.
4. In Saga Auto, tap **Connect without a cable** and choose the car.
5. In Settings, set **Start with car Bluetooth**.

The car screen must show its phone-link page every time. After a Bluetooth start, open the app once to turn on the microphone and GPS; Android doesn't allow either from the background.

## Build

JDK 17 and the Android SDK: `./gradlew assembleDebug testDebugUnitTest`. GitHub Actions builds the APK on every push to `main`.

## Credits and license

GPL-3.0, see [LICENSE](LICENSE). Based on AA Bridge by Ali Morgan, which is based on [CarAALink](https://github.com/JObersi10/CarAALink) by JObersi10. The head unit certificate comes from aasdk; read [PROVENANCE.md](app/src/main/assets/aa/PROVENANCE.md) before publishing an APK.

Not affiliated with Google, Proton, or the makers of CarbitLink or QDLink.
