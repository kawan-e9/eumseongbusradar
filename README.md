# Eumseong Bus Radar

Jadwal bus koridor 대소·성본·무극·진천, alarm, peta hub, pencarian, dan cuaca live mengikuti GPS dengan fallback Eumseong.

## v3.0

- Modular: `index.html`, `style.css`, `app.js`, `sky.js`.
- Daftar tidak lagi dibangun ulang tiap detik; hanya hitung mundur yang diperbarui.
- Panel pengaturan alarm hidup dan tersimpan.
- Satu sistem cuaca Open-Meteo, refresh sekitar 10 menit.
- Tombol Home/kembali ke atas, anti-putih overscroll, target sentuh minimal 44px.
- Back Android menutup panel/modal dulu.
- Gerbang pra-push: `python3 tools/cek.py`.
- APK: `Eumseong-Bus-Radar-v3.0.apk`, versionCode 12, package `id.eumseong.busradar`.
