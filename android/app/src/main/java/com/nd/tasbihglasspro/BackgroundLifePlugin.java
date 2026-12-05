package com.nd.tasbihglasspro;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.PowerManager;
import android.provider.Settings;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/**
 * There is no code-level way to stop Android from killing a background app
 * under memory pressure — that is an OS-level decision, not something an
 * app can override. The one real, standard lever an app does have is
 * asking the user to exempt it from battery-optimization/Doze throttling
 * (the same system prompt apps like WhatsApp use), which meaningfully
 * reduces how eagerly Android suspends or kills the process in the
 * background. This is NOT a guarantee — some phone brands (Xiaomi/MIUI,
 * Oppo/ColorOS, Vivo etc.) layer their own, more aggressive task killers
 * on top that this cannot reach; those need the user to separately allow
 * "Autostart" / "No restrictions" in that phone's own battery settings
 * app, which no app can trigger programmatically.
 */
@CapacitorPlugin(name = "BackgroundLife")
public class BackgroundLifePlugin extends Plugin {

    @PluginMethod
    public void isIgnoringBatteryOptimizations(PluginCall call) {
        JSObject r = new JSObject();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PowerManager pm = (PowerManager) getContext().getSystemService(Context.POWER_SERVICE);
            boolean ignoring = pm != null && pm.isIgnoringBatteryOptimizations(getContext().getPackageName());
            r.put("ignoring", ignoring);
            r.put("supported", true);
        } else {
            r.put("ignoring", true);
            r.put("supported", false);
        }
        call.resolve(r);
    }

    @PluginMethod
    public void requestIgnoreBatteryOptimizations(PluginCall call) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            call.resolve(new JSObject().put("launched", false));
            return;
        }
        try {
            Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            intent.setData(Uri.parse("package:" + getContext().getPackageName()));
            getActivity().startActivity(intent);
            call.resolve(new JSObject().put("launched", true));
        } catch (Exception e) {
            try {
                getActivity().startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
                call.resolve(new JSObject().put("launched", true));
            } catch (Exception e2) {
                call.resolve(new JSObject().put("launched", false));
            }
        }
    }
}
