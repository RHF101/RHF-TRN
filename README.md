# RHF TRN

RHF TRN adalah aplikasi Android untuk analisis APK secara read-only dan manajemen perangkat yang **hanya berjalan setelah enrollment serta persetujuan pemilik**.

## Fitur utama
- Pemilihan APK melalui Storage Access Framework.
- Hash SHA-256, metadata paket, versi, permission, dan pemeriksaan pola risiko.
- Laporan status SAFE, SUSPICIOUS, HIGH RISK, atau UNKNOWN.
- Registrasi perangkat dengan consent pemilik dan status approval admin.
- Sinkronisasi Firebase Authentication dan Realtime Database.
- Tema gelap Material 3 dengan aksen merah.

Scanner tidak mengubah APK asli, tidak menginstal payload, tidak melakukan surveillance, dan hasilnya bukan jaminan deteksi malware.

## Konfigurasi dan build
1. Pastikan Android Studio, JDK 17, Android SDK 35, dan perangkat/emulator tersedia.
2. Letakkan `google-services.json` di `app/google-services.json`.
3. Aktifkan Email/Password Authentication dan Realtime Database di Firebase.
4. Deploy rules: `firebase deploy --only database` setelah meninjau aturan.
5. Build: `./gradlew assembleDebug`.
6. APK: `app/build/outputs/apk/debug/app-debug.apk`.

Firebase API key pada konfigurasi Android bukan secret; keamanan harus ditegakkan melalui Authentication, App Check, dan database rules. Jangan menaruh service-account key atau password di aplikasi.

## Verifikasi yang perlu dilakukan di mesin Android
- `./gradlew test`
- `./gradlew assembleDebug`
- Instal APK ke emulator/perangkat Android 8+
- Uji Storage Access Framework dengan APK valid dan file rusak
- Uji rules menggunakan Firebase Emulator Suite sebelum produksi

## Upload Termux
Lihat `scripts/upload_to_github.sh`. Script tidak menyimpan token; gunakan GitHub CLI atau credential helper.
