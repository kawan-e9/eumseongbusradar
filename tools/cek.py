#!/usr/bin/env python3
"""Gerbang pra-push Eumseong Bus Radar v3.26 (web tetap v3.15)."""
import json
import pathlib
import re
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
errors = []
oks = []

def check(cond, msg):
    (oks if cond else errors).append(msg)

files = {}
for name in ["index.html", "style.css", "app.js", "sky.js", "sw.js", "build-apk.sh",
             "app/src/main/AndroidManifest.xml",
             "app/src/main/java/id/eumseong/busradar/MainActivity.java",
             "app/src/main/res/values/strings.xml", "README.md",
             "app/src/main/java/id/eumseong/busradar/BusWidgetProviderBase.java",
             "app/src/main/java/id/eumseong/busradar/NextBusWidgetProvider.java",
             "app/src/main/java/id/eumseong/busradar/CompactBusWidgetProvider.java",
             "app/src/main/java/id/eumseong/busradar/ScheduleBusWidgetProvider.java",
             "app/src/main/java/id/eumseong/busradar/AlarmBusWidgetProvider.java",
             "app/src/main/java/id/eumseong/busradar/StripBusWidgetProvider.java",
             "app/src/main/java/id/eumseong/busradar/MiniBusWidgetProvider.java",
             "app/src/main/res/layout/widget_next_bus.xml",
             "app/src/main/res/layout/widget_bus_compact.xml",
             "app/src/main/res/layout/widget_bus_schedule.xml",
             "app/src/main/res/layout/widget_bus_alarm.xml",
             "app/src/main/res/layout/widget_bus_strip.xml",
             "app/src/main/res/layout/widget_bus_mini.xml",
             "app/src/main/res/layout/widget_bus_tall.xml",
             "app/src/main/res/layout/preview_widget_bus_tall.xml",
             "app/src/main/res/xml/tall_bus_widget_info.xml",
             "app/src/main/java/id/eumseong/busradar/TallBusWidgetProvider.java",
             "app/src/main/res/layout/preview_widget_bus_strip.xml",
             "app/src/main/res/layout/preview_widget_bus_mini.xml",
             "app/src/main/res/layout/preview_widget_bus_compact.xml",
             "app/src/main/res/layout/preview_widget_next_bus.xml",
             "app/src/main/res/layout/preview_widget_bus_schedule.xml",
             "app/src/main/res/layout/preview_widget_bus_alarm.xml",
             "app/src/main/res/layout/widget_bus_fallback.xml",
             "app/src/main/res/xml/next_bus_widget_info.xml",
             "app/src/main/res/xml/compact_bus_widget_info.xml",
             "app/src/main/res/xml/schedule_bus_widget_info.xml",
             "app/src/main/res/xml/alarm_bus_widget_info.xml",
             "app/src/main/res/xml/strip_bus_widget_info.xml",
             "app/src/main/res/xml/mini_bus_widget_info.xml",
             "app/src/main/res/drawable/ic_widget_refresh.xml",
             "app/src/main/res/drawable/ic_widget_alarm.xml",
             "app/src/main/res/drawable/widget_bg.xml",
             "app/src/main/res/drawable/widget_panel_button.xml"]:
    path = ROOT / name
    check(path.exists(), f"berkas {name} ada")
    files[name] = path.read_text(errors="replace") if path.exists() else ""

html, css, js, sky = files["index.html"], files["style.css"], files["app.js"], files["sky.js"]
check("./style.css?v=3.15" in html and "./sky.js?v=3.15" in html and "./app.js?v=3.15" in html,
      "index memuat style/sky/app v3.15")
check("<style>" not in html and html.count("<script") == 3, "index modular tanpa style/script besar sebaris")
check('APP_VERSION = "3.15"' in js, "APP_VERSION 3.15")
check("선본" not in html + js, "typo 선본 tidak ada")
check("성본" in html + js, "성본 benar")

# Jadwal: schedules.json dan tertanam harus 176, unik, jam sah, selaras.
data = json.loads((ROOT / "schedules.json").read_text())
schedules = data.get("schedules", [])
check(len(schedules) == 176, f"schedules.json 176 jadwal ({len(schedules)})")
ids = [x.get("id") for x in schedules]
check(len(ids) == len(set(ids)), "id jadwal unik")
check(all(re.fullmatch(r"([01]\d|2[0-3]):[0-5]\d", str(x.get("time", ""))) for x in schedules),
      "jam jadwal sah")
embedded = re.findall(r'\{"id": "([^"]+)"', js)
check(len(embedded) == 176, f"jadwal tertanam 176 ({len(embedded)})")
check(set(embedded) == set(ids), "jadwal tertanam selaras schedules.json")

# Id dan handler yatim.
html_ids = set(re.findall(r'id=["\']([^"\']+)', html))
refs = set(re.findall(r'getElementById\(["\']([^"\']+)', js + sky))
refs -= {"interactiveMapWorld", "mapBusEstimate"}
check(not (refs - html_ids), f"id dirujuk ada semua (hilang: {sorted(refs - html_ids)})")
handlers = set(re.findall(r'on\w+="([A-Za-z_$][\w$]*)\(', html))
funcs = set(re.findall(r'function\s+([A-Za-z_$][\w$]*)', js))
missing_handlers = sorted(h for h in handlers if h not in funcs and h != "if")
check(not missing_handlers, f"handler ada semua (hilang: {missing_handlers})")
for required in ["leadMinutesInput", "walkBufferInput", "autoArmNextToggle",
                 "autoCleanAlarmToggle", "autoWeekendWarnToggle", "peakDelayToggle",
                 "quickImportBox", "glanceOverlay", "mapHudAlarmBtn", "weatherPill",
                 "heroDepartLabel", "heroDepartTime", "heroArriveLabel", "heroArriveTime",
                 "heroAlarmStatus", "widgetTimeModeSelect", "networkHubChips",
                 "networkHubDetail", "networkCorridorList", "topBtn"]:
    check(required in html_ids, f"panel/tombol {required} hidup")

# Render hemat dan alarm.
check("renderBusList" in js and "listSignatures" in js, "render daftar memakai signature")
check("updateVisibleCountdowns" in js, "hitung mundur diperbarui tanpa rebuild daftar")
check("updateSlide3InteractiveMap" not in js, "interval peta yatim 160ms dibuang")
check("function toggleAlarm" in js and "function runAutomations" in js, "alarm hidup")
check("window.__androidBack" in js, "Back Android menutup panel dulu")
check("overscroll-behavior:none" in css and "100lvh + 288px" in css, "anti-putih overscroll")
# Anti-regresi gulir sentuh v3.4: pola lama memutus rantai gulir ke viewport.
check("overflow-x:clip" in css and "overflow-y:visible" in css, "overflow clip/visible anti kontainer gulir")
check("body{background:transparent!important;overscroll-behavior:auto" in css, "body overscroll auto")
check(not re.search(r"body\{[^}]*overscroll-behavior:none", css), "body tanpa overscroll none")
check("overflow-x:hidden;overflow-y:auto" not in css, "pola overflow lama tidak kembali")
check("touch-action:pan-x pan-y" in css, "touch-action pan halaman")
check("homeBtn" not in html and "goHome" not in html + js and ">Home<" not in html,
      "tombol Home melayang dibuang")
check("topBtn" in html_ids and "function goTop" in js, "tombol Atas dipertahankan")
check("min-height:44px" in css, "target sentuh minimal 44px")
check("white-space:normal;overflow:visible;text-overflow:clip" in css
      and "Eumseong Bus Radar" in html, "judul header utuh tanpa ellipsis")
check("font-size:clamp(19px,5.4vw,23px)" in css and ".bus-route-main{font-size:16px" in css
      and ".bus-time{font-size:23px" in css, "tipografi judul dan kartu jadwal naik skala")
check("hero-time-grid" in html + css and "Berangkat asal" in html and "Tiba acuan" in html,
      "hero berangkat dan tiba berlabel")
check("bus-status-tag" in js + css and "Berikutnya" in js and "Sudah lewat" in js,
      "status kartu jadwal mudah dibedakan")
check(".network-hub-chip{height:46px;min-height:46px" in css
      and "font-size:14.5px" in css and ".network-connect-btn{height:46px" in css,
      "chip Peta Hub pil 46px berteks besar")
check(".network-corridor-card{padding:10px 12px" in css
      and ".network-corridor-stops{font-size:14px" in css
      and ".interactive-map-viewport" in css,
      "kartu Peta Hub rapat dan peta interaktif terbaca")
check("prefers-reduced-motion:reduce" in css, "gerakan menghormati reduced-motion")
check("weather-cache" in sky + css and "belum live" in sky,
      "cuaca cache berlabel jujur")

# Cuaca satu sistem.
check(sky.count("api.open-meteo.com") == 1, "satu fetch Open-Meteo di sky.js")
check("600000" in sky and "sunrise" in sky and "sunset" in sky, "cuaca refresh 10 menit + sunrise/sunset")
check("api.open-meteo.com" not in js, "tidak ada sistem cuaca kedua di app.js")
check("hero-weather" not in html + js + css, "cuaca hero lama dibuang")

# Versi, package, label, cache, build.
manifest = files["app/src/main/AndroidManifest.xml"]
build = files["build-apk.sh"]
check('package="id.eumseong.busradar"' in manifest, "package lama dipertahankan")
check('android:versionCode="38"' in manifest and 'android:versionName="3.26"' in manifest,
      "manifest v3.26 versionCode 38")
check("--version-code 38" in build and '--version-name "3.26"' in build, "build v3.26 versionCode 38")
check("Eumseong-Bus-Radar-v3.26.apk" in build, "nama APK v3.26")
# v3.26: bus di layar kunci — widget kategori keyguard + notifikasi
# persisten (kit vivo hanya kit bawaan, pihak ketiga tidak ditampilkan).
_java = ROOT / "app/src/main/java/id/eumseong/busradar"
_lock = (_java / "LockScreenNotifier.java").read_text(encoding="utf-8")
_lock_info = (ROOT / "app/src/main/res/xml/lockscreen_bus_widget_info.xml").read_text(encoding="utf-8")
_sched = (_java / "WidgetRefreshScheduler.java").read_text(encoding="utf-8")
_main = (_java / "MainActivity.java").read_text(encoding="utf-8")
check('android:widgetCategory="keyguard|home_screen"' in _lock_info
      and "LockScreenBusWidgetProvider" in manifest,
      "widget kategori keyguard terdaftar v3.26")
check("VISIBILITY_PUBLIC" in _lock and "setOngoing(true)" in _lock
      and "setChronometerCountDown" in _lock and "IMPORTANCE_LOW" in _lock
      and "ACTION_OFF" in _lock,
      "notifikasi persisten layar kunci senyap + hitung mundur + tombol matikan v3.26")
check("needsRefresh" in _sched and "LockScreenNotifier.enabled" in _sched,
      "rantai refresh hidup untuk layar kunci walau tanpa widget v3.26")
check("Bus di layar kunci" in _main and "setLockScreenNotification" in _main,
      "dialog penjelasan layar kunci + jembatan pengaturan v3.26")
# v3.24: pola izin optimal jujur — hanya izin yang benar dipakai fitur.
for perm in ["POST_NOTIFICATIONS", "VIBRATE", "ACCESS_NETWORK_STATE", "WAKE_LOCK",
             "INTERNET", "RECEIVE_BOOT_COMPLETED", "ACCESS_FINE_LOCATION"]:
    check(perm in manifest, f"manifest izin {perm} v3.24")
for perm in ["ACCESS_BACKGROUND_LOCATION", "FOREGROUND_SERVICE", "CAMERA",
             "RECORD_AUDIO", "READ_CONTACTS"]:
    check(perm not in manifest, f"tanpa izin tak terpakai {perm}")
_java = ROOT / "app/src/main/java/id/eumseong/busradar"
_main = (_java / "MainActivity.java").read_text(encoding="utf-8")
_weather = (_java / "WidgetWeather.java").read_text(encoding="utf-8")
check("notifyAlarm" in files["app.js"] and "showAlarmNotification" in _main
      and "POST_NOTIFICATIONS" in _main and "Izin agar optimal" in _main,
      "notifikasi alarm native + panduan izin lengkap v3.24")
check("isOnline" in _weather and "PARTIAL_WAKE_LOCK" in _weather,
      "cuaca cek jaringan + wake lock sesaat v3.24")
# v3.23: widget tidak berganti sendiri di vivo — tiga lapis penjadwalan.
java_dir = ROOT / "app/src/main/java/id/eumseong/busradar"
scheduler = (java_dir / "WidgetRefreshScheduler.java").read_text(encoding="utf-8")
receiver = (java_dir / "WidgetUpdateReceiver.java").read_text(encoding="utf-8")
check("SCHEDULE_EXACT_ALARM" in manifest
      and "REQUEST_IGNORE_BATTERY_OPTIMIZATIONS" in manifest,
      "manifest izin alarm exact + pengecualian baterai v3.23")
check("setInexactRepeating" in scheduler and "INTERVAL_FIFTEEN_MINUTES" in scheduler
      and "JobScheduler" in scheduler and "setPersisted(true)" in scheduler,
      "lapis cadangan heartbeat 15 menit + JobScheduler persisten")
job = (java_dir / "WidgetRefreshJobService.java").read_text(encoding="utf-8")
check("WidgetDataRefresher.refresh" in job and "WidgetRefreshScheduler.schedule" in job
      and "BIND_JOB_SERVICE" in manifest, "job service refresh + hidupkan rantai alarm")
check(receiver.index("WidgetRefreshScheduler.schedule") < receiver.index("WidgetDataRefresher.refresh"),
      "receiver menjadwalkan tick dulu sebelum refresh")
main_src = (java_dir / "MainActivity.java").read_text(encoding="utf-8")
check("maybeShowWidgetPermissionGuide" in main_src
      and "ACTION_REQUEST_SCHEDULE_EXACT_ALARM" in main_src
      and "ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS" in main_src,
      "panduan izin widget di aplikasi")
check("updatedSuffix" in files["app/src/main/java/id/eumseong/busradar/BusWidgetProviderBase.java"]
      and "KEY_UPDATED_AT" in files["app/src/main/java/id/eumseong/busradar/BusWidgetProviderBase.java"],
      "indikator jam update terakhir di widget")
# v3.20: cuaca interaktif widget native Open-Meteo + cache + fallback.
java_dir = ROOT / "app/src/main/java/id/eumseong/busradar"
weather_java = (java_dir / "WidgetWeather.java").read_text(encoding="utf-8")
refresher = (java_dir / "WidgetDataRefresher.java").read_text(encoding="utf-8")
check("api.open-meteo.com" in weather_java and "weather_code" in weather_java
      and "STALE_MS" in weather_java and "maybeFetch" in weather_java,
      "cuaca widget Open-Meteo tanpa kunci, cache 30 menit")
check(all(t in weather_java for t in ["CLEAR", "CLOUDY", "FOG", "RAIN", "SNOW", "THUNDER"]),
      "enam keadaan cuaca widget terpetakan dari kode WMO")
check("WidgetWeather.maybeFetch" in refresher,
      "cuaca diambil mengikuti refresh widget per menit")
check("drawWeatherCard" in files["app/src/main/java/id/eumseong/busradar/BusWidgetProviderBase.java"]
      and all(t in files["app/src/main/java/id/eumseong/busradar/BusWidgetProviderBase.java"]
              for t in ["drawSun", "drawMoonAndStars", "drawClouds", "drawRain",
                        "drawSnow", "drawFogBands", "drawLightning"]),
      "kartu widget menggambar cerah/malam/mendung/hujan/salju/kabut/petir subtil")
# v3.19: widget harus menghitung ulang native, bukan menggambar data lama.
scheduler = (java_dir / "WidgetRefreshScheduler.java").read_text(encoding="utf-8")
receiver = (java_dir / "WidgetUpdateReceiver.java").read_text(encoding="utf-8")
check("schedules.json" in refresher and "BOARD_DAESO_STOP" in refresher,
      "refresher native membaca jadwal tertanam koridor")
check("setAndAllowWhileIdle" in scheduler and "canScheduleExactAlarms" in scheduler,
      "alarm refresh per menit hemat + exact bila diizinkan")
check("WidgetDataRefresher.refresh" in receiver, "receiver tick/boot refresh native")
check("RECEIVE_BOOT_COMPLETED" in manifest and "BOOT_COMPLETED" in manifest
      and "MY_PACKAGE_REPLACED" in manifest and "TIMEZONE_CHANGED" in manifest,
      "manifest receiver boot/ganti jam/update APK")
check("widgetNativeConfig" in (ROOT / "app.js").read_text(encoding="utf-8"),
      "aplikasi menyinkronkan pengaturan widget ke native")
check("Eumseong Bus Radar" in files["app/src/main/res/values/strings.xml"], "label aplikasi")
check("eumseong-bus-radar-v3.15" in files["sw.js"], "cache service worker v3.15")
for asset in ["style.css", "app.js", "sky.js", "schedules.json"]:
    check(asset in files["sw.js"], f"cache memuat {asset}")
    check(asset in build, f"build menyalin {asset}")
main_activity = files["app/src/main/java/id/eumseong/busradar/MainActivity.java"]
check("setDecorFitsSystemWindows(false)" in main_activity
      and "controller.hide(WindowInsets.Type.statusBars()" in main_activity
      and "WindowInsets.Type.navigationBars()" in main_activity
      and "BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE" in main_activity,
      "fullscreen immersive status/navigation bar tersembunyi")
check("SYSTEM_UI_FLAG_IMMERSIVE_STICKY" in main_activity
      and "SYSTEM_UI_FLAG_FULLSCREEN" in main_activity
      and "SYSTEM_UI_FLAG_HIDE_NAVIGATION" in main_activity
      and "LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES" in main_activity,
      "fullscreen immersive sticky sampai tepi/cutout")
check("onWindowFocusChanged" in main_activity and "onResume" in main_activity
      and "onConfigurationChanged" in main_activity and "onPageFinished" in main_activity,
      "fullscreen diterapkan ulang fokus/resume/rotasi/WebView selesai")
check("setDecorFitsSystemWindows(true)" not in main_activity
      and "controller.show(WindowInsets.Type.statusBars()" not in main_activity
      and "bar tampil" not in main_activity,
      "konfigurasi notification bar tampil lama ditolak")
check("env(safe-area-inset-bottom)" in css and "env(safe-area-inset-top)" in css,
      "dock dan konten aman safe-area/gesture bar")
check("EumseongBusRadarApp/3.15" in files["app/src/main/java/id/eumseong/busradar/MainActivity.java"],
      "UA APK v3.15")

# Widget Android empat varian + jembatan data berlabel.
widget_base = files["app/src/main/java/id/eumseong/busradar/BusWidgetProviderBase.java"]
main_java = files["app/src/main/java/id/eumseong/busradar/MainActivity.java"]
providers = {
    "StripBusWidgetProvider": ("widget_strip_name", "strip_bus_widget_info"),
    "MiniBusWidgetProvider": ("widget_mini_name", "mini_bus_widget_info"),
    "CompactBusWidgetProvider": ("widget_compact_name", "compact_bus_widget_info"),
    "NextBusWidgetProvider": ("widget_name", "next_bus_widget_info"),
    "ScheduleBusWidgetProvider": ("widget_schedule_name", "schedule_bus_widget_info"),
    "AlarmBusWidgetProvider": ("widget_alarm_name", "alarm_bus_widget_info"),
}
for provider, (label, info) in providers.items():
    java = files[f"app/src/main/java/id/eumseong/busradar/{provider}.java"]
    check(provider in manifest and label in manifest and f"@xml/{info}" in manifest,
          f"manifest receiver widget {provider} terdaftar")
    check("extends BusWidgetProviderBase" in java, f"provider {provider} memakai basis bersama")
    info_xml = files[f"app/src/main/res/xml/{info}.xml"]
    check("initialLayout" in info_xml and "previewLayout" in info_xml
          and "resizeMode" in info_xml and "home_screen" in info_xml,
          f"provider info {info} lengkap")
check("extends AppWidgetProvider" in widget_base and "RemoteViews" in widget_base,
      "basis widget AppWidgetProvider + RemoteViews")
check("setChronometerCountDown" in widget_base and "SystemClock.elapsedRealtime" in widget_base,
      "hitung mundur Chronometer widget")
check("PendingIntent.getActivity" in widget_base and "MainActivity.class" in widget_base,
      "ketuk widget membuka aplikasi")
check("Buka Eumseong Bus Radar" in widget_base and "bindNoData" in widget_base,
      "widget tanpa data memberi petunjuk, bukan jadwal palsu")
check("Rintik kecil" in widget_base and "Keping kecil" in widget_base
      and "tidak mendominasi" in widget_base and "drawOval" in widget_base,
      "cuaca subtil: rintik/keping kecil, awan tipis tidak mendominasi")
check("Berangkat asal" in widget_base and "Tiba acuan" in widget_base
      and "KEY_COUNTDOWN_LABEL" not in widget_base,
      "label berangkat/tiba widget tidak ambigu tanpa label menuju dobel")
for layout, ids in {
    "widget_bus_strip": ["widget_root", "widget_scene", "widget_strip_route", "widget_strip_times"],
    "widget_bus_mini": ["widget_root", "widget_scene", "widget_mini_route", "widget_mini_primary_label",
                        "widget_mini_primary_time", "widget_mini_secondary"],
    "widget_next_bus": ["widget_root", "widget_scene", "widget_route", "widget_depart_label", "widget_depart_time",
                        "widget_arrive_label", "widget_arrive_time"],
    "widget_bus_compact": ["widget_root", "widget_scene", "widget_compact_bus_no",
                             "widget_compact_route", "widget_compact_primary_label",
                           "widget_compact_primary_time", "widget_compact_secondary"],
    "widget_bus_schedule": ["widget_root", "widget_scene",    "widget_schedule_row_1", "widget_schedule_row_2",
                            "widget_schedule_row_3"],
    "widget_bus_alarm": ["widget_root", "widget_scene", "widget_alarm_route", "widget_alarm_countdown",
                         "widget_alarm_times", "widget_alarm_status"],
}.items():
    layout_xml = files[f"app/src/main/res/layout/{layout}.xml"]
    for wid in ids:
        check(wid in layout_xml, f"layout {layout} {wid}")
    check(("<Chronometer" in layout_xml) == (layout == "widget_bus_alarm"),
          f"Chronometer hanya varian alarm: {layout}")
check("updateWidgetData" in main_java and "JSONObject" in main_java
      and "BusWidgetProviderBase.updateAll" in main_java,
      "jembatan native updateWidgetData ke semua widget")
check("pushWidgetData" in js and "AndroidBridge.updateWidgetData" in js
      and "lastWidgetSig" in js and "widgetTimeMode" in js,
      "JS meneruskan data widget dan pilihan acuan")
check("Berangkat ${originName}" in js and "Tiba ${anchorName}" in js
      and "Menuju berangkat" not in js and "Menuju tiba" not in js,
      "payload widget berangkat/tiba berlabel tanpa menuju dobel")
check("slice(0, 3)" in js and "upcoming" in js,
      "payload widget memuat tiga bus berikutnya")
check('find "$BUILD/gen" "$APP/java"' in build,
      "build mengompilasi semua Java termasuk widget")


# v3.4 anti-regresi strip kuning, header, peta interaktif, widget kecil, SVG.
check(".toast-banner{visibility:hidden;opacity:0;pointer-events:none" in css
      and "calc(-100% - env(safe-area-inset-top,0px) - 40px)" in css
      and ".toast-banner.show{visibility:visible;opacity:1;pointer-events:auto" in css,
      "toast kuning tersembunyi tidak mengintip strip fullscreen")
check(".brand-titles p{font-size:12px" in css and "white-space:nowrap" in css
      and "대소·성본·무극·진천" in html,
      "subjudul header satu baris")
check("interactiveMapViewport" in html_ids and "interactiveMapSvg" in html_ids
      and "mapNodeDetail" in html_ids and "GEO_NODES" in js and "GEO_EDGES" in js,
      "peta vektor geografis interaktif ada")
check("findShortestTopologyPath" in js and "dist[nxt]" in js and "route.minutes" in js,
      "rute awal-tujuan Dijkstra berbobot menit")
check("locateOnMap" in js and "navigator.geolocation.getCurrentPosition" in js
      and "simpul terdekat" in js and "mapGpsMarker" in js,
      "GPS pengguna dan simpul terdekat")
check("estimateBusOnMap" in js and "bukan GPS bus sebenarnya" in js
      and "mapBusEstimate" in js,
      "marker bus estimasi jadwal berlabel jujur")
check("map.kakao.com/link/map/" in js and "Jadikan awal" in js and "Jadikan tujuan" in js
      and "Bus berikutnya" in js,
      "detail simpul awal/tujuan/KakaoMap/bus berikutnya")
check("pointerdown" in js and "lastPinch" in js and "zoomMap" in js
      and "touch-action:none" in css and "Gulir halaman dari luar area peta" in html,
      "pan dan zoom cubit/tombol peta")
check("position:static" in css and ".map-info-hud{position:static" in css
      and ".map-legend-bar{position:static" in css,
      "kontrol panel legenda peta tidak menimpa simpul")
check("widgetAmbiencePayload" not in js and "sceneProgress" not in js
      and "weatherCode" not in js and "busweatherchange" not in js + sky,
      "payload widget tanpa data cuaca dan tanpa progres rute")
check("drawWeatherCard" in widget_base and "drawBus" not in widget_base
      and "Kartu cuaca gaya iPhone" in widget_base and "Sailfish" not in widget_base
      and "KEY_SCENE_PROGRESS" not in widget_base,
      "widget kartu cuaca interaktif tanpa garis rute dan tanpa gambar bus")
check("ACTION_REFRESH" in widget_base and "widget_refresh" not in widget_base
      and "widget_alarm_button" not in widget_base
      and "ic_widget_refresh" not in widget_base + "".join(
          v for k, v in files.items() if "/layout/" in k)
      and "ic_widget_alarm" not in widget_base + "".join(
          v for k, v in files.items() if "/layout/" in k),
      "v3.25 ikon refresh/alarm dibuang dari semua widget")
for info, cells, min_h in [("strip_bus_widget_info", (4, 1), "40dp"),
                            ("mini_bus_widget_info", (2, 1), "40dp")]:
    info_xml = files[f"app/src/main/res/xml/{info}.xml"]
    check(f'android:targetCellWidth="{cells[0]}"' in info_xml
          and f'android:targetCellHeight="{cells[1]}"' in info_xml
          and f'android:minHeight="{min_h}"' in info_xml
          and f'android:minResizeHeight="{min_h}"' in info_xml,
          f"widget kecil {info} benar-benar {cells[0]}x{cells[1]} dan teks tidak kepotong")
check('android:minResizeWidth="110dp"' in files["app/src/main/res/xml/compact_bus_widget_info.xml"]
      and 'android:minResizeHeight="110dp"' in files["app/src/main/res/xml/compact_bus_widget_info.xml"]
      and 'android:minResizeHeight="110dp"' in files["app/src/main/res/xml/next_bus_widget_info.xml"],
      "batas resize widget sesuai nama sel dan menjaga teks utuh")
all_text = html + css + js + sky + widget_base + main_java + "".join(files.values())
emoji_re = re.compile("[\U0001F300-\U0001FAFF\u2600-\u27BF]")
check(not emoji_re.search(all_text), "tidak ada emoticon/emoji sebagai ikon atau dekorasi")
check(not any(glyph in html + js for glyph in ["◉", "⇄", "★", "●", "↑"]),
      "glyph ikon lama diganti SVG")
check("SVG_ICONS.eye" in js and "SVG_ICONS.swap" in js and "SVG_ICONS.arrowUp" in js
      and "ic_widget_refresh" not in "".join(
          v for k, v in files.items() if "/layout/" in k),
      "ikon SVG web, widget tanpa ikon refresh/alarm")

# Assets APK sinkron byte-identik.
for name in ["index.html", "style.css", "app.js", "sky.js", "sw.js", "schedules.json", "manifest.json"]:
    asset = ROOT / "app/src/main/assets" / name
    check(asset.exists() and asset.read_bytes() == (ROOT / name).read_bytes(),
          f"assets APK sinkron: {name}")

# Sintaks JS.
for name in ["app.js", "sky.js", "sw.js"]:
    result = subprocess.run(["node", "--check", str(ROOT / name)],
                            capture_output=True, text=True)
    check(result.returncode == 0, f"sintaks {name} bersih")

check("grid-template-columns:92px minmax(0,1fr) 44px" in css and ".seg-btn{font-size:12px" in css
      and "white-space:nowrap;overflow:hidden" in css and ".bus-anchor-time{display:inline-block" in css,
      "kartu jadwal dan filter arah tidak patah per kata")
check("calc(var(--nav-height) + 118px" in css and ".float-nav button{width:52px;height:52px" in css,
      "dock dan tombol Atas tidak menimpa konten terakhir")
check("drawWeatherCard" in widget_base and "Kartu cuaca gaya iPhone" in widget_base
      and "drawBus" not in widget_base and all("centerCrop" not in files[f"app/src/main/res/layout/{n}.xml"] for n in ["widget_bus_strip","widget_bus_mini","widget_next_bus","widget_bus_compact","widget_bus_schedule","widget_bus_alarm","widget_bus_tall"]),
      "widget kartu cuaca tanpa bus dan tanpa centerCrop")
check("640" in widget_base and "546" in widget_base and "shadowColor" in "".join(
          v for k, v in files.items() if "/layout/" in k),
      "bitmap widget aman dan teks berbayangan halus v3.25")

# v3.5 anti-regresi strip biru kiri kartu dan judul header ketutupan tombol.
check("box-shadow:inset" not in css and "box-shadow: inset" not in css
      and ".bus-item,.bus-item.next-up,.bus-item.soon,.bus-item.now{box-shadow:none}" in css,
      "kartu jadwal tanpa strip vertikal kiri")
check(".bus-item.next-up{border:1.5px solid #fee500}" in css and "Berikutnya" in js,
      "kartu Berikutnya cukup border kuning dan label")
check("grid-template-columns:minmax(0,1fr) auto" in css
      and ".brand-titles h1{font-size:clamp(13.5px,3.9vw,16px)" in css
      and "white-space:normal;overflow:visible;text-overflow:clip;overflow-wrap:normal;word-break:normal;max-width:100%" in css,
      "judul header fluid di kolom sendiri, tidak meluber ke tombol")
check(".header-actions .icon-btn{width:40px;height:40px;min-width:40px;min-height:40px}" in css
      and ".brand-mark{width:38px;height:38px;flex:0 0 38px}" in css,
      "tombol header 40px dan logo 38px memberi ruang judul")

# v3.6 anti-regresi tabrakan huruf m dan punch hole kamera.
check(".bus-item{grid-template-columns:92px minmax(0,1fr) 44px;gap:10px}" in css
      and ".bus-time-col{min-width:0;overflow:hidden}" in css
      and ".bus-delta{font-size:11px" in css,
      "kolom Dalam 3j 29m cukup lebar, tidak menabrak Tiba")
check("grid-template-columns:88px minmax(0,1fr) 44px" in css
      and ".bus-anchor-time{font-size:12px}" in css,
      "kartu layar sempit tetap memberi ruang hitung mundur dan Tiba")
check(".app-shell{padding-top:max(26px,calc(env(safe-area-inset-top,0px) + 14px))}" in css
      and ".top-header{padding-top:14px}" in css,
      "judul turun aman dari punch hole kamera")

# v3.22 cuaca widget subtil (sejak v3.21): tanpa label nama cuaca/suhu, deskripsi menyebut cuaca.
widget_layouts = "".join(files[f"app/src/main/res/layout/{n}.xml"] for n in
    ["widget_bus_strip","widget_bus_mini","widget_next_bus","widget_bus_compact","widget_bus_schedule","widget_bus_alarm","widget_bus_tall"])
widget_strings = files["app/src/main/res/values/strings.xml"]
check(widget_strings.count("kartu cuaca interaktif") == 7,
      "deskripsi tujuh widget menyebut kartu cuaca interaktif")
check("drawWeatherLabel" not in widget_base and "WidgetWeather.label" not in widget_base
      and "static String label" not in weather_java,
      "tanpa label nama cuaca dan tanpa suhu di kartu widget")
check("Rintik kecil" in widget_base and "Keping kecil" in widget_base
      and "tidak mendominasi" in widget_base and "drawOval" in widget_base,
      "cuaca subtil: rintik/keping kecil, awan tipis tidak mendominasi")
check("Berangkat asal" in widget_base and "Tiba acuan" in widget_base
      and "KEY_ALARM" in widget_base and "KEY_COUNTDOWN_AT" in widget_base,
      "isi widget nomor bus rute berangkat tiba dan alarm tetap")

# v3.9 anti-regresi widget dobel, garis rute, dan 2x2 kepotong.
widget_all = widget_layouts + widget_base + main_java + js
check(not any(t in widget_all for t in ["sceneProgress", "sceneFrom", "sceneMid", "sceneTo",
                                        "sceneStatus", "KEY_SCENE_", "progress bar",
                                        "Menuju berangkat", "Menuju tiba", "widget_strip_countdown",
                                        "widget_mini_countdown", "widget_compact_countdown",
                                        "widget_schedule_countdown", "widget_countdown_label",
                                        "widget_compact_hint", "widget_schedule_hint",
                                        "widget_alarm_hint", "widget_hint"]),
      "widget tanpa garis rute, label menuju, hitung mundur dobel, dan hint")
check("drawRain" in widget_base and "drawLine" in widget_base,
      "bitmap widget garis hujan cuaca, tanpa garis rute")
check(widget_layouts.count("<Chronometer") == 1
      and "widget_alarm_countdown" in files["app/src/main/res/layout/widget_bus_alarm.xml"],
      "hitung mundur hanya varian alarm")
compact_xml = files["app/src/main/res/layout/widget_bus_compact.xml"]
compact_info = files["app/src/main/res/xml/compact_bus_widget_info.xml"]
check(compact_xml.count("<TextView") == 5
      and "<Chronometer" not in compact_xml
      and "countdown" not in compact_xml and "hint" not in compact_xml
      and "widget_compact_alarm" not in compact_xml,
      "widget 2x2 hanya nomor bus, rute, label jam, jam utama, jam kedua")
check(compact_xml.index("widget_compact_bus_no") < compact_xml.index("widget_compact_route")
      and "ImageButton" not in compact_xml
      and 'android:text="511번"' in compact_xml
      and 'android:textSize="26sp"' in compact_xml,
      "nomor bus besar 2x2 lebar penuh tanpa ikon refresh/alarm")
check('<Space' not in compact_xml and "ellipsize" not in compact_xml
      and 'android:maxLines="2"' in compact_xml
      and 'android:text="대소 → 성본&#10;→ 무극"' in compact_xml
      and 'android:textSize="13.5sp"' in compact_xml
      and 'android:textSize="11sp"' in compact_xml
      and 'android:textSize="32sp"' in compact_xml
      and 'android:textSize="12sp"' in compact_xml,
      "rute 2x2 utuh tanpa nomor dobel, jam berangkat 32sp menonjol, label/tiba lebih kecil")
check("compactBusNo(busNo)" in widget_base and "compactBusNoTextSize" in widget_base
      and "compactRouteOnly(route, variant == Variant.TALL)" in widget_base and "hasSeongbon" in widget_base
      and 'append(" → 성본")' in widget_base,
      "nomor bus dan rute 2x2 dipisah, rute asal Seongbon tujuan akhir")
# v3.15 anti-regresi ukuran nama: semua provider memakai ukuran sel
# Android 70*sel-30dp untuk target, minimum, dan batas resize, agar
# launcher tidak memaksa Ringkas 2x2 menjadi ruang setara 3x3.
widget_sizes = {
    "strip_bus_widget_info": (4, 1, 250, 40),
    "mini_bus_widget_info": (2, 1, 110, 40),
    "compact_bus_widget_info": (2, 2, 110, 110),
    "next_bus_widget_info": (4, 2, 250, 110),
    "schedule_bus_widget_info": (4, 3, 250, 180),
    "alarm_bus_widget_info": (4, 2, 250, 110),
}
for info_name, (cells_w, cells_h, min_w, min_h) in widget_sizes.items():
    info_xml = files[f"app/src/main/res/xml/{info_name}.xml"]
    check(f'android:targetCellWidth="{cells_w}"' in info_xml
          and f'android:targetCellHeight="{cells_h}"' in info_xml
          and f'android:minWidth="{min_w}dp"' in info_xml
          and f'android:minHeight="{min_h}dp"' in info_xml
          and f'android:minResizeWidth="{min_w}dp"' in info_xml
          and f'android:minResizeHeight="{min_h}dp"' in info_xml,
          f"ukuran {info_name} sesuai nama {cells_w}x{cells_h} ({min_w}x{min_h}dp)")
check('android:minWidth="150dp"' not in compact_info
      and 'android:minHeight="170dp"' not in compact_info,
      "minimum lama Ringkas 150x170dp yang memaksa 3x3 dibuang")
# Estimasi geometri sel 2x2 nyata di vivo Wahyu sekitar 148x137dp:
# padding vertikal 11 + baris nomor/tombol 27 + rute 2 baris sekitar 33
# + label sekitar 15 + jam 32sp sekitar 36 + tiba sekitar 15 = 137dp.
# Lebar isi 130dp; nomor bus mendapat 77dp sesudah dua tombol 25dp dan
# jarak 3dp. Provider minimum tetap 110x110dp sesuai nama 2x2.
check('android:textSize="26sp"' in compact_xml
      and 'android:textSize="32sp"' in compact_xml
      and 'android:paddingTop="5dp"' in compact_xml
      and 'android:paddingBottom="6dp"' in compact_xml,
      "nomor bus dan jam 2x2 tetap terbesar, layout muat sel 2x2 nyata")
check("widget_schedule_route" not in widget_all
      and "widget_alarm_primary" not in widget_all
      and "Alarm aktif" in widget_base,
      "tiga bus tanpa rute pertama dobel, alarm tanpa jam dobel")

# v3.9 anti-regresi tidak dapat ditambahkan, preview kosong, teks kecil.
preview_names = ["preview_widget_bus_strip", "preview_widget_bus_mini",
                 "preview_widget_bus_compact", "preview_widget_next_bus",
                 "preview_widget_bus_schedule", "preview_widget_bus_alarm", "preview_widget_bus_tall"]
all_widget_layouts = widget_layouts + "".join(
    files[f"app/src/main/res/layout/{n}.xml"] for n in preview_names) + files["app/src/main/res/layout/widget_bus_fallback.xml"]
layout_tags = set(re.findall(r"<([A-Za-z][A-Za-z0-9.]*)", all_widget_layouts))
allowed_tags = {"FrameLayout", "LinearLayout", "TextView", "ImageView", "ImageButton", "Chronometer"}
check(layout_tags <= allowed_tags and "<Space" not in all_widget_layouts,
      f"semua layout widget RemoteViews sah tanpa Space: {sorted(layout_tags)}")
for info, preview, desc in [
        ("strip_bus_widget_info", "preview_widget_bus_strip", "widget_strip_description"),
        ("mini_bus_widget_info", "preview_widget_bus_mini", "widget_mini_description"),
        ("compact_bus_widget_info", "preview_widget_bus_compact", "widget_compact_description"),
        ("next_bus_widget_info", "preview_widget_next_bus", "widget_description"),
        ("schedule_bus_widget_info", "preview_widget_bus_schedule", "widget_schedule_description"),
        ("alarm_bus_widget_info", "preview_widget_bus_alarm", "widget_alarm_description")]:
    info_xml = files[f"app/src/main/res/xml/{info}.xml"]
    preview_xml = files[f"app/src/main/res/layout/{preview}.xml"]
    check(f'android:previewLayout="@layout/{preview}"' in info_xml
          and f'android:description="@string/{desc}"' in info_xml
          and desc in widget_strings and ("15:15" in preview_xml or "15:20" in preview_xml),
          f"preview dan deskripsi {info} tampil bercontoh")
check("onEnabled" in widget_base and "onAppWidgetOptionsChanged" in widget_base
      and "safeBuildViews" in widget_base and "widget_bus_fallback" in widget_base,
      "widget lama terisi saat aktif/resize dan fallback gelap")
check(not any(f'android:autoSizeMinTextSize="{n}sp"' in all_widget_layouts
              for n in ["8", "9", "9.4", "9.8", "10.1", "10.9"]),
      "tidak ada auto-size widget yang mengecilkan teks di bawah 11sp")
compact_preview = files["app/src/main/res/layout/preview_widget_bus_compact.xml"]
check('android:textSize="26sp"' in compact_xml and 'android:textSize="32sp"' in compact_xml
      and 'android:textSize="13.5sp"' in compact_xml and compact_xml.count("<TextView") == 5
      and compact_preview.index("511번") < compact_preview.index("대소 → 성본")
      and "ImageButton" not in compact_preview
      and 'android:textSize="26sp"' in compact_preview
      and 'android:textSize="32sp"' in compact_preview,
      "preview 2x2 mengikuti nomor bus/jam besar tanpa ikon")

# v3.20 kartu cuaca: gradasi langit + adegan per keadaan, chip tombol tetap.
widget_bg = files["app/src/main/res/drawable/widget_bg.xml"]
widget_panel_button = files["app/src/main/res/drawable/widget_panel_button.xml"]
check("drawWeatherCard(context, variant)" in widget_base
      and "skyColors" in widget_base and "LinearGradient" in widget_base
      and "--text-main: #f3f6fa" in css and "--text-muted: #9fb0c5" in css
      and "--accent-kakao: #f5d800" in css,
      "bitmap widget langit cuaca gradasi, teks putih/muted/kuning tetap")
check("Sailfish" not in widget_base + all_widget_layouts
      and all_widget_layouts.count("Panel aplikasi Eumseong Bus Radar") == 8
      and widget_strings.count("kartu cuaca interaktif") == 7,
      "tujuh widget, preview, dan deskripsi kartu cuaca interaktif")
check("#182434" in widget_bg and "#24FFFFFF" in widget_bg
      and 'android:radius="24dp"' in widget_bg and "<solid" in widget_bg
      and "<gradient" not in widget_bg,
      "preview/fallback widget panel navy datar aplikasi membulat 24dp")
check("widget_panel_button" not in all_widget_layouts and "ImageButton" not in all_widget_layouts,
      "v3.25 tujuh widget tanpa tombol refresh/alarm")
check(all(color in all_widget_layouts for color in ["#FFFFFF", "#D9EAF8", "#FFD54A"]),
      "teks widget putih bersih, label biru muda, jam kuning hangat v3.25")
check(max(640*112, 320*112, 320*320, 280*420, 546*256, 546*250) <= 140000
      and "640" in widget_base and "546" in widget_base and "320" in widget_base,
      "bitmap kartu cuaca tujuh varian aman di bawah 140000 piksel")

# Rute widget: simulasi pemadatan seluruh 176 jadwal pada lebar isi
# minimum nyata tiap varian. Rute utama tidak boleh memakai ellipsize;
# 2x2/lebar/alarm dua baris eksplisit agar launcher tidak memotongnya.
def route_parts(bus_no, route):
    short_bus = bus_no.replace("시외버스", "시외").replace("시내버스", "시내")
    prefix = f"{short_bus} · " if short_bus else ""
    if "→" not in route:
        return prefix, route, "", False
    origin, rest = [x.strip() for x in route.split("→", 1)]
    origin = re.split(r"[/·]", re.sub(r"\([^)]*\)", "", origin).strip())[0].strip().replace("무극터미널", "무극")
    tokens = []
    for token in re.split(r"[→·,]", re.sub(r"\([^)]*\)", "", rest)):
        stop = token.replace("경유", "").replace("공휴일운행안함", "공휴일 없음").strip()
        if stop:
            tokens.append(stop)
    return prefix, origin, (tokens[-1] if tokens else ""), "성본" in tokens

def compact_bus_no(bus_no):
    clean = bus_no.replace("시외버스", "시외").replace("시내버스", "시내").strip()
    return clean or "Bus"

def compact_bus_no_size(bus_no):
    return 19 if len(compact_bus_no(bus_no)) >= 5 else 23

def compact_route_only(route):
    _, origin, last, has_seongbon = route_parts("", route)
    first = origin + " → 성본" if has_seongbon and origin != "성본" and last != "성본" else origin
    return first + "\n→ " + last if last and last != origin else first

def compact_route(bus_no, route):
    prefix, origin, last, has_seongbon = route_parts(bus_no, route)
    first = prefix + origin
    if has_seongbon and origin != "성본" and last != "성본" and last and last != origin:
        return first + "\n성본 → " + last
    if last and last != origin:
        return first + "\n→ " + last
    return first

def short_route(bus_no, route, include_final=True):
    prefix, origin, last, has_seongbon = route_parts(bus_no, route)
    out = prefix + origin
    if has_seongbon and origin != "성본" and last != "성본":
        out += " → 성본"
    if include_final and last and last != origin:
        out += " → " + last
    return out

def format_route(origin, stops):
    origin, stops = origin.strip(), stops.strip()
    if stops.startswith(origin + "·"):
        stops = stops[len(origin) + 1:].strip()
    elif stops.startswith(origin + " "):
        stops = stops[len(origin) + 1:].strip()
    return f"{origin} → {stops}" if stops else origin

def text_width_dp(text, sp=16.0):
    width = 0.0
    for ch in text:
        if ch == " ":
            width += 4.5
        elif ch == "·":
            width += 5.0
        elif ch == "→":
            width += 14.0
        elif ch.isdigit():
            width += 9.0
        elif ord(ch) >= 0xAC00:
            width += 16.0
        else:
            width += 8.0
    return width * sp / 16.0

def route_fits(text, sp, max_width):
    return "…" not in text and all(text_width_dp(line, sp) <= max_width
                                    for line in text.split("\n"))

route_inputs = [(x.get("busNo", ""), format_route(x.get("origin", ""), x.get("stops", "")))
                for x in schedules]
compact_routes = [compact_route(bus, route) for bus, route in route_inputs]
compact_bus_numbers = [compact_bus_no(bus) for bus, _ in route_inputs]
compact_routes_only = [compact_route_only(route) for _, route in route_inputs]
anchor_routes = [short_route(bus, route, False) for bus, route in route_inputs]
final_routes = [short_route(bus, route, True) for bus, route in route_inputs]
check(compact_bus_no("511번") == "511번"
      and compact_route_only("대소 → 성본 → 무극") == "대소 → 성본\n→ 무극",
      "contoh screenshot 511 nomor besar terpisah, rute 2x2 utuh tanpa nomor dobel")
check(all(route_fits(bus, compact_bus_no_size(bus), 77) for bus in compact_bus_numbers),
      f"seluruh {len(compact_bus_numbers)} nomor bus 2x2 utuh pada area 77dp di samping tombol "
      f"(terlebar: {max(compact_bus_numbers, key=lambda b: text_width_dp(b, compact_bus_no_size(b)))!r})")
check(all(route_fits(route, 13.5, 130) and route.count("\n") <= 1 for route in compact_routes_only),
      f"seluruh {len(compact_routes_only)} rute 2x2 tanpa nomor utuh dua baris pada lebar isi 130dp "
      f"(terlebar: {max(compact_routes_only, key=lambda r: max(text_width_dp(l, 13.5) for l in r.split(chr(10))))!r})")
check(all(bus not in route for bus, route in zip(compact_bus_numbers, compact_routes_only)),
      "rute 2x2 tidak mengulang nomor bus")
check(route_fits("15:20", 32, 130) and route_fits("Tiba Seongbon ±15:27", 12, 130),
      "jam berangkat 32sp dan jam tiba 12sp 2x2 utuh pada lebar isi 130dp")
check(all(route_fits(route, 16, 126) and route.count("\n") <= 1 for route in compact_routes),
      "rute padat varian lebar/alarm tetap utuh dua baris pada lebar isi 126dp")
check(all(route_fits(route, 16, 122) for route in compact_routes),
      "seluruh rute lebar/alarm utuh pada lebar isi 122dp sesudah tombol")
check(all(route_fits(route, 12, 130) for route in anchor_routes),
      "seluruh rute mini asal-Seongbon utuh pada lebar isi 130dp")
check(all(route_fits(route, 13, 138) for route in anchor_routes),
      "seluruh rute strip asal-Seongbon utuh pada lebar isi 138dp sesudah tombol")
check(all(route_fits(route, 12, 198) for route in final_routes),
      "seluruh rute tiga-bus utuh pada lebar isi 198dp dengan auto-size minimum 12sp")
route_layout_names = ["widget_bus_strip", "widget_bus_mini", "widget_bus_compact",
                      "widget_next_bus", "widget_bus_schedule", "widget_bus_alarm",
                      "preview_widget_bus_strip", "preview_widget_bus_mini",
                      "preview_widget_bus_compact", "preview_widget_next_bus",
                      "preview_widget_bus_alarm"]
route_ids = ["widget_strip_route", "widget_mini_route", "widget_compact_route",
             "widget_route", "widget_alarm_route", "widget_schedule_row_1",
             "widget_schedule_row_2", "widget_schedule_row_3"]
route_lines = []
for name in route_layout_names:
    for line in files[f"app/src/main/res/layout/{name}.xml"].splitlines():
        if any(route_id in line for route_id in route_ids) or "900번" in line or "511번" in line or "대소 → 성본" in line:
            route_lines.append(line)
check(route_lines and all("ellipsize" not in line for line in route_lines),
      "semua rute utama dan preview widget tanpa ellipsize")
mini_xml = files["app/src/main/res/layout/widget_bus_mini.xml"]
check('android:minWidth="110dp"' in files["app/src/main/res/xml/mini_bus_widget_info.xml"]
      and 'android:minHeight="40dp"' in files["app/src/main/res/xml/mini_bus_widget_info.xml"]
      and 'android:paddingTop="34dp"' not in mini_xml
      and mini_xml.index("widget_mini_route") < mini_xml.index("widget_mini_primary_time")
      and "ImageButton" not in mini_xml,
      "mini benar-benar 2x1, rute lalu jam di bawahnya tanpa ikon")
check(all(text_width_dp(route, 12) <= 162
          and max(text_width_dp(token, 12) for token in route.split()) <= 81
          for route in anchor_routes),
      "seluruh rute mini asal-Seongbon utuh membungkus dua baris pada lebar 81dp")
check("compactRouteLine(busNo, route)" in widget_base
      and "shortRouteLine(busNo, route, false)" in widget_base
      and "BusWidgetProviderBase.shortRouteLine" in files["app/src/main/java/id/eumseong/busradar/MainActivity.java"],
      "semua varian memakai rute padat, bukan rute mentah panjang")
check('passed ? "Sudah lewat" : primaryLabel' in widget_base,
      "status sudah lewat 2x2 di label, bukan memanjangkan rute")

# v3.17 anti-regresi: RemoteViews tidak mendukung plain <View> spacer
# (widget 2x3 putih kosong) dan header compact harus menampung tombol 32dp.
_layouts = list(pathlib.Path("app/src/main/res/layout").glob("*.xml"))
check(all("<View " not in f.read_text() for f in _layouts),
      "tidak ada spacer <View> di layout widget (RemoteViews)")
check('android:layout_height="34dp"' in files["app/src/main/res/layout/widget_bus_compact.xml"],
      "header compact 34dp menampung tombol 32dp tanpa kepotong")
check('android:paddingEnd="72dp"' not in files["app/src/main/res/layout/widget_bus_strip.xml"],
      "rute strip lebar penuh tanpa tombol overlay")

tall_layout = files["app/src/main/res/layout/widget_bus_tall.xml"]
check('android:textSize="25sp"' in tall_layout and "ImageButton" not in tall_layout and "21f" in widget_base, "nomor bus tall lebar penuh (25sp/21sp empat digit, tanpa ikon)")

check(all(c in "".join(files.values()) for c in ["#FFFFFF", "#D9EAF8", "#FFD54A", "shadowColor", "sans-serif-medium"])
      and "#9FB0C5" not in "".join(files[f"app/src/main/res/layout/{n}.xml"] for n in ["widget_bus_tall","widget_bus_compact","widget_bus_mini","widget_next_bus"]),
      "v3.25 tipografi widget terang tidak kusam, bayangan teks, warna tidak nabrak")

# Simulasi lebar teks widget 2 sel (sel nyata vivo ~148dp, isi ~132dp;
# v3.25 tanpa ikon: ruang nomor lebar penuh ~132dp tall, ~130dp compact). Lebar glyph perkiraan em:
def _w(text, sp):
    total = 0.0
    for ch in text:
        if ch.isdigit(): total += 0.58
        elif "\uac00" <= ch <= "\ud7a3": total += 1.0
        elif ch == " ": total += 0.30
        elif ch in "→±": total += 0.80
        elif ch == ":": total += 0.30
        else: total += 0.52
    return total * sp
for label, text, sp, avail in [
    ("tall 500번 25sp", "500번", 25, 132),
    ("tall 1234번 21sp", "1234번", 21, 132),
    ("compact 500번 26sp", "500번", 26, 130),
    ("compact 1234번 22sp", "1234번", 22, 130),
    ("tall rute satu baris 14sp", "대소 → 성본 → 무극", 14, 132),
    ("tall rute panjang 11.5sp", "도청2리 → 성본 → 대소", 11.5, 132),
    ("tall tiba auto-size ~12.5sp", "Tiba Seongbon ±16:07", 12.5, 132),
    ("compact tiba 12sp", "Tiba Seongbon ±16:07", 12, 130),
]:
    check(_w(text, sp) <= avail, f"simulasi {label}: {_w(text, sp):.0f}dp <= {avail}dp")

# v3.22 anti-regresi jam utama terpotong mode tiba acuan (±09:42 tampil
# ±09:4 di v3.21) dan cuaca hujan biru referensi.
check("primaryTimeTextSize" in widget_base and "COMPLEX_UNIT_DIP" in widget_base
      and "longTime ? 35f : 44f" in widget_base
      and "longTime ? 27f : 32f" in widget_base
      and "longTime ? 19f : 24f" in widget_base,
      "jam utama sadar-panjang per varian dalam DIP (6 karakter mengecil)")
check('android:autoSizeMaxTextSize="44sp"' in tall_layout
      and 'android:autoSizeMinTextSize="30sp"' in tall_layout
      and 'android:autoSizeMaxTextSize="32sp"' in compact_xml,
      "layout jam utama match_parent + auto-size pengaman kedua")
check("drawReferenceCloud" in widget_base and "overlayAlpha" in widget_base
      and "Color.rgb(70, 108, 148)" in widget_base
      and "Color.rgb(122, 156, 188)" in widget_base,
      "hujan biru medium terang + awan kecil elegan seperti widget referensi")
for label, text, sp, avail in [
    ("tall berangkat 09:20 44", "09:20", 44, 132),
    ("tall tiba ±09:42 35", "±09:42", 35, 132),
    ("tall tiba terpanjang ±23:59 35", "±23:59", 35, 132),
    ("compact berangkat 09:20 32", "09:20", 32, 130),
    ("compact tiba ±09:42 27", "±09:42", 27, 130),
    ("mini berangkat 09:20 24", "09:20", 24, 70),
    ("mini tiba ±09:42 19", "±09:42", 19, 70),
    ("lebar tiba ±09:42 22 setengah kolom", "±09:42", 22, 110),
]:
    check(_w(text, sp) <= avail, f"simulasi {label}: {_w(text, sp):.0f}dp <= {avail}dp")
check(_w("±09:42", 44) > 132, "bukti bug lama: ±09:42 pada 44 melebihi lebar isi tall 132dp")

print("=== Gerbang pra-push Eumseong Bus Radar ===")
for msg in oks:
    print("  ok ", msg)
for msg in errors:
    print("  GAGAL", msg)
if errors:
    print(f"\nHasil: GAGAL — {len(errors)} masalah.")
    sys.exit(1)

print("\nHasil: LOLOS — aman untuk push / build APK.")

# v3.4 anti-regresi background ramai dan font gede bertumpuk (appended checks run after print guard? no: inserted before final print by placement below)
