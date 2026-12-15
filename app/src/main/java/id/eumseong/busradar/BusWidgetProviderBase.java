package id.eumseong.busradar;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;
import android.widget.RemoteViews;

import java.util.Random;

/**
 * Widget Eumseong Bus Radar. Ambience cuaca Sailfish dan progress bar tipis digambar sebagai bitmap
 * native karena RemoteViews tidak menjalankan animasi bebas. Bitmap
 * diperbarui saat aplikasi mengirim data/cuaca, tombol refresh ditekan,
 * dan pembaruan berkala Android (minimum 30 menit). Chronometer tetap
 * berjalan oleh sistem.
 */
public abstract class BusWidgetProviderBase extends AppWidgetProvider {
    static final String PREFS = "bus_widget";
    static final String KEY_HAS_DATA = "hasData";
    static final String KEY_EMPTY = "empty";
    static final String KEY_MODE = "mode";
    static final String KEY_ROUTE = "route";
    static final String KEY_BUS_NO = "busNo";
    static final String KEY_ORIGIN_NAME = "originName";
    static final String KEY_ANCHOR_NAME = "anchorName";
    static final String KEY_DEPART_LABEL = "departLabel";
    static final String KEY_DEPART_TIME = "departTime";
    static final String KEY_ARRIVE_LABEL = "arriveLabel";
    static final String KEY_ARRIVE_TIME = "arriveTime";
    static final String KEY_PRIMARY_LABEL = "primaryLabel";
    static final String KEY_PRIMARY_TIME = "primaryTime";
    static final String KEY_SECONDARY_LABEL = "secondaryLabel";
    static final String KEY_SECONDARY_TIME = "secondaryTime";
    static final String KEY_COUNTDOWN_LABEL = "countdownLabel";
    static final String KEY_COUNTDOWN_AT = "countdownAt";
    static final String KEY_DEPART_AT = "departAt";
    static final String KEY_ARRIVE_AT = "arriveAt";
    static final String KEY_ALARM = "alarmText";
    static final String KEY_UPCOMING = "upcoming";
    static final String KEY_UPDATED_AT = "updatedAt";
    static final String KEY_WEATHER_CODE = "weatherCode";
    static final String KEY_WEATHER_IS_DAY = "weatherIsDay";
    static final String KEY_WEATHER_CLOUD = "weatherCloud";
    static final String KEY_WEATHER_RAIN = "weatherRain";
    static final String KEY_WEATHER_SNOW = "weatherSnow";
    static final String KEY_WEATHER_PRECIP = "weatherPrecip";
    static final String KEY_WEATHER_TEMP = "weatherTemp";
    static final String KEY_WEATHER_LABEL = "weatherLabel";
    static final String KEY_WEATHER_LIVE = "weatherLive";
    static final String KEY_SCENE_PROGRESS = "sceneProgress";
    static final String KEY_SCENE_FROM = "sceneFrom";
    static final String KEY_SCENE_MID = "sceneMid";
    static final String KEY_SCENE_TO = "sceneTo";
    static final String KEY_SCENE_STATUS = "sceneStatus";
    private static final String ACTION_REFRESH = "id.eumseong.busradar.WIDGET_REFRESH";

    enum Variant { STRIP, MINI, COMPACT, WIDE, SCHEDULE, ALARM }

    protected abstract Variant variant();

    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) manager.updateAppWidget(id, buildViews(context, variant()));
    }

    @Override public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_REFRESH.equals(intent.getAction())) updateAll(context);
    }

    static void updateAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        updateVariant(context, manager, StripBusWidgetProvider.class, Variant.STRIP);
        updateVariant(context, manager, MiniBusWidgetProvider.class, Variant.MINI);
        updateVariant(context, manager, CompactBusWidgetProvider.class, Variant.COMPACT);
        updateVariant(context, manager, NextBusWidgetProvider.class, Variant.WIDE);
        updateVariant(context, manager, ScheduleBusWidgetProvider.class, Variant.SCHEDULE);
        updateVariant(context, manager, AlarmBusWidgetProvider.class, Variant.ALARM);
    }

    private static void updateVariant(Context context, AppWidgetManager manager, Class<?> cls, Variant variant) {
        for (int id : manager.getAppWidgetIds(new ComponentName(context, cls))) {
            manager.updateAppWidget(id, buildViews(context, variant));
        }
    }

    private static int layoutFor(Variant variant) {
        switch (variant) {
            case STRIP: return R.layout.widget_bus_strip;
            case MINI: return R.layout.widget_bus_mini;
            case COMPACT: return R.layout.widget_bus_compact;
            case SCHEDULE: return R.layout.widget_bus_schedule;
            case ALARM: return R.layout.widget_bus_alarm;
            case WIDE: default: return R.layout.widget_next_bus;
        }
    }

    private static PendingIntent openIntent(Context context, int request, String target) {
        Intent open = new Intent(context, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        if (target != null) open.putExtra("openTarget", target);
        return PendingIntent.getActivity(context, request, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static RemoteViews buildViews(Context context, Variant variant) {
        RemoteViews views = new RemoteViews(context.getPackageName(), layoutFor(variant));
        views.setOnClickPendingIntent(R.id.widget_root, openIntent(context, 100 + variant.ordinal(), null));
        Intent refresh = new Intent(context, providerClass(variant));
        refresh.setAction(ACTION_REFRESH);
        views.setOnClickPendingIntent(R.id.widget_refresh, PendingIntent.getBroadcast(
                context, 200 + variant.ordinal(), refresh,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        views.setOnClickPendingIntent(R.id.widget_alarm_button,
                openIntent(context, 300 + variant.ordinal(), "alarm"));

        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        views.setImageViewBitmap(R.id.widget_scene, drawScene(prefs, variant));
        if (!prefs.getBoolean(KEY_HAS_DATA, false)) {
            bindNoData(views, variant);
            return views;
        }

        String route = text(prefs, KEY_ROUTE, "Bus berikutnya");
        String busNo = text(prefs, KEY_BUS_NO, "");
        String routeLine = busNo.isEmpty() ? route : busNo + " · " + route;
        String departLabel = text(prefs, KEY_DEPART_LABEL, "Berangkat asal");
        String departTime = text(prefs, KEY_DEPART_TIME, "--:--");
        String arriveLabel = text(prefs, KEY_ARRIVE_LABEL, "Tiba acuan");
        String arriveTime = text(prefs, KEY_ARRIVE_TIME, "±--:--");
        if (!arriveTime.startsWith("±") && !"--:--".equals(arriveTime)) arriveTime = "±" + arriveTime;
        String primaryLabel = text(prefs, KEY_PRIMARY_LABEL, departLabel);
        String primaryTime = text(prefs, KEY_PRIMARY_TIME, departTime);
        String secondaryLabel = text(prefs, KEY_SECONDARY_LABEL, arriveLabel);
        String secondaryTime = text(prefs, KEY_SECONDARY_TIME, arriveTime);
        String countdownLabel = text(prefs, KEY_COUNTDOWN_LABEL, "Menuju berangkat");
        String alarm = text(prefs, KEY_ALARM, "");
        long countdownAt = prefs.getLong(KEY_COUNTDOWN_AT, 0L);
        long remain = countdownAt - System.currentTimeMillis();
        boolean empty = prefs.getBoolean(KEY_EMPTY, false);
        boolean passed = !empty && countdownAt > 0 && remain <= 0;
        String hint = empty ? "Jadwal hari ini habis. Ketuk untuk membuka aplikasi."
                : passed ? "Sudah lewat. Ketuk untuk memuat bus berikutnya."
                : "Ketuk aplikasi · refresh gambar · alarm.";

        switch (variant) {
            case STRIP:
                views.setTextViewText(R.id.widget_strip_route, routeLine);
                views.setTextViewText(R.id.widget_strip_times,
                        departLabel + " " + departTime + " · " + arriveLabel + " " + arriveTime);
                views.setTextViewText(R.id.widget_strip_countdown_label, countdownLabel);
                bindChronometer(views, R.id.widget_strip_countdown, remain, empty || passed);
                break;
            case MINI:
                views.setTextViewText(R.id.widget_mini_route, routeLine);
                views.setTextViewText(R.id.widget_mini_primary_label, primaryLabel);
                views.setTextViewText(R.id.widget_mini_primary_time, primaryTime);
                views.setTextViewText(R.id.widget_mini_secondary, secondaryLabel + " " + secondaryTime);
                bindChronometer(views, R.id.widget_mini_countdown, remain, empty || passed);
                break;
            case COMPACT:
                views.setTextViewText(R.id.widget_compact_route, routeLine);
                views.setTextViewText(R.id.widget_compact_primary_label, primaryLabel);
                views.setTextViewText(R.id.widget_compact_primary_time, primaryTime);
                views.setTextViewText(R.id.widget_compact_secondary, secondaryLabel + " " + secondaryTime);
                views.setTextViewText(R.id.widget_compact_countdown_label, countdownLabel);
                bindChronometer(views, R.id.widget_compact_countdown, remain, empty || passed);
                views.setTextViewText(R.id.widget_compact_alarm, alarm);
                views.setTextViewText(R.id.widget_compact_hint, hint);
                break;
            case SCHEDULE:
                views.setTextViewText(R.id.widget_schedule_route, routeLine);
                bindScheduleRows(views, prefs);
                views.setTextViewText(R.id.widget_schedule_countdown_label, countdownLabel);
                bindChronometer(views, R.id.widget_schedule_countdown, remain, empty || passed);
                views.setTextViewText(R.id.widget_schedule_alarm, alarm);
                views.setTextViewText(R.id.widget_schedule_hint, hint);
                break;
            case ALARM:
                views.setTextViewText(R.id.widget_alarm_route, routeLine);
                views.setTextViewText(R.id.widget_alarm_countdown_label, countdownLabel);
                bindChronometer(views, R.id.widget_alarm_countdown, remain, empty || passed);
                views.setTextViewText(R.id.widget_alarm_primary,
                        primaryLabel + " " + primaryTime + " · " + secondaryLabel + " " + secondaryTime);
                views.setTextViewText(R.id.widget_alarm_status, alarm);
                views.setTextViewText(R.id.widget_alarm_hint, hint);
                break;
            case WIDE: default:
                views.setTextViewText(R.id.widget_route, routeLine);
                views.setTextViewText(R.id.widget_depart_label, departLabel);
                views.setTextViewText(R.id.widget_depart_time, departTime);
                views.setTextViewText(R.id.widget_arrive_label, arriveLabel);
                views.setTextViewText(R.id.widget_arrive_time, arriveTime);
                views.setTextViewText(R.id.widget_countdown_label, countdownLabel);
                bindChronometer(views, R.id.widget_countdown, remain, empty || passed);
                views.setTextViewText(R.id.widget_alarm, alarm);
                views.setTextViewText(R.id.widget_hint, hint);
                break;
        }
        return views;
    }

    private static Class<?> providerClass(Variant variant) {
        switch (variant) {
            case STRIP: return StripBusWidgetProvider.class;
            case MINI: return MiniBusWidgetProvider.class;
            case COMPACT: return CompactBusWidgetProvider.class;
            case SCHEDULE: return ScheduleBusWidgetProvider.class;
            case ALARM: return AlarmBusWidgetProvider.class;
            case WIDE: default: return NextBusWidgetProvider.class;
        }
    }

    // Sailfish ambience: gelap simpel, cuaca samar, progress bar tipis, tanpa gambar bus.
    private static Bitmap drawScene(SharedPreferences prefs, Variant variant) {
        int w = variant == Variant.STRIP ? 640 : variant == Variant.MINI ? 320
                : variant == Variant.COMPACT ? 340 : 546;
        int h = variant == Variant.STRIP || variant == Variant.MINI ? 112
                : variant == Variant.SCHEDULE ? 250 : variant == Variant.COMPACT ? 340 : 256;
        Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bitmap);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        int code = prefs.getInt(KEY_WEATHER_CODE, 0);
        boolean day = prefs.getInt(KEY_WEATHER_IS_DAY, 1) != 0;
        float cloud = prefs.getFloat(KEY_WEATHER_CLOUD, 20f);
        boolean rain = prefs.getFloat(KEY_WEATHER_RAIN, 0f) > 0 || prefs.getFloat(KEY_WEATHER_PRECIP, 0f) > 0
                || code == 51 || code == 53 || code == 55 || (code >= 61 && code <= 67) || (code >= 80 && code <= 82) || code >= 95;
        boolean snow = prefs.getFloat(KEY_WEATHER_SNOW, 0f) > 0 || (code >= 71 && code <= 77) || code == 85 || code == 86;
        boolean fog = code == 45 || code == 48;
        int top, mid, bottom;
        if (snow) { top = Color.rgb(18, 34, 48); mid = Color.rgb(27, 52, 70); bottom = Color.rgb(12, 26, 38); }
        else if (rain) { top = Color.rgb(8, 24, 38); mid = Color.rgb(16, 44, 62); bottom = Color.rgb(8, 22, 34); }
        else if (fog) { top = Color.rgb(20, 34, 44); mid = Color.rgb(35, 54, 66); bottom = Color.rgb(14, 28, 38); }
        else if (!day) { top = Color.rgb(4, 12, 24); mid = Color.rgb(10, 28, 46); bottom = Color.rgb(6, 18, 30); }
        else if (cloud > 75) { top = Color.rgb(16, 36, 52); mid = Color.rgb(28, 58, 78); bottom = Color.rgb(12, 32, 46); }
        else { top = Color.rgb(10, 42, 64); mid = Color.rgb(18, 72, 96); bottom = Color.rgb(10, 36, 52); }
        p.setShader(new LinearGradient(0, 0, w, h, new int[]{top, mid, bottom}, null, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);
        p.setShader(null);
        // Cahaya ambience lembut di kanan atas, tidak menutupi teks.
        float glowX = w * .86f, glowY = h * .16f, glowR = Math.min(w, h) * .42f;
        p.setShader(new android.graphics.RadialGradient(glowX, glowY, glowR,
                new int[]{day ? Color.argb(72, 255, 213, 120) : Color.argb(64, 210, 226, 255), Color.TRANSPARENT},
                null, Shader.TileMode.CLAMP));
        c.drawCircle(glowX, glowY, glowR, p); p.setShader(null);
        p.setColor(day ? Color.argb(150, 255, 220, 130) : Color.argb(170, 240, 246, 255));
        c.drawCircle(glowX, glowY, Math.max(7f, Math.min(w, h) * .055f), p);
        Random random = new Random(42);
        if (!day && cloud < 55 && !rain && !snow) {
            p.setColor(Color.argb(120, 255, 255, 255));
            for (int i = 0; i < 42; i++) c.drawCircle(random.nextFloat() * w, random.nextFloat() * h * .55f, 1.2f, p);
        }
        int clouds = Math.max(1, Math.round(cloud / 24f));
        p.setColor(Color.argb(day ? 42 : 34, 255, 255, 255));
        for (int i = 0; i < clouds; i++) {
            float cx = w * (.18f + .2f * i), cy = h * (.12f + .05f * (i % 3));
            c.drawOval(new RectF(cx - w*.13f, cy - h*.07f, cx + w*.13f, cy + h*.07f), p);
        }
        if (rain) {
            p.setColor(Color.argb(72, 190, 225, 255)); p.setStrokeWidth(1.6f);
            for (int i = 0; i < 46; i++) { float x = random.nextFloat()*w, y = random.nextFloat()*h; c.drawLine(x, y, x-4, y+13, p); }
        }
        if (snow) {
            p.setColor(Color.argb(110, 255, 255, 255));
            for (int i = 0; i < 54; i++) c.drawCircle(random.nextFloat()*w, random.nextFloat()*h, 1.7f, p);
        }
        if (fog) {
            p.setColor(Color.argb(42, 220, 235, 245));
            for (int i = 0; i < 3; i++) c.drawOval(new RectF(-w*.1f, h*(.3f+i*.16f), w*1.1f, h*(.42f+i*.16f)), p);
        }
        // Progress bar tipis ala Sailfish + titik halte.
        long departAt = prefs.getLong(KEY_DEPART_AT, 0L), arriveAt = prefs.getLong(KEY_ARRIVE_AT, 0L);
        float progress = prefs.getFloat(KEY_SCENE_PROGRESS, 0f);
        long now = System.currentTimeMillis();
        if (departAt > 0 && arriveAt > departAt) progress = Math.max(0f, Math.min(1f, (now-departAt)/(float)(arriveAt-departAt)));
        float x1 = w*.07f, x3 = w*.93f, y = h*.88f;
        p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeWidth(3f);
        p.setColor(Color.argb(90, 255, 255, 255)); c.drawLine(x1, y, x3, y, p);
        p.setColor(Color.argb(230, 53, 208, 186)); c.drawLine(x1, y, x1 + (x3-x1)*progress, y, p);
        p.setStyle(Paint.Style.FILL);
        String[] labels = {text(prefs, KEY_SCENE_FROM, "무극"), text(prefs, KEY_SCENE_MID, "성본"), text(prefs, KEY_SCENE_TO, "대소")};
        float[] xs = {x1, w*.5f, x3};
        p.setTextAlign(Paint.Align.CENTER); p.setFakeBoldText(true); p.setTextSize(Math.max(11f, h*.065f));
        for (int i=0;i<3;i++) {
            p.setColor(Color.argb(235,255,255,255)); c.drawCircle(xs[i], y, 4f, p);
            p.setColor(Color.argb(190,220,235,248)); c.drawText(labels[i], xs[i], Math.min(h-3, y+h*.105f), p);
        }
        p.setTextAlign(Paint.Align.LEFT); p.setFakeBoldText(false); p.setTextSize(Math.max(11f, h*.06f));
        p.setColor(Color.argb(175, 215, 232, 248));
        c.drawText(weatherText(prefs, code), 12, Math.max(14, h*.1f), p);
        return bitmap;
    }

    private static String weatherText(SharedPreferences prefs, int code) {
        String name;
        if (code == 0) name = "Cerah"; else if (code <= 2) name = "Sebagian cerah";
        else if (code == 3) name = "Berawan"; else if (code == 45 || code == 48) name = "Berkabut";
        else if (code >= 71 && code <= 86) name = "Salju"; else if (code >= 51) name = "Hujan";
        else name = "Cuaca";
        String temp = prefs.contains(KEY_WEATHER_TEMP)
                ? Math.round(prefs.getFloat(KEY_WEATHER_TEMP, 0f)) + "°C " : "";
        return temp + name + " · " + text(prefs, KEY_WEATHER_LABEL, "Eumseong")
                + (prefs.getBoolean(KEY_WEATHER_LIVE, false) ? " live" : " cache");
    }

    private static void bindScheduleRows(RemoteViews views, SharedPreferences prefs) {
        String upcoming = text(prefs, KEY_UPCOMING, "");
        String[] rows = upcoming.isEmpty() ? new String[0] : upcoming.split("\\n");
        int[] ids = {R.id.widget_schedule_row_1, R.id.widget_schedule_row_2, R.id.widget_schedule_row_3};
        for (int i = 0; i < ids.length; i++) {
            if (i < rows.length && !rows[i].trim().isEmpty()) {
                views.setViewVisibility(ids[i], View.VISIBLE);
                views.setTextViewText(ids[i], rows[i].trim());
            } else views.setViewVisibility(ids[i], View.GONE);
        }
    }

    private static void bindChronometer(RemoteViews views, int id, long remain, boolean hide) {
        if (!hide && remain > 0) {
            views.setViewVisibility(id, View.VISIBLE);
            views.setChronometerCountDown(id, true);
            views.setChronometer(id, SystemClock.elapsedRealtime() + remain, null, true);
        } else views.setViewVisibility(id, View.GONE);
    }

    private static void bindNoData(RemoteViews views, Variant variant) {
        String title = "Buka Eumseong Bus Radar";
        String hint = "Ketuk untuk memuat jadwal dan cuaca.";
        switch (variant) {
            case STRIP:
                views.setTextViewText(R.id.widget_strip_route, title);
                views.setTextViewText(R.id.widget_strip_times, "Berangkat --:-- · Tiba ±--:--");
                views.setTextViewText(R.id.widget_strip_countdown_label, hint);
                views.setViewVisibility(R.id.widget_strip_countdown, View.GONE); break;
            case MINI:
                views.setTextViewText(R.id.widget_mini_route, title);
                views.setTextViewText(R.id.widget_mini_primary_label, "Bus berikutnya");
                views.setTextViewText(R.id.widget_mini_primary_time, "--:--");
                views.setTextViewText(R.id.widget_mini_secondary, "Tiba acuan ±--:--");
                views.setViewVisibility(R.id.widget_mini_countdown, View.GONE); break;
            case COMPACT:
                views.setTextViewText(R.id.widget_compact_route, title);
                views.setTextViewText(R.id.widget_compact_primary_label, "Bus berikutnya");
                views.setTextViewText(R.id.widget_compact_primary_time, "--:--");
                views.setTextViewText(R.id.widget_compact_secondary, "Berangkat dan tiba tampil di sini");
                views.setTextViewText(R.id.widget_compact_countdown_label, "Hitung mundur");
                views.setViewVisibility(R.id.widget_compact_countdown, View.GONE);
                views.setTextViewText(R.id.widget_compact_alarm, "");
                views.setTextViewText(R.id.widget_compact_hint, hint); break;
            case SCHEDULE:
                views.setTextViewText(R.id.widget_schedule_route, title);
                views.setTextViewText(R.id.widget_schedule_row_1, "Tiga bus berikutnya tampil di sini");
                views.setViewVisibility(R.id.widget_schedule_row_1, View.VISIBLE);
                views.setViewVisibility(R.id.widget_schedule_row_2, View.GONE);
                views.setViewVisibility(R.id.widget_schedule_row_3, View.GONE);
                views.setTextViewText(R.id.widget_schedule_countdown_label, "Hitung mundur");
                views.setViewVisibility(R.id.widget_schedule_countdown, View.GONE);
                views.setTextViewText(R.id.widget_schedule_alarm, "");
                views.setTextViewText(R.id.widget_schedule_hint, hint); break;
            case ALARM:
                views.setTextViewText(R.id.widget_alarm_route, title);
                views.setTextViewText(R.id.widget_alarm_countdown_label, "Hitung mundur bus berikutnya");
                views.setViewVisibility(R.id.widget_alarm_countdown, View.GONE);
                views.setTextViewText(R.id.widget_alarm_primary, "Berangkat --:-- · Tiba ±--:--");
                views.setTextViewText(R.id.widget_alarm_status, "Alarm tampil di sini");
                views.setTextViewText(R.id.widget_alarm_hint, hint); break;
            case WIDE: default:
                views.setTextViewText(R.id.widget_route, title);
                views.setTextViewText(R.id.widget_depart_label, "Berangkat asal");
                views.setTextViewText(R.id.widget_depart_time, "--:--");
                views.setTextViewText(R.id.widget_arrive_label, "Tiba acuan");
                views.setTextViewText(R.id.widget_arrive_time, "±--:--");
                views.setTextViewText(R.id.widget_countdown_label, "Hitung mundur");
                views.setViewVisibility(R.id.widget_countdown, View.GONE);
                views.setTextViewText(R.id.widget_alarm, "");
                views.setTextViewText(R.id.widget_hint, hint); break;
        }
    }

    private static String text(SharedPreferences prefs, String key, String fallback) {
        String value = prefs.getString(key, fallback);
        return value == null || value.trim().isEmpty() ? fallback : value;
    }
}
