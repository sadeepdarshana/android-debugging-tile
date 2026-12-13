# Debugging Tile

A Quick Settings tile for Android that turns **Developer options, USB debugging and Wireless debugging** on or off with one tap.

Useful if you deploy to your phone over Wi-Fi (`adb pair` / `adb connect`) but don't want debugging left on all day, or on public Wi-Fi.

| Tile state | Meaning |
|---|---|
| **Wi-Fi + USB on** | Developer options, USB debugging and Wireless debugging are on |
| **USB only** | Wireless debugging is off (for example no Wi-Fi, or the network wasn't allowed) |
| **Off** | All three are off |

Tap when on: everything turns off. Tap when off: everything turns on.

## Requirements

- Android 13 (API 33) or newer. Tested on a Samsung Galaxy S25 Ultra (One UI, Android 17).
- To build: Android SDK (build-tools and a platform, API 33+), a JDK 11+, `adb`. No Gradle needed.

## Install

The app needs `WRITE_SECURE_SETTINGS` to change these settings. Android only lets you grant that from a computer over adb, once. So the first install needs a USB or Wi-Fi adb connection to the phone.

```bash
git clone https://github.com/sadeepdarshana/android-debugging-tile.git
cd android-debugging-tile
./build.sh --install
```

`--install` builds the APK, installs it, grants the permission and opens the app. The app shows the current state and whether the permission is granted.

Then add the tile: pull down Quick Settings, tap the edit (pencil) button and drag **Debugging** into your tiles. Android may also offer to add it when you first open the app. From a computer you can add it directly:

```bash
adb shell cmd statusbar add-tile io.github.sadeepdarshana.debuggingtile/.DebuggingTileService
```

Reinstalling after uninstalling needs the permission granted again (`./build.sh --install` does it).

## Notes

- Turning debugging off ends your adb session. Turn it back on from the tile, and adb reconnects by itself if the computer is already paired for Wireless debugging (pairings survive the toggle).
- Wireless debugging only works on Wi-Fi, and Android asks once per network whether to allow it. If you decline, the tile settles on **USB only**.
- The tile flips the same three switches as the Settings app, but unlike switching off Developer options in Settings, it does not reset your other developer settings.
- `WRITE_SECURE_SETTINGS` is powerful. The app only touches `development_settings_enabled`, `adb_enabled` and `adb_wifi_enabled`, has no network permission and collects nothing. Read the source: it's three small files in `src/`.

## Security tips for Wireless debugging

- Only choose "Always allow on this network" for networks you trust, like home. Turn debugging off on public Wi-Fi.
- Pairing codes only work while the pairing popup is open. Pair at home, ideally with the QR code in Android Studio.
- Prefer Wireless debugging over `adb tcpip 5555`, which listens on a fixed port and stays on across networks until reboot.
- Keep your computer's `~/.android/adbkey` private: it's what the phone trusts.

## License

MIT. The tile icon is the Material Design "code" icon (Apache License 2.0).
