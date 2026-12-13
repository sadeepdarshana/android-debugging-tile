#!/usr/bin/env bash
# Builds the APK with the Android SDK command-line tools (no Gradle).
#   ./build.sh            build out/debugging-tile.apk
#   ./build.sh --install  also install it over adb, grant the permission and open the app
# Uses $ANDROID_HOME (or $ANDROID_SDK_ROOT, or the default SDK location), the newest
# build-tools and platform found there, and a JDK 11+ from $JAVA_HOME or PATH.
set -euo pipefail
cd "$(dirname "$0")"

PKG=io.github.sadeepdarshana.debuggingtile
SDK=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}
if [ -z "$SDK" ]; then
    case "$(uname)" in
        Darwin) SDK=$HOME/Library/Android/sdk ;;
        *) SDK=$HOME/Android/Sdk ;;
    esac
fi
[ -d "$SDK" ] || { echo "Android SDK not found. Set ANDROID_HOME." >&2; exit 1; }

newest() { ls "$1" 2>/dev/null | grep -E "$2" | sort -V | tail -1; }
BT=$SDK/build-tools/$(newest "$SDK/build-tools" '^[0-9.]+$')
PLATFORM=$(newest "$SDK/platforms" '^android-[0-9]+$')
JAR=$SDK/platforms/$PLATFORM/android.jar
[ -x "$BT/aapt2" ] || { echo "No build-tools in $SDK/build-tools" >&2; exit 1; }
[ -f "$JAR" ] || { echo "No platform in $SDK/platforms (need android-33 or newer)" >&2; exit 1; }

JAVAC=${JAVA_HOME:+$JAVA_HOME/bin/}javac
KEYTOOL=${JAVA_HOME:+$JAVA_HOME/bin/}keytool
command -v "$JAVAC" >/dev/null || { echo "javac not found. Install a JDK or set JAVA_HOME." >&2; exit 1; }

# Standard Android debug key, created the same way Android Studio would if missing.
KS=$HOME/.android/debug.keystore
if [ ! -f "$KS" ]; then
    mkdir -p "$HOME/.android"
    "$KEYTOOL" -genkeypair -keystore "$KS" -storepass android -keypass android -alias androiddebugkey \
        -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
fi

echo "Building with $(basename "$BT") build-tools and $PLATFORM"
rm -rf out && mkdir -p out/gen out/classes
"$BT/aapt2" compile --dir res -o out/res.zip
"$BT/aapt2" link -o out/base.apk -I "$JAR" --manifest AndroidManifest.xml --java out/gen \
    --min-sdk-version 33 --target-sdk-version 36 out/res.zip
"$JAVAC" --release 11 -nowarn -Xlint:-options -cp "$JAR" -d out/classes $(find src out/gen -name '*.java')
"$BT/d8" --min-api 33 --lib "$JAR" --output out $(find out/classes -name '*.class')
(cd out && zip -q base.apk classes.dex)
"$BT/zipalign" -f 4 out/base.apk out/aligned.apk
"$BT/apksigner" sign --ks "$KS" --ks-pass pass:android --out out/debugging-tile.apk out/aligned.apk
echo "Built out/debugging-tile.apk"

if [ "${1:-}" = "--install" ]; then
    adb install -r out/debugging-tile.apk
    adb shell pm grant "$PKG" android.permission.WRITE_SECURE_SETTINGS
    adb shell am start -n "$PKG/.MainActivity"
fi
