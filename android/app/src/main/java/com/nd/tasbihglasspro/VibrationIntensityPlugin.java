package com.nd.tasbihglasspro;

import android.content.Context;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/**
 * Standard web/Capacitor vibration APIs only control DURATION — the motor
 * always buzzes at its default strength. Real amplitude (motor strength)
 * control only exists as a native Android API (VibrationEffect, API 26+,
 * and only on devices whose motor actually supports it), so it needs this
 * small dedicated plugin rather than anything JS alone can do.
 */
@CapacitorPlugin(name = "VibrationIntensity")
public class VibrationIntensityPlugin extends Plugin {

    private Vibrator vibrator() {
        return (Vibrator) getContext().getSystemService(Context.VIBRATOR_SERVICE);
    }

    @PluginMethod
    public void vibrate(PluginCall call) {
        long duration = call.getLong("duration", 100L);
        int amplitude = call.getInt("amplitude", 255);
        Vibrator v = vibrator();
        if (v == null || !v.hasVibrator()) {
            call.resolve(new JSObject().put("ok", false));
            return;
        }
        if (duration <= 0) {
            v.cancel();
            call.resolve(new JSObject().put("ok", true));
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            int amp = Math.max(1, Math.min(255, amplitude));
            boolean ampSupported = v.hasAmplitudeControl();
            v.vibrate(VibrationEffect.createOneShot(duration, ampSupported ? amp : VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            v.vibrate(duration);
        }
        call.resolve(new JSObject().put("ok", true));
    }

    @PluginMethod
    public void cancel(PluginCall call) {
        Vibrator v = vibrator();
        if (v != null) v.cancel();
        call.resolve();
    }

    @PluginMethod
    public void capabilities(PluginCall call) {
        Vibrator v = vibrator();
        boolean hasMotor = v != null && v.hasVibrator();
        boolean amplitudeControl = hasMotor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && v.hasAmplitudeControl();
        JSObject r = new JSObject();
        r.put("hasMotor", hasMotor);
        r.put("amplitudeControl", amplitudeControl);
        call.resolve(r);
    }
}
