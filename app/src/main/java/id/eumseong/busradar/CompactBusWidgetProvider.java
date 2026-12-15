package id.eumseong.busradar;

/** Widget ringkas 2x2: nomor bus, rute, jam utama, dan jam kedua. */
public class CompactBusWidgetProvider extends BusWidgetProviderBase {
    @Override protected Variant variant() { return Variant.COMPACT; }
}
