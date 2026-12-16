package id.eumseong.busradar;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Penerima tick alarm per menit, boot, ganti jam/zona waktu, dan update APK.
 * Tick berikutnya dijadwalkan DULU sebelum refresh (v3.23): rantai alarm
 * satu-kali tidak boleh mati hanya karena refresh gagal/lambat, karena
 * tidak ada yang menghidupkannya lagi sampai aplikasi dibuka.
 */
public class WidgetUpdateReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (LockScreenNotifier.ACTION_OFF.equals(intent.getAction())) {
            LockScreenNotifier.setEnabled(context, false);
            return;
        }
        WidgetRefreshScheduler.schedule(context);
        WidgetDataRefresher.refresh(context);
    }
}
