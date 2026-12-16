package id.eumseong.busradar;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.PowerManager;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;

/**
 * Cuaca interaktif widget subtil (v3.22, sejak v3.20): kartu widget berubah mengikuti cuaca
 * Daeso/Eumseong hari ini. Sumber Open-Meteo tanpa kunci API, sama dengan
 * sky.js di aplikasi. Diambil native saat refresh widget berjalan (alarm
 * per menit v3.19), jadi tidak perlu membuka aplikasi. Cache 30 menit;
 * offline memakai cache terakhir, dan tanpa cache sama sekali kartu
 * memakai keadaan dasar siang/malam dari jam perangkat.
 */
final class WidgetWeather {
    enum State { CLEAR, CLOUDY, FOG, RAIN, SNOW, THUNDER }

    static final String KEY_CODE = "weatherCode";
    static final String KEY_IS_DAY = "weatherIsDay";
    static final String KEY_TEMP = "weatherTemp";
    static final String KEY_CLOUD = "weatherCloud";
    static final String KEY_FETCHED_AT = "weatherFetchedAt";

    private static final long STALE_MS = 30L * 60L * 1000L;
    private static final String URL_TEXT =
            "https://api.open-meteo.com/v1/forecast?latitude=36.97&longitude=127.54"
            + "&current=temperature_2m,weather_code,is_day,cloud_cover,precipitation,rain,snowfall"
            + "&timezone=Asia%2FSeoul&forecast_days=1";
    private static volatile boolean fetching;

    private WidgetWeather() {}

    static final class Snapshot {
        State state = State.CLEAR;
        boolean isDay = true;
        boolean hasTemp;
        double temp;
        int cloud;
        boolean live;
    }

    static Snapshot snapshot(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(
                BusWidgetProviderBase.PREFS, Context.MODE_PRIVATE);
        Snapshot snap = new Snapshot();
        long fetchedAt = prefs.getLong(KEY_FETCHED_AT, 0L);
        if (fetchedAt <= 0L) {
            int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
            snap.isDay = hour >= 7 && hour < 19;
            snap.state = State.CLEAR;
            snap.live = false;
            return snap;
        }
        int code = prefs.getInt(KEY_CODE, 0);
        snap.isDay = prefs.getInt(KEY_IS_DAY, 1) == 1;
        snap.cloud = prefs.getInt(KEY_CLOUD, 0);
        snap.state = stateFor(code, snap.cloud);
        snap.hasTemp = true;
        snap.temp = prefs.getFloat(KEY_TEMP, 0f);
        snap.live = System.currentTimeMillis() - fetchedAt < 2L * STALE_MS;
        return snap;
    }

    static State stateFor(int code, int cloud) {
        if (code == 95 || code == 96 || code == 99) return State.THUNDER;
        if (code == 71 || code == 73 || code == 75 || code == 77
                || code == 85 || code == 86) return State.SNOW;
        if ((code >= 51 && code <= 67) || (code >= 80 && code <= 82)) return State.RAIN;
        if (code == 45 || code == 48) return State.FOG;
        if (code == 2 || code == 3 || cloud >= 55) return State.CLOUDY;
        return State.CLEAR;
    }

    /** Ambil cuaca di latar bila cache basi; sesudahnya gambar ulang widget. */
    static void maybeFetch(final Context context, boolean force) {
        final Context app = context.getApplicationContext();
        SharedPreferences prefs = app.getSharedPreferences(
                BusWidgetProviderBase.PREFS, Context.MODE_PRIVATE);
        long age = System.currentTimeMillis() - prefs.getLong(KEY_FETCHED_AT, 0L);
        if (!force && age < STALE_MS) return;
        if (fetching) return;
        // v3.24 ACCESS_NETWORK_STATE: offline jangan buang waktu/timeout,
        // cache terakhir tetap dipakai.
        if (!isOnline(app)) return;
        fetching = true;
        new Thread(new Runnable() {
            @Override public void run() {
                // v3.24 WAKE_LOCK: thread ini jalan sesudah receiver/job
                // selesai; tahan CPU sesaat (maks 15 dtk) agar fetch cuaca
                // tidak tertidur di tengah jalan saat layar mati.
                PowerManager.WakeLock lock = null;
                try {
                    PowerManager pm = (PowerManager)
                            app.getSystemService(Context.POWER_SERVICE);
                    if (pm != null) {
                        lock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,
                                "busradar:weather");
                        lock.acquire(15000L);
                    }
                } catch (Exception ignored) {}
                try {
                    fetch(app);
                    BusWidgetProviderBase.updateAll(app);
                } catch (Exception ignored) {
                    // Offline/gagal: cache terakhir tetap dipakai.
                } finally {
                    fetching = false;
                    try {
                        if (lock != null && lock.isHeld()) lock.release();
                    } catch (Exception ignored) {}
                }
            }
        }, "widget-weather").start();
    }

    private static boolean isOnline(Context context) {
        try {
            ConnectivityManager cm = (ConnectivityManager)
                    context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return true;
            Network net = cm.getActiveNetwork();
            if (net == null) return false;
            NetworkCapabilities caps = cm.getNetworkCapabilities(net);
            return caps != null
                    && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        } catch (Exception ignored) {
            return true; // gagal cek tidak boleh mematikan cuaca
        }
    }

    private static void fetch(Context context) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(URL_TEXT).openConnection();
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(8000);
        conn.setRequestProperty("User-Agent", "EumseongBusRadar/3.24 widget");
        try {
            InputStream in = conn.getInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
            in.close();
            JSONObject current = new JSONObject(
                    new String(out.toByteArray(), StandardCharsets.UTF_8))
                    .getJSONObject("current");
            context.getSharedPreferences(BusWidgetProviderBase.PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putInt(KEY_CODE, current.optInt("weather_code", 0))
                    .putInt(KEY_IS_DAY, current.optInt("is_day", 1))
                    .putFloat(KEY_TEMP, (float) current.optDouble("temperature_2m", 0))
                    .putInt(KEY_CLOUD, current.optInt("cloud_cover", 0))
                    .putLong(KEY_FETCHED_AT, System.currentTimeMillis())
                    .apply();
        } finally {
            conn.disconnect();
        }
    }
}
