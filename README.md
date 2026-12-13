# Eumseong Bus Radar

Navigasi bus lokal Eumseong rute Daeso–Seongbon–Mugeuk: jadwal, alarm keberangkatan, dan hari libur Korea.

## Fitur
- 176 jadwal bus koridor Daeso, Seongbon, Mugeuk, Jincheon
- Alarm keberangkatan dengan auto-arm dan auto-clean
- Data jadwal dan hari libur Korea dari schedules.json
- Mode offline PWA

## Struktur
| Bagian | Isi |
|---|---|
| `index.html` | Aplikasi web utama |
| `manifest.json`, `sw.js` | PWA dan cache offline |
| `app/` | Proyek Android (WebView), paket `id.eumseong.busradar` |
| `docs/workflows/` | GitHub Actions build APK dan pemeriksa web |

## Android
Salin file web ke `app/src/main/assets/`, lalu `gradle assembleDebug`
(JDK 17, Android SDK 34). Workflow di `docs/workflows/android.yml`
membangun APK otomatis setelah dipindahkan ke `.github/workflows/`.

Lihat [LICENSE](LICENSE) dan [CHANGELOG.md](CHANGELOG.md).
