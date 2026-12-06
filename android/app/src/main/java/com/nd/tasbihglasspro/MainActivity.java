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

        // Must also be called before super.onCreate()/setContentView(). On
        // API < 31 this is what makes the splash theme actually work —
        // without it the system falls back to a plain black window until
        // the WebView is ready, which is the "black screen on open" delay.
        SplashScreen splashScreen = SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);

        // The system normally drops the splash the instant the Activity's
        // window has drawn ANY frame — which can be slightly before the
        // WebView has actually finished spinning up and painted the real
        // page. That gap showed up as a brief black flash right after the
        // logo. Holding the (already branded, non-black) splash on screen
        // for this short fixed window closes that gap, since it covers the
        // WebView's cold-start time on virtually any device without being
        // long enough to read as a deliberate delay.
        final long splashStart = System.currentTimeMillis();
        final long MIN_SPLASH_MS = 260;
        splashScreen.setKeepOnScreenCondition(() -> System.currentTimeMillis() - splashStart < MIN_SPLASH_MS);
        splashScreen.setOnExitAnimationListener(splashScreenView -> splashScreenView.remove());
    }
}
