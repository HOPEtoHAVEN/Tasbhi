package com.nd.tasbihglasspro;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/**
 * A precise "has the real page actually been painted yet" signal, called
 * from JS once the browser has painted at least one real frame of the app
 * (see the double-requestAnimationFrame call in index.html's native-bridge
 * script). MainActivity's splash keepOnScreenCondition polls this flag
 * instead of guessing a fixed delay, so the splash drops the instant
 * content is truly visible — no earlier (which caused the black flash)
 * and no later than necessary (which would feel slow).
 */
@CapacitorPlugin(name = "AppBoot")
public class AppBootPlugin extends Plugin {
    public static volatile boolean ready = false;

    @PluginMethod
    public void ready(PluginCall call) {
        ready = true;
        call.resolve();
    }
}
