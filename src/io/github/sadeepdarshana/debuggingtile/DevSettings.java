package io.github.sadeepdarshana.debuggingtile;

import android.content.ContentResolver;
import android.provider.Settings;

/** Reads and writes developer options, USB debugging and wireless debugging as one switch. */
final class DevSettings {
    static final String DEV = Settings.Global.DEVELOPMENT_SETTINGS_ENABLED;
    static final String ADB = Settings.Global.ADB_ENABLED;
    static final String WIFI = "adb_wifi_enabled"; // Settings.Global.ADB_WIFI_ENABLED, hidden API

    static boolean get(ContentResolver r, String key) {
        return Settings.Global.getInt(r, key, 0) == 1;
    }

    static boolean anyOn(ContentResolver r) {
        return get(r, ADB) || get(r, WIFI);
    }

    /** Throws SecurityException until WRITE_SECURE_SETTINGS is granted over adb. */
    static void setAll(ContentResolver r, boolean on) {
        if (on) {
            Settings.Global.putInt(r, DEV, 1);
            Settings.Global.putInt(r, ADB, 1);
            Settings.Global.putInt(r, WIFI, 1);
        } else {
            Settings.Global.putInt(r, WIFI, 0);
            Settings.Global.putInt(r, ADB, 0);
            Settings.Global.putInt(r, DEV, 0);
        }
    }

    static String summary(ContentResolver r) {
        boolean dev = get(r, DEV), adb = get(r, ADB), wifi = get(r, WIFI);
        if (wifi) return "Wi-Fi + USB on";
        if (adb) return "USB only";
        return dev ? "Off (dev options on)" : "Off";
    }

    private DevSettings() {}
}
