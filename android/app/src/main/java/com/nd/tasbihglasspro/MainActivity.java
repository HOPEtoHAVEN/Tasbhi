package com.nd.tasbihglasspro;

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

        // The system normally drops the splash the instant the Activity's
        // window has drawn ANY frame — which can be before the WebView has
        // actually painted the real page, showing as a brief black flash
        // right after the logo. A blind fixed delay was tried before and
        // still wasn't always enough on slower devices, so this now polls a
        // precise signal instead: index.html's native-bridge script calls
        // AppBoot.ready() itself, via double-requestAnimationFrame, the
        // instant the browser has genuinely painted a real frame of the
        // app. The splash drops exactly then — no earlier (no flash) and no
        // later than necessary (no artificial delay). MAX_SPLASH_MS is only
        // a safety net in case that signal is ever missed, so the splash
        // can never hang indefinitely.
        final long splashStart = System.currentTimeMillis();
        final long MAX_SPLASH_MS = 1500;
        splashScreen.setKeepOnScreenCondition(() ->
                !AppBootPlugin.ready && (System.currentTimeMillis() - splashStart) < MAX_SPLASH_MS);
        splashScreen.setOnExitAnimationListener(splashScreenView -> splashScreenView.remove());
    }
}
