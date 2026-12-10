# Nev Launcher — catatan proyek untuk Claude

Pemilik mengembangkan semuanya dari HP: **tidak ada build lokal**. Semua build lewat GitHub Actions.
Repo: NestMCC/NevDev, branch kerja: `tema-cyber-desain` (fork Zalith Launcher 2, basis PojavLauncher). Bahasa pemilik: Indonesia (gaya santai).

## Alur kerja
- Ubah kode -> commit -> `git push origin tema-cyber-desain` -> CI build.
- Pemilik bilang "Build gagal": `gh run list --branch tema-cyber-desain --limit 1`, lalu
  `gh run view <id> --log-failed | grep -E "e: file:|Unresolved|Location:"`, perbaiki, push.
- Kesalahan build yang sering: import hilang (`getValue/setValue`, `animateFloat`), opt-in `ExperimentalMaterial3ExpressiveApi`, parameter komposabel yang tidak ada (cek signature dulu).
- Akhir commit: trailer `Co-Authored-By: Claude ...` dan `Claude-Session: ...` sesuai sesi.
- Versi sekarang 6.0.0 (kode 600000) di `NevLauncher/gradle.properties`. Naikkan saat diminta.
- CI `Build CI` bawaan hanya arm64; arsitektur lain/Lite lewat Run workflow (`arches` JSON, `lite=true`). Rilis ada di repo `NestMCC/Nev-Launcher`; `index.html` situs memakai rilis terbaru dinamis + `DL_BASE`.
- Balas pemilik: akhiri dengan pengingat ketik "update CLAUDE.md" sebelum menutup chat.
- JANGAN hapus fitur lama saat memodifikasi; cek dulu dengan grep. Nama menu (Beranda, Server, File, dll) jangan diganti.

## Fitur yang sudah ada (jangan sampai hilang)
- Tema: Nev Lava, Cryogenic, Cyber (gaya desain + tata letak sendiri); **Hero** sekarang tema desain sendiri (`DesignStyleType.HERO`, kartu di Pengaturan → Tampilan sejajar Nev/Cryogenic/Cyber/Liquid; warna sendiri `ColorThemeType.HERO` hitam + putih; bukan saklar lagi, setting `launcherHeroHome` dihapus); gaya kotak (boxy) HANYA untuk tema Hero dan sekarang KOTAK MURNI radius 0 (`boxyRadius()` = 0; Nev/Futuristik/Liquid bulat) (`isBoxy()`, `BoxyButtons.kt`, `boxyBorder()`, import-swap tombol Material ke `ui.theme.*`).
- Tema desain **Liquid** (`ColorThemeType.LIQUID` + `DesignStyleType.LIQUID`, `ui/theme/LiquidStyle.kt`): palet kaca, latar cairan bergerak (`liquidBackdrop`), tepi kaca berputar (`liquidGlassRim` di BackgroundCard), efek gelombang saat tombol ditekan (`liquidPress` di `BoxyButtons.kt`), bentuk bulat (kotak hanya di Hero). Berbagi animasi putar `LocalLiquidSpin`. Dipilih dari Pengaturan → Tampilan.
- Beranda **Dashboard** (`DashboardHome` di `LauncherScreen.kt`; dipakai semua tema desain kecuali Cyber dan Hero): salam sesuai jam, banner "MINECRAFT JAVA" + tagline "Petualangan tanpa akhir menantimu!", kartu Waktu Bermain (`PlayTimeStatsCard(compact=true)`), akun + Main + pilih versi, daftar Paket & Versi. Warna tetap mengikuti tema (Nev Lava).
- Tema/gaya **Futuristik** (dulu "Cryogenic"; enum internal tetap `CRYOGENIC`, flag `NevStyle.futuristic`): palet emas di atas navy (`CryogenicColors.kt`), panel kaca bulat berbingkai emas, kolom kiri `FuturisticRail` (logo + menu pil berlabel + item Beranda, di `MainScreen.kt`), pil "Beranda" di TopBar, beranda `FuturisticHome` (`LauncherScreen.kt`: sambutan, kartu Versi Minecraft + MAIN, Versi kamu, Akun, Waktu Bermain). Kartu tema Futuristik memasang gaya CRYOGENIC otomatis. Cut-corner/CryoDialog lama tidak dipakai lagi oleh Futuristik (hanya Cyber).
- Server Hub (cari, lokasi, online, game, favorit), unduh mod/modpack/shader dengan dependensi, kartu seri versi.
- Perekaman layar (+ noise cancelling), overlay FPS/koordinat/arah, Menu Game satu panel, musik (mini player), statistik waktu bermain.
- Timer waktu bermain di bola menu game, di kanan FPS (setting `showPlayTimer`, saklar "Timer Waktu Bermain" di Menu Game; `GameScreen.kt` viewModel `startPlayTimer`, tampil di `GameBall.kt`; teks "Dunia X | Sesi Y": waktu dunia dari `game/playtime/WorldTimeTracker.kt` yang membaca log game, mulai 0 tiap masuk dunia/server, dimulai di `VMActivity`). Timer di mod Nevtimasion SENGAJA DIHAPUS atas permintaan pemilik: jangan dikembalikan.
- Latar launcher mengikuti gambar game drop dari versi yang dipilih (`game/version/DropBackground.kt`, gambar di `assets/dropbg/<kunci>.jpg`, daftar kunci di README folder itu; versi tanpa gambar memakai drop terdekat/lebih lama; `BackgroundViewModel.applyDropBackground` mencadangkan latar pengguna ke `background_user.bak`; setting `dropBackground`, saklar di Pengaturan → Launcher; impor latar sendiri mematikannya).
- Kontrol: layout default NestMC, kontrol mengikuti tema (`controlFollowTheme`, `LocalControlAccent`), **Liquid** (`controlLiquid`, `LayerController/.../utils/LiquidEffect.kt`: kaca putih bening, gelombang cairan saat ditekan, garis tepi berputar).
- Backup dunia otomatis (`game/backup/WorldBackupManager.kt`; saat keluar + tiap 30 mnt; tab "Backup" di Kelola Versi; folder `versions/<instance>/backup-world/`).
- Analisis crash: `game/crash/CrashAnalyzer.kt` (aturan offline) + `AiCrashClient.kt` (opsional, API key milik pengguna) + `ui/components/CrashAnalysisDialog.kt`.
- Installer komponen di latar (`components/ComponentInstaller.kt`) dengan kartu progres di beranda hero; layar loading game bermerek "NEV LAUNCHER" (`GameLoadingOverlay.kt`). Loading saat membuka aplikasi SENGAJA DIHAPUS (jangan dikembalikan): `SplashActivity` langsung ke beranda, komponen diperiksa di latar (`ComponentInstaller.checkAndStart()`).
- `setting/SettingsGuard.kt`: cadangan pengaturan (MMKV) saat versi berubah + pemulihan bila kosong. Pengaturan baru harus lewat `AllSettings` dengan nilai bawaan agar update tidak mereset.
- Startup game: cache verifikasi file (`VerifiedFileCache`), cache pemindaian mod (`ModScanCache`), log waktu per tahap `LaunchTiming` di `GameLaunchFlow.kt`.
- Dialog pasang mod: kotak info dependensi otomatis + tombol hijau "+ INSTAL" (`_Download.Single.kt`).
- Donasi "Dukung Nev Launcher", akun Ely.by, folder data di beranda penyimpanan, kredit NestMC, teks "Nev Launcher" (pakai spasi).

## Pola kode
- Pengaturan: `boolSetting/intSetting/stringSetting/enumSetting` di `setting/AllSettings.kt` (MMKV lintas proses; proses `:game` menjalankan VMActivity).
- String: tambahkan ke `res/values` DAN `res/values-in`.
- PERINGATAN: jangan tambah flag JVM diagnostic/eksperimental (mis. `-XX:-BytecodeVerificationRemote`): di Java 25 itu membuat JVM gagal start (`IgnoreUnrecognizedVMOptions` tidak menolong). Uji dulu lewat log game.
- Belum dikerjakan/belum dikonfirmasi: mode hemat, dialog lemari pakaian bergaya kotak, halaman Favorit bergaya grid, fitur sosial, hapus APK lama otomatis di Actions.

## Tambahan sesi 6.0.0 (jangan sampai hilang)
- Tema: Liquid Glass; glow dimatikan; Rush dihapus; beranda + dock Cyber; tombol kembali bertema; logo bola melayang; basis Zalith Launcher 2; Server Lokal dihapus; unduh otomatis pengaya; filter Unduh horizontal; Impor Modpack hanya di Modpack. Catatan Horizon/Starling: belum dipilih.
- Penyimpanan: Java selain 8 dipasang malas (`ComponentInstaller.ensureJre`), `game/storage/StorageCleaner.kt` bersihkan temp, `useLegacyPackaging` tetap true. Optimasi performa + Baseline Profile sudah ada.
- **Penopang Performa/pembatas FPS DIHAPUS karena membuat game terasa lebih berat: jangan ditambah lagi.**
- **"Render Distance Smooth" dan "Batas Simulation Distance" DIHAPUS atas permintaan pemilik (UI, options.txt, flag GC): jangan dikembalikan.**
- **Semua optimasi game ada di mod Nevtimasion** (dulu OptiFlow). Atas permintaan pemilik, optimasi di launcher DIHAPUS (tab Optimasi di Menu Game, resolusi adaptif, Render Scale, `autoOptimizeOptions`, setting `opt*`): jangan dikembalikan.
- Mod **Nevtimasion** (folder `Nevtimasion/`, Fabric 26.2 + 1.21.11 + 1.21.1 + 1.20.1, Gradle 9.8.0, JDK 25, workflow `nevtimasion.yml`; mixin `defaultRequire` 0). Pengaturan + preset di dalam game: tombol "Nevtimasion" di menu jeda (`NevtimasionScreen`, `PauseScreenMixin`) atau Mod Menu; config `config/nevtimasion.json`; semua fitur mati bawaan. Sejak 1.1.0: Render Scale dalam mod (`RenderScale`, `GameRendererMixin`), mob tersembunyi (`HiddenMobs`), muat ulang chunk saat lag (`Governor.reloadChunks`, jeda 60 dtk). Versi 1.21.11 ada di `Nevtimasion/mc1.21.11/` (Java 21, mapping Mojang): berbagi kode `src/main/java`, berkas bernama sama di folder itu menimpa (`Compat`, `HudOverlay`, `RenderScale`, mixin HUD/BlockEntity/render); API beda antar versi taruh di `Compat`. Versi 1.21.1 ada di `Nevtimasion/mc1.21.1/` (Java 21): mengambil `Compat`, `HudOverlay`, mixin HUD dan `RenderTargetMixin` dari folder 1.21.11 (daftar `from12111` di build.gradle), sisanya dari `src/main/java`; punya sendiri `RenderScale` (blit OpenGL, otomatis mati di grafik Fabulous) serta mixin BlockEntity/EntityRenderer/GameRenderer. Kalau menambah mixin di 1.21.11, cek juga masuk jar 1.21.1. Versi 1.20.1 ada di `Nevtimasion/mc1.20.1/` (Java 17): mengambil `Compat`, `HudOverlay`, `RenderTargetMixin` dari folder 1.21.11 dan `RenderScale`, mixin BlockEntity/EntityRenderer dari folder 1.21.1; punya sendiri mixin HUD, GameRenderer, dan `ScreenMixin` (latar gelap layar Nevtimasion). Kode bersama harus tetap bisa dikompilasi Java 17. Belum ada: Motion Blur.
- `build.yml` membangun Nevtimasion ke `assets/nevtimasion/nevtimasion.jar` (26.2), `nevtimasion-1.21.11.jar`, `nevtimasion-1.21.1.jar`, dan `nevtimasion-1.20.1.jar`; `GameHandler.installNevtimasion()` memasangnya sebagai `mods/nevtimasion-nev.jar` (saklar `installNevtimasion` di Pengaturan Game).
- **JANGAN pakai jar Smeariom** (berkas yang dikirim pemilik berisi muatan tersembunyi yang mencurigakan seperti malware). Mod hanya boleh dibangun dari kode sumber sendiri; jangan salin kode/jar orang lain.
- **Nev Launcher Lite**: build `-Dlite=true` (ID `.v2.lite`, nama "Nev Launcher Lite", `BuildConfig.LITE`, `LiteMode.kt`): tanpa jre-17, Server Hub, musik, dan tema berat (hanya Nev Lava); animasi pindah halaman + efek hari raya mati bawaan; tombol "Pasang Java 21/25 (Internal)" di Pengaturan → Java hanya di Lite. Lite harus dibangun ulang manual tiap ada perubahan kode.
- Renderer bawaan: Krypton Wrapper (`NGGL4ESRenderer`, urutan pertama di `Renderers.init`, batas 26.2); Nev Renderer (Vulkan) untuk 26.3+.
- Belum diputuskan: jar Nevtimasion dikirim lewat artifact Actions (sekarang), Google Form/Sheet ulasan di `index.html`, tab Rust/Starling, "Bagikan log", Java diunduh sesuai kebutuhan agar APK kecil.
