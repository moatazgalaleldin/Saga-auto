# Saga Auto

Saga Auto runs Android Auto on car screens that only support CarbitLink (EasyConnection) or QDLink phone mirroring, like the head unit in the Proton Saga. These screens don't run Android Auto themselves. Saga Auto runs it on the phone and shows it on the car screen.

**Status:** 0.2.0, tested in a Proton Saga with the cable.

## Features

- **Android Auto on the car screen.** Maps, music, calls and messages, with touch input from the car screen.
- **Cable connection.** Plug the phone into the car's USB port and Android Auto starts.
- **Wireless connection (optional).** Works with car screens that support CarbitLink over Wi-Fi.
- **Starts with the car's Bluetooth (optional).** When the phone connects to the car, the app looks for the screen for 3 minutes.
- **Typing locks while the car moves.** The app uses GPS speed to tell Android Auto when the car is moving. Typing unlocks after 5 seconds stopped. Voice input always works. An optional setting, off by default, allows typing at any speed.
- **Charging status.** The home screen shows the phone's battery level and whether the car's USB port is actually charging it.
- **Video controls.** Advanced settings let you choose smoothness (30 or 60 fps), picture size and screen fill, and show what your car screen supports.
- **Day and night mode** switch at sunrise and sunset.
- **Diagnostics.** Connection logs can be shared from the app to help fix problems.

## Requirements

- An Android phone running Android 10 or later, with the Android Auto app installed.
- A car screen with CarbitLink (EasyConnection) or QDLink phone mirroring.
- A USB data cable. For wireless, a car screen that supports CarbitLink over Wi-Fi.

## Install

1. Download `Saga-Auto.apk` from the latest [release](../../releases/latest).
2. Open the file on the phone. If Android asks, allow your browser to install unknown apps.
3. Open Saga Auto and follow the 4 setup steps:
   1. Allow the requested permissions (microphone, location, notifications, nearby devices).
   2. Turn on Android Auto developer mode: in Android Auto's settings, tap **Version** 10 times.
   3. Start the head unit server: in Android Auto's settings, tap **⋮** → **Start head unit server**. Repeat this after every phone restart.
   4. Connect to the car.

## Use

**With a cable**

1. Start the car and open the phone-link page on the car screen.
2. Connect the phone to the car's USB port.

**Without a cable**

1. Pair the phone with the car's Bluetooth.
2. Open the phone-link page on the car screen.
3. In Saga Auto, tap **Connect without a cable** and choose the car.
4. Optional: in Settings, turn on **Start with car Bluetooth**.

After a Bluetooth start, open the app once so it can use the microphone and GPS, because Android doesn't allow either from the background.

## How it works

The car screen expects a phone that mirrors its display. Saga Auto acts as that phone and, at the same time, acts as an Android Auto head unit for the Android Auto app.

```
Android Auto app ──(head unit server)──▶ Saga Auto ──(CarbitLink / QDLink)──▶ Car screen
                  ◀── touch, mic, car state ──        ◀────── touch input ──────
```

1. **Android Auto session.** Saga Auto connects to Android Auto's head unit server on the phone and opens a TLS session, the same way a car with built-in Android Auto would.
2. **Video.** Android Auto draws into a hidden virtual display. Saga Auto encodes it as H.264 at the car screen's resolution.
3. **Car link.** The video is sent over USB (CarbitLink or QDLink) or over Wi-Fi Direct (CarbitLink wireless). Car screens are found over mDNS, and the app tries the advertised port first, then 10930 and 10931.
4. **Input and audio.** Touches on the car screen go back to Android Auto. Media and call audio play through the car's Bluetooth.
5. **Driving state.** GPS speed sets Android Auto's driving status, which locks keyboards and long lists while moving.

### Project layout

| Path | Contents |
|---|---|
| `app/src/main/kotlin/dev/caraalink/aa` | Android Auto session: TLS, framing, protobuf messages, audio, video, mic, driving state |
| `app/src/main/kotlin/dev/caraalink/link` | Car screen protocols: CarbitLink, QDLink, socket transports |
| `app/src/main/kotlin/dev/caraalink/usb` | USB accessory handling |
| `app/src/main/kotlin/dev/caraalink/wireless` | Wi-Fi Direct, mDNS discovery, Bluetooth start |
| `app/src/main/kotlin/dev/caraalink/video` | H.264 encoding |
| `app/src/main/kotlin/dev/caraalink/service` | Foreground service that keeps the link running |
| `app/src/main/kotlin/dev/caraalink/ui` | Jetpack Compose screens (Material 3) |
| `app/src/main/kotlin/dev/caraalink/diagnostics` | Logs and connection checks |
| `protocol` | Shared protocol code |
| `docs/CarbitLink-Protocol.md` | Notes on the CarbitLink protocol |

## Build from source

Requires JDK 17 and the Android SDK (API 34).

```sh
./gradlew assembleDebug testDebugUnitTest
```

The APK is written to `app/build/outputs/apk/debug/`. GitHub Actions builds it and publishes a release on every push to `main`.

Stack: Kotlin 1.9, Jetpack Compose with Material 3, Android Gradle Plugin 8.5, min SDK 29, target SDK 34.

## Known limitations

- Developer mode and the head unit server must be on. The server stops after each phone restart.
- Wireless only works on car screens with CarbitLink Wi-Fi support.
- Bluetooth alone can't carry video. It's only used to start the connection and for audio.

## License

GPL-3.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE).

Not affiliated with Google, Proton, or the makers of CarbitLink or QDLink. Android Auto is a trademark of Google LLC.
