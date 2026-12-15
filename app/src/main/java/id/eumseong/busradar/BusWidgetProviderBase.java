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
import android.graphics.Path;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;
import android.widget.RemoteViews;

import java.util.Calendar;
import java.util.Random;

/**
 * Widget Eumseong Bus Radar: nomor bus, rute, dan jam saja.
 * Glass OriginOS interaktif digambar sebagai bitmap native: kaca buram
 * elegan yang hanya mewakili cuaca/jam secara visual, tanpa teks cuaca.
 * Varian alarm memakai Chronometer sistem.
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
    static final String KEY_COUNTDOWN_AT = "countdownAt";
    static final String KEY_ALARM = "alarmText";
    static final String KEY_UPCOMING = "upcoming";
    static final String KEY_UPDATED_AT = "updatedAt";
    static final String KEY_WEATHER_CODE = "weatherCode";
    static final String KEY_WEATHER_IS_DAY = "weatherIsDay";
    static final String KEY_WEATHER_CLOUD = "weatherCloud";
    static final String KEY_WEATHER_RAIN = "weatherRain";
    static final String KEY_WEATHER_SNOW = "weatherSnow";
    static final String KEY_WEATHER_PRECIP = "weatherPrecip";
    private static final String ACTION_REFRESH = "id.eumseong.busradar.WIDGET_REFRESH";

    enum Variant { STRIP, MINI, COMPACT, WIDE, SCHEDULE, ALARM }

    protected abstract Variant variant();

    @Override public void onEnabled(Context context) {
        updateAll(context);
    }

    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) manager.updateAppWidget(id, safeBuildViews(context, variant()));
    }

    @Override public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager,
            int appWidgetId, android.os.Bundle newOptions) {
        manager.updateAppWidget(appWidgetId, safeBuildViews(context, variant()));
    }

    private static RemoteViews safeBuildViews(Context context, Variant variant) {
        try {
            return buildViews(context, variant);
        } catch (RuntimeException error) {
            RemoteViews fallback = new RemoteViews(context.getPackageName(), R.layout.widget_bus_fallback);
            fallback.setOnClickPendingIntent(R.id.widget_root,
                    openIntent(context, 400 + variant.ordinal(), null));
            return fallback;
        }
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
            manager.updateAppWidget(id, safeBuildViews(context, variant));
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
        views.setImageViewBitmap(R.id.widget_scene, drawOriginGlassAmbience(prefs, variant));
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
        String alarm = text(prefs, KEY_ALARM, "");
        long countdownAt = prefs.getLong(KEY_COUNTDOWN_AT, 0L);
        long remain = countdownAt - System.currentTimeMillis();
        boolean empty = prefs.getBoolean(KEY_EMPTY, false);
        boolean passed = !empty && countdownAt > 0 && remain <= 0;
        if (passed && variant != Variant.SCHEDULE) routeLine += " · sudah lewat";

        switch (variant) {
            case STRIP:
                views.setTextViewText(R.id.widget_strip_route, routeLine);
                views.setTextViewText(R.id.widget_strip_times,
                        departLabel + " " + departTime + " · " + arriveLabel + " " + arriveTime);
                break;
            case MINI:
                views.setTextViewText(R.id.widget_mini_route, routeLine);
                views.setTextViewText(R.id.widget_mini_primary_label, primaryLabel);
                views.setTextViewText(R.id.widget_mini_primary_time, primaryTime);
                views.setTextViewText(R.id.widget_mini_secondary, secondaryLabel + " " + secondaryTime);
                break;
            case COMPACT:
                views.setTextViewText(R.id.widget_compact_route,
                        compactRouteLine(busNo, route) + (passed ? " · sudah lewat" : ""));
                views.setTextViewText(R.id.widget_compact_primary_label, primaryLabel);
                views.setTextViewText(R.id.widget_compact_primary_time, primaryTime);
                views.setTextViewText(R.id.widget_compact_secondary, secondaryLabel + " " + secondaryTime);
                break;
            case SCHEDULE:
                if (empty || text(prefs, KEY_UPCOMING, "").isEmpty()) {
                    views.setTextViewText(R.id.widget_schedule_row_1, routeLine);
                    views.setViewVisibility(R.id.widget_schedule_row_1, View.VISIBLE);
                    views.setViewVisibility(R.id.widget_schedule_row_2, View.GONE);
                    views.setViewVisibility(R.id.widget_schedule_row_3, View.GONE);
                } else bindScheduleRows(views, prefs);
                break;
            case ALARM:
                views.setTextViewText(R.id.widget_alarm_route, routeLine);
                bindChronometer(views, R.id.widget_alarm_countdown, remain, empty || passed);
                views.setTextViewText(R.id.widget_alarm_times,
                        departLabel + " " + departTime + " · " + arriveLabel + " " + arriveTime);
                boolean alarmActive = alarm.startsWith("Alarm aktif");
                views.setViewVisibility(R.id.widget_alarm_status,
                        alarmActive ? View.VISIBLE : View.GONE);
                views.setTextViewText(R.id.widget_alarm_status, alarmActive ? alarm : "");
                break;
            case WIDE: default:
                views.setTextViewText(R.id.widget_route, routeLine);
                views.setTextViewText(R.id.widget_depart_label, departLabel);
                views.setTextViewText(R.id.widget_depart_time, departTime);
                views.setTextViewText(R.id.widget_arrive_label, arriveLabel);
                views.setTextViewText(R.id.widget_arrive_time, arriveTime);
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

    // Glass OriginOS interaktif: kaca buram elegan, cuaca/jam samar di dalamnya.
    // Khusus widget; tanpa garis rute, gambar bus, atau teks cuaca/suhu/lokasi/live.
    private static Bitmap drawOriginGlassAmbience(SharedPreferences prefs, Variant variant) {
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
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        boolean dawn = hour >= 5 && hour < 8;
        boolean dusk = hour >= 17 && hour < 20;

        // Palet kaca OriginOS: biru-abu translusen lembut, cukup gelap untuk teks putih/kuning.
        int glassTop, glassMid, glassBottom;
        if (snow) {
            glassTop = Color.argb(232, 72, 96, 118); glassMid = Color.argb(238, 48, 70, 92); glassBottom = Color.argb(242, 28, 46, 64);
        } else if (rain) {
            glassTop = Color.argb(236, 44, 66, 88); glassMid = Color.argb(240, 30, 52, 74); glassBottom = Color.argb(244, 18, 36, 54);
        } else if (fog) {
            glassTop = Color.argb(232, 76, 96, 112); glassMid = Color.argb(238, 54, 74, 92); glassBottom = Color.argb(242, 34, 52, 70);
        } else if (!day) {
            glassTop = Color.argb(238, 34, 48, 72); glassMid = Color.argb(242, 22, 36, 58); glassBottom = Color.argb(246, 12, 24, 40);
        } else if (dawn || dusk) {
            glassTop = Color.argb(232, 92, 82, 104); glassMid = Color.argb(238, 58, 66, 92); glassBottom = Color.argb(242, 32, 48, 70);
        } else if (cloud > 75) {
            glassTop = Color.argb(234, 62, 84, 106); glassMid = Color.argb(240, 42, 64, 88); glassBottom = Color.argb(244, 26, 44, 64);
        } else {
            glassTop = Color.argb(232, 58, 92, 122); glassMid = Color.argb(238, 38, 70, 100); glassBottom = Color.argb(242, 24, 50, 76);
        }

        float radius = Math.min(w, h) * 0.14f;
        RectF glassBounds = new RectF(1f, 1f, w - 1f, h - 1f);
        Path glassPath = new Path();
        glassPath.addRoundRect(glassBounds, radius, radius, Path.Direction.CW);
        c.save();
        c.clipPath(glassPath);

        // Lapisan dasar kaca: gradasi langit diagonal yang halus.
        p.setShader(new LinearGradient(0, 0, w, h,
                new int[]{glassTop, glassMid, glassBottom},
                new float[]{0f, 0.52f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);
        p.setShader(null);

        // Cahaya matahari/bulan bergerak mengikuti jam, sangat samar di balik kaca.
        float dayProgress = Math.max(0f, Math.min(1f, (hour - 6f) / 12f));
        float nightHour = hour >= 18 ? hour - 18f : hour + 6f;
        float nightProgress = Math.max(0f, Math.min(1f, nightHour / 12f));
        float lightProgress = day ? dayProgress : nightProgress;
        float glowX = w * (0.16f + 0.68f * lightProgress);
        float glowY = h * (0.34f - 0.20f * (float) Math.sin(Math.PI * lightProgress));
        float glowR = Math.min(w, h) * 0.62f;
        int glowColor = dawn || dusk ? Color.argb(54, 255, 190, 132)
                : day ? Color.argb(48, 255, 226, 168) : Color.argb(46, 190, 216, 255);
        p.setShader(new RadialGradient(glowX, glowY, glowR,
                new int[]{glowColor, Color.TRANSPARENT}, null, Shader.TileMode.CLAMP));
        c.drawCircle(glowX, glowY, glowR, p);
        p.setShader(null);
        p.setColor(day ? Color.argb(88, 255, 236, 190) : Color.argb(96, 238, 245, 255));
        c.drawCircle(glowX, glowY, Math.max(5f, Math.min(w, h) * 0.038f), p);

        Random random = new Random(42);
        if (!day && cloud < 55 && !rain && !snow && !fog) {
            p.setColor(Color.argb(72, 255, 255, 255));
            for (int i = 0; i < 30; i++) {
                c.drawCircle(random.nextFloat() * w, random.nextFloat() * h * 0.58f, 1.1f, p);
            }
        }

        // Awan buram besar dan tipis, jumlahnya mengikuti tutupan awan.
        int clouds = Math.max(1, Math.min(5, Math.round(cloud / 22f)));
        for (int i = 0; i < clouds; i++) {
            float cx = w * (0.14f + 0.19f * i);
            float cy = h * (0.16f + 0.07f * (i % 3));
            p.setShader(new RadialGradient(cx, cy, w * 0.20f,
                    new int[]{Color.argb(day ? 34 : 26, 255, 255, 255), Color.TRANSPARENT},
                    null, Shader.TileMode.CLAMP));
            c.drawOval(new RectF(cx - w * 0.20f, cy - h * 0.13f,
                    cx + w * 0.20f, cy + h * 0.13f), p);
        }
        p.setShader(null);

        if (rain) {
            p.setColor(Color.argb(46, 205, 232, 255));
            p.setStrokeWidth(1.3f);
            p.setStrokeCap(Paint.Cap.ROUND);
            for (int i = 0; i < 38; i++) {
                float x = random.nextFloat() * w, y = random.nextFloat() * h;
                c.drawLine(x, y, x - 3f, y + 11f, p);
            }
        }
        if (snow) {
            p.setColor(Color.argb(82, 255, 255, 255));
            for (int i = 0; i < 42; i++) {
                c.drawCircle(random.nextFloat() * w, random.nextFloat() * h, 1.6f, p);
            }
        }
        if (fog) {
            for (int i = 0; i < 3; i++) {
                float cy = h * (0.34f + i * 0.18f);
                p.setShader(new RadialGradient(w * 0.5f, cy, w * 0.58f,
                        new int[]{Color.argb(34, 235, 244, 250), Color.TRANSPARENT},
                        null, Shader.TileMode.CLAMP));
                c.drawOval(new RectF(-w * 0.12f, cy - h * 0.09f,
                        w * 1.12f, cy + h * 0.09f), p);
            }
            p.setShader(null);
        }

        // Kilau kaca OriginOS: sapuan cahaya diagonal dari kiri atas, tidak ramai.
        Path glassSheen = new Path();
        glassSheen.moveTo(0, 0);
        glassSheen.lineTo(w * 0.58f, 0);
        glassSheen.lineTo(w * 0.24f, h);
        glassSheen.lineTo(0, h);
        glassSheen.close();
        p.setShader(new LinearGradient(0, 0, w * 0.58f, h,
                new int[]{Color.argb(42, 255, 255, 255), Color.argb(8, 255, 255, 255), Color.TRANSPARENT},
                null, Shader.TileMode.CLAMP));
        c.drawPath(glassSheen, p);
        p.setShader(null);

        // Pantulan bawah sangat tipis agar permukaan terasa berlapis.
        p.setShader(new LinearGradient(0, h * 0.68f, 0, h,
                new int[]{Color.TRANSPARENT, Color.argb(24, 255, 255, 255)},
                null, Shader.TileMode.CLAMP));
        c.drawRect(0, h * 0.68f, w, h, p);
        p.setShader(null);
        c.restore();

        // Highlight tepi halus dan bayangan dalam tipis di sekeliling kaca.
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.6f);
        p.setColor(Color.argb(104, 255, 255, 255));
        c.drawRoundRect(new RectF(1.2f, 1.2f, w - 1.2f, h - 1.2f), radius, radius, p);
        p.setStrokeWidth(1f);
        p.setColor(Color.argb(42, 0, 0, 0));
        float inset = Math.max(3f, Math.min(w, h) * 0.018f);
        c.drawRoundRect(new RectF(inset, inset, w - inset, h - inset),
                Math.max(4f, radius - inset), Math.max(4f, radius - inset), p);
        p.setStyle(Paint.Style.FILL);
        return bitmap;
    }

    // Rute ringkas 2x2: nomor bus, asal, Seongbon bila dilewati, tujuan akhir.
    private static String compactRouteLine(String busNo, String route) {
        String clean = route == null ? "" : route.trim();
        String prefix = busNo == null || busNo.trim().isEmpty() ? "" : busNo.trim() + " · ";
        if (clean.length() <= 24) return prefix + clean;
        String[] sides = clean.split("→", 2);
        if (sides.length < 2) return prefix + clean;
        String origin = sides[0].trim();
        String[] stops = sides[1].split("[·,]");
        String last = stops.length == 0 ? "" : stops[stops.length - 1].trim();
        last = last.replaceAll("\\([^)]*\\)", "").trim();
        StringBuilder out = new StringBuilder(prefix).append(origin);
        boolean hasSeongbon = sides[1].contains("성본")
                && !"성본".equals(origin) && !"성본".equals(last);
        if (hasSeongbon) out.append(" → 성본");
        if (!last.isEmpty() && !last.equals(origin)) out.append(" → ").append(last);
        return out.toString();
    }

    private static void bindScheduleRows(RemoteViews views, SharedPreferences prefs) {
        String upcoming = text(prefs, KEY_UPCOMING, "");
        String[] rows = upcoming.isEmpty() ? new String[0] : upcoming.split("\\n\\n");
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
        switch (variant) {
            case STRIP:
                views.setTextViewText(R.id.widget_strip_route, title);
                views.setTextViewText(R.id.widget_strip_times, "Berangkat --:-- · Tiba ±--:--");
                break;
            case MINI:
                views.setTextViewText(R.id.widget_mini_route, title);
                views.setTextViewText(R.id.widget_mini_primary_label, "Berangkat asal");
                views.setTextViewText(R.id.widget_mini_primary_time, "--:--");
                views.setTextViewText(R.id.widget_mini_secondary, "Tiba acuan ±--:--");
                break;
            case COMPACT:
                views.setTextViewText(R.id.widget_compact_route, title);
                views.setTextViewText(R.id.widget_compact_primary_label, "Berangkat asal");
                views.setTextViewText(R.id.widget_compact_primary_time, "--:--");
                views.setTextViewText(R.id.widget_compact_secondary, "Tiba acuan ±--:--");
                break;
            case SCHEDULE:
                views.setTextViewText(R.id.widget_schedule_row_1, title);
                views.setViewVisibility(R.id.widget_schedule_row_1, View.VISIBLE);
                views.setViewVisibility(R.id.widget_schedule_row_2, View.GONE);
                views.setViewVisibility(R.id.widget_schedule_row_3, View.GONE);
                break;
            case ALARM:
                views.setTextViewText(R.id.widget_alarm_route, title);
                views.setViewVisibility(R.id.widget_alarm_countdown, View.GONE);
                views.setTextViewText(R.id.widget_alarm_times, "Berangkat --:-- · Tiba ±--:--");
                views.setViewVisibility(R.id.widget_alarm_status, View.GONE);
                break;
            case WIDE: default:
                views.setTextViewText(R.id.widget_route, title);
                views.setTextViewText(R.id.widget_depart_label, "Berangkat asal");
                views.setTextViewText(R.id.widget_depart_time, "--:--");
                views.setTextViewText(R.id.widget_arrive_label, "Tiba acuan");
                views.setTextViewText(R.id.widget_arrive_time, "±--:--");
                break;
        }
    }

    private static String text(SharedPreferences prefs, String key, String fallback) {
        String value = prefs.getString(key, fallback);
        return value == null || value.trim().isEmpty() ? fallback : value;
    }
}
