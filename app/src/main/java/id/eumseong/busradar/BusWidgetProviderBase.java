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
 * Widget Eumseong Bus Radar. Adegan cuaca/bus digambar sebagai bitmap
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

    private static Bitmap drawScene(SharedPreferences prefs, Variant variant) {
        int w = variant == Variant.MINI || variant == Variant.COMPACT ? 420 : 760;
        int h = variant == Variant.STRIP || variant == Variant.MINI ? 190
                : variant == Variant.SCHEDULE ? 540 : variant == Variant.COMPACT ? 420 : 360;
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
        if (snow) { top = Color.rgb(116, 145, 170); mid = Color.rgb(190, 211, 226); bottom = Color.rgb(235, 244, 250); }
        else if (rain) { top = Color.rgb(39, 57, 78); mid = Color.rgb(82, 108, 133); bottom = Color.rgb(145, 168, 184); }
        else if (fog) { top = Color.rgb(91, 108, 124); mid = Color.rgb(151, 168, 181); bottom = Color.rgb(204, 216, 224); }
        else if (!day) { top = Color.rgb(5, 15, 34); mid = Color.rgb(20, 42, 72); bottom = Color.rgb(43, 68, 99); }
        else if (cloud > 75) { top = Color.rgb(83, 113, 140); mid = Color.rgb(151, 179, 200); bottom = Color.rgb(220, 235, 243); }
        else { top = Color.rgb(38, 122, 190); mid = Color.rgb(111, 190, 235); bottom = Color.rgb(220, 243, 252); }
        p.setShader(new LinearGradient(0, 0, 0, h, new int[]{top, mid, bottom}, null, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);
        p.setShader(null);

        Random random = new Random(42);
        if (!day && cloud < 55 && !rain && !snow) {
            p.setColor(Color.argb(210, 255, 255, 255));
            for (int i = 0; i < 70; i++) c.drawCircle(random.nextFloat() * w, random.nextFloat() * h * .62f, 1.6f, p);
        }
        float sunX = w * .82f, sunY = h * .20f;
        p.setColor(day ? Color.rgb(255, 213, 74) : Color.rgb(253, 246, 216));
        c.drawCircle(sunX, sunY, Math.min(w, h) * .075f, p);
        if (!day) {
            p.setColor(top);
            c.drawCircle(sunX + 14, sunY - 8, Math.min(w, h) * .068f, p);
        }
        int clouds = Math.max(1, Math.round(cloud / 18f));
        p.setColor(Color.argb(day ? 150 : 105, 255, 255, 255));
        for (int i = 0; i < clouds; i++) {
            float cx = w * (.12f + .16f * i), cy = h * (.13f + .05f * (i % 3));
            c.drawOval(new RectF(cx - 58, cy - 18, cx + 58, cy + 20), p);
            c.drawOval(new RectF(cx - 28, cy - 32, cx + 42, cy + 18), p);
        }
        if (rain) {
            p.setColor(Color.argb(185, 220, 240, 255)); p.setStrokeWidth(2.4f);
            for (int i = 0; i < 95; i++) {
                float x = random.nextFloat() * w, y = random.nextFloat() * h;
                c.drawLine(x, y, x - 7, y + 22, p);
            }
        }
        if (snow) {
            p.setColor(Color.argb(230, 255, 255, 255));
            for (int i = 0; i < 110; i++) c.drawCircle(random.nextFloat() * w, random.nextFloat() * h, 2.6f, p);
        }
        if (fog) {
            p.setColor(Color.argb(105, 238, 245, 248));
            for (int i = 0; i < 5; i++) c.drawOval(new RectF(-w*.15f, h*(.28f+i*.12f), w*1.15f, h*(.42f+i*.12f)), p);
        }

        float groundY = h * .82f;
        p.setColor(Color.argb(175, 7, 22, 36));
        c.drawRect(0, groundY, w, h, p);
        float x1 = w * .10f, x2 = w * .50f, x3 = w * .90f;
        float y1 = groundY - h * .10f, y2 = groundY - h * .20f, y3 = groundY - h * .10f;
        Path route = new Path(); route.moveTo(x1, y1); route.quadTo(x2, y2 - h*.08f, x3, y3);
        p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(Color.argb(220, 255, 255, 255)); p.setStrokeWidth(11f); c.drawPath(route, p);
        p.setColor(Color.rgb(254, 229, 0)); p.setStrokeWidth(6f); c.drawPath(route, p);
        p.setStyle(Paint.Style.FILL);
        String[] labels = {text(prefs, KEY_SCENE_FROM, "무극"), text(prefs, KEY_SCENE_MID, "성본"), text(prefs, KEY_SCENE_TO, "대소")};
        float[] xs = {x1, x2, x3}, ys = {y1, y2, y3};
        p.setTextAlign(Paint.Align.CENTER); p.setFakeBoldText(true); p.setTextSize(Math.max(20f, h * .075f));
        for (int i = 0; i < 3; i++) {
            p.setColor(Color.WHITE); c.drawCircle(xs[i], ys[i], 10f, p);
            p.setColor(Color.rgb(11, 22, 34)); c.drawCircle(xs[i], ys[i], 4.5f, p);
            p.setColor(Color.WHITE);
            c.drawText(labels[i], xs[i], Math.min(h - 8, ys[i] + h * .13f), p);
        }

        long departAt = prefs.getLong(KEY_DEPART_AT, 0L), arriveAt = prefs.getLong(KEY_ARRIVE_AT, 0L);
        float progress = prefs.getFloat(KEY_SCENE_PROGRESS, 0f);
        long now = System.currentTimeMillis();
        if (departAt > 0 && arriveAt > departAt) {
            progress = Math.max(0f, Math.min(1f, (now - departAt) / (float) (arriveAt - departAt)));
        }
        float bx = (1-progress)*(1-progress)*x1 + 2*(1-progress)*progress*x2 + progress*progress*x3;
        float by = (1-progress)*(1-progress)*y1 + 2*(1-progress)*progress*(y2-h*.08f) + progress*progress*y3;
        drawBus(c, bx, by - h*.10f, Math.max(48f, w*.085f));
        p.setTextAlign(Paint.Align.LEFT); p.setTextSize(Math.max(17f, h*.058f)); p.setColor(Color.WHITE);
        String weather = weatherText(prefs, code);
        c.drawText(weather, 16, h - 14, p);
        return bitmap;
    }

    private static void drawBus(Canvas c, float cx, float cy, float width) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float height = width * .72f;
        p.setColor(Color.argb(90, 254, 229, 0));
        c.drawCircle(cx, cy, width*.72f, p);
        p.setColor(Color.rgb(254, 229, 0));
        c.drawRoundRect(new RectF(cx-width/2, cy-height/2, cx+width/2, cy+height/2), 12, 12, p);
        p.setColor(Color.rgb(11, 22, 34));
        c.drawRoundRect(new RectF(cx-width*.38f, cy-height*.34f, cx+width*.38f, cy-height*.02f), 7, 7, p);
        p.setStrokeWidth(4f); p.setStyle(Paint.Style.STROKE);
        c.drawLine(cx-width/2, cy+height*.12f, cx+width/2, cy+height*.12f, p);
        p.setStyle(Paint.Style.FILL);
        c.drawCircle(cx-width*.28f, cy+height*.28f, 4.5f, p);
        c.drawCircle(cx+width*.28f, cy+height*.28f, 4.5f, p);
        c.drawCircle(cx-width*.28f, cy+height*.52f, width*.10f, p);
        c.drawCircle(cx+width*.28f, cy+height*.52f, width*.10f, p);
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
