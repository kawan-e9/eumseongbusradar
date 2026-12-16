package id.eumseong.busradar;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Penerima tick alarm per menit, boot, ganti jam/zona waktu, dan update APK.
 * Setiap kejadian menghitung ulang data widget secara native lalu menjadwalkan
 * tick berikutnya, jadi widget tidak bergantung pada aplikasi yang dibuka.
 */
public class WidgetUpdateReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        WidgetDataRefresher.refresh(context);
        WidgetRefreshScheduler.schedule(context);
    }
}
