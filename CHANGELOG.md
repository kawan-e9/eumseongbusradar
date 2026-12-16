# Changelog

## v3.26 — 16 Desember 2026

- Bus berikutnya di layar kunci. Kit layar kunci vivo hanya menampilkan kit bawaan vivo/sistem dan Android menghapus widget layar kunci sejak 5.0, jadi widget pihak ketiga tidak muncul di daftar "Tambah kit". Jalur paling andal: notifikasi persisten senyap yang tampil penuh di layar kunci (nomor bus, jam berangkat, jam tiba, hitung mundur chronometer), berganti sendiri tiap menit lewat rantai refresh yang sama, bisa dimatikan dari tombol Matikan pada notifikasi atau dialog penjelasan sekali tampil di aplikasi.
- Widget kedelapan kategori keyguard+home_screen (mini 2x1) didaftarkan agar muncul bila HP/launcher mendukung kit pihak ketiga, dan tetap bisa dipasang di layar utama.
- Rantai refresh kini hidup juga untuk notifikasi layar kunci walau tidak ada widget terpasang.
- Ditandatangani kunci tetap yang sama dengan v3.20–v3.25, bisa ditimpa langsung tanpa uninstall.
- APK: `Eumseong-Bus-Radar-v3.26.apk`, versionCode 38, package `id.eumseong.busradar`.

## v3.25 — 16 Desember 2026

- Ikon alarm dan refresh dibuang dari semua varian widget atas permintaan pengguna karena tidak terpakai; ketuk kartu tetap membuka aplikasi dan update widget berjalan otomatis per menit. Ruang yang bebas dipakai nomor bus lebih besar (2x2 26sp/empat digit 22sp, 2x3 25sp/21sp) dan rute lebar penuh tanpa padding cadangan tombol.
- Tulisan widget dibuat lebih bagus dan tidak kusam: teks utama putih bersih #FFFFFF, label biru muda terang #D9EAF8, jam kuning hangat #FFD54A, status hijau mint #6EE7B7, font sans-serif-medium, bayangan teks halus, dan lapisan peredup latar cuaca sedikit diperkuat agar warna tidak nabrak di cerah/hujan/salju.
- Ditandatangani kunci tetap yang sama dengan v3.20–v3.24, bisa ditimpa langsung tanpa uninstall.
- APK: `Eumseong-Bus-Radar-v3.25.apk`, versionCode 37, package `id.eumseong.busradar`.

## v3.24 — 16 Desember 2026

- Pola izin optimal jujur: hanya izin yang benar dipakai fitur. Ditambah `POST_NOTIFICATIONS` (notifikasi alarm bus kini native lewat jembatan Android, karena WebView tidak punya Notification API), `VIBRATE` (getar alarm), `ACCESS_NETWORK_STATE` (cek online sebelum ambil cuaca Open-Meteo, offline memakai cache), dan `WAKE_LOCK` (tahan CPU maks 15 detik saat thread cuaca widget jalan agar tidak tertidur layar mati).
- Sudah ada sebelumnya dan dipertahankan: `INTERNET` (cuaca/web), `RECEIVE_BOOT_COMPLETED` (widget hidup sesudah restart), `SCHEDULE_EXACT_ALARM` + `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` (widget per menit), lokasi presisi/perkiraan (GPS peta), `WRITE_EXTERNAL_STORAGE` maks Android 9 (ekspor file lama).
- Tidak diminta karena tidak dipakai: lokasi latar belakang, foreground service, kamera/mikrofon/kontak, dan sejenisnya.
- Panduan izin di aplikasi diperluas mencakup semua izin yang perlu tindakan pengguna: alarm exact, baterai "Tidak dibatasi", notifikasi, dan lokasi; bisa ditunda 7 hari. Izin normal otomatis dari sistem.
- Ditandatangani kunci tetap yang sama dengan v3.20–v3.23, bisa ditimpa langsung tanpa uninstall.
- APK: `Eumseong-Bus-Radar-v3.24.apk`, versionCode 36, package `id.eumseong.busradar`.

## v3.23 — 16 Desember 2026

- Perbaikan bug uji v3.22 di HP nyata: widget masih tidak berganti sendiri, hanya segar saat aplikasi dibuka. Penyebab paling mungkin: izin `SCHEDULE_EXACT_ALARM` tidak dideklarasikan sehingga alarm per menit selalu inexact dan ditunda hemat baterai vivo/Doze; rantai alarm satu-kali yang mati tidak ada yang menghidupkan lagi.
- Tiga lapis penjadwalan: alarm per menit (exact bila diizinkan), heartbeat alarm berulang 15 menit, dan JobScheduler periodik persisten 15 menit yang hidup sesudah boot. Receiver menjadwalkan tick berikutnya sebelum refresh agar rantai tidak mati karena refresh gagal.
- Panduan izin di aplikasi: bila alarm exact/baterai belum diizinkan, aplikasi menawarkan membuka pengaturan izin alarm dan baterai ("Tidak dibatasi"); bisa ditunda 7 hari.
- Widget menampilkan indikator jam update terakhir (↻HH:MM) sebagai bukti berganti sendiri.
- Ditandatangani kunci tetap yang sama dengan v3.20–v3.22, bisa ditimpa langsung tanpa uninstall.
- APK: `Eumseong-Bus-Radar-v3.23.apk`, versionCode 35, package `id.eumseong.busradar`.

## v3.22 — 16 Desember 2026

- Perbaikan bug uji v3.21: jam besar widget Tinggi terpotong pada mode jam tiba halte acuan (±09:4, seharusnya ±09:42) karena jam 6 karakter pada 44sp melebihi lebar isi dua sel. Ukuran jam utama kini sadar-panjang di semua varian berjam utama (Tinggi 35, Ringkas 27, Mini 19 untuk 6 karakter; ukuran penuh untuk 5 karakter) dalam DIP, layout jam match_parent + auto-size sebagai pengaman, jam tiba Lebar 22 untuk 6 karakter, hitung mundur Alarm match_parent agar auto-size bekerja.
- Cuaca widget dibuat semirip widget cuaca referensi pengguna: hujan biru medium terang (bukan navy gelap), rintik halus tersebar, satu awan kecil elegan kanan atas untuk hujan/mendung/petir, lapisan peredup per keadaan; tetap tanpa label nama cuaca dan suhu, teks bus terbaca.
- Ditandatangani kunci tetap yang sama dengan v3.20/v3.21, bisa ditimpa langsung tanpa uninstall.
- APK: `Eumseong-Bus-Radar-v3.22.apk`, versionCode 34, package `id.eumseong.busradar`.

## v3.21 — 16 Desember 2026

- Cuaca widget dibuat simpel gaya iPhone weather sesudah uji v3.20 terasa terlalu ramai: label nama cuaca dan suhu (mis. "Hujan 3°") dihapus total, awan besar diganti awan tipis memipih di tepi atas, hujan cukup rintik kecil tipis tanpa percikan, salju keping kecil tanpa tumpukan, kabut tiga pita tipis, petir kilat kecil, cerah matahari kecil tanpa sinar, malam bintang halus dan bulan kecil. Gradasi langit diredupkan dan lapisan navy diperkuat agar teks bus terbaca jelas dan tidak bertumpuk.
- Cuaca tetap native Open-Meteo cache 30 menit mengikuti refresh per menit; desain, teks, dan ketujuh varian widget tidak berubah selain latar kartu.
- Ditandatangani kunci tetap yang sama dengan v3.20, jadi bisa ditimpa langsung tanpa uninstall.
- APK: `Eumseong-Bus-Radar-v3.21.apk`, versionCode 33, package `id.eumseong.busradar`.

## v3.20 — 16 Desember 2026

- Cuaca interaktif di semua widget: kartu berubah mengikuti cuaca Daeso/Eumseong hari ini — cerah biru bermatahari, mendung abu berawan, kabut berpita putih, hujan gelap berbintik garis hujan, salju pucat berkeping dan tumpukan salju, petir berawan gelap dengan kilat, malam cerah berbintang dan berbulan; label kecil nama cuaca + suhu di pojok kartu.
- Cuaca native dari Open-Meteo tanpa kunci API, diambil saat refresh widget per menit v3.19 berjalan (cache 30 menit), jadi tidak perlu membuka aplikasi; offline memakai cache terakhir, tanpa cache kartu dasar siang/malam dari jam perangkat. Tombol refresh widget memaksa ambil cuaca terbaru.
- Desain, teks, dan ketujuh varian widget tidak berubah selain latar kartu; lapisan navy tipis menjaga teks tetap terbaca.
- APK: `Eumseong-Bus-Radar-v3.20.apk`, versionCode 32, package `id.eumseong.busradar`.

## v3.19 — 16 Desember 2026

- Perbaikan widget tidak update bila aplikasi tidak diklik (mis. jam 09.00 widget masih jam 07.00): data widget sebelumnya hanya ditulis JavaScript WebView saat aplikasi dibuka, sedangkan update berkala Android (minimum 30 menit) hanya menggambar ulang data lama.
- Kini bus berikutnya dihitung ulang native dari `schedules.json` tertanam dengan aturan koridor, arah, jam sibuk, dan titik acuan yang sama; pengaturan, jadwal kustom, dan alarm disinkronkan aplikasi ke native.
- Alarm refresh tiap pergantian menit (exact hanya bila sistem sudah mengizinkan, selain itu inexact yang boleh jalan saat Doze), receiver boot/ganti jam/zona waktu/update APK, tombol refresh widget menghitung ulang. Desain dan ketujuh varian widget tidak berubah.
- APK: `Eumseong-Bus-Radar-v3.19.apk`, versionCode 31, package `id.eumseong.busradar`.

## v3.18 — 15 Desember 2026

- Perbaikan nomor bus kepotong di widget 2x3 ("50…" seharusnya "500번"): font nomor bus tall 26sp -> 22sp dengan auto-size 17–22sp, tombol refresh/alarm 36dp -> 32dp, padding samping 10dp -> 8dp, header 36dp -> 34dp. Preview tall disinkronkan.
- Widget 2x2: nomor empat digit tetap 19sp (simulasi 1234번 utuh di 2x2 dan 2x3).
- Rute 2x3 kini satu baris (tidak patah bertumpuk), teks tiba satu baris auto-size; simulasi lebar teks masuk gerbang cek.
- APK: `Eumseong-Bus-Radar-v3.18.apk`, versionCode 30, package `id.eumseong.busradar`.

## v3.17 — 15 Desember 2026

- Perbaikan widget 2x3 putih kosong: spacer `<View>` (tidak didukung RemoteViews) di layout tall dan preview diganti `LinearLayout` kosong berbobot.
- Perbaikan widget 2x2: header 27dp yang menampung tombol 32dp (ikon refresh/alarm kepotong) dinaikkan ke 34dp; preview compact/mini disinkronkan ke tombol 32dp.
- Strip 4x1: paddingEnd rute 58dp -> 72dp agar teks tidak tertutup tombol overlay 68dp.
- Tekstur panel varian tall kini 280x420 (sebelumnya landscape 546x256 ter-stretch).
- APK: `Eumseong-Bus-Radar-v3.17.apk`, versionCode 29, package `id.eumseong.busradar`.


## v3.16 — 15 Desember 2026
- Widget ketujuh Tinggi 2×3 (110×180dp, target sel 2×3): nomor bus besar
  sebaris tombol refresh/alarm 36dp, rute utuh, jam berangkat 44sp, dan
  jam tiba acuan mengisi penuh tiga sel, dengan preview dan deskripsi
  sendiri. Data dan tampilan tanpa data berbagi jalur widget Ringkas 2×2.
- Tombol refresh/alarm widget Ringkas 2×2, Mini 2×1, dan Strip 4×1
  dinaikkan menjadi 32dp (dari 25/24/27dp) agar lebih mudah diketuk,
  menyamai Lebar, Tiga Bus, dan Alarm.
- Semua widget kini punya batas resize maksimum (`maxResizeWidth`/
  `maxResizeHeight`) agar tidak membesar tanpa batas saat di-resize:
  Strip 420×180dp, Mini 300×180dp, Ringkas 300×300dp, Tinggi 300×420dp,
  Lebar dan Alarm 420×300dp, Tiga Bus 420×420dp.
- APK: `Eumseong-Bus-Radar-v3.16.apk`, versionCode 28,
  package `id.eumseong.busradar`.

## 1.0 — 14 Desember 2026
- Struktur proyek Android lengkap di repo, workflow build APK
- README, changelog, lisensi, template issue

## 13 Desember 2026
- Perbaikan bug: alarm berfungsi, XSS jadwal kustom ditutup,
  schedules.json dan hari libur Korea dimuat, state tervalidasi,
  simulasi jam reset lintas hari
