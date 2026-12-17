package dev.timewarp;

import java.util.Set;
import java.util.HashSet;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class TimeHooks implements IXposedHookLoadPackage {
    private static final Map<String, ClockState> states = new ConcurrentHashMap<>();

    private static class ClockState {
        final double multiplier;
        final long wallBase, nanoBase, elapsedBase, uptimeBase;
        ClockState(double m) {
            multiplier = Math.max(0.1, Math.min(10.0, m));
            wallBase = java.lang.System.currentTimeMillis();
            nanoBase = java.lang.System.nanoTime();
            elapsedBase = android.os.SystemClock.elapsedRealtime();
            uptimeBase = android.os.SystemClock.uptimeMillis();
        }
        long scale(long now, long base) {
            return base + (long)((now - base) * multiplier);
        }
    }

    @Override public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        try {
            XSharedPreferences prefs = new XSharedPreferences("dev.timewarp", "config");
            prefs.reload();
            String raw = prefs.getString("packages", "");
            Set<String> targets = new HashSet<>();
            for (String s : raw.split(",")) if (!s.trim().isEmpty()) targets.add(s.trim());
            if (!targets.contains(lpparam.packageName)) return;

            ClockState state = new ClockState(prefs.getFloat("speed", 1.0f));
            states.put(lpparam.packageName, state);

            hookStatic("java.lang.System", "currentTimeMillis", original -> state.scale(original, state.wallBase));
            hookStatic("java.lang.System", "nanoTime", original -> state.scale(original, state.nanoBase));
            hookStatic("android.os.SystemClock", "elapsedRealtime", original -> state.scale(original, state.elapsedBase));
            hookStatic("android.os.SystemClock", "uptimeMillis", original -> state.scale(original, state.uptimeBase));
            hookStatic("android.os.SystemClock", "elapsedRealtimeNanos", original -> state.scale(original, state.elapsedBase * 1000000L));
            hookStatic("android.os.SystemClock", "uptimeNanos", original -> state.scale(original, state.uptimeBase * 1000000L));
            XposedBridge.log("TimeWarp: experimental hooks installed for " + lpparam.packageName + " at " + state.multiplier + "x");
        } catch (Throwable t) {
            XposedBridge.log(t);
        }
    }

    private interface ClockTransform { long transform(long original); }

    private void hookStatic(String className, String method, ClockTransform transform) {
        try {
            Class<?> c = XposedHelpers.findClass(className, null);
            XposedBridge.hookAllMethods(c, method, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam param) {
                    Object result = param.getResult();
                    if (result instanceof Long) param.setResult(transform.transform((Long) result));
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("TimeWarp: unable to hook " + className + "." + method + ": " + t);
        }
    }
}
