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
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.View;
import java.util.Random;
import android.widget.RemoteViews;


/**
 * Widget Eumseong Bus Radar: nomor bus, rute, dan jam.
 * Kartu widget cuaca interaktif (v3.20): warna dan adegan kartu mengikuti
 * cuaca Daeso/Eumseong hari ini dari Open-Meteo (cerah, mendung, kabut,
 * hujan berbintik, salju, petir, malam berbintang), dengan lapisan navy
 * tipis agar teks putih/kuning tetap terbaca. Varian alarm memakai
 * Chronometer.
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
    private static final String ACTION_REFRESH = "id.eumseong.busradar.WIDGET_REFRESH";

    enum Variant { STRIP, MINI, COMPACT, WIDE, SCHEDULE, ALARM, TALL }

    protected abstract Variant variant();

    @Override public void onEnabled(Context context) {
        WidgetDataRefresher.refresh(context);
        WidgetRefreshScheduler.schedule(context);
    }

    @Override public void onDisabled(Context context) {
        // Batalkan alarm hanya bila tidak ada varian widget lain terpasang.
        if (!WidgetRefreshScheduler.hasWidgets(context)) {
            WidgetRefreshScheduler.cancel(context);
        }
    }

    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        // Hitung ulang dari jadwal tertanam, bukan menggambar data lama.
        WidgetDataRefresher.refresh(context);
        WidgetRefreshScheduler.schedule(context);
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
        if (ACTION_REFRESH.equals(intent.getAction())) {
            WidgetWeather.maybeFetch(context, true);
            WidgetDataRefresher.refresh(context);
            WidgetRefreshScheduler.schedule(context);
        }
    }

    static void updateAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        updateVariant(context, manager, StripBusWidgetProvider.class, Variant.STRIP);
        updateVariant(context, manager, MiniBusWidgetProvider.class, Variant.MINI);
        updateVariant(context, manager, CompactBusWidgetProvider.class, Variant.COMPACT);
        updateVariant(context, manager, NextBusWidgetProvider.class, Variant.WIDE);
        updateVariant(context, manager, ScheduleBusWidgetProvider.class, Variant.SCHEDULE);
        updateVariant(context, manager, AlarmBusWidgetProvider.class, Variant.ALARM);
        updateVariant(context, manager, TallBusWidgetProvider.class, Variant.TALL);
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
            case TALL: return R.layout.widget_bus_tall;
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
        views.setImageViewBitmap(R.id.widget_scene, drawWeatherCard(context, variant));
        if (!prefs.getBoolean(KEY_HAS_DATA, false)) {
            bindNoData(views, variant);
            return views;
        }

        String route = text(prefs, KEY_ROUTE, "Bus berikutnya");
        String busNo = text(prefs, KEY_BUS_NO, "");
        String routeLine = shortRouteLine(busNo, route, true);
        String anchorRouteLine = shortRouteLine(busNo, route, false);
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
        // Indikator segar v3.23: jam update terakhir, agar terlihat apakah
        // widget benar berganti sendiri tanpa membuka aplikasi.
        String updated = updatedSuffix(prefs);
        long countdownAt = prefs.getLong(KEY_COUNTDOWN_AT, 0L);
        long remain = countdownAt - System.currentTimeMillis();
        boolean empty = prefs.getBoolean(KEY_EMPTY, false);
        boolean passed = !empty && countdownAt > 0 && remain <= 0;

        switch (variant) {
            case STRIP:
                views.setTextViewText(R.id.widget_strip_route, anchorRouteLine);
                views.setTextViewText(R.id.widget_strip_times,
                        (passed ? "Sudah lewat · " : "") + departLabel + " " + departTime
                                + " · " + arriveLabel + " " + arriveTime + updated);
                break;
            case MINI:
                views.setTextViewText(R.id.widget_mini_route, anchorRouteLine);
                views.setTextViewText(R.id.widget_mini_primary_label, passed ? "Sudah lewat" : primaryLabel);
                views.setTextViewText(R.id.widget_mini_primary_time, primaryTime);
                views.setTextViewTextSize(R.id.widget_mini_primary_time,
                        TypedValue.COMPLEX_UNIT_DIP, primaryTimeTextSize(variant, primaryTime));
                views.setTextViewText(R.id.widget_mini_secondary, secondaryLabel + " " + secondaryTime + updated);
                break;
            case COMPACT:
            case TALL:
                String compactBusNo = compactBusNo(busNo);
                views.setTextViewText(R.id.widget_compact_bus_no, compactBusNo);
                views.setTextViewTextSize(R.id.widget_compact_bus_no,
                        TypedValue.COMPLEX_UNIT_SP, compactBusNoTextSize(compactBusNo, variant == Variant.TALL));
                views.setTextViewText(R.id.widget_compact_route, compactRouteOnly(route, variant == Variant.TALL));
                views.setTextViewText(R.id.widget_compact_primary_label,
                        passed ? "Sudah lewat" : primaryLabel);
                views.setTextViewText(R.id.widget_compact_primary_time, primaryTime);
                views.setTextViewTextSize(R.id.widget_compact_primary_time,
                        TypedValue.COMPLEX_UNIT_DIP, primaryTimeTextSize(variant, primaryTime));
                views.setTextViewText(R.id.widget_compact_secondary, secondaryLabel + " " + secondaryTime + updated);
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
                views.setTextViewText(R.id.widget_alarm_route, compactRouteLine(busNo, route));
                bindChronometer(views, R.id.widget_alarm_countdown, remain, empty || passed);
                views.setTextViewText(R.id.widget_alarm_times,
                        departLabel + " " + departTime + " · " + arriveLabel + " " + arriveTime + updated);
                boolean alarmActive = alarm.startsWith("Alarm aktif");
                views.setViewVisibility(R.id.widget_alarm_status,
                        alarmActive || passed ? View.VISIBLE : View.GONE);
                views.setTextViewText(R.id.widget_alarm_status,
                        alarmActive ? alarm : passed ? "Sudah lewat" : "");
                break;
            case WIDE: default:
                views.setTextViewText(R.id.widget_route, compactRouteLine(busNo, route));
                views.setTextViewText(R.id.widget_depart_label, passed ? "Sudah lewat" : departLabel);
                views.setTextViewText(R.id.widget_depart_time, departTime);
                views.setTextViewText(R.id.widget_arrive_label, arriveLabel + updated);
                views.setTextViewText(R.id.widget_arrive_time, arriveTime);
                views.setTextViewTextSize(R.id.widget_arrive_time,
                        TypedValue.COMPLEX_UNIT_DIP, arriveTime.length() >= 6 ? 22f : 26f);
                break;
        }
        return views;
    }

    /** " · ↻09:45" dari KEY_UPDATED_AT, kosong bila belum pernah update. */
    private static String updatedSuffix(SharedPreferences prefs) {
        long at = prefs.getLong(KEY_UPDATED_AT, 0L);
        if (at <= 0L) return "";
        java.util.Calendar c = java.util.Calendar.getInstance();
        c.setTimeInMillis(at);
        return String.format(java.util.Locale.US, " · ↻%02d:%02d",
                c.get(java.util.Calendar.HOUR_OF_DAY), c.get(java.util.Calendar.MINUTE));
    }

    private static Class<?> providerClass(Variant variant) {
        switch (variant) {
            case STRIP: return StripBusWidgetProvider.class;
            case MINI: return MiniBusWidgetProvider.class;
            case COMPACT: return CompactBusWidgetProvider.class;
            case SCHEDULE: return ScheduleBusWidgetProvider.class;
            case ALARM: return AlarmBusWidgetProvider.class;
            case TALL: return TallBusWidgetProvider.class;
            case WIDE: default: return NextBusWidgetProvider.class;
        }
    }

    // Kartu cuaca gaya iPhone weather yang simpel (v3.22, sejak v3.21): cuaca cukup diwakili
    // visual halus saja — gradasi lembut, rintik/keping kecil, pita tipis —
    // tanpa label nama cuaca, tanpa suhu, dan awan tidak mendominasi,
    // agar teks bus terbaca jelas dan tidak bertumpuk. Digambar
    // deterministik agar tidak berkedip tiap refresh per menit.
    private static Bitmap drawWeatherCard(Context context, Variant variant) {
        int w = variant == Variant.STRIP ? 640 : variant == Variant.MINI ? 320
                : variant == Variant.COMPACT ? 320 : variant == Variant.TALL ? 280 : 546;
        int h = variant == Variant.STRIP || variant == Variant.MINI ? 112
                : variant == Variant.SCHEDULE ? 250 : variant == Variant.COMPACT ? 320
                : variant == Variant.TALL ? 420 : 256;
        WidgetWeather.Snapshot snap = WidgetWeather.snapshot(context);
        Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bitmap);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float radius = Math.min(w, h) * 0.14f;
        RectF bounds = new RectF(1f, 1f, w - 1f, h - 1f);
        Path clip = new Path();
        clip.addRoundRect(bounds, radius, radius, Path.Direction.CW);
        c.clipPath(clip);

        int[] sky = skyColors(snap);
        p.setShader(new LinearGradient(0, 0, 0, h, sky[0], sky[1],
                android.graphics.Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);
        p.setShader(null);

        Random rnd = new Random(1000L * variant.ordinal() + snap.state.ordinal() * 17L
                + (snap.isDay ? 1 : 0));
        float unit = Math.min(w, h) / 112f;
        switch (snap.state) {
            case CLEAR:
                if (snap.isDay) drawSun(c, p, w, h, unit);
                else drawMoonAndStars(c, p, w, h, unit, rnd);
                break;
            case CLOUDY:
                drawClouds(c, p, w, h, unit, rnd, snap.isDay ? 40 : 32, 2);
                drawReferenceCloud(c, p, w, h, unit, snap.isDay ? 150 : 110);
                break;
            case FOG:
                drawClouds(c, p, w, h, unit, rnd, 34, 2);
                drawFogBands(c, p, w, h, unit);
                break;
            case RAIN:
                drawRain(c, p, w, h, unit, rnd);
                drawReferenceCloud(c, p, w, h, unit, snap.isDay ? 205 : 150);
                break;
            case SNOW:
                drawClouds(c, p, w, h, unit, rnd, 40, 2);
                drawSnow(c, p, w, h, unit, rnd);
                break;
            case THUNDER:
                drawRain(c, p, w, h, unit, rnd);
                drawReferenceCloud(c, p, w, h, unit, 170);
                drawLightning(c, p, w, h, unit);
                break;
        }

        // Lapisan navy tipis + penggelapan bawah: teks tetap terbaca di
        // langit cerah/salju sekalipun, warna cuaca tetap terlihat.
        p.setColor(Color.argb(overlayAlpha(snap), 10, 18, 30));
        c.drawRect(0, 0, w, h, p);
        p.setShader(new LinearGradient(0, h * 0.45f, 0, h,
                Color.TRANSPARENT, Color.argb(96, 8, 14, 24),
                android.graphics.Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);
        p.setShader(null);


        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.5f);
        p.setColor(Color.argb(60, 255, 255, 255));
        c.drawRoundRect(bounds, radius, radius, p);
        p.setStyle(Paint.Style.FILL);
        return bitmap;
    }

    private static int[] skyColors(WidgetWeather.Snapshot snap) {
        // Gradasi halus khas iOS weather, diredupkan agar teks bus dominan.
        switch (snap.state) {
            case CLOUDY:
                return snap.isDay ? new int[]{Color.rgb(84, 106, 132), Color.rgb(128, 150, 172)}
                        : new int[]{Color.rgb(24, 34, 50), Color.rgb(46, 60, 80)};
            case FOG:
                return snap.isDay ? new int[]{Color.rgb(96, 110, 124), Color.rgb(140, 154, 166)}
                        : new int[]{Color.rgb(34, 44, 58), Color.rgb(68, 82, 96)};
            case RAIN:
                // Biru hujan seperti widget cuaca referensi pengguna:
                // gradasi biru medium terang, bukan navy gelap.
                return snap.isDay ? new int[]{Color.rgb(70, 108, 148), Color.rgb(122, 156, 188)}
                        : new int[]{Color.rgb(14, 24, 40), Color.rgb(36, 54, 76)};
            case SNOW:
                return snap.isDay ? new int[]{Color.rgb(92, 120, 150), Color.rgb(148, 174, 198)}
                        : new int[]{Color.rgb(30, 46, 68), Color.rgb(74, 98, 128)};
            case THUNDER:
                return new int[]{Color.rgb(26, 32, 54), Color.rgb(56, 60, 88)};
            case CLEAR: default:
                return snap.isDay ? new int[]{Color.rgb(36, 102, 168), Color.rgb(96, 164, 214)}
                        : new int[]{Color.rgb(8, 18, 40), Color.rgb(28, 48, 82)};
        }
    }

    private static int overlayAlpha(WidgetWeather.Snapshot snap) {
        // Hujan/cerah siang dibiarkan biru terang seperti widget cuaca
        // referensi; salju tetap lebih diredupkan agar teks terbaca.
        switch (snap.state) {
            case SNOW: return 108;
            case RAIN: return snap.isDay ? 34 : 52;
            case CLEAR: return snap.isDay ? 30 : 62;
            case CLOUDY: return snap.isDay ? 46 : 62;
            case FOG: return 58;
            case THUNDER: default: return 70;
        }
    }

    private static void drawReferenceCloud(Canvas c, Paint p, int w, int h,
                                           float unit, int alpha) {
        // Satu awan kecil elegan di kanan atas seperti ikon widget cuaca
        // referensi, tidak mendominasi dan tanpa label/suhu.
        float cx = w - 34f * unit, cy = 30f * unit, r = 10f * unit;
        p.setColor(Color.argb(alpha, 248, 251, 255));
        c.drawCircle(cx - r * 0.95f, cy + r * 0.18f, r * 0.72f, p);
        c.drawCircle(cx - r * 0.15f, cy - r * 0.28f, r * 0.95f, p);
        c.drawCircle(cx + r * 0.78f, cy + r * 0.12f, r * 0.78f, p);
        c.drawRoundRect(new RectF(cx - r * 1.65f, cy + r * 0.05f,
                cx + r * 1.55f, cy + r * 0.78f), r * 0.36f, r * 0.36f, p);
    }

    private static void drawSun(Canvas c, Paint p, int w, int h, float unit) {
        // Matahari kecil di pojok, tanpa sinar, cukup penanda cerah.
        float cx = w - 30f * unit, cy = 28f * unit, r = 11f * unit;
        p.setColor(Color.argb(42, 255, 214, 90));
        c.drawCircle(cx, cy, r * 1.9f, p);
        p.setColor(Color.argb(190, 255, 220, 110));
        c.drawCircle(cx, cy, r, p);
    }

    private static void drawMoonAndStars(Canvas c, Paint p, int w, int h, float unit, Random rnd) {
        // Bintang halus dan bulan sabit kecil.
        p.setColor(Color.argb(120, 255, 255, 255));
        for (int i = 0; i < 18; i++) {
            float x = rnd.nextFloat() * w, y = rnd.nextFloat() * h * 0.75f;
            c.drawCircle(x, y, (0.6f + rnd.nextFloat() * 0.9f) * unit, p);
        }
        float cx = w - 30f * unit, cy = 28f * unit, r = 10f * unit;
        p.setColor(Color.argb(36, 253, 246, 216));
        c.drawCircle(cx, cy, r * 1.8f, p);
        p.setColor(Color.argb(210, 253, 246, 216));
        c.drawCircle(cx, cy, r, p);
        p.setColor(Color.rgb(16, 30, 56));
        c.drawCircle(cx + r * 0.45f, cy - r * 0.3f, r * 0.85f, p);
    }

    private static void drawClouds(Canvas c, Paint p, int w, int h, float unit,
                                   Random rnd, int alpha, int count) {
        // Awan tipis memipih di tepi atas saja, tidak mendominasi kartu.
        for (int i = 0; i < count; i++) {
            float cx = (0.12f + 0.76f * rnd.nextFloat()) * w;
            float cy = (0.02f + 0.10f * rnd.nextFloat()) * h;
            float r = (9f + rnd.nextFloat() * 10f) * unit;
            p.setColor(Color.argb(alpha, 255, 255, 255));
            c.drawOval(new RectF(cx - r * 1.9f, cy - r * 0.55f,
                    cx + r * 1.9f, cy + r * 0.55f), p);
            c.drawOval(new RectF(cx - r * 1.1f, cy - r * 0.85f,
                    cx + r * 1.1f, cy + r * 0.35f), p);
        }
    }

    private static void drawRain(Canvas c, Paint p, int w, int h, float unit, Random rnd) {
        // Rintik kecil halus seperti widget cuaca referensi: garis
        // tipis miring sedikit, tersebar merata, tanpa percikan di dasar.
        p.setStrokeCap(Paint.Cap.ROUND);
        int drops = Math.max(34, (w * h) / 2600);
        for (int i = 0; i < drops; i++) {
            float x = rnd.nextFloat() * (w + 16f * unit);
            float y = rnd.nextFloat() * h;
            float len = (6f + rnd.nextFloat() * 7f) * unit;
            p.setStrokeWidth((0.55f + rnd.nextFloat() * 0.45f) * unit);
            p.setColor(Color.argb(38 + rnd.nextInt(72), 225, 240, 255));
            c.drawLine(x, y, x - len * 0.18f, y + len, p);
        }
    }

    private static void drawSnow(Canvas c, Paint p, int w, int h, float unit, Random rnd) {
        // Keping kecil saja, tanpa tumpukan salju di dasar.
        for (int i = 0; i < 36; i++) {
            float x = rnd.nextFloat() * w, y = rnd.nextFloat() * h;
            float r = (0.7f + rnd.nextFloat() * 1.3f) * unit;
            p.setColor(Color.argb(70 + rnd.nextInt(85), 255, 255, 255));
            c.drawCircle(x, y, r, p);
        }
    }

    private static void drawFogBands(Canvas c, Paint p, int w, int h, float unit) {
        // Tiga pita tipis dan sangat transparan.
        for (int i = 0; i < 3; i++) {
            float y = h * (0.34f + i * 0.2f);
            float bandH = 7f * unit;
            p.setShader(new LinearGradient(0, y, 0, y + bandH,
                    Color.TRANSPARENT, Color.argb(46, 235, 242, 248),
                    android.graphics.Shader.TileMode.CLAMP));
            c.drawRect(0, y, w, y + bandH, p);
        }
        p.setShader(null);
    }

    private static void drawLightning(Canvas c, Paint p, int w, int h, float unit) {
        // Kilat kecil di pojok atas, tanpa pendaran besar.
        float x = w * 0.86f, y = h * 0.08f, s = 15f * unit;
        Path bolt = new Path();
        bolt.moveTo(x, y);
        bolt.lineTo(x - s * 0.55f, y + s * 1.15f);
        bolt.lineTo(x - s * 0.08f, y + s * 1.15f);
        bolt.lineTo(x - s * 0.42f, y + s * 2.2f);
        bolt.lineTo(x + s * 0.5f, y + s * 0.85f);
        bolt.lineTo(x + s * 0.05f, y + s * 0.85f);
        bolt.lineTo(x + s * 0.42f, y);
        bolt.close();
        p.setColor(Color.argb(185, 255, 224, 96));
        c.drawPath(bolt, p);
    }

    // Rute widget selalu dipadatkan dan tidak pernah mengandalkan wrap
    // launcher. Khusus 2x2 dan 2x3, nomor bus besar berdiri sendiri di baris atas
    // sebaris refresh/alarm, lalu rute tanpa nomor dobel tampil di bawahnya,
    // misalnya "511번" / "대소 → 성본" / "→ 무극". Varian kecil cukup
    // nomor bus, asal, dan Seongbon.
    private static String[] routeParts(String busNo, String route) {
        String clean = route == null ? "" : route.trim();
        String shortBusNo = busNo == null ? "" : busNo.trim()
                .replace("시외버스", "시외").replace("시내버스", "시내");
        String prefix = shortBusNo.isEmpty() ? "" : shortBusNo + " · ";
        if (clean.isEmpty()) return new String[]{prefix, "Bus berikutnya", "", "0"};
        if (!clean.contains("→")) return new String[]{prefix, clean, "", "0"};

        String[] sides = clean.split("→", 2);
        // Asal dipadatkan juga: "(급행) 감곡/무극" menjadi "감곡",
        // "서울남부/출발지" menjadi "서울남부", agar rute utuh.
        String origin = sides[0].replaceAll("\\([^)]*\\)", "").trim();
        origin = origin.split("[/·]")[0].trim().replace("무극터미널", "무극");
        String rest = sides.length > 1 ? sides[1] : "";
        // Tujuan akhir adalah token terakhir sesudah semua panah/pemisah,
        // termasuk pola stops seperti "성본·도청2리 → 무극".
        String[] tokens = rest.replaceAll("\\([^)]*\\)", "").split("[→·,]");
        String last = "";
        boolean hasSeongbon = false;
        for (String token : tokens) {
            String stop = token.replace("경유", "")
                    .replace("공휴일운행안함", "공휴일 없음").trim();
            if (stop.isEmpty()) continue;
            if ("성본".equals(stop)) hasSeongbon = true;
            last = stop;
        }
        return new String[]{prefix, origin, last, hasSeongbon ? "1" : "0"};
    }

    private static String compactBusNo(String busNo) {
        String clean = busNo == null ? "" : busNo.trim()
                .replace("시외버스", "시외").replace("시내버스", "시내");
        return clean.isEmpty() ? "Bus" : clean;
    }

    private static float compactBusNoTextSize(String busNo, boolean tall) {
        // 2x2: 511번 23sp, empat digit 3001번 19sp. 2x3 lebih sempit
        // relatif terhadap tombolnya: 22sp, empat digit 17.5sp, agar
        // nomor utuh tidak kepotong jadi "50…" di lebar dua sel.
        if (tall) return busNo.length() >= 5 ? 17.5f : 22f;
        return busNo.length() >= 5 ? 19f : 23f;
    }

    // Jam utama sadar-panjang (v3.22): mode tiba halte acuan menambah "±"
    // menjadi 6 karakter (mis. ±09:42) yang pada 44sp melebihi lebar isi
    // dua sel (~132dp) sehingga digit terakhir terpotong (tampil ±09:4).
    // Ukuran diturunkan per varian dan memakai DIP agar skala font
    // perangkat tidak membesarkannya lagi melewati kartu.
    private static float primaryTimeTextSize(Variant variant, String time) {
        boolean longTime = time != null && time.length() >= 6;
        switch (variant) {
            case TALL: return longTime ? 35f : 44f;
            case MINI: return longTime ? 19f : 24f;
            case COMPACT: default: return longTime ? 27f : 32f;
        }
    }

    private static String compactRouteOnly(String route, boolean tall) {
        String[] part = routeParts("", route);
        boolean viaSeongbon = "1".equals(part[3])
                && !"성본".equals(part[1]) && !"성본".equals(part[2]);
        String first = viaSeongbon ? part[1] + " → 성본" : part[1];
        if (!part[2].isEmpty() && !part[2].equals(part[1])) {
            // 2x3 cukup tinggi: rute satu baris, tidak patah bertumpuk.
            return tall ? first + " → " + part[2] : first + "\n→ " + part[2];
        }
        return first;
    }

    private static String compactRouteLine(String busNo, String route) {
        String[] part = routeParts(busNo, route);
        String first = part[0] + part[1];
        boolean viaSeongbon = "1".equals(part[3])
                && !"성본".equals(part[1]) && !"성본".equals(part[2]);
        if (viaSeongbon && !part[2].isEmpty() && !part[2].equals(part[1])) {
            return first + "\n성본 → " + part[2];
        }
        if (!part[2].isEmpty() && !part[2].equals(part[1])) {
            return first + "\n→ " + part[2];
        }
        return first;
    }

    static String shortRouteLine(String busNo, String route, boolean includeFinal) {
        String[] part = routeParts(busNo, route);
        StringBuilder out = new StringBuilder(part[0]).append(part[1]);
        boolean viaSeongbon = "1".equals(part[3])
                && !"성본".equals(part[1]) && !"성본".equals(part[2]);
        if (viaSeongbon) out.append(" → 성본");
        if (includeFinal && !part[2].isEmpty() && !part[2].equals(part[1])) {
            out.append(" → ").append(part[2]);
        }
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
                views.setTextViewTextSize(R.id.widget_mini_primary_time,
                        TypedValue.COMPLEX_UNIT_DIP, 24f);
                views.setTextViewText(R.id.widget_mini_secondary, "Tiba acuan ±--:--");
                break;
            case COMPACT:
            case TALL:
                views.setTextViewText(R.id.widget_compact_bus_no, "Bus");
                views.setTextViewTextSize(R.id.widget_compact_bus_no,
                        TypedValue.COMPLEX_UNIT_SP, 23f);
                views.setTextViewText(R.id.widget_compact_route, "Buka aplikasi");
                views.setTextViewText(R.id.widget_compact_primary_label, "Berangkat asal");
                views.setTextViewText(R.id.widget_compact_primary_time, "--:--");
                views.setTextViewTextSize(R.id.widget_compact_primary_time,
                        TypedValue.COMPLEX_UNIT_DIP, variant == Variant.TALL ? 44f : 32f);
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
