# Eumseong Bus Radar

Jadwal bus koridor 대소·성본·무극·진천, alarm, peta hub, pencarian, dan cuaca live mengikuti GPS dengan fallback Eumseong.

## v3.2

- APK fullscreen immersive seperti Teman Saenghwal: status bar dan navigation bar tersembunyi, konten sampai tepi layar, geser tepi menampilkan bar sementara, dock tetap aman dari gesture bar.
- Judul header utuh tanpa ellipsis; tipografi isi, label, angka, dan tombol naik skala seimbang dengan kartu.
- Hero bus berikutnya menampilkan rute, Berangkat asal, Tiba acuan, hitung mundur berlabel, status alarm, dan bus cadangan.
- Kartu jadwal membedakan Berikutnya, Segera, Sekarang, Sudah lewat, dan Alarm aktif.
- Tab Peta Hub dirapatkan: chip simpul dan tombol Terhubung ke menjadi pil 46px berteks besar, kartu simpul/koridor padding rapat, isi lebih banyak terlihat tanpa terasa sempit.
- Empat varian widget Android terdeteksi terpisah: Ringkas 2×2, Lebar 4×2, Tiga Bus 4×3, dan Alarm Besar. Semua menampilkan jam berangkat asal dan jam tiba acuan berlabel.
- Pengaturan Widget Layar Utama memilih acuan utama widget: jam berangkat asal (bawaan) atau jam tiba halte acuan; pilihan tersimpan dan langsung memperbarui widget.
- Batas widget: hitung mundur Chronometer berjalan tanpa membuka aplikasi, tetapi widget tidak mengambil jadwal sendiri. Setelah bus lewat, buka aplikasi agar bus berikutnya dimuat; pembaruan berkala Android minimal 30 menit dan tidak dijamin tepat waktu.
- APK: `Eumseong-Bus-Radar-v3.2.apk`, versionCode 14, package `id.eumseong.busradar`.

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
