# Eumseong Bus Radar

Jadwal bus koridor 대소·성본·무극·진천, alarm, peta hub, pencarian, dan cuaca live mengikuti GPS dengan fallback Eumseong.

## v3.1

- Gulir sentuh diperbaiki: halaman semua tab bisa digeser sampai bawah, header ikut bergulir hilang, dock bawah tetap, anti-putih overscroll tetap.
- Tombol Home melayang dibuang karena dobel fungsi dengan navigasi bawah; hanya tombol kembali ke atas yang dipertahankan.
- APK: `Eumseong-Bus-Radar-v3.1.apk`, versionCode 13, package `id.eumseong.busradar`.
- Widget Android "Bus Berikutnya — Eumseong": rute, jam berangkat, hitung mundur Chronometer, dan alarm aktif. Data diteruskan aplikasi ke widget setiap bus berikutnya/alarm berubah dan aplikasi dibuka; ketuk widget membuka aplikasi. Batas jujur: hitung mundur berjalan tanpa membuka aplikasi, tetapi widget tidak mengambil jadwal sendiri — setelah bus lewat, buka aplikasi agar bus berikutnya dimuat (pembaruan berkala Android minimal 30 menit).

## v3.0

- Modular: `index.html`, `style.css`, `app.js`, `sky.js`.
- Daftar tidak lagi dibangun ulang tiap detik; hanya hitung mundur yang diperbarui.
- Panel pengaturan alarm hidup dan tersimpan.
- Satu sistem cuaca Open-Meteo, refresh sekitar 10 menit.
- Tombol kembali ke atas, anti-putih overscroll, target sentuh minimal 44px.
- Back Android menutup panel/modal dulu.
- Gerbang pra-push: `python3 tools/cek.py`.
- APK: `Eumseong-Bus-Radar-v3.0.apk`, versionCode 12, package `id.eumseong.busradar`.
