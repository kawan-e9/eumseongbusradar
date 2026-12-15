#!/usr/bin/env python3
"""Gerbang pra-push Eumseong Bus Radar v3.0."""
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
             "app/src/main/res/values/strings.xml", "README.md"]:
    path = ROOT / name
    check(path.exists(), f"berkas {name} ada")
    files[name] = path.read_text(errors="replace") if path.exists() else ""

html, css, js, sky = files["index.html"], files["style.css"], files["app.js"], files["sky.js"]
check("./style.css?v=3.0" in html and "./sky.js?v=3.0" in html and "./app.js?v=3.0" in html,
      "index memuat style/sky/app v3.0")
check("<style>" not in html and html.count("<script") == 3, "index modular tanpa style/script besar sebaris")
check('APP_VERSION = "3.0"' in js, "APP_VERSION 3.0")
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
check(not (refs - html_ids), f"id dirujuk ada semua (hilang: {sorted(refs - html_ids)})")
handlers = set(re.findall(r'on\w+="([A-Za-z_$][\w$]*)\(', html))
funcs = set(re.findall(r'function\s+([A-Za-z_$][\w$]*)', js))
missing_handlers = sorted(h for h in handlers if h not in funcs and h != "if")
check(not missing_handlers, f"handler ada semua (hilang: {missing_handlers})")
for required in ["leadMinutesInput", "walkBufferInput", "autoArmNextToggle",
                 "autoCleanAlarmToggle", "autoWeekendWarnToggle", "peakDelayToggle",
                 "quickImportBox", "glanceOverlay", "mapHudAlarmBtn", "weatherPill",
                 "homeBtn", "topBtn"]:
    check(required in html_ids, f"panel/tombol {required} hidup")

# Render hemat dan alarm.
check("renderBusList" in js and "listSignatures" in js, "render daftar memakai signature")
check("updateVisibleCountdowns" in js, "hitung mundur diperbarui tanpa rebuild daftar")
check("updateSlide3InteractiveMap" not in js, "interval peta yatim 160ms dibuang")
check("function toggleAlarm" in js and "function runAutomations" in js, "alarm hidup")
check("window.__androidBack" in js, "Back Android menutup panel dulu")
check("overscroll-behavior:none" in css and "100lvh + 288px" in css, "anti-putih overscroll")
check("min-height:44px" in css, "target sentuh minimal 44px")

# Cuaca satu sistem.
check(sky.count("api.open-meteo.com") == 1, "satu fetch Open-Meteo di sky.js")
check("600000" in sky and "sunrise" in sky and "sunset" in sky, "cuaca refresh 10 menit + sunrise/sunset")
check("api.open-meteo.com" not in js, "tidak ada sistem cuaca kedua di app.js")
check("hero-weather" not in html + js + css, "cuaca hero lama dibuang")

# Versi, package, label, cache, build.
manifest = files["app/src/main/AndroidManifest.xml"]
build = files["build-apk.sh"]
check('package="id.eumseong.busradar"' in manifest, "package lama dipertahankan")
check('android:versionCode="12"' in manifest and 'android:versionName="3.0"' in manifest,
      "manifest v3.0 versionCode 12")
check("--version-code 12" in build and '--version-name "3.0"' in build, "build v3.0 versionCode 12")
check("Eumseong-Bus-Radar-v3.0.apk" in build, "nama APK v3.0")
check("Eumseong Bus Radar" in files["app/src/main/res/values/strings.xml"], "label aplikasi")
check("eumseong-bus-radar-v3.0" in files["sw.js"], "cache service worker v3.0")
for asset in ["style.css", "app.js", "sky.js", "schedules.json"]:
    check(asset in files["sw.js"], f"cache memuat {asset}")
    check(asset in build, f"build menyalin {asset}")
check("#0C141D" in files["app/src/main/java/id/eumseong/busradar/MainActivity.java"],
      "notification bar #0C141D")
check("EumseongBusRadarApp/3.0" in files["app/src/main/java/id/eumseong/busradar/MainActivity.java"],
      "UA APK v3.0")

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

print("=== Gerbang pra-push Eumseong Bus Radar ===")
for msg in oks:
    print("  ok ", msg)
for msg in errors:
    print("  GAGAL", msg)
if errors:
    print(f"\nHasil: GAGAL — {len(errors)} masalah.")
    sys.exit(1)
print("\nHasil: LOLOS — aman untuk push / build APK.")
