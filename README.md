# Admin Guru — SMAN 1 Cilamaya

Aplikasi Administrasi Guru Android (Kotlin + Jetpack Compose + Firebase Auth & Firestore) untuk **SMA Negeri 1 Cilamaya**.

## Cara Membuat File APK & AAB via GitHub Actions

Repository ini sudah dilengkapi workflow otomatis di `.github/workflows/build-apk.yml`:

1. **Push proyek ke GitHub** (atau gunakan menu Push to GitHub di AI Studio).
2. Buka tab **Actions** di repository GitHub Anda, lalu pilih workflow **Build Admin Guru APK & AAB**.
3. Setiap kali ada `push` ke `main`/`master` atau dijalankan manual lewat **Run workflow**:
   - **AdminGuru-Debug-APK** (`app-debug.apk`) langsung dibuat dan siap dipasang di HP Android (SHA-1 debug sudah terdaftar untuk Google Sign-In).

### Membuat APK & AAB Release untuk Publikasi (Google Play / Distribusi Resmi)

Untuk menghasilkan file **Release APK** dan **Android App Bundle (`.aab`)** bertanda tangan resmi:

1. Buat keystore upload (alias wajib `upload`):
   ```bash
   keytool -genkey -v -keystore my-upload-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
   ```
2. Konversi `my-upload-key.jks` ke Base64:
   ```bash
   base64 -w 0 my-upload-key.jks
   ```
3. Buka **GitHub Repository → Settings → Secrets and variables → Actions** dan tambahkan 3 secrets berikut:
   - `KEYSTORE_BASE64`: hasil Base64 keystore di atas
   - `STORE_PASSWORD`: password keystore Anda
   - `KEY_PASSWORD`: password key alias `upload`
4. Daftarkan juga SHA-1 keystore rilis Anda ke Firebase Console (Project Settings → Android App) agar Google Sign-In berfungsi pada build rilis.
5. Jalankan ulang workflow (atau buat tag rilis misalnya `git tag v1.0.0 && git push origin v1.0.0`), lalu unduh artifact **AdminGuru-Release-Signed** berisi `.apk` dan `.aab`.
