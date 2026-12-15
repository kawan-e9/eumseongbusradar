package id.eumseong.busradar;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.view.View;
import android.widget.RemoteViews;

/**
 * Basis bersama semua varian widget Eumseong Bus Radar.
 * Data diteruskan aplikasi lewat AndroidBridge.updateWidgetData ke
 * SharedPreferences. Widget tidak mengambil jadwal sendiri; setelah
 * bus lewat, widget meminta membuka aplikasi agar bus berikutnya
 * dimuat (pembaruan berkala Android minimal 30 menit).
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

    enum Variant { COMPACT, WIDE, SCHEDULE, ALARM }

    protected abstract Variant variant();

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] appWidgetIds) {
        for (int id : appWidgetIds) {
            manager.updateAppWidget(id, buildViews(context, variant()));
        }
    }

    static void updateAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        updateVariant(context, manager, CompactBusWidgetProvider.class, Variant.COMPACT);
        updateVariant(context, manager, NextBusWidgetProvider.class, Variant.WIDE);
        updateVariant(context, manager, ScheduleBusWidgetProvider.class, Variant.SCHEDULE);
        updateVariant(context, manager, AlarmBusWidgetProvider.class, Variant.ALARM);
    }

    private static void updateVariant(Context context, AppWidgetManager manager,
                                      Class<?> providerClass, Variant variant) {
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, providerClass));
        for (int id : ids) {
            manager.updateAppWidget(id, buildViews(context, variant));
        }
    }

    private static int layoutFor(Variant variant) {
        switch (variant) {
            case COMPACT: return R.layout.widget_bus_compact;
            case SCHEDULE: return R.layout.widget_bus_schedule;
            case ALARM: return R.layout.widget_bus_alarm;
            case WIDE:
            default: return R.layout.widget_next_bus;
        }
    }

    private static RemoteViews buildViews(Context context, Variant variant) {
        RemoteViews views = new RemoteViews(context.getPackageName(), layoutFor(variant));
        Intent open = new Intent(context, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pending = PendingIntent.getActivity(context, variant.ordinal(), open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_root, pending);

        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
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
        if (!arriveTime.startsWith("±") && !"--:--".equals(arriveTime)) {
            arriveTime = "±" + arriveTime;
        }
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
        String hint = empty
                ? "Jadwal hari ini habis. Ketuk untuk membuka aplikasi."
                : passed
                ? "Sudah lewat. Ketuk untuk membuka aplikasi dan memuat bus berikutnya."
                : "Ketuk untuk membuka aplikasi.";

        switch (variant) {
            case COMPACT:
                views.setTextViewText(R.id.widget_compact_route, routeLine);
                views.setTextViewText(R.id.widget_compact_primary_label, primaryLabel);
                views.setTextViewText(R.id.widget_compact_primary_time, primaryTime);
                views.setTextViewText(R.id.widget_compact_secondary,
                        secondaryLabel + " " + secondaryTime);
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
            case WIDE:
            default:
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

    private static void bindScheduleRows(RemoteViews views, SharedPreferences prefs) {
        String upcoming = text(prefs, KEY_UPCOMING, "");
        String[] rows = upcoming.isEmpty() ? new String[0] : upcoming.split("\n");
        int[] ids = {
                R.id.widget_schedule_row_1,
                R.id.widget_schedule_row_2,
                R.id.widget_schedule_row_3
        };
        for (int i = 0; i < ids.length; i++) {
            if (i < rows.length && !rows[i].trim().isEmpty()) {
                views.setViewVisibility(ids[i], View.VISIBLE);
                views.setTextViewText(ids[i], rows[i].trim());
            } else {
                views.setViewVisibility(ids[i], View.GONE);
            }
        }
    }

    private static void bindChronometer(RemoteViews views, int id, long remain, boolean hide) {
        if (!hide && remain > 0) {
            views.setViewVisibility(id, View.VISIBLE);
            views.setChronometerCountDown(id, true);
            views.setChronometer(id, SystemClock.elapsedRealtime() + remain, null, true);
        } else {
            views.setViewVisibility(id, View.GONE);
        }
    }

    private static void bindNoData(RemoteViews views, Variant variant) {
        String title = "Buka Eumseong Bus Radar";
        String hint = "Ketuk untuk membuka aplikasi dan memuat jadwal bus berikutnya.";
        switch (variant) {
            case COMPACT:
                views.setTextViewText(R.id.widget_compact_route, title);
                views.setTextViewText(R.id.widget_compact_primary_label, "Bus berikutnya");
                views.setTextViewText(R.id.widget_compact_primary_time, "--:--");
                views.setTextViewText(R.id.widget_compact_secondary, "Berangkat dan tiba akan tampil di sini");
                views.setTextViewText(R.id.widget_compact_countdown_label, "Hitung mundur");
                views.setViewVisibility(R.id.widget_compact_countdown, View.GONE);
                views.setTextViewText(R.id.widget_compact_alarm, "");
                views.setTextViewText(R.id.widget_compact_hint, hint);
                break;
            case SCHEDULE:
                views.setTextViewText(R.id.widget_schedule_route, title);
                views.setTextViewText(R.id.widget_schedule_row_1, "Tiga bus berikutnya akan tampil di sini");
                views.setViewVisibility(R.id.widget_schedule_row_1, View.VISIBLE);
                views.setViewVisibility(R.id.widget_schedule_row_2, View.GONE);
                views.setViewVisibility(R.id.widget_schedule_row_3, View.GONE);
                views.setTextViewText(R.id.widget_schedule_countdown_label, "Hitung mundur");
                views.setViewVisibility(R.id.widget_schedule_countdown, View.GONE);
                views.setTextViewText(R.id.widget_schedule_alarm, "");
                views.setTextViewText(R.id.widget_schedule_hint, hint);
                break;
            case ALARM:
                views.setTextViewText(R.id.widget_alarm_route, title);
                views.setTextViewText(R.id.widget_alarm_countdown_label, "Hitung mundur bus berikutnya");
                views.setViewVisibility(R.id.widget_alarm_countdown, View.GONE);
                views.setTextViewText(R.id.widget_alarm_primary, "Berangkat --:-- · Tiba ±--:--");
                views.setTextViewText(R.id.widget_alarm_status, "Alarm akan tampil di sini");
                views.setTextViewText(R.id.widget_alarm_hint, hint);
                break;
            case WIDE:
            default:
                views.setTextViewText(R.id.widget_route, title);
                views.setTextViewText(R.id.widget_depart_label, "Berangkat asal");
                views.setTextViewText(R.id.widget_depart_time, "--:--");
                views.setTextViewText(R.id.widget_arrive_label, "Tiba acuan");
                views.setTextViewText(R.id.widget_arrive_time, "±--:--");
                views.setTextViewText(R.id.widget_countdown_label, "Hitung mundur");
                views.setViewVisibility(R.id.widget_countdown, View.GONE);
                views.setTextViewText(R.id.widget_alarm, "");
                views.setTextViewText(R.id.widget_hint, hint);
                break;
        }
    }

    private static String text(SharedPreferences prefs, String key, String fallback) {
        String value = prefs.getString(key, fallback);
        return value == null ? fallback : value;
    }
}
