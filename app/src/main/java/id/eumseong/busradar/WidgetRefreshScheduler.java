package id.eumseong.busradar;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.app.job.JobInfo;
import android.app.job.JobScheduler;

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
    private static final int HEARTBEAT_REQUEST_CODE = 7102;
    private static final int JOB_ID = 7103;

    private WidgetRefreshScheduler() {}

    static boolean hasWidgets(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        Class<?>[] providers = {
                StripBusWidgetProvider.class, MiniBusWidgetProvider.class,
                CompactBusWidgetProvider.class, NextBusWidgetProvider.class,
                ScheduleBusWidgetProvider.class, AlarmBusWidgetProvider.class,
                TallBusWidgetProvider.class, LockScreenBusWidgetProvider.class
        };
        for (Class<?> provider : providers) {
            if (manager.getAppWidgetIds(new ComponentName(context, provider)).length > 0) {
                return true;
            }
        }
        return false;
    }

    /** Rantai refresh juga hidup untuk notifikasi layar kunci (v3.26),
     *  walau tidak ada widget terpasang. */
    static boolean needsRefresh(Context context) {
        return hasWidgets(context) || LockScreenNotifier.enabled(context);
    }

    private static PendingIntent tickIntent(Context context) {
        Intent intent = new Intent(context, WidgetUpdateReceiver.class);
        intent.setAction(ACTION_TICK);
        return PendingIntent.getBroadcast(context, REQUEST_CODE, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static PendingIntent heartbeatIntent(Context context) {
        Intent intent = new Intent(context, WidgetUpdateReceiver.class);
        intent.setAction(ACTION_TICK);
        return PendingIntent.getBroadcast(context, HEARTBEAT_REQUEST_CODE, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /**
     * Lapis cadangan v3.23. Rantai alarm satu-kali per menit bisa mati
     * senyap di vivo (alarm inexact ditunda hemat baterai/Doze, proses
     * dibunuh, tick tidak pernah datang) dan tidak ada yang menghidupkannya
     * lagi sampai aplikasi dibuka — persis bug yang dilaporkan pengguna.
     * Dua lapis ini tidak bergantung pada rantai itu:
     * 1) alarm berulang inexact 15 menit (heartbeat penghidup rantai),
     * 2) JobScheduler periodik persisten 15 menit (hidup sesudah boot).
     */
    static void scheduleBackups(Context context) {
        Context app = context.getApplicationContext();
        AlarmManager alarms = (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
        JobScheduler jobs = (JobScheduler) app.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        if (!needsRefresh(app)) {
            if (alarms != null) alarms.cancel(heartbeatIntent(app));
            if (jobs != null) jobs.cancel(JOB_ID);
            return;
        }
        if (alarms != null) {
            alarms.setInexactRepeating(AlarmManager.RTC_WAKEUP,
                    System.currentTimeMillis() + 15 * 60_000L,
                    AlarmManager.INTERVAL_FIFTEEN_MINUTES, heartbeatIntent(app));
        }
        if (jobs != null && jobs.getPendingJob(JOB_ID) == null) {
            jobs.schedule(new JobInfo.Builder(JOB_ID,
                    new ComponentName(app, WidgetRefreshJobService.class))
                    .setPeriodic(15 * 60_000L)
                    .setPersisted(true)
                    .build());
        }
    }

    /** Jadwalkan tick berikutnya; batalkan bila tidak ada widget terpasang. */
    static void schedule(Context context) {
        Context app = context.getApplicationContext();
        AlarmManager alarms = (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
        if (alarms == null) return;
        PendingIntent pending = tickIntent(app);
        if (!needsRefresh(app)) {
            alarms.cancel(pending);
            scheduleBackups(app);
            return;
        }
        scheduleBackups(app);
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
        if (alarms != null) {
            alarms.cancel(tickIntent(app));
            alarms.cancel(heartbeatIntent(app));
        }
        JobScheduler jobs = (JobScheduler) app.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        if (jobs != null) jobs.cancel(JOB_ID);
    }

    /** true bila alarm exact diizinkan (atau Android lama yang tidak perlu izin). */
    static boolean exactAlarmAllowed(Context context) {
        if (Build.VERSION.SDK_INT < 31) return true;
        AlarmManager alarms = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        return alarms != null && alarms.canScheduleExactAlarms();
    }
}
