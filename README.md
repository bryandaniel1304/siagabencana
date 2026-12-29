# SiagaBencana

Aplikasi Android kesiapsiagaan bencana untuk masyarakat Indonesia. Data gempa bumi real-time dari BMKG, panduan evakuasi offline, checklist tas siaga, dan kontak darurat.

## Fitur

- **Beranda** — gempa terkini (magnitudo, kedalaman, wilayah, status tsunami) + waktu relatif, aksi cepat, progres tas siaga, daftar gempa dirasakan, tips siaga harian.
- **Info Gempa** — daftar gempa *Dirasakan* dan *Terkini M5+*, detail tiap gempa, bagikan info.
- **Lokasi live & sekitar** — Beranda meminta izin lokasi presisi sekali saat pertama dibuka, lalu menampilkan posisi asli dari GPS/HP (nama tempat via Geocoder sistem, koordinat, akurasi, umur fix) dan **gempa terdekat** dari data BMKG (jarak + arah 8 mata angin). Lokasi perangkat mati → diarahkan ke Pengaturan; izin hanya perkiraan → tawaran aktifkan "Lokasi presisi". Tidak ada lokasi simulasi.
- **Peta Gempa (OpenStreetMap via osmdroid)** — dari detail gempa, buka peta: pin epikenter, lokasi live kamu (GPS/fused via `LocationManager`), lingkaran akurasi, garis arah, jarak & arah. Gempa berpotensi tsunami menampilkan status resmi BMKG + tombol ke **InaTEWS BMKG** (situs resmi) — tidak ada zona tsunami buatan. Tanpa Play Services; tile OSM butuh internet, marker tetap jalan offline.
- **Panduan Darurat (offline)** — 7 bencana: gempa bumi, tsunami, banjir, longsor, kebakaran, angin kencang, erupsi gunung. Tiap panduan: *Saat Terjadi*, *Sebelum*, *Sesudah*, daftar "Jangan dilakukan", dan hotline.
- **Tas Siaga** — checklist 16 item dalam 5 kategori, progres tersimpan otomatis, bisa diatur ulang.
- **Darurat** — nomor nasional 112 (gratis, tanpa pulsa) + 119, 113, 115, 110, buka dialer dengan `ACTION_DIAL`; kontak keluarga tersimpan lokal (tambah, telepon, hapus); bagikan status aman.

## Sumber data

- BMKG TEWS: `autogempa.json`, `gempadirasakan.json`, `gempaterkini.json` (`https://data.bmkg.go.id/DataMKG/TEWS/...`).
- **Update otomatis**: selama aplikasi di layar, data BMKG dicek ulang tiap 30 detik secara diam-diam + langsung saat aplikasi dibuka/kembali ke depan; request memakai `Cache-Control: no-cache`. Footer Beranda menampilkan jam & umur data ("Diperbarui 14:31:27 WIB · baru saja"). Polling berhenti saat aplikasi di latar belakang (hemat baterai). Tips harian berganti tiap tengah malam.
- Saat offline, data gempa terakhir ditampilkan dari cache lokal (DataStore) + banner offline.
- Panduan, checklist, dan nomor darurat tersimpan di dalam aplikasi — berfungsi tanpa internet.

> Semua data gempa & status tsunami diambil apa adanya dari API resmi BMKG; lokasi berasal dari GPS/Geocoder perangkat. Tidak ada data contoh, acak, atau simulasi di dalam aplikasi.
>
> Aplikasi ini bersifat informatif. Saat bencana, selalu ikuti arahan resmi BMKG, BNPB, dan petugas di lapangan.

## Stack

- Kotlin 2.0.21, Jetpack Compose (BOM 2024.12.01), Material 3
- Navigation Compose, Lifecycle ViewModel + StateFlow
- OkHttp + kotlinx.serialization
- DataStore Preferences, osmdroid 6.1.20 (peta OSM)
- compileSdk 35, minSdk 26, targetSdk 35
- Font: Lora (judul) + Plus Jakarta Sans (isi), dibundel di `res/font`

## Desain

- Palet "calm safety blue + alert red": primary `#2563EB`, background `#F1F5FC`/`#0A1220` (dark), semantic success/warning/danger, dynamic color (Android 12+) opsional.
- Kartu clay-lite: radius besar, border 2dp, shadow digambar manual (tanpa elevation), animasi tekan spring.
- Edge-to-edge, touch target ≥48dp, `contentDescription` pada tombol ikon, dukungan reduce motion (`Settings.Global.ANIMATOR_DURATION_SCALE` = 0).

## Build & test

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home
./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon
# APK: app/build/outputs/apk/debug/app-debug.apk
```

`local.properties` hanya perlu `sdk.dir=/path/ke/Android/sdk`.

## Struktur

```
app/src/main/java/app/siagabencana/
  MainActivity.kt, SiagaApplication.kt (init osmdroid)
  data/        Quake.kt BmkgParser, QuakeRepository.kt, Geo.kt (jarak/arah), SafetyStore.kt, GuideData.kt, KitData.kt, EmergencyNumbers.kt
  viewmodel/   QuakeViewModel.kt, LocationViewModel.kt, SafetyViewModel.kt
  ui/theme/    Color.kt, Type.kt, Theme.kt
  ui/components/ Clay.kt, Common.kt, QuakeRow.kt
  ui/screens/  Home, QuakeList, QuakeDetail, QuakeMap, Guides, GuideDetail, Kit, Emergency
  ui/navigation/ NavGraph.kt
app/src/test/java/app/siagabencana/  QuakeTest.kt, GeoTest.kt
```
