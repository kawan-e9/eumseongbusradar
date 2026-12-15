package id.eumseong.busradar;

/** Widget besar 4x3: tiga bus berikutnya, rute, berangkat, dan tiba. */
public class ScheduleBusWidgetProvider extends BusWidgetProviderBase {
    @Override protected Variant variant() { return Variant.SCHEDULE; }
}
