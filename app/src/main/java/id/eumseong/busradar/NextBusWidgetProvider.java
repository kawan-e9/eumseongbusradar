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
 * Widget layar utama "Bus Berikutnya".
 *
 * Data diteruskan aplikasi (jembatan AndroidBridge.updateWidget) ke
 * SharedPreferences setiap bus berikutnya/alarm berubah dan aplikasi
 * dibuka. Hitung mundur memakai Chronometer countdown RemoteViews,
 * jadi berjalan tanpa membuka aplikasi. Widget tidak mengambil jadwal
 * sendiri: setelah bus lewat, widget meminta membuka aplikasi agar
 * bus berikutnya dimuat ulang (pembaruan berkala Android minimal
 * 30 menit dan tidak dijamin tepat waktu).
 */
public class NextBusWidgetProvider extends AppWidgetProvider {
    static final String PREFS = "bus_widget";
    static final String KEY_HAS_DATA = "hasData";
    static final String KEY_ROUTE = "route";
    static final String KEY_BUS_NO = "busNo";
    static final String KEY_TIME = "timeText";
    static final String KEY_DEPART_AT = "departAtMillis";
    static final String KEY_ALARM = "alarmText";

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] appWidgetIds) {
        for (int id : appWidgetIds) {
            manager.updateAppWidget(id, buildViews(context));
        }
    }

    /** Dipanggil jembatan native setelah data bus berikutnya disimpan. */
    static void updateAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(
                new ComponentName(context, NextBusWidgetProvider.class));
        for (int id : ids) {
            manager.updateAppWidget(id, buildViews(context));
        }
    }

    private static RemoteViews buildViews(Context context) {
        RemoteViews views = new RemoteViews(context.getPackageName(),
                R.layout.widget_next_bus);

        Intent open = new Intent(context, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pending = PendingIntent.getActivity(context, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_root, pending);

        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        boolean hasData = prefs.getBoolean(KEY_HAS_DATA, false);
        if (!hasData) {
            views.setTextViewText(R.id.widget_route, "Buka Eumseong Bus Radar");
            views.setTextViewText(R.id.widget_time, "--:--");
            views.setViewVisibility(R.id.widget_countdown, View.GONE);
            views.setTextViewText(R.id.widget_alarm, "");
            views.setTextViewText(R.id.widget_hint,
                    "Ketuk untuk membuka aplikasi dan memuat jadwal bus berikutnya.");
            return views;
        }

        String route = prefs.getString(KEY_ROUTE, "");
        String busNo = prefs.getString(KEY_BUS_NO, "");
        String time = prefs.getString(KEY_TIME, "--:--");
        String alarm = prefs.getString(KEY_ALARM, "");
        long departAt = prefs.getLong(KEY_DEPART_AT, 0L);
        long remain = departAt - System.currentTimeMillis();

        views.setTextViewText(R.id.widget_route,
                (busNo == null || busNo.isEmpty()) ? route : busNo + " · " + route);
        views.setTextViewText(R.id.widget_time, time);
        views.setTextViewText(R.id.widget_alarm, alarm == null ? "" : alarm);

        if (departAt > 0 && remain > 0) {
            views.setViewVisibility(R.id.widget_countdown, View.VISIBLE);
            views.setChronometerCountDown(R.id.widget_countdown, true);
            views.setChronometer(R.id.widget_countdown,
                    SystemClock.elapsedRealtime() + remain, null, true);
            views.setTextViewText(R.id.widget_hint, "Ketuk untuk membuka aplikasi.");
        } else {
            views.setViewVisibility(R.id.widget_countdown, View.GONE);
            views.setTextViewText(R.id.widget_hint,
                    "Sudah lewat / habis hari ini. Ketuk untuk membuka aplikasi dan memuat bus berikutnya.");
        }
        return views;
    }
}
