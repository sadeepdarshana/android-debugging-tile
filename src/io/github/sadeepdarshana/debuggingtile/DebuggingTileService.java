package io.github.sadeepdarshana.debuggingtile;

import android.os.Handler;
import android.os.Looper;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.widget.Toast;

public class DebuggingTileService extends TileService {
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    public void onStartListening() {
        refresh();
    }

    @Override
    public void onClick() {
        try {
            DevSettings.setAll(getContentResolver(), !DevSettings.anyOn(getContentResolver()));
        } catch (SecurityException e) {
            Toast.makeText(this, "Grant WRITE_SECURE_SETTINGS over adb first", Toast.LENGTH_LONG).show();
        }
        refresh();
        // Wireless debugging can switch itself back off (no Wi-Fi, untrusted network): show the real state.
        handler.postDelayed(this::refresh, 1500);
    }

    private void refresh() {
        Tile t = getQsTile();
        if (t == null) return;
        t.setState(DevSettings.anyOn(getContentResolver()) ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        t.setSubtitle(DevSettings.summary(getContentResolver()));
        t.updateTile();
    }
}
