package id.eumseong.busradar;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Menghitung ulang bus berikutnya secara native dari schedules.json tertanam.
 *
 * Sebelum v3.19 data widget hanya ditulis JavaScript di WebView saat aplikasi
 * dibuka; onUpdate berkala Android hanya menggambar ulang SharedPreferences
 * lama, jadi widget bisa tertinggal berjam-jam. Kelas ini memakai aturan
 * koridor yang sama dengan getCorridorBuses()/busWidgetTimes() di app.js
 * (filter papan koridor + arah pilihan, tambahan jam sibuk, dan offset titik
 * acuan), dengan pengaturan yang terakhir disinkronkan aplikasi. Tanpa
 * sinkronisasi pun default-nya sama dengan default aplikasi, jadi widget
 * langsung benar setelah update APK tanpa harus membuka aplikasi dulu.
 */
final class WidgetDataRefresher {
    static final String KEY_CONFIG_CORRIDOR_DIR = "configCorridorDir";
    static final String KEY_CONFIG_ANCHOR = "configCountdownAnchor";
    static final String KEY_CONFIG_PEAK = "configPeakDelay";
    static final String KEY_CONFIG_LEAD = "configLeadMinutes";
    static final String KEY_CONFIG_CUSTOM = "configCustomSchedules";
    static final String KEY_CONFIG_ALARMS = "configAlarms";

    private static final Map<String, String> PLACE_NAMES = new HashMap<>();
    static {
        PLACE_NAMES.put("대소", "Daeso");
        PLACE_NAMES.put("성본", "Seongbon");
        PLACE_NAMES.put("무극", "Mugeuk");
        PLACE_NAMES.put("진천", "Jincheon");
        PLACE_NAMES.put("광혜원", "Gwanghyewon");
        PLACE_NAMES.put("광혜", "Gwanghyewon");
        PLACE_NAMES.put("음성", "Eumseong");
        PLACE_NAMES.put("감곡", "Gamgok");
        PLACE_NAMES.put("삼성", "Samseong");
        PLACE_NAMES.put("생극", "Saenggeuk");
        PLACE_NAMES.put("맹동", "Maengdong");
        PLACE_NAMES.put("혁신", "Hyeoksin");
        PLACE_NAMES.put("덕산", "Deoksan");
        PLACE_NAMES.put("이월", "Iwol");
        PLACE_NAMES.put("백곡", "Baekgok");
        PLACE_NAMES.put("초평", "Chopyeong");
        PLACE_NAMES.put("증평", "Jeungpyeong");
        PLACE_NAMES.put("보천", "Bocheon");
        PLACE_NAMES.put("청주", "Cheongju");
        PLACE_NAMES.put("충주", "Chungju");
        PLACE_NAMES.put("서울남부", "Seoul Nambu");
        PLACE_NAMES.put("수원", "Suwon");
        PLACE_NAMES.put("안산", "Ansan");
        PLACE_NAMES.put("인천공항", "Incheon Airport");
    }

    private WidgetDataRefresher() {}

    private static final class Bus {
        String id = "";
        String board = "";
        String dir = "";
        String time = "";
        String origin = "";
        String stops = "";
        String busNo = "";
        int effectiveMinutes;
    }

    /** Hitung ulang lalu gambar ulang semua varian widget. */
    static synchronized void refresh(Context context) {
        try {
            refreshInternal(context.getApplicationContext());
        } catch (Exception ignored) {
            // Kegagalan hitung tidak boleh mengosongkan widget; data lama
            // tetap digambar ulang oleh pemanggil/alarm berikutnya.
            BusWidgetProviderBase.updateAll(context);
        }
    }

    private static void refreshInternal(Context context) throws Exception {
        SharedPreferences prefs = context.getSharedPreferences(
                BusWidgetProviderBase.PREFS, Context.MODE_PRIVATE);
        String corridorDir = prefs.getString(KEY_CONFIG_CORRIDOR_DIR, "ALL");
        String anchor = prefs.getString(KEY_CONFIG_ANCHOR, "SEONGBON");
        boolean peak = prefs.getBoolean(KEY_CONFIG_PEAK, true);
        int lead = prefs.getInt(KEY_CONFIG_LEAD, 10);
        String mode = prefs.getString(BusWidgetProviderBase.KEY_MODE, "origin");
        if (!"anchor".equals(mode)) mode = "origin";

        List<Bus> buses = loadBuses(context, prefs);
        List<Bus> corridor = new ArrayList<>();
        for (Bus bus : buses) {
            boolean inCorridor = "BOARD_DAESO_STOP".equals(bus.board)
                    || ("BOARD_JINCHEON".equals(bus.board)
                        && (bus.stops.contains("대소") || bus.stops.contains("성본")
                            || bus.stops.contains("무극")))
                    || ("BOARD_INTERCITY_LIST".equals(bus.board) && bus.stops.contains("진천"));
            if (!inCorridor) continue;
            if (corridorDir != null && !"ALL".equals(corridorDir)
                    && !corridorDir.equals(bus.dir)) continue;
            bus.effectiveMinutes = timeToMinutes(bus.time)
                    + (peak ? peakDelayMinutes(bus.time) : 0)
                    + anchorOffsetMinutes(bus, anchor);
            corridor.add(bus);
        }
        Collections.sort(corridor, new Comparator<Bus>() {
            @Override public int compare(Bus a, Bus b) {
                return Integer.compare(timeToMinutes(a.time), timeToMinutes(b.time));
            }
        });

        Calendar now = Calendar.getInstance();
        double curMinutes = now.get(Calendar.HOUR_OF_DAY) * 60
                + now.get(Calendar.MINUTE) + now.get(Calendar.SECOND) / 60.0;
        List<Bus> upcoming = new ArrayList<>();
        for (Bus bus : corridor) {
            // Sama dengan getDeltaInfo di app.js: selisih dibulatkan ke menit.
            if (Math.round(bus.effectiveMinutes - curMinutes) >= 0) upcoming.add(bus);
        }

        SharedPreferences.Editor editor = prefs.edit();
        String anchorName = anchorDisplayName(anchor);
        if (upcoming.isEmpty()) {
            editor.putBoolean(BusWidgetProviderBase.KEY_HAS_DATA, true)
                    .putBoolean(BusWidgetProviderBase.KEY_EMPTY, true)
                    .putString(BusWidgetProviderBase.KEY_MODE, mode)
                    .putString(BusWidgetProviderBase.KEY_ROUTE, "Tidak ada bus tersisa hari ini")
                    .putString(BusWidgetProviderBase.KEY_BUS_NO, "")
                    .putString(BusWidgetProviderBase.KEY_ORIGIN_NAME, "")
                    .putString(BusWidgetProviderBase.KEY_ANCHOR_NAME, anchorName)
                    .putString(BusWidgetProviderBase.KEY_DEPART_LABEL, "Berangkat asal")
                    .putString(BusWidgetProviderBase.KEY_DEPART_TIME, "--:--")
                    .putString(BusWidgetProviderBase.KEY_ARRIVE_LABEL, "Tiba " + anchorName)
                    .putString(BusWidgetProviderBase.KEY_ARRIVE_TIME, "±--:--")
                    .putString(BusWidgetProviderBase.KEY_PRIMARY_LABEL, "Berangkat asal")
                    .putString(BusWidgetProviderBase.KEY_PRIMARY_TIME, "--:--")
                    .putString(BusWidgetProviderBase.KEY_SECONDARY_LABEL, "Tiba " + anchorName)
                    .putString(BusWidgetProviderBase.KEY_SECONDARY_TIME, "±--:--")
                    .putLong(BusWidgetProviderBase.KEY_COUNTDOWN_AT, 0L)
                    .putString(BusWidgetProviderBase.KEY_ALARM, "")
                    .putString(BusWidgetProviderBase.KEY_UPCOMING, "");
        } else {
            Bus next = upcoming.get(0);
            Times times = timesFor(next, anchor, anchorName, mode, peak);
            StringBuilder upcomingText = new StringBuilder();
            for (int i = 0; i < Math.min(3, upcoming.size()); i++) {
                Bus bus = upcoming.get(i);
                Times t = timesFor(bus, anchor, anchorName, mode, peak);
                if (upcomingText.length() > 0) upcomingText.append("\n\n");
                upcomingText.append(BusWidgetProviderBase.shortRouteLine(
                                bus.busNo, routeChain(bus), true))
                        .append('\n').append(t.departLabel).append(' ').append(t.departTime)
                        .append(" · ").append(t.arriveLabel).append(" ±").append(t.arriveTime);
            }
            editor.putBoolean(BusWidgetProviderBase.KEY_HAS_DATA, true)
                    .putBoolean(BusWidgetProviderBase.KEY_EMPTY, false)
                    .putString(BusWidgetProviderBase.KEY_MODE, mode)
                    .putString(BusWidgetProviderBase.KEY_ROUTE, routeChain(next))
                    .putString(BusWidgetProviderBase.KEY_BUS_NO, next.busNo)
                    .putString(BusWidgetProviderBase.KEY_ORIGIN_NAME, times.originName)
                    .putString(BusWidgetProviderBase.KEY_ANCHOR_NAME, anchorName)
                    .putString(BusWidgetProviderBase.KEY_DEPART_LABEL, times.departLabel)
                    .putString(BusWidgetProviderBase.KEY_DEPART_TIME, times.departTime)
                    .putString(BusWidgetProviderBase.KEY_ARRIVE_LABEL, times.arriveLabel)
                    .putString(BusWidgetProviderBase.KEY_ARRIVE_TIME, "±" + times.arriveTime)
                    .putString(BusWidgetProviderBase.KEY_PRIMARY_LABEL, times.primaryLabel)
                    .putString(BusWidgetProviderBase.KEY_PRIMARY_TIME, times.primaryTime)
                    .putString(BusWidgetProviderBase.KEY_SECONDARY_LABEL, times.secondaryLabel)
                    .putString(BusWidgetProviderBase.KEY_SECONDARY_TIME, times.secondaryTime)
                    .putLong(BusWidgetProviderBase.KEY_COUNTDOWN_AT, times.countdownAt)
                    .putString(BusWidgetProviderBase.KEY_ALARM, alarmText(prefs, next.id, lead))
                    .putString(BusWidgetProviderBase.KEY_UPCOMING, upcomingText.toString());
        }
        editor.putLong(BusWidgetProviderBase.KEY_UPDATED_AT, System.currentTimeMillis());
        editor.apply();
        BusWidgetProviderBase.updateAll(context);
        // Notifikasi persisten layar kunci mengikuti data yang sama (v3.26).
        LockScreenNotifier.update(context);
        // Cuaca kartu widget: ambil Open-Meteo bila cache basi (>30 menit),
        // lalu gambar ulang; offline tetap memakai cache terakhir.
        WidgetWeather.maybeFetch(context, false);
    }

    private static final class Times {
        String originName, departLabel, departTime, arriveLabel, arriveTime;
        String primaryLabel, primaryTime, secondaryLabel, secondaryTime;
        long countdownAt;
    }

    private static Times timesFor(Bus bus, String anchor, String anchorName,
                                  String mode, boolean peak) {
        Times t = new Times();
        t.originName = placeName(bus.origin);
        t.departTime = bus.time;
        t.arriveTime = formatMinutes(bus.effectiveMinutes);
        t.departLabel = "Berangkat " + t.originName;
        t.arriveLabel = "Tiba " + anchorName;
        boolean primaryIsAnchor = "anchor".equals(mode);
        t.primaryLabel = primaryIsAnchor ? t.arriveLabel : t.departLabel;
        t.primaryTime = primaryIsAnchor ? "±" + t.arriveTime : t.departTime;
        t.secondaryLabel = primaryIsAnchor ? t.departLabel : t.arriveLabel;
        t.secondaryTime = primaryIsAnchor ? t.departTime : "±" + t.arriveTime;
        t.countdownAt = millisToday(primaryIsAnchor ? t.arriveTime : t.departTime);
        return t;
    }

    private static String alarmText(SharedPreferences prefs, String busId, int lead) {
        try {
            String raw = prefs.getString(KEY_CONFIG_ALARMS, "");
            if (raw == null || raw.isEmpty()) return "";
            JSONObject alarms = new JSONObject(raw);
            JSONObject alarm = alarms.optJSONObject(busId);
            if (alarm == null) return "";
            int leadMin = alarm.optInt("leadMin", lead);
            if (leadMin <= 0) leadMin = lead;
            return "Alarm aktif " + leadMin + " menit sebelum bus";
        } catch (Exception ignored) {
            return "";
        }
    }

    private static List<Bus> loadBuses(Context context, SharedPreferences prefs) throws Exception {
        List<Bus> buses = new ArrayList<>();
        String json;
        InputStream in = context.getAssets().open("schedules.json");
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
            json = new String(out.toByteArray(), StandardCharsets.UTF_8);
        } finally {
            in.close();
        }
        JSONArray schedules = new JSONObject(json).optJSONArray("schedules");
        if (schedules != null) {
            for (int i = 0; i < schedules.length(); i++) {
                Bus bus = parseBus(schedules.optJSONObject(i));
                if (bus != null) buses.add(bus);
            }
        }
        // Jadwal kustom pengguna yang terakhir disinkronkan aplikasi.
        String customRaw = prefs.getString(KEY_CONFIG_CUSTOM, "");
        if (customRaw != null && !customRaw.isEmpty()) {
            try {
                JSONArray custom = new JSONArray(customRaw);
                for (int i = 0; i < custom.length(); i++) {
                    Bus bus = parseBus(custom.optJSONObject(i));
                    if (bus == null) continue;
                    boolean exists = false;
                    for (Bus existing : buses) if (existing.id.equals(bus.id)) { exists = true; break; }
                    if (!exists) buses.add(bus);
                }
            } catch (Exception ignored) {
                // Jadwal kustom rusak tidak boleh menghentikan refresh.
            }
        }
        return buses;
    }

    private static Bus parseBus(JSONObject row) {
        if (row == null) return null;
        Bus bus = new Bus();
        bus.id = row.optString("id", "");
        bus.board = row.optString("board", "BOARD_DAESO_STOP");
        bus.dir = row.optString("dir", "M2D");
        bus.time = row.optString("time", "");
        bus.origin = row.optString("origin", "");
        bus.stops = row.optString("stops", "");
        bus.busNo = row.optString("busNo", "");
        if (!bus.time.matches("\\d{2}:\\d{2}") || bus.origin.isEmpty() || bus.stops.isEmpty()) {
            return null;
        }
        return bus;
    }

    private static int peakDelayMinutes(String hhmm) {
        int m = timeToMinutes(hhmm);
        return ((m >= 420 && m <= 540) || (m >= 1020 && m <= 1140)) ? 5 : 0;
    }

    private static int anchorOffsetMinutes(Bus bus, String anchor) {
        if ("MUGEUK".equals(anchor)) return bus.origin.contains("대소") ? 25 : 0;
        if ("DAESO".equals(anchor)) return bus.origin.contains("무극") ? 25 : 0;
        // SEONGBON (default)
        if (bus.origin.contains("무극") && bus.stops.contains("성본")) return 12;
        if (bus.origin.contains("대소") && bus.stops.contains("성본")) return 7;
        return 0;
    }

    private static String anchorDisplayName(String anchor) {
        if ("MUGEUK".equals(anchor)) return "Mugeuk";
        if ("DAESO".equals(anchor)) return "Daeso";
        return "Seongbon";
    }

    private static String placeName(String value) {
        String raw = value == null ? "" : value.trim();
        String mapped = PLACE_NAMES.get(raw);
        return mapped != null ? mapped : raw;
    }

    private static String routeChain(Bus bus) {
        String origin = bus.origin.trim();
        String stops = bus.stops.trim();
        if (!origin.isEmpty() && stops.startsWith(origin + "·")) {
            stops = stops.substring(origin.length() + 1).trim();
        } else if (!origin.isEmpty() && stops.startsWith(origin + " ")) {
            stops = stops.substring(origin.length() + 1).trim();
        }
        return stops.isEmpty() ? origin : origin + " → " + stops;
    }

    private static int timeToMinutes(String hhmm) {
        try {
            return Integer.parseInt(hhmm.substring(0, 2)) * 60
                    + Integer.parseInt(hhmm.substring(3, 5));
        } catch (Exception ignored) {
            return 0;
        }
    }

    private static String formatMinutes(int total) {
        int norm = ((total % 1440) + 1440) % 1440;
        return String.format(Locale.US, "%02d:%02d", norm / 60, norm % 60);
    }

    private static long millisToday(String hhmm) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, Integer.parseInt(hhmm.substring(0, 2)));
        cal.set(Calendar.MINUTE, Integer.parseInt(hhmm.substring(3, 5)));
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }
}
