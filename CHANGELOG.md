# Changelog

Semua perubahan penting proyek ini dicatat di file ini. Format mengikuti
[Keep a Changelog](https://keepachangelog.com/id/1.1.0/).

## [Unreleased]

### Ditambah
- Gerbang detekt 1.23.8 di CI (audit statis Kotlin, aturan bawaan penuh, `maxIssues: 0`): tugas `:detekt` memeriksa skrip build + `app/src/main/java` + `app/src/test/java` sebelum build; laporan diunggah sebagai artefak `laporan-detekt`. Temuan lama (934 temuan, terbanyak MagicNumber 691) tercatat di `config/detekt/baseline.xml` sehingga temuan baru menggagalkan CI. Trigger push workflow Build diperbaiki (`branches: ["**"]` ditambah di samping `tags`): sebelumnya push branch tidak pernah memicu Build, jadi gerbang apa pun di workflow itu tak jalan di master.
- Pemerataan sistem pengelolaan repo dengan repo Tasirin lain (pola tasirin-download-manager): workflow `Gitleaks` (deteksi secret ter-commit), `.github/CODEOWNERS`, `SECURITY.md`, `CONTRIBUTING.md`, `.editorconfig`, `scripts/cek-cepat.sh`, `tools/pasang-hook.sh` (kait pre-push), dan `tools/bekas-hapusan.txt` (daftar nama metode yang dihapus, dilarang dipakai lagi). Dependabot dan auto-merge TIDAK ditambahkan — Dependabot sengaja dimatikan di repo ini (lihat entri Diubah di bawah) dan keputusan itu dipertahankan.
- Dependabot dihidupkan lagi + workflow Auto-merge (keputusan owner 2026-10-28, membalik entri pematian di bawah demi pemerataan penuh): Dependabot memantau gradle (berkelompok androidx/kotlinx; major AGP/Kotlin dan Compose BOM dikecualikan) dan github-actions (berkelompok); PR non-Gradle di-auto-merge sesudah CI hijau dengan deteksi berkas gagal-tertutup, PR Gradle tetap manual.

### Diubah
- Dependabot dimatikan (hapus `dependabot.yml`): tak ada lagi PR update otomatis.
- Skema versi + rilis: `versionName` semantic manual (`2.1.0`, …), rilis via tag `v*` (ganti rilis-menimpa `v2.0` tiap push).
- Dependabot: naikkan 6 GitHub Actions (checkout, setup-java, gradle, upload-artifact, codeql, labeler, stale).

### Diperbaiki
- Pin runner CI ke `ubuntu-24.04` (antisipasi migrasi `ubuntu-latest` → Ubuntu 26 mulai 2026-10-19).
- Workflow Build kini ramah PR Dependabot: di konteks PR, secret repo (termasuk `KEYSTORE_BASE64`) tidak diteruskan GitHub sehingga langkah "Cek kesehatan keystore" selalu gagal dan menyembunyikan hasil build sebenarnya (semua PR Dependabot tampak merah di langkah yang sama). Kini ada langkah deteksi ketersediaan keystore — tanpa keystore, langkah khusus rilis (cek kesehatan keystore, verifikasi tanda tangan, VirusTotal, cek ukuran) dilewati dan build menjalankan `testDebugUnitTest lintDebug assembleDebug`; dengan keystore (push/tag) perilaku rilis tidak berubah.

### Diperbaiki
- Smart cast reader di lambda `.use` (val lokal per iterasi).
- Reader jaringan selalu ditutup (`.use`): probe RTSP/HTTP kamera, router, traceroute, ONVIF.
- Scan URL_PATH dibatasi Semaphore seperti scanner lain.
- Progress UI di-throttle ±150 mdtk; jeda dicek per chunk; scan baru tunggu job lama selesai.
- Cache mDNS buang entri basi (IP reuse DHCP).
- Target traceroute dukung IPv6 literal + `[ip]:port` (ada unit test).
- Riwayat scan ditulis atomik (tmp+rename).
- Izin notifikasi diberi penjelasan bila pernah ditolak.
- CI disederhanakan: `repo-guard.yml` digabung jadi job pertama `build.yml`.
- Perbaikan kompilasi: tambah `import launch` di ScanLoop dan jadikan penghitung
  siklus monitor integer.
- Discovery SSDP hidup lagi: balasan dibedakan dari isi paket (bukan port
  pengirim yang ephemeral); cache mDNS tak di-discovery ulang tiap scan bila
  kosong; `lastPtr` tak bocor lintas section DNS.
- Scan Router hanya melaporkan host mirip router (panel web generik milik
  printer/kamera tak ikut); probe TCP ke port UDP-only 161/1900 dibuang dari
  Router dan Discover; loop baca header Router berhenti di baris kosong.
- Prefix CIDR invalid (/33, /99, negatif) ditolak eksplisit, tak lagi diam-diam
  menjadi scan /24 penuh (ada uji).
- Widget hanya menghitung favorit yang jelas online (unknown bukan online).
- Cek internet direnggangkan ke ~30 detik, dua ping paralel, dilewati bila
  gateway jelas offline — hemat baterai.
- Posisi resume kedaluwarsa 48 jam agar tak menunjuk ke jaringan DHCP lama.
- Scan Ping/Trace tak lagi menghapus port: hasil non-port mewarisi port lama
  sehingga data tak hilang dan diff tak false "berubah".
- Traceroute tak lagi berpotensi gantung: `probeHop` memakai `waitFor` ber-timeout
  + baca output setelah proses selesai; regex TTL-habis longgar (":" opsional).
- Rescan per-host kini mempertahankan tebakan OS (`scanHost` isi dari TTL) dan
  menandai `lastSeenScan` agar tak ketandai basi.
- Probe kamera/RTSP berhenti di baris kosong akhir header (bukan 25 baris penuh)
  agar tak menahan thread IO saat server keep-alive; sama untuk banner port.
- Notifikasi favorit offline di-throttle per-IP (sebelumnya satu timestamp global
  sehingga beberapa favorit offline bareng hanya satu yang dinotif).
- Deep scan kini menghormati tombol jeda; `onCleared` menulis disk di IO agar
  tak ANR; ID notifikasi stabil-positif anti-tabrakan.
- Probe UDP SSDP/mDNS (multicast-only) dilewati di scan unicast per-IP karena
  praktis tak dibalas — sudah dicakup discovery multicast.
- Laporan progres per chunk mengikuti urutan selesai (satu host lambat tak
  menahan laporan host cepat).
- Race `ScannerManager.stop()`: assignment `currentJob` kini di bawah kunci dan
  `finally` hanya meng-nol-kan job miliknya sendiri agar scan baru tak ter-cancel
  atau menjadi yatim.
- DNS di thread UI: ekspansi target saat `startScan`, resolve domain monitor
  tunggal, dan `refreshNetworkInfo` (gateway/`ip route`) kini berjalan di IO.
- Semaphore blokir (`java.util.concurrent`) di Port/Camera/Router/Discover
  diganti `kotlinx.coroutines.sync.Semaphore` agar antrean tidak menahan thread IO;
  `UdpScanner` yang sebelumnya tanpa batas kini memakai semaphore yang sama.
- Progress retry tidak lagi menghitung ganda (>100%), daftar retry dibatasi
  2000 IP agar tak OOM, dan offset checkpoint basi dijepit agar resume tak crash.
- Probe RTSP CCTV dibatasi 25 baris (seperti probe web) agar tak menggantung
  sampai timeout tiap port.
- Hasil scan kini otoritatif: port tertutup hilang dan host tak muncul bisa
  offline (sebelumnya union port menumpuk selamanya).
- Uptime/ping per host kini append di memori + simpan disk throttle 10 detik
  (dipaksa saat scan selesai/berhenti) agar tak O(n²) tiap host.
- Input port kustom selebar >1000 port ditolak (fallback port default) agar tak
  meledakkan coroutine/OOM — cakupan penuh tetap via deep scan.
- IPv6 ditolak eksplisit; satu IP penuh hanya memindai sisa /24-nya (bukan
  berekor ke /16 ±61rb host); ping menghormati timeout level via `waitFor`;
  traceroute mendukung IPv6 dan selesai tanpa syarat latency target.
- Cakupan uji ScanLoop: progres retry tak melebihi total, retry dilewati saat
  host hilang melebihi batas, dan checkpoint basi tidak crash.
- Progress pembuka scan ikut dijepit agar tak melebihi total saat resume basi.

### Diubah
- Workflow Build: push/PR yang hanya menyentuh docs (`**.md`, `LICENSE`,
  `.gitignore`) tidak lagi memicu build — hemat menit Actions dan nomor versi
  (selaras repo Tasirin lain).

## [2.0] - 2026-08-21

### Diubah (SDK target)
- `minSdk` dinaikkan dari 21 ke 29 (Android 10); `targetSdk`/`compileSdk` dari 35 ke 36.
- Guard API `Build.VERSION_CODES.O`/`N`/`M` yang kini selalu benar dihapus dari
  `ScanNotifier`, `ScanService`, dan `NetRadarWidget` (efficiency cleanup).
- `forceDarkAllowed` disatukan kembali ke `values/themes.xml` (resource
  `values-v29` tidak lagi dibutuhkan karena `minSdk 29`).

### Ditambahkan
- Tombol **Berhenti** pada notifikasi scan dan pemisahan logika notifikasi
  dari `ScanViewModel`.
- Export dan impor backup JSON untuk hasil scan, favorit, riwayat, serta pengaturan.
- Tema **AMOLED** dengan latar hitam murni.
- Input rentang port kustom untuk port scan dan deep scan.
- Tampilan port yang sedang dipindai pada progress deep scan.

### Diperbaiki
- Kebocoran socket, process, dan resource audio pada alur pemindaian.
- Race condition manajemen scanner dan state hasil.
- Progres retry, throttle notifikasi per-IP, hostname mDNS saat rescan,
  serta pembersihan status uptime/ping.
- Null-safety monitor tunggal dan penanganan error yang sebelumnya senyap.

### Keamanan
- CI memverifikasi fingerprint dan masa berlaku keystore rilis.
- Nilai rahasia tidak lagi menyertakan fallback langsung di workflow.

### Dioptimalkan
- Deep scan tidak lagi membuat daftar berisi 65.536 objek port untuk rentang penuh.
- Resume scan melewati subnet selesai tanpa memperluas IP-nya terlebih dahulu.
- Event retry dipadatkan, lookup vendor MAC dideduplikasi, dan dependensi preview dihapus.

### Ditambahkan
- Guard otomatis di CI: setiap perubahan kode/CI tanpa pembaruan `CHANGELOG.md` mengagalkan build.
- `lintDebug` dengan `abortOnError=true` dijalankan pada build resmi.
- `scripts/check_repo.py` sebagai guard lokal ringan (tanpa Android SDK) untuk struktur README, rahasia, dan aturan.
- Dokumen `AGENTS.md` kini memuat bagian **Keputusan historis** dan **Pola bug & guard**.
- Perubahan diharuskan lewat pull request agar status check CodeQL/build terkunci oleh protected branch.

### Diperbaiki (build & workflow)
- Workflow CI kini mengunggah `mapping.txt` (R8 ProGuard) sebagai aset release bersama APK untuk kemudahan deobfuscation crash.
- VirusTotal scan diberi `--connect-timeout` + `--retry` pada `curl` agar tidak gagal karena gangguan jaringan transient (SSL/connection reset).

### Diperbaiki (lint)
- Error lint `MissingPermission` pada notifikasi ditangani dengan `@SuppressLint` (guard `hasPermission()` sudah ada).
- API Compose yang deprecated diperbarui: `Divider` → `HorizontalDivider`,
  `LinearProgressIndicator(Float)` → overload lambda, ikon `Label`/`Sort` → `Icons.AutoMirrored.Filled.*`.
- Parameter composable yang tidak terpakai dibersihkan (`darkTheme`, `onTheme`, `scanSpeed`,
  `networkQualityColor`) beserta rantai pemanggilnya, dan variabel `deferred` yang menaungi nama dihilangkan.

### Diperbaiki (bug)
- **Socket leak di `RouterScanner`**: `sock.close()` hanya dipanggil di cabang sukses sehingga socket
  bocor saat `sock.connect()` gagal/timeout. Kini ditutup lewat `finally` (pola try-finally baku).
