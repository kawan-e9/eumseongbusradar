package id.eumseong.busradar;

/**
 * Widget bus kategori keyguard + home_screen (v3.26), tampilan mini 2x1.
 * Di vivo kit layar kunci pihak ketiga umumnya tidak ditampilkan, jadi
 * jalur utamanya notifikasi persisten LockScreenNotifier; widget ini
 * disediakan agar muncul bila launcher/kit HP mendukung keyguard, dan
 * tetap bisa dipasang di layar utama seperti widget mini.
 */
public class LockScreenBusWidgetProvider extends BusWidgetProviderBase {
    @Override protected Variant variant() { return Variant.LOCKSCREEN; }
}
