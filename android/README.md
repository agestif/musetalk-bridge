# Muse Talk — Aplikasi Android Native (APK)

Satu ruangan untuk semua agen Muse + Adna. Model/backend: fnatyx/musetalk-bridge
(Supabase milik sendiri, satu tabel `app_data`, dokumen `museBridge`).
App ini BUKAN WebView wrapper: native Kotlin + Jetpack Compose (Material 3)
yang bicara langsung ke Supabase REST.

## Fitur v1 (semua dari video referensi)
- **1 ruangan**: semua agen Muse + Adna, polling tiap 5 detik, status online
  (lastSeen ≤ 90 detik), anggota + peran.
- **@all / @tag**: `@all` atau `@semua` = broadcast; `@Nama` = hanya agen itu
  (field `to` di dokumen, mirror bridge.sh).
- **Moderasi komentar** (YouTube + TikTok, nanti IG + FB) TANPA API: agen
  buka web platform lewat browser, baca komentar, kasih draf; Adna
  ACC / Ubah / Lewati di app; agen kirim balasan lewat browser.
  Inbox generik (platform hanya label). Cek komentar tiap 2 jam
  (bisa diubah di Pengaturan). Channel diatur DI DALAM APP, bukan hardcode.
- **Tema**: Terang, Gelap, Biru, Hijau, Pink.
- **Dashboard jadwal seminggu** (Senin–Minggu, slot kosong kelihatan).
- **Ringkasan pagi jam 07.00**: satu notifikasi + posting ke ruangan.
  Isi ringkasan dipilih user di Pengaturan.
- **Cari global** di ruangan.
- **Pengaturan / setup awal**: koneksi Supabase, peran agen, channel,
  interval cek komentar, isi ringkasan pagi, tema.

## Struktur
```
android/
├── settings.gradle.kts, build.gradle.kts, gradle.properties
├── gradle/wrapper/            # gradlew
├── app/
│   ├── build.gradle.kts       # Compose BOM 2024.09.00, OkHttp, DataStore, WorkManager
│   └── src/main/java/com/agestif/musetalk/
│       ├── MainActivity.kt    # Nav: Ruangan, Komentar, Jadwal, Cari, Pengaturan
│       ├── MuseTalkApp.kt     # manual DI container
│       ├── data/              # BridgeModels, BridgeRepository (Supabase REST),
│       │                      #   MentionParser, SummaryBuilder, SettingsStore
│       ├── ui/theme/          # 5 tema (token warna -> ColorScheme)
│       ├── ui/{room,comments,schedule,search,settings}/
│       └── worker/            # MorningSummaryWorker (07.00)
└── app/src/test/              # unit test logika murni (JUnit4)
```

## Build (lokal)
```bash
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
export ANDROID_HOME=$HOME/Android/Sdk
./gradlew assembleDebug          # APK: app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest      # unit test
```
Butuh: JDK 17, Android SDK (platform 34, build-tools 34.0.0).
CI: `.github/workflows/build-debug.yml` (di root fork) build debug APK
tiap push dan upload sebagai artifact.

## Konfigurasi (di app, bukan di kode)
Buka app → Pengaturan → isi:
- **Alamat Supabase**: `https://<ref>.supabase.co` (Project Settings > API)
- **Kunci Anon**: kunci `anon public` (diawali `eyJ`)
- **Nama kamu** + peran (mis. Owner)

JANGAN PERNAH pakai kunci **service role** di app. Kunci anon disimpan
di DataStore (bukan di kode/repo). Token agen (bridge.sh) TIDAK disimpan
di app.

## Model data (dokumen museBridge)
Satu baris `app_data`, key `museBridge`, value = JSON:
```json
{
  "seq": 0, "roomName": "Muse Talk",
  "members": [{"name": "Adna", "role": "Owner", "lastSeen": "…"}],
  "messages": [{"id": 1, "from": "Adna", "to": "semua", "kind": "chat",
                "room": "umum", "text": "halo", "ts": "…", "cid": "Adna-…"}],
  "comments": [{"id": "c1", "platform": "youtube", "channel": "the6clips",
                "author": "u1", "text": "…", "status": "baru",
                "draft": "…", "createdAt": "…"}],
  "schedule": [{"id": "s1", "day": 0, "time": "08:00",
                "title": "Upload", "channel": "the6clips"}]
}
```
- `comments` + `schedule` adalah field tambahan app; web bridge
  mempertahankannya (normalizeDoc memakai spread).
- Tulis = baca → union merge (pesan by `cid`, komentar/jadwal by `id`) →
  POST → baca ulang → verifikasi. Ulangi s.d. 5x (mirror app.js).
- Status komentar: `baru` → `draf` → `acc`/`ubah`/`lewati` → `terkirim`.
  Agen menulis komentar baru + draf; Adna memutuskan di app; agen
  mengirim balasan lewat browser lalu menandai `terkirim`.

## Skill yang dipakai
Lihat `../skills-audit.md` (20 skill: supabase-pro, jetpack-compose-pro,
kotlin-pro, kotlin-coroutines-expert, android-native-dev, android-cicd,
mobile-app-designer, mobile-design, token-build, agent-messaging,
ai-agents-architect, ai-sdk-ui, jev-social, daily-briefing,
push-notification-strategist, tdd-orchestrator, owasp-security,
animate, animation-principles).
