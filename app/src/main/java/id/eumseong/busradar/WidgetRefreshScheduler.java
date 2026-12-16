package id.eumseong.busradar;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.Calendar;

/**
 * Alarm refresh widget tiap pergantian menit.
 *
 * updatePeriodMillis widget dibatasi Android minimum 30 menit dan gampang
 * ditunda hemat baterai, jadi tidak cukup untuk jam bus. Alarm ini hemat:
 * satu bangun singkat per menit hanya bila ada widget terpasang, memakai
 * alarm exact hanya bila sistem sudah mengizinkannya (tanpa meminta izin
 * khusus), selain itu alarm inexact yang boleh jalan saat Doze.
 */
final class WidgetRefreshScheduler {
    static final String ACTION_TICK = "id.eumseong.busradar.WIDGET_TICK";
    private static final int REQUEST_CODE = 7101;

    private WidgetRefreshScheduler() {}

    static boolean hasWidgets(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        Class<?>[] providers = {
                StripBusWidgetProvider.class, MiniBusWidgetProvider.class,
                CompactBusWidgetProvider.class, NextBusWidgetProvider.class,
                ScheduleBusWidgetProvider.class, AlarmBusWidgetProvider.class,
                TallBusWidgetProvider.class
        };
        for (Class<?> provider : providers) {
            if (manager.getAppWidgetIds(new ComponentName(context, provider)).length > 0) {
                return true;
            }
        }
        return false;
    }

    private static PendingIntent tickIntent(Context context) {
        Intent intent = new Intent(context, WidgetUpdateReceiver.class);
        intent.setAction(ACTION_TICK);
        return PendingIntent.getBroadcast(context, REQUEST_CODE, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /** Jadwalkan tick berikutnya; batalkan bila tidak ada widget terpasang. */
    static void schedule(Context context) {
        Context app = context.getApplicationContext();
        AlarmManager alarms = (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
        if (alarms == null) return;
        PendingIntent pending = tickIntent(app);
        if (!hasWidgets(app)) {
            alarms.cancel(pending);
            return;
        }
        Calendar next = Calendar.getInstance();
        next.set(Calendar.SECOND, 2);
        next.set(Calendar.MILLISECOND, 0);
        next.add(Calendar.MINUTE, 1);
        long triggerAt = next.getTimeInMillis();
        try {
            if (Build.VERSION.SDK_INT >= 31 && alarms.canScheduleExactAlarms()) {
                alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending);
            } else {
                alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending);
            }
        } catch (SecurityException ignored) {
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending);
        }
    }

    static void cancel(Context context) {
        Context app = context.getApplicationContext();
        AlarmManager alarms = (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
        if (alarms != null) alarms.cancel(tickIntent(app));
    }
}
