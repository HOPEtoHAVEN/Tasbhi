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
 *
 * Real-world finding: even on a motor that DOES report amplitude-control
 * support, cheap ERM vibration motors (what most Android phones actually
 * ship) have such a narrow real torque range that varying amplitude alone
 * is barely perceptible — every level ends up feeling about the same. The
 * one thing that IS reliably perceptible on every motor, amplitude support
 * or not, is how a pulse is shaped over time: a single continuous buzz
 * reads as mild no matter its length, while a quick burst of several short
 * pulses reads as distinctly more urgent/intense — the same principle
 * behind Android's and iOS's own built-in "double click"/"heavy click"
 * haptic effects. So each intensity level here is a genuinely different
 * pulse pattern (Light = one soft pulse, Max = a quick triple-pulse burst),
 * not just a different number fed into the same single buzz.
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
        int level = call.getInt("level", 1); // 0=Light, 1=Medium, 2=Strong, 3=Max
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
            boolean ampSupported = v.hasAmplitudeControl();
            int amp = ampSupported ? Math.max(1, Math.min(255, amplitude)) : VibrationEffect.DEFAULT_AMPLITUDE;
            v.vibrate(buildIntensityEffect(duration, amp, level));
        } else {
            v.vibrate(duration);
        }
        call.resolve(new JSObject().put("ok", true));
    }

    /**
     * Turns one requested pulse into a level-specific pattern. Pulse count
     * and timing (not just amplitude) is what actually varies here, so the
     * difference is felt even on hardware where amplitude control does
     * nothing. The whole pattern is kept close to the caller's requested
     * duration (never ballooning a short tap-feedback pulse into something
     * long and distracting), capped at 260ms regardless of input.
     */
    private VibrationEffect buildIntensityEffect(long duration, int amp, int level) {
        long d = Math.min(duration, 260L);
        switch (level) {
            case 0: { // Light — one short, soft pulse
                return VibrationEffect.createOneShot(Math.max(8, (long) (d * 0.55)), amp);
            }
            case 2: { // Strong — two quick pulses back-to-back
                long p = Math.max(10, (long) (d * 0.42));
                long gap = Math.max(10, (long) (d * 0.18));
                return VibrationEffect.createWaveform(new long[]{p, gap, p}, new int[]{amp, 0, amp}, -1);
            }
            case 3: { // Max — a quick triple-pulse burst, felt as distinctly more urgent
                long p = Math.max(10, (long) (d * 0.32));
                long gap = Math.max(8, (long) (d * 0.14));
                return VibrationEffect.createWaveform(new long[]{p, gap, p, gap, p}, new int[]{amp, 0, amp, 0, amp}, -1);
            }
            default: { // Medium — one normal pulse
                return VibrationEffect.createOneShot(d, amp);
            }
        }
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
