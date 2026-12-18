package com.mylittleswordadventure.game;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.Manifest;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Build;
import android.os.PowerManager;
import android.webkit.JavascriptInterface;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import android.content.pm.PackageManager;
import android.webkit.GeolocationPermissions;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/** Fullscreen wrapper that runs the game (bundled in assets/) offline in a WebView. */
public class MainActivity extends Activity {
    private WebView web;
    private String geoOrigin;
    private GeolocationPermissions.Callback geoCallback;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        // the game runs at 60 fps: ask 90/120 Hz screens to drop to 60 Hz so the phone stays cooler
        WindowManager.LayoutParams lp = getWindow().getAttributes();
        lp.preferredRefreshRate = 60f;
        getWindow().setAttributes(lp);
        web = new WebView(this);
        web.setBackgroundColor(0xFF120D1F);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);                 // high scores & settings
        s.setMediaPlaybackRequiresUserGesture(false); // music
        s.setAllowFileAccess(true);
        s.setGeolocationEnabled(true);
        web.addJavascriptInterface(new DeviceTemps(), "SwordAndroid");
        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient() { // "use my location" for the weather chip
            @Override public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback cb) {
                if (checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) { cb.invoke(origin, true, false); return; }
                geoOrigin = origin; geoCallback = cb;
                requestPermissions(new String[] { Manifest.permission.ACCESS_COARSE_LOCATION }, 1);
            }
        });
        setContentView(web);
        hideSystemUi();
        if (state != null) web.restoreState(state);
        else web.loadUrl("file:///android_asset/index.html?app=android");
    }

    @SuppressWarnings("deprecation")
    private void hideSystemUi() {
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN
            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemUi();
    }

    @Override
    protected void onPause() {
        super.onPause();
        web.evaluateJavascript("window.__appPause && window.__appPause()", null);
        web.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
        web.evaluateJavascript("window.__appResume && window.__appResume()", null);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        // Back pauses the game while playing; otherwise it leaves the app.
        web.evaluateJavascript("window.__appBack ? window.__appBack() : 'exit'", new ValueCallback<String>() {
            @Override public void onReceiveValue(String value) {
                if (value == null || value.contains("exit")) finish();
            }
        });
    }

    /** Battery & CPU temperature for the title screen. */
    class DeviceTemps {
        @JavascriptInterface
        public void shareImage(String b64, String text) { // the game's SHARE button: picture + message to any app
            try {
                byte[] data = android.util.Base64.decode(b64, android.util.Base64.DEFAULT);
                java.io.FileOutputStream out = new java.io.FileOutputStream(new File(getCacheDir(), ShareProvider.NAME));
                out.write(data); out.close();
                final Intent send = new Intent(Intent.ACTION_SEND);
                send.setType("image/png");
                send.putExtra(Intent.EXTRA_STREAM, android.net.Uri.parse("content://" + getPackageName() + ".share/" + ShareProvider.NAME));
                send.putExtra(Intent.EXTRA_TEXT, text);
                send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                runOnUiThread(new Runnable() { @Override public void run() { startActivity(Intent.createChooser(send, "Share your adventure")); } });
            } catch (Exception e) { }
        }

        @JavascriptInterface
        public void vibrate(String pattern) { // "30" or "30,40,60": buzz, pause, buzz ... (milliseconds)
            try {
                android.os.Vibrator v = (android.os.Vibrator) getSystemService(VIBRATOR_SERVICE);
                if (v == null || !v.hasVibrator()) return;
                String[] parts = pattern.split(",");
                long[] p = new long[parts.length + 1];
                p[0] = 0;
                for (int i = 0; i < parts.length; i++) p[i + 1] = Math.max(0, Math.min(1000, Long.parseLong(parts[i].trim())));
                if (Build.VERSION.SDK_INT >= 26) v.vibrate(android.os.VibrationEffect.createWaveform(p, -1));
                else v.vibrate(p, -1);
            } catch (Exception e) { }
        }

        @JavascriptInterface
        public void exitApp() { // the game's Quit button
            runOnUiThread(new Runnable() { @Override public void run() { finishAndRemoveTask(); } });
        }

        @JavascriptInterface
        public String deviceTemps() {
            String battery = "null", cpu = "null";
            int thermal = -1;
            try {
                Intent b = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
                int t = b == null ? Integer.MIN_VALUE : b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Integer.MIN_VALUE);
                if (t != Integer.MIN_VALUE) battery = String.valueOf(t / 10.0);
            } catch (Exception e) { }
            Double c = readCpuTemp();
            if (c != null) cpu = String.format(java.util.Locale.US, "%.1f", c);
            if (Build.VERSION.SDK_INT >= 29) {
                try { thermal = ((PowerManager) getSystemService(POWER_SERVICE)).getCurrentThermalStatus(); } catch (Exception e) { }
            }
            return "{\"battery\":" + battery + ",\"cpu\":" + cpu + ",\"thermal\":" + thermal + "}";
        }
    }

    /** Hottest CPU thermal zone, if this phone lets apps read them (many don't). */
    private Double readCpuTemp() {
        Double best = null;
        File[] zones = new File("/sys/class/thermal").listFiles();
        if (zones == null) return null;
        for (File z : zones) {
            if (!z.getName().startsWith("thermal_zone")) continue;
            try {
                String type = readLine(new File(z, "type")).toLowerCase(java.util.Locale.US);
                if (!(type.contains("cpu") || type.contains("tsens") || type.contains("soc") || type.contains("apc") || type.contains("mtktscpu"))) continue;
                double v = Double.parseDouble(readLine(new File(z, "temp")).trim());
                if (v > 1000) v /= 1000.0;
                if (v > 10 && v < 125 && (best == null || v > best)) best = v;
            } catch (Exception e) { }
        }
        return best;
    }

    private static String readLine(File f) throws Exception {
        BufferedReader r = new BufferedReader(new FileReader(f));
        try { String s = r.readLine(); return s == null ? "" : s; } finally { r.close(); }
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        if (geoCallback != null) {
            geoCallback.invoke(geoOrigin, results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED, false);
            geoCallback = null;
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    protected void onDestroy() {
        web.destroy();
        super.onDestroy();
    }
}
