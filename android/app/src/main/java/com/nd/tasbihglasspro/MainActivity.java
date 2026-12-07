package com.nd.tasbihglasspro;

import android.app.backup.BackupManager;
import android.os.Bundle;
import androidx.core.splashscreen.SplashScreen;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        // Custom native plugins must be registered before super.onCreate(),
        // while the bridge is still being built.
        registerPlugin(VibrationIntensityPlugin.class);
        registerPlugin(BackgroundLifePlugin.class);
        registerPlugin(AppBootPlugin.class);
        AppBootPlugin.ready = false;

        // Must also be called before super.onCreate()/setContentView(). On
        // API < 31 this is what makes the splash theme actually work —
        // without it the system falls back to a plain black window until
        // the WebView is ready, which is the "black screen on open" delay.
        SplashScreen splashScreen = SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);

        // Give the WebView itself (not just the Activity window) an opaque
        // background matching the app's own dark theme. Without this, the
        // WebView's default background can briefly show through as a flash
        // whenever Android has to recompose its surface — most noticeably
        // right after the app is brought back from the background, where
        // the system may have reclaimed its GPU surface under memory
        // pressure. This doesn't change any page content, only what shows
        // through for the instant before the page paints over it.
        try {
            getBridge().getWebView().setBackgroundColor(android.graphics.Color.parseColor("#141615"));
        } catch (Exception ignored) {
            // Non-fatal cosmetic touch — never worth crashing the app over.
        }

        // The system normally drops the splash the instant the Activity's
        // window has drawn ANY frame — which can be before the WebView has
        // actually painted the real page, showing as a brief black flash
        // right after the logo. A blind fixed delay was tried before and
        // still wasn't always enough on slower devices, so this instead
        // polls a precise signal: index.html's native-bridge script calls
        // AppBoot.ready() itself, via double-requestAnimationFrame, the
        // instant the browser has genuinely painted a real frame of the
        // app. The splash drops exactly then — no earlier (no flash) and no
        // later than necessary. MAX_SPLASH_MS is only a safety net for the
        // rare case that signal is missed entirely, so the splash can never
        // hang indefinitely — kept short (not the earlier 1500ms) so that
        // if the signal IS ever missed, launches still feel fast rather
        // than silently falling back to a long worst-case wait every time.
        final long splashStart = System.currentTimeMillis();
        final long MAX_SPLASH_MS = 500;
        splashScreen.setKeepOnScreenCondition(() ->
                !AppBootPlugin.ready && (System.currentTimeMillis() - splashStart) < MAX_SPLASH_MS);
        splashScreen.setOnExitAnimationListener(splashScreenView -> splashScreenView.remove());
    }

    // "Auto backup to Google Drive, every time I close the app": this is the
    // real, honest version of that an app is actually allowed to do.
    // android:allowBackup + the backup-rules XML files already make this
    // app eligible for Android's own Auto Backup, which silently saves app
    // data (the tasbih counts, stored in the WebView's Local
    // Storage/IndexedDB) to the user's Google account — but Android decides
    // the actual timing itself (normally once the device is idle, charging
    // and on Wi-Fi), and deliberately does not let any app force an
    // immediate cloud upload on its own schedule — that's an intentional
    // battery/data-usage protection, not a gap in this app. What an app CAN
    // do is tell the system "something changed, a backup is worth doing
    // soon" — which is exactly what this does every time the app is
    // backgrounded/closed, so a backup is as likely to happen as soon as
    // possible afterwards, without needing any Google sign-in inside the
    // app itself.
    @Override
    public void onPause() {
        super.onPause();
        try {
            new BackupManager(this).dataChanged();
        } catch (Exception ignored) {
            // Never worth crashing the app over a backup hint.
        }
    }
}
