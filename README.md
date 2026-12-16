# Eumseong Bus Radar

## v3.24

- Pola izin optimal jujur: hanya izin yang benar dipakai fitur. Ditambah `POST_NOTIFICATIONS` (notifikasi alarm bus kini native lewat jembatan Android, karena WebView tidak punya Notification API), `VIBRATE` (getar alarm), `ACCESS_NETWORK_STATE` (cek online sebelum ambil cuaca Open-Meteo, offline memakai cache), dan `WAKE_LOCK` (tahan CPU maks 15 detik saat thread cuaca widget jalan agar tidak tertidur layar mati).
- Sudah ada sebelumnya dan dipertahankan: `INTERNET` (cuaca/web), `RECEIVE_BOOT_COMPLETED` (widget hidup sesudah restart), `SCHEDULE_EXACT_ALARM` + `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` (widget per menit), lokasi presisi/perkiraan (GPS peta), `WRITE_EXTERNAL_STORAGE` maks Android 9 (ekspor file lama).
- Tidak diminta karena tidak dipakai: lokasi latar belakang, foreground service, kamera/mikrofon/kontak, dan sejenisnya.
- Panduan izin di aplikasi diperluas mencakup semua izin yang perlu tindakan pengguna: alarm exact, baterai "Tidak dibatasi", notifikasi, dan lokasi; bisa ditunda 7 hari. Izin normal otomatis dari sistem.
- Ditandatangani kunci tetap yang sama dengan v3.20–v3.23, bisa ditimpa langsung tanpa uninstall.
- APK: `Eumseong-Bus-Radar-v3.24.apk`, versionCode 36, package `id.eumseong.busradar`.

## v3.23

- Perbaikan bug uji v3.22 di HP nyata: widget masih tidak berganti sendiri, hanya segar saat aplikasi dibuka. Penyebab paling mungkin: izin `SCHEDULE_EXACT_ALARM` tidak dideklarasikan sehingga alarm per menit selalu inexact dan ditunda hemat baterai vivo/Doze; rantai alarm satu-kali yang mati tidak ada yang menghidupkan lagi.
- Tiga lapis penjadwalan: alarm per menit (exact bila diizinkan), heartbeat alarm berulang 15 menit, dan JobScheduler periodik persisten 15 menit yang hidup sesudah boot. Receiver menjadwalkan tick berikutnya sebelum refresh agar rantai tidak mati karena refresh gagal.
- Panduan izin di aplikasi: bila alarm exact/baterai belum diizinkan, aplikasi menawarkan membuka pengaturan izin alarm dan baterai ("Tidak dibatasi"); bisa ditunda 7 hari.
- Widget menampilkan indikator jam update terakhir (↻HH:MM) sebagai bukti berganti sendiri.
- Ditandatangani kunci tetap yang sama dengan v3.20–v3.22, bisa ditimpa langsung tanpa uninstall.
- APK: `Eumseong-Bus-Radar-v3.23.apk`, versionCode 35, package `id.eumseong.busradar`.

## v3.22

- Perbaikan jam besar widget terpotong pada mode jam tiba halte acuan (tampil ±09:4, seharusnya ±09:42): ukuran jam utama kini sadar-panjang per varian (Tinggi 44→35, Ringkas 32→27, Mini 24→19 untuk jam 6 karakter berawalan ±) memakai DIP agar skala font perangkat tidak membesarkannya melewati kartu, plus auto-size layout sebagai pengaman kedua; jam tiba varian Lebar juga disesuaikan.
- Cuaca widget diselaraskan dengan widget cuaca referensi pengguna: hujan gradasi biru medium terang dengan rintik halus dan satu awan kecil elegan di kanan atas, tanpa label nama cuaca/suhu; teks bus tetap terbaca.
- APK: `Eumseong-Bus-Radar-v3.22.apk`, versionCode 34, package `id.eumseong.busradar`. Kunci tanda tangan sama dengan v3.20/v3.21, bisa ditimpa langsung.

## v3.21

- Cuaca widget simpel gaya iPhone weather: tanpa label nama cuaca/suhu, awan tipis di tepi atas, hujan rintik kecil, salju keping kecil, kabut pita tipis, petir kilat kecil, matahari/bulan kecil; teks bus tetap jelas. Kunci tanda tangan sama dengan v3.20, bisa ditimpa langsung.
- APK: `Eumseong-Bus-Radar-v3.21.apk`, versionCode 33, package `id.eumseong.busradar`.

## v3.20

- Cuaca interaktif di ketujuh widget: kartu berubah mengikuti cuaca Daeso/Eumseong (cerah, mendung, kabut, hujan berbintik, salju, petir, malam berbintang) dari Open-Meteo native, cache 30 menit, update mengikuti refresh per menit tanpa membuka aplikasi; offline memakai cache terakhir.
- APK: `Eumseong-Bus-Radar-v3.20.apk`, versionCode 32, package `id.eumseong.busradar`.

## v3.19

- Widget kini menghitung ulang bus berikutnya secara native dari jadwal tertanam dan refresh tiap pergantian menit lewat alarm, termasuk sesudah boot, ganti jam/zona waktu, dan update APK — tidak lagi tertinggal bila aplikasi tidak dibuka. Desain dan ketujuh varian widget tidak berubah.
- APK: `Eumseong-Bus-Radar-v3.19.apk`, versionCode 31, package `id.eumseong.busradar`.

## v3.18

- Nomor bus widget 2x3 tidak kepotong lagi (22sp, empat digit 17.5sp, tombol 32dp), rute dan teks tiba satu baris rapi; simulasi nomor 4 digit utuh di 2x3 dan 2x2.
- APK: `Eumseong-Bus-Radar-v3.18.apk`, versionCode 30, package `id.eumseong.busradar`.

## v3.17

- Widget 2x3 diperbaiki (spacer RemoteViews), ikon 2x2 tidak kepotong, audit semua varian widget.
- APK: `Eumseong-Bus-Radar-v3.17.apk`, versionCode 29, package `id.eumseong.busradar`.

## v3.16

- Widget ketujuh Tinggi 2×3 (110×180dp): nomor bus besar sebaris tombol refresh/alarm 36dp, rute utuh, jam berangkat 44sp, dan jam tiba acuan mengisi penuh tiga sel, lengkap dengan preview dan deskripsi sendiri. Sekarang tujuh varian widget: Strip 4×1, Mini 2×1, Ringkas 2×2, Tinggi 2×3, Lebar 4×2, Tiga Bus 4×3, dan Alarm 4×2. Tombol refresh/alarm Ringkas, Mini, dan Strip dinaikkan menjadi 32dp agar lebih mudah diketuk, dan semua widget diberi batas resize maksimum (`maxResizeWidth`/`maxResizeHeight`) agar tidak membesar tanpa batas saat di-resize. Tekstur panel navy aplikasi dalam dipertahankan.
- APK: `Eumseong-Bus-Radar-v3.16.apk`, versionCode 28, package `id.eumseong.busradar`.

## v3.15

- Ukuran semua widget disesuaikan dengan namanya memakai ukuran sel Android 70×sel−30dp: Strip 4×1 (250×40dp), Mini 2×1 (110×40dp), Ringkas 2×2 (110×110dp), Lebar 4×2 (250×110dp), Tiga Bus 4×3 (250×180dp), dan Alarm 4×2 (250×110dp), termasuk batas resize. Minimum Ringkas lama 150×170dp yang memaksa launcher memberi ruang setara 3×3 dibuang; layout 2×2 dirapatkan agar nomor bus besar sebaris refresh/alarm, rute dua baris, jam berangkat besar, dan jam tiba tetap utuh di sel 2×2 sebenarnya. Mini 2×1 juga dirombak agar tidak lagi setinggi 110dp. Tekstur panel navy aplikasi dalam dipertahankan.
- APK: `Eumseong-Bus-Radar-v3.15.apk`, versionCode 27, package `id.eumseong.busradar`.

## v3.14

- Widget Ringkas 2×2 dirombak sesuai hierarki utama: nomor bus besar 26sp di baris atas kiri, sebaris tombol refresh dan alarm di kanan; rute utuh tanpa nomor dobel di bawahnya, misalnya `511번` / `대소 → 성본` / `→ 무극`. Jam berangkat diperbesar menjadi 38sp sebagai elemen utama kedua, label dan jam tiba lebih kecil tetapi tetap utuh terbaca. Nomor empat digit menyesuaikan ukuran agar tidak terpotong. Tekstur panel navy aplikasi dalam dipertahankan.
- APK: `Eumseong-Bus-Radar-v3.14.apk`, versionCode 26, package `id.eumseong.busradar`.

## v3.13

- Rute widget tidak lagi terpotong ellipsis: 2×2, lebar, dan alarm memakai dua baris eksplisit nomor bus + asal lalu Seongbon → tujuan akhir, misalnya `511번 · 대소` / `성본 → 무극`. Strip dan mini cukup nomor bus, asal, dan Seongbon. Semua rute utama dan preview tanpa `ellipsize`; tekstur panel navy aplikasi dalam dipertahankan.
- APK: `Eumseong-Bus-Radar-v3.13.apk`, versionCode 25, package `id.eumseong.busradar`.

## v3.12

- Tekstur semua enam widget disamakan dengan aplikasi dalamnya: panel navy datar `#182434`, border putih 14%, tombol chip `#1E2C40`, teks `#F3F6FA`/`#9FB0C5`, dan aksen kuning `#F5D800`. Efek cahaya, sheen diagonal, specular, highlight tepi mencolok, dan frost glass OriginOS dibuang. Isi tetap simpel nomor bus, rute, dan jam; 2×2 besar utuh tanpa ellipsis.
- APK: `Eumseong-Bus-Radar-v3.12.apk`, versionCode 24, package `id.eumseong.busradar`.

## v3.11

- Background semua enam widget menjadi glass OriginOS kaca buram murni dan statis: gradasi abu-biru translusen halus, lapisan frost, kilau diagonal sangat tipis, highlight tepi, sudut membulat, tombol kaca, dan bayangan dalam tipis. Adegan interaktif cuaca/jam dibuang total dari widget: tanpa matahari/bulan, awan, hujan, salju, kabut, bintang, atau gradasi langit cuaca; payload widget tidak lagi membawa data cuaca. Isi tetap simpel nomor bus, rute, dan jam. Rute 2×2 selalu dipadatkan menjadi asal, Seongbon bila dilewati, dan tujuan akhir, misalnya `900번 · 무극 → 성본 → 진천`, utuh tanpa ellipsis.
- APK: `Eumseong-Bus-Radar-v3.11.apk`, versionCode 23, package `id.eumseong.busradar`.

## v3.10

- Background semua enam widget diganti dari Sailfish menjadi glass ala OriginOS interaktif, khusus widget: kaca buram translusen elegan, highlight tepi halus, sudut membulat, kilau diagonal, dan bayangan dalam sangat tipis. Di dalam kaca, gradasi langit serta cahaya matahari/bulan berubah mengikuti jam; awan, hujan, salju, kabut, dan bintang tampil sangat samar mengikuti cuaca, tanpa teks cuaca/suhu/lokasi/live. Isi tetap simpel nomor bus, rute, dan jam; 2×2 besar utuh, tanpa garis rute atau informasi dobel.
- APK: `Eumseong-Bus-Radar-v3.10.apk`, versionCode 22, package `id.eumseong.busradar`.

## v3.9

- Widget Ringkas 2×2 diperbaiki: elemen `Space` bukan RemoteViews yang membuat preview kosong dan widget tidak dapat ditambahkan dibuang. Semua enam varian kini memakai layout RemoteViews sah, preview khusus bercontoh terbaca, dan deskripsi per varian. Widget 2×2 dirombak besar: rute ringkas 16sp, label 13sp, jam berangkat 34sp, jam tiba 15sp, tombol refresh/alarm di baris sendiri. Background Sailfish simpel, tanpa garis rute, tanpa dobel, tanpa teks cuaca.
- APK: `Eumseong-Bus-Radar-v3.9.apk`, versionCode 21, package `id.eumseong.busradar`.

Jadwal bus koridor 대소·성본·무극·진천, alarm, peta hub, pencarian, dan cuaca live mengikuti GPS dengan fallback Eumseong.

## v3.8

- Semua enam widget disederhanakan: garis rute/progress bar bawah dan label titik halte dibuang, informasi dobel seperti “Menuju berangkat” + jam berangkat, hitung mundur di varian non-alarm, status alarm berulang, dan hint dibuang. Isi inti hanya nomor bus, rute, jam berangkat asal, dan jam tiba acuan; varian tiga bus hanya daftar tiga bus, varian alarm hitung mundur utama plus satu baris berangkat/tiba. Background tetap ambience Sailfish visual saja tanpa teks cuaca/suhu/lokasi/live.
- APK: `Eumseong-Bus-Radar-v3.8.apk`, versionCode 20, package `id.eumseong.busradar`.

## v3.7

- Widget disederhanakan: keterangan cuaca, suhu, lokasi cuaca, dan live/cache dibuang dari semua enam varian dan preview. Ambience Sailfish visual saja yang mewakili cuaca/jam; isi widget hanya rute, berangkat asal, tiba acuan, hitung mundur, alarm, dan progress bar tipis.
- APK: `Eumseong-Bus-Radar-v3.7.apk`, versionCode 19, package `id.eumseong.busradar`.

## v3.6

- Kolom hitung mundur kartu jadwal dilebarkan agar “Dalam 3j 29m” dan sejenisnya tidak menabrak “Tiba Seongbon”.
- Header diturunkan sedikit dengan safe-area atas agar judul tidak tertutup punch hole kamera pada APK fullscreen.
- APK: `Eumseong-Bus-Radar-v3.6.apk`, versionCode 18, package `id.eumseong.busradar`.

## v3.5

- Strip biru/cyan vertikal di tepi kiri kartu jadwal dihilangkan; kartu Berikutnya cukup border kuning dan label Berikutnya.
- Header dirombak: judul Eumseong Bus Radar utuh, tidak tertutup tombol jam/mata/matahari pada lebar 360/412px.
- APK: `Eumseong-Bus-Radar-v3.5.apk`, versionCode 17, package `id.eumseong.busradar`.

## v3.4

- Widget background Sailfish gelap simpel, progress bar tipis tanpa gambar bus, teks kontras tinggi.
- Tipografi kartu jadwal dan filter dirapikan di 360/412px.

- Strip kuning fullscreen dibuang: toast kuning yang tersembunyi kini benar-benar tidak terlihat dan tidak mengintip dari safe-area atas; fullscreen immersive dan dock aman dipertahankan.
- Header subjudul 대소·성본·무극·진천 tetap satu baris, judul utuh, tipografi seimbang.
- Peta Hub menjadi peta vektor SVG interaktif offline: 17 simpul pada koordinat geografis perkiraan wilayah, pan, zoom cubit/tombol/roda, label awal tidak bertumpuk, kontrol/panel/legenda terpisah di bawah peta.
- Ketuk simpul menampilkan koridor, bus berikutnya dari jadwal, tombol jadikan awal/tujuan, jadwal, dan KakaoMap. Awal-tujuan memakai Dijkstra berbobot menit ruas, menyorot jalur/transit, dan menampilkan estimasi perjalanan di luar waktu tunggu.
- GPS pengguna dan simpul terdekat tampil bila izin diberikan; tanpa GPS peta tetap berfungsi. Marker bus adalah estimasi dari jadwal, bukan GPS bus sebenarnya. Koordinat simpul adalah perkiraan pusat wilayah/halte, bukan survei titik tiang halte; KakaoMap dipakai untuk navigasi presisi.
- Enam varian widget: Strip 4×1, Mini 2×1, Ringkas 2×2, Lebar 4×2, Tiga Bus 4×3, Alarm 4×2. Background bitmap native mengikuti cuaca dan adegan bus Daeso–Seongbon–Mugeuk mengikuti progres jadwal; tombol refresh menggambar ulang, tombol alarm membuka Tersimpan/alarm, ketuk widget membuka aplikasi.
- Batas widget: RemoteViews bukan animasi 60fps. Adegan diperbarui saat data/cuaca berubah, refresh ditekan, aplikasi dibuka, dan pembaruan berkala Android minimum 30 menit; Chronometer tetap berjalan.
- Semua ikon web SVG dan ikon/adegan widget vektor/bitmap native; emoticon/emoji dilarang oleh `tools/cek.py`.
- APK: `Eumseong-Bus-Radar-v3.4.apk`, versionCode 16, package `id.eumseong.busradar`.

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
