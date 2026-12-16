package id.eumseong.busradar;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

/**
 * Bus berikutnya di layar kunci (v3.26).
 *
 * Kit layar kunci vivo hanya menampilkan kit bawaan vivo/sistem; widget
 * pihak ketiga (AppWidget kategori keyguard) tidak muncul di daftar
 * "Tambah kit" vivo, dan Android sendiri menghapus widget layar kunci
 * sejak 5.0. Jalur paling andal yang benar-benar tampil di layar kunci
 * adalah notifikasi persisten: ongoing, senyap, tampil penuh di layar
 * kunci (VISIBILITY_PUBLIC), diperbarui tiap menit oleh rantai refresh
 * widget yang sama, dengan hitung mundur chronometer bawaan sistem.
 * Pengguna bisa mematikannya dari tombol "Matikan" di notifikasi atau
 * dialog penjelasan sekali tampil di aplikasi.
 */
final class LockScreenNotifier {
    static final String KEY_ENABLED = "lockScreenNotif";
    static final String ACTION_OFF = "id.eumseong.busradar.LOCKSCREEN_OFF";
    private static final String CHANNEL = "bus_lockscreen";
    private static final int NOTIF_ID = 7105;

    private LockScreenNotifier() {}

    /** Default menyala: pengguna memang memintanya; bisa dimatikan kapan saja. */
    static boolean enabled(Context context) {
        return context.getSharedPreferences(BusWidgetProviderBase.PREFS, Context.MODE_PRIVATE)
                .getBoolean(KEY_ENABLED, true);
    }

    static void setEnabled(Context context, boolean on) {
        context.getSharedPreferences(BusWidgetProviderBase.PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_ENABLED, on).apply();
        if (on) {
            WidgetRefreshScheduler.schedule(context);
            WidgetDataRefresher.refresh(context);
        } else {
            NotificationManager nm = (NotificationManager)
                    context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) nm.cancel(NOTIF_ID);
            WidgetRefreshScheduler.schedule(context);
        }
    }

    /** Gambar ulang notifikasi dari data widget terakhir; aman dipanggil sering. */
    static void update(Context context) {
        try {
            Context app = context.getApplicationContext();
            NotificationManager nm = (NotificationManager)
                    app.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            if (!enabled(app)) {
                nm.cancel(NOTIF_ID);
                return;
            }
            SharedPreferences prefs = app.getSharedPreferences(
                    BusWidgetProviderBase.PREFS, Context.MODE_PRIVATE);
            if (!prefs.getBoolean(BusWidgetProviderBase.KEY_HAS_DATA, false)) return;

            if (Build.VERSION.SDK_INT >= 26 && nm.getNotificationChannel(CHANNEL) == null) {
                NotificationChannel ch = new NotificationChannel(CHANNEL,
                        "Bus di layar kunci", NotificationManager.IMPORTANCE_LOW);
                ch.setDescription("Bus berikutnya tampil persisten di layar kunci");
                ch.setShowBadge(false);
                ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
                nm.createNotificationChannel(ch);
            }

            boolean empty = prefs.getBoolean(BusWidgetProviderBase.KEY_EMPTY, false);
            String busNo = prefs.getString(BusWidgetProviderBase.KEY_BUS_NO, "");
            String route = prefs.getString(BusWidgetProviderBase.KEY_ROUTE, "");
            String departLabel = prefs.getString(BusWidgetProviderBase.KEY_DEPART_LABEL, "Berangkat asal");
            String departTime = prefs.getString(BusWidgetProviderBase.KEY_DEPART_TIME, "--:--");
            String arriveLabel = prefs.getString(BusWidgetProviderBase.KEY_ARRIVE_LABEL, "Tiba acuan");
            String arriveTime = prefs.getString(BusWidgetProviderBase.KEY_ARRIVE_TIME, "±--:--");
            long countdownAt = prefs.getLong(BusWidgetProviderBase.KEY_COUNTDOWN_AT, 0L);
            long remainMin = countdownAt > 0
                    ? Math.round((countdownAt - System.currentTimeMillis()) / 60000.0) : -1;

            String title;
            String text;
            if (empty) {
                title = "Tidak ada bus tersisa hari ini";
                text = "Bus koridor Daeso–Seongbon–Mugeuk sudah habis untuk hari ini.";
            } else {
                title = (busNo == null || busNo.isEmpty() ? "Bus berikutnya" : busNo)
                        + " · " + departLabel + " " + departTime;
                text = route + "\n" + arriveLabel + " " + arriveTime
                        + (remainMin >= 0 ? " · " + remainMin + " menit lagi" : "");
            }

            Intent open = new Intent(app, MainActivity.class);
            open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent openPi = PendingIntent.getActivity(app, 7106, open,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            Intent off = new Intent(app, WidgetUpdateReceiver.class);
            off.setAction(ACTION_OFF);
            PendingIntent offPi = PendingIntent.getBroadcast(app, 7107, off,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            Notification.Builder nb = Build.VERSION.SDK_INT >= 26
                    ? new Notification.Builder(app, CHANNEL)
                    : new Notification.Builder(app);
            nb.setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(title)
                    .setContentText(text.replace('\n', ' '))
                    .setStyle(new Notification.BigTextStyle().bigText(text))
                    .setContentIntent(openPi)
                    .setOngoing(true)
                    .setOnlyAlertOnce(true)
                    .setShowWhen(false)
                    .setVisibility(Notification.VISIBILITY_PUBLIC)
                    .setCategory(Notification.CATEGORY_STATUS)
                    .addAction(new Notification.Action.Builder(null, "Matikan", offPi).build());
            if (!empty && countdownAt > System.currentTimeMillis()) {
                // Hitung mundur hidup bawaan sistem di layar kunci.
                nb.setWhen(countdownAt)
                        .setShowWhen(true)
                        .setUsesChronometer(true);
                if (Build.VERSION.SDK_INT >= 24) nb.setChronometerCountDown(true);
            }
            nm.notify(NOTIF_ID, nb.build());
        } catch (Exception ignored) {
            // Notifikasi gagal tidak boleh mengganggu refresh widget.
        }
    }
}
