package io.github.sadeepdarshana.debuggingtile;

import android.Manifest;
import android.app.Activity;
import android.app.StatusBarManager;
import android.content.ComponentName;
import android.content.pm.PackageManager;
import android.graphics.drawable.Icon;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.TextView;

/** Shows the current state and whether the permission is granted, and offers to add the tile. */
public class MainActivity extends Activity {
    private TextView text;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        text = new TextView(this);
        text.setGravity(Gravity.CENTER);
        text.setTextSize(18);
        text.setTextIsSelectable(true);
        text.setPadding(48, 48, 48, 48);
        setContentView(text);
        getSystemService(StatusBarManager.class).requestAddTileService(
                new ComponentName(this, DebuggingTileService.class), "Debugging",
                Icon.createWithResource(this, R.drawable.ic_tile), getMainExecutor(), result -> {});
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean granted = checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS)
                == PackageManager.PERMISSION_GRANTED;
        text.setText("Debugging: " + DevSettings.summary(getContentResolver())
                + "\n\nPermission: " + (granted ? "granted"
                        : "NOT granted. From a computer run:\n\nadb shell pm grant " + getPackageName()
                                + " android.permission.WRITE_SECURE_SETTINGS")
                + "\n\nAdd the \"Debugging\" tile from the Quick Settings edit screen.");
    }
}
