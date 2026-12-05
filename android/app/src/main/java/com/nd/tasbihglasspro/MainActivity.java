package com.nd.tasbihglasspro;

import android.os.Bundle;
import androidx.core.splashscreen.SplashScreen;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Must be called before super.onCreate()/setContentView(). On API < 31
        // this is what makes the splash theme actually work — without it the
        // system falls back to a plain black window until the WebView is
        // ready, which is the "black screen on open" delay.
        SplashScreen splashScreen = SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);

        // No fade, no icon animation, no minimum show time: drop the splash
        // the instant the WebView has drawn its first frame.
        splashScreen.setOnExitAnimationListener(splashScreenView -> splashScreenView.remove());
    }
}
