# Panduan Lengkap: Build AAB & Publish PayHook ke Google Play Store

## Daftar Isi

1. [Prasyarat](#1-prasyarat)
2. [Membuat Keystore untuk Signing](#2-membuat-keystore-untuk-signing)
3. [Konfigurasi Signing di Gradle](#3-konfigurasi-signing-di-gradle)
4. [Build AAB (Android App Bundle)](#4-build-aab-android-app-bundle)
5. [Persiapan Akun Google Play Console](#5-persiapan-akun-google-play-console)
6. [Membuat Aplikasi di Play Console](#6-membuat-aplikasi-di-play-console)
7. [App Signing by Google Play](#7-app-signing-by-google-play)
8. [Upload AAB ke Play Console](#8-upload-aab-ke-play-console)
9. [Melengkapi Store Listing](#9-melengkapi-store-listing)
10. [Content Rating & Data Safety](#10-content-rating--data-safety)
11. [Review & Publish](#11-review--publish)
12. [Catatan Penting untuk PayHook](#12-catatan-penting-untuk-payhook)

---

## 1. Prasyarat

### Software yang Dibutuhkan

| Komponen | Versi Minimum | Keterangan |
|----------|--------------|------------|
| JDK | 17 | Sudah termasuk di Android Studio |
| Android Studio | Hedgehog (2023.1.1)+ | Atau gunakan command line |
| Android SDK Platform | 34 | compileSdk & targetSdk project ini |
| Android Build-Tools | 34.0.0 | Untuk build release |
| Gradle | 8.5 | Sudah dikonfigurasi via wrapper |
| Kotlin | 1.9.22 | Sesuai project |

### Akun yang Dibutuhkan

- **Google Developer Account** — biaya pendaftaran **$25 USD** (sekali bayar seumur hidup)
  - Daftar di: https://play.google.com/console/signup
  - Butuh waktu 2–7 hari untuk verifikasi identitas

### File & Aset yang Dibutuhkan untuk Play Store

| Aset | Spesifikasi |
|------|-------------|
| Ikon Aplikasi | 512 x 512 px, PNG (32-bit, dengan alpha) |
| Feature Graphic | 1024 x 500 px, PNG atau JPEG |
| Screenshot (min. 2) | Min. 320px, max 3840px per sisi, PNG atau JPEG |
| Deskripsi Singkat | Maks. 80 karakter |
| Deskripsi Lengkap | Maks. 4000 karakter |
| Privacy Policy URL | Wajib (karena Notification Listener) |

---

## 2. Membuat Keystore untuk Signing

Keystore adalah file kunci kriptografi yang digunakan untuk menandatangani APK/AAB. **Simpan baik-baik — jika hilang, kamu tidak bisa update aplikasi di Play Store.**

### Opsi A: Via Command Line (keytool)

Buka terminal/PowerShell di folder project:

```powershell
keytool -genkeypair `
  -v `
  -keystore payhook-release-key.jks `
  -keyalg RSA `
  -keysize 2048 `
  -validity 10000 `
  -alias payhook `
  -storepass "PASSWORD_STORE_KAMU" `
  -keypass "PASSWORD_KEY_KAMU" `
  -dname "CN=Nama Kamu, OU=Development, O=Nama Perusahaan, L=Jakarta, ST=DKI Jakarta, C=ID"
```

**Penjelasan parameter:**

| Parameter | Keterangan |
|-----------|------------|
| `-keystore` | Nama file keystore yang akan dibuat |
| `-keyalg RSA` | Algoritma enkripsi (RSA standar) |
| `-keysize 2048` | Ukuran key (minimum 2048 untuk Play Store) |
| `-validity 10000` | Masa berlaku dalam hari (~27 tahun) |
| `-alias` | Nama alias untuk key ini |
| `-storepass` | Password untuk membuka file keystore |
| `-keypass` | Password untuk key spesifik |
| `-dname` | Distinguished Name (identitas pemilik) |

### Opsi B: Via Android Studio

1. **Build** → **Generate Signed Bundle / APK...**
2. Pilih **Android App Bundle**
3. Klik **Create new...** di bagian Key store path
4. Isi semua field:
   - **Key store path**: Pilih lokasi penyimpanan (misal: `C:\keystore\payhook-release-key.jks`)
   - **Password**: Buat password yang kuat
   - **Alias**: `payhook`
   - **Key password**: Buat password
   - **Validity**: 25+ tahun
   - **Certificate**: Isi nama, organisasi, kota, negara

### PENTING: Backup Keystore

```
📁 Simpan di 3 tempat berbeda:
├── 🔒 USB drive terenkripsi
├── ☁️ Cloud storage (Google Drive/OneDrive) dalam file ZIP berpassword
└── 💾 Hard drive lokal
```

> ⚠️ **JANGAN PERNAH commit keystore ke Git repository!**

---

## 3. Konfigurasi Signing di Gradle

### Langkah 3.1: Buat file `keystore.properties`

Buat file `keystore.properties` di **root project** (sejajar dengan `build.gradle.kts`):

```properties
storeFile=C:/keystore/payhook-release-key.jks
storePassword=PASSWORD_STORE_KAMU
keyAlias=payhook
keyPassword=PASSWORD_KEY_KAMU
```

### Langkah 3.2: Tambahkan ke `.gitignore`

```gitignore
# Keystore - JANGAN commit ke repository
keystore.properties
*.jks
*.keystore
local.properties
```

### Langkah 3.3: Update `app/build.gradle.kts`

Tambahkan konfigurasi signing di `app/build.gradle.kts`:

```kotlin
import java.util.Properties
import java.io.FileInputStream

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
}

// Load keystore properties
val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties()
if (keystorePropertiesFile.exists()) {
    keystoreProperties.load(FileInputStream(keystorePropertiesFile))
}

android {
    namespace = "com.payhook.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.payhook.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
    }

    // ===== TAMBAHKAN BAGIAN INI =====
    signingConfigs {
        create("release") {
            storeFile = file(keystoreProperties.getProperty("storeFile", ""))
            storePassword = keystoreProperties.getProperty("storePassword", "")
            keyAlias = keystoreProperties.getProperty("keyAlias", "")
            keyPassword = keystoreProperties.getProperty("keyPassword", "")
        }
    }
    // ================================

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true  // Tambahkan ini untuk hapus resource tak terpakai
            signingConfig = signingConfigs.getByName("release")  // Tambahkan ini
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.8"
    }
}

// ... dependencies tetap sama
```

---

## 4. Build AAB (Android App Bundle)

### Via Command Line

```powershell
# Pastikan di folder root project
cd C:\kotlin\payhook

# Build release AAB
.\gradlew.bat clean bundleRelease
```

File AAB akan berada di:
```
app/build/outputs/bundle/release/app-release.aab
```

### Via Android Studio

1. **Build** → **Generate Signed Bundle / APK...**
2. Pilih **Android App Bundle**
3. Pilih keystore yang sudah dibuat, isi password
4. Pilih build variant: **release**
5. Klik **Create**

### Verifikasi AAB

```powershell
# Cek ukuran dan info AAB
Get-ChildItem "app\build\outputs\bundle\release\" | Format-Table Name, @{N="Size(MB)";E={[math]::Round($_.Length/1MB,2)}}, LastWriteTime
```

> Google Play menerima AAB maksimal **200 MB** (sebelum kompresi Play Store).

---

## 5. Persiapan Akun Google Play Console

### 5.1 Daftar Akun Developer

1. Buka https://play.google.com/console/signup
2. Login dengan Google Account
3. Bayar biaya registrasi **$25 USD**
4. Isi informasi developer:
   - **Developer name**: Nama yang akan tampil di Play Store
   - **Email**: Email kontak publik
   - **Phone**: Nomor telepon (untuk verifikasi)
   - **Website**: (opsional, tapi disarankan)

### 5.2 Verifikasi Identitas (Wajib sejak 2023)

Google sekarang mewajibkan verifikasi identitas untuk semua developer baru:

**Untuk Akun Personal:**
- Upload **KTP/Passport**
- Foto selfie memegang dokumen identitas
- Proses: 2–7 hari kerja

**Untuk Akun Organisasi:**
- Dokumen SIUP/NIB/Akta Pendirian
- Nomor D-U-N-S (bisa daftar gratis di https://www.dnb.com)
- Proses: 7–14 hari kerja

### 5.3 Setup Pembayaran (jika ingin monetisasi)

- **Merchant account** di Google Play Console
- Hubungkan dengan rekening bank untuk penerimaan dana
- (Untuk PayHook: kemungkinan aplikasi ini gratis, jadi opsional)

---

## 6. Membuat Aplikasi di Play Console

### 6.1 Buat Aplikasi Baru

1. Buka **Google Play Console** → https://play.google.com/console/
2. Klik **"Create app"**
3. Isi detail:
   - **App name**: `PayHook - Payment Webhook`
   - **Default language**: `Indonesian (id)` atau `English (en-US)`
   - **App or Game**: **App**
   - **Free or Paid**: **Free**
4. Centang semua pernyataan kebijakan
5. Klik **"Create app"**

### 6.2 Dashboard Checklist

Setelah membuat app, Play Console akan menampilkan checklist yang harus diselesaikan:

```
□ App access (akses aplikasi)
□ Ads (apakah ada iklan)
□ Content ratings (rating konten)
□ Target audience (target audiens)
□ News apps (aplikasi berita)
□ Data safety (keamanan data)
□ Government apps
□ App category & contact details
□ Store listing (deskripsi & screenshot)
```

---

## 7. App Signing by Google Play

### Apa itu Google Play App Signing?

Sejak Agustus 2021, Google **mewajibkan** Play App Signing untuk semua aplikasi baru. Ini berarti:

- **Upload Key**: Key yang kamu pakai untuk sign AAB sebelum upload (keystore yang dibuat di langkah 2)
- **App Signing Key**: Key yang dikelola Google untuk sign APK final yang didownload user

### 7.1 Cara Kerja

```
Kamu sign AAB ──→ Upload ke ──→ Google re-sign ──→ User download
dengan Upload     Play Console    dengan App       APK yang ditandatangani
Key (milikmu)                     Signing Key      oleh Google
                                  (milik Google)
```

### 7.2 Konfigurasi di Play Console

1. Buka **Setup** → **App signing** di Play Console
2. Pilih salah satu opsi:
   - **Opsi A (Disarankan)**: Biarkan Google membuat App Signing Key
     - Upload key kamu hanya dipakai sebagai "upload key"
     - Paling aman — Google mengelola signing key
   - **Opsi B**: Upload existing signing key (pengguna tingkat lanjut)
     - Export dari keystore menggunakan PEPK tool

**Untuk PayHook, pilih Opsi A** (Let Google manage your app signing key).

### 7.3 Export Upload Key Certificate (jika diminta)

```powershell
keytool -export `
  -rfc `
  -keystore payhook-release-key.jks `
  -alias payhook `
  -file upload_certificate.pem
```

Upload file `.pem` ini ke Play Console jika diminta.

---

## 8. Upload AAB ke Play Console

### 8.1 Pilih Track

Play Console punya 4 track rilis:

| Track | Keterangan | Disarankan untuk |
|-------|-----------|-----------------|
| **Internal testing** | Maks. 100 tester, langsung aktif | Testing pertama |
| **Closed testing** | Tester terbatas via email/grup | Beta testing |
| **Open testing** | Siapa saja bisa jadi tester | Pre-launch |
| **Production** | Publik di Play Store | Rilis final |

> 💡 **Disarankan**: Mulai dari **Internal testing** dulu untuk memverifikasi semuanya berjalan.

### 8.2 Upload ke Internal Testing (Langkah Pertama)

1. Buka **Testing** → **Internal testing**
2. Klik **"Create new release"**
3. Upload file `app-release.aab`
4. Isi **Release name**: `1.0.0 (1)`
5. Isi **Release notes** (dalam Bahasa Indonesia):

```
Rilis pertama PayHook v1.0.0:
- Monitoring notifikasi pembayaran dari aplikasi e-wallet dan bank
- Dukungan webhook dengan 4 tipe autentikasi
- Logging aktivitas pembayaran
- Ekstraksi nominal Rupiah otomatis
```

6. Klik **"Review release"** → **"Start rollout to Internal testing"**

### 8.3 Tambah Tester untuk Internal Testing

1. Buka **Internal testing** → **Testers**
2. Buat **email list** baru
3. Tambahkan email tester (Google Account)
4. Share link testing ke tester

### 8.4 Promosi ke Production

Setelah testing selesai:

1. Buka **Production** → **"Create new release"**
2. Klik **"Add from library"** → pilih AAB yang sudah diupload
3. Review dan klik **"Start rollout to Production"**

---

## 9. Melengkapi Store Listing

### 9.1 Main Store Listing

Buka **Grow** → **Store listing** → **Main store listing**

#### Teks

| Field | Contoh Isi |
|-------|-----------|
| **App name** | PayHook - Payment Webhook |
| **Short description** | Monitor notifikasi pembayaran & kirim otomatis ke webhook endpoint |
| **Full description** | *(lihat contoh di bawah)* |

**Contoh Full Description:**

```
PayHook adalah aplikasi Android yang memonitor notifikasi pembayaran dari aplikasi e-wallet dan bank di smartphone Anda, kemudian mengirimkan data pembayaran secara otomatis ke webhook endpoint yang Anda konfigurasi.

✅ FITUR UTAMA:
• Monitoring notifikasi pembayaran otomatis
• Deteksi nominal Rupiah (Rp) dari berbagai format
• Mendukung DANA, GoPay, OVO, ShopeePay, dan bank lainnya
• Multiple webhook endpoint dengan 4 tipe autentikasi (Bearer Token, API Key, Basic Auth, Tanpa Auth)
• Log aktivitas pembayaran 30 hari
• Test webhook sebelum dipakai
• Keamanan data lokal — data tidak dikirim ke server kami

✅ KEGUNAAN:
• Konfirmasi pembayaran otomatis untuk sistem billing/invoice
• Integrasi dengan sistem PMS Hotel, POS, atau ERP
• Notifikasi real-time ke Telegram/Discord/Slack via webhook
• Pencatatan transaksi otomatis

⚙️ CARA KERJA:
1. Tambahkan aplikasi e-wallet/bank ke daftar pantauan
2. Konfigurasi webhook endpoint Anda
3. PayHook membaca notifikasi masuk, mengekstrak nominal
4. Data dikirim ke webhook dalam format JSON

🔒 KEAMANAN:
• Semua data tersimpan 100% lokal di perangkat
• Komunikasi webhook via HTTPS
• Tidak ada iklan, tidak ada tracking

📋 IZIN YANG DIBUTUHKAN:
• Notification Listener: Untuk membaca notifikasi pembayaran
• Internet: Untuk mengirim data ke webhook endpoint
```

#### Grafik & Screenshot

| Aset | Spesifikasi | Jumlah |
|------|-------------|--------|
| App icon | 512 x 512 px, PNG | 1 |
| Feature graphic | 1024 x 500 px | 1 |
| Phone screenshots | 16:9 atau 9:16, min 320px | Min. 2, maks. 8 |
| 7" tablet screenshots | (opsional) | 0-8 |
| 10" tablet screenshots | (opsional) | 0-8 |

> 💡 **Tips**: Screenshot bisa diambil dari emulator Android Studio dengan ukuran yang sesuai.

### 9.2 Kategorisasi

| Field | Isi |
|-------|-----|
| **App category** | Tools (Alat) atau Finance (Keuangan) |
| **Tags** | Payment, Webhook, Notification, Automation |
| **Contact email** | email@domainmu.com |
| **Contact website** | (opsional) |

---

## 10. Content Rating & Data Safety

### 10.1 Content Rating Questionnaire

1. Buka **Policy** → **App content** → **Content ratings**
2. Klik **"Start questionnaire"**
3. Pilih kategori: **Utility, Productivity, Communication, or Other**
4. Jawab pertanyaan (untuk PayHook, sebagian besar jawab **No**):
   - Violence? **No**
   - Sexual content? **No**
   - Language? **No**
   - Controlled substances? **No**
   - User-generated content? **No**
   - Interactive elements? **No** (kecuali jika ada fitur sharing)

Hasil yang diharapkan: **Rating E (Everyone)** / **3+**

### 10.2 Data Safety Form

Ini **sangat penting** — Google sekarang mewajibkan transparansi data.

Buka **Policy** → **App content** → **Data safety**

#### Data yang dikumpulkan PayHook:

| Tipe Data | Dikumpulkan? | Dibagikan? | Keterangan |
|-----------|-------------|-----------|------------|
| Financial info (payment info) | Ya (hanya lokal) | Ya (ke webhook user) | Nominal pembayaran |
| App activity | Ya (hanya lokal) | Ya (ke webhook user) | Notifikasi yang dibaca |
| App info and performance | Tidak | Tidak | - |
| Device or other identifiers | Tidak | Tidak | - |
| Location | Tidak | Tidak | - |
| Personal info | Tidak | Tidak | - |

#### Jawaban untuk Data Safety:

1. **Does your app collect or share any of the required user data types?** → **Yes**
2. **Is all collected data encrypted in transit?** → **Yes** (HTTPS only, `usesCleartextTraffic=false`)
3. **Do you provide a way for users to request data deletion?** → **Yes** (user bisa hapus log dari app)
4. **Data collected**: Financial info → Payment amounts → Purpose: App functionality
5. **Data shared**: Financial info → Payment amounts → Shared with: User-configured external service (webhook)

### 10.3 Privacy Policy

**Wajib** karena PayHook menggunakan `NotificationListenerService` dan memproses data pembayaran.

Buat halaman Privacy Policy yang berisi:
- Data apa yang dikumpulkan (nominal pembayaran, nama sumber)
- Data disimpan dimana (lokal di perangkat)
- Data dikirim kemana (ke webhook endpoint yang dikonfigurasi user sendiri)
- Data tidak dijual ke pihak ketiga
- Cara menghapus data (dari menu Settings di app)
- Kontak untuk pertanyaan privasi

> Kamu bisa host Privacy Policy di GitHub Pages, blog, atau website sendiri.

Contoh link: `https://github.com/usernamemu/payhook/blob/main/PRIVACY_POLICY.md`

### 10.4 Permissions Declaration

Karena PayHook menggunakan `QUERY_ALL_PACKAGES`, kamu **harus** mengisi form **Permissions Declaration** di Play Console dan menjelaskan:

> "Aplikasi ini memerlukan daftar aplikasi terinstal agar pengguna dapat memilih aplikasi e-wallet/bank mana yang ingin dipantau notifikasinya untuk otomasi webhook pembayaran."

Jika tidak disetujui, kamu perlu mengganti cara menampilkan daftar app (misal hardcode daftar e-wallet populer saja).

---

## 11. Review & Publish

### 11.1 Checklist Final Sebelum Submit

```
✅ AAB sudah di-sign dengan upload key
✅ App signing by Google Play sudah disetup
✅ Store listing lengkap (nama, deskripsi, screenshot, ikon)
✅ Content rating sudah diisi
✅ Data safety sudah diisi
✅ Privacy policy URL sudah diisi
✅ Target audience sudah dipilih
✅ App category sudah dipilih
✅ Kontak developer sudah diisi
✅ QUERY_ALL_PACKAGES declaration sudah disubmit
```

### 11.2 Submit untuk Review

1. Pastikan semua item di checklist **Play Console dashboard** sudah hijau ✅
2. Buka track yang ingin di-publish (Internal/Production)
3. Klik **"Review release"**
4. Periksa semua warning/error
5. Klik **"Start rollout"**

### 11.3 Proses Review Google

| Tipe Review | Durasi | Keterangan |
|-------------|--------|------------|
| Aplikasi baru | 3–7 hari kerja | Review pertama paling lama |
| Update aplikasi | 1–3 hari kerja | Biasanya lebih cepat |
| Policy violation | Bisa lebih lama | Jika ada masalah kepatuhan |

> ⚠️ PayHook menggunakan `NotificationListenerService` — Google **mungkin** meminta justifikasi tambahan karena ini termasuk sensitive permission. Pastikan deskripsi di Play Console jelas menjelaskan kenapa fitur ini dibutuhkan.

---

## 12. Catatan Penting untuk PayHook

### 12.1 Sensitive Permission: NotificationListenerService

Google sangat ketat dengan `NotificationListenerService`. Kamu **harus**:

1. **Menjelaskan dengan detail** di Store Listing mengapa aplikasi membaca notifikasi
2. **Mengisi form Permissions Declaration** di Play Console
3. **Memiliki Privacy Policy** yang secara eksplisit menyebut pembacaan notifikasi
4. **Tidak menyalahgunakan** data notifikasi untuk tujuan lain

Jika Google menolak, kamu mungkin perlu:
- Membuat video demo untuk menunjukkan fungsi app
- Memperjelas use-case di deskripsi

### 12.2 QUERY_ALL_PACKAGES

Permission ini juga sensitif. Alternatif jika ditolak:
- Ganti dengan hardcode daftar package e-wallet/bank populer
- Atau gunakan `<queries>` tag di manifest untuk mendaftarkan package spesifik

### 12.3 Update Versi untuk Rilis Berikutnya

Setiap kali update, naikkan `versionCode` dan `versionName` di `app/build.gradle.kts`:

```kotlin
defaultConfig {
    applicationId = "com.payhook.app"
    minSdk = 26
    targetSdk = 34
    versionCode = 2          // Naikkan setiap rilis (integer)
    versionName = "1.1.0"    // Naikkan sesuai semver
}
```

### 12.4 Perintah Build Cepat

```powershell
# Build debug APK (untuk testing)
.\gradlew.bat assembleDebug

# Build release APK (signed)
.\gradlew.bat assembleRelease

# Build release AAB (untuk Play Store)
.\gradlew.bat bundleRelease

# Clean + Build AAB
.\gradlew.bat clean bundleRelease

# Cek output
Get-ChildItem "app\build\outputs\bundle\release\"
```

### 12.5 Struktur File Penting

```
C:\kotlin\payhook\
├── keystore.properties          ← Password keystore (JANGAN commit!)
├── local.properties             ← Path Android SDK (JANGAN commit!)
├── app/
│   ├── build.gradle.kts         ← Konfigurasi signing
│   ├── proguard-rules.pro       ← Rules obfuscation
│   └── build/outputs/
│       ├── apk/release/         ← APK signed
│       └── bundle/release/      ← AAB untuk Play Store
└── payhook-release-key.jks      ← File keystore (SIMPAN AMAN!)
```

---

## Ringkasan Langkah Cepat

```
1. keytool → buat keystore (.jks)
2. keystore.properties → simpan password
3. build.gradle.kts → tambah signingConfigs
4. gradlew bundleRelease → build AAB
5. play.google.com/console → daftar/login
6. Create app → upload AAB
7. Isi store listing, content rating, data safety
8. Submit review → tunggu approval
9. 🎉 Aplikasi live di Play Store!
```
