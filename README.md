# PayHook 🪝

**Alternatif Payment Gateway Gratis untuk Android**

PayHook mengubah notifikasi pembayaran dari aplikasi bank dan e-wallet menjadi webhook otomatis. Tanpa biaya transaksi, tanpa registrasi payment gateway.

---

## 📋 Daftar Isi

- [Apa itu PayHook?](#apa-itu-payhook)
- [Cara Kerja](#cara-kerja)
- [Fitur](#fitur)
- [Aplikasi yang Didukung](#aplikasi-yang-didukung)
- [Setup & Instalasi](#setup--instalasi)
- [Konfigurasi untuk HMS FREEHOST](#konfigurasi-untuk-hms-freehost)
- [Konfigurasi Webhook](#konfigurasi-webhook)
- [Simulasi Skenario](#simulasi-skenario)
- [Nominal Unik](#nominal-unik)
- [Tipe Autentikasi](#tipe-autentikasi)
- [Format Webhook](#format-webhook)
- [Contoh Integrasi Server](#contoh-integrasi-server)
- [Keamanan](#keamanan)
- [FAQ](#faq)
- [Build dari Source](#build-dari-source)

---

## Apa itu PayHook?

PayHook adalah aplikasi Android yang berfungsi sebagai **pengganti payment gateway** untuk menerima pembayaran otomatis. Alih-alih menggunakan layanan berbayar seperti Midtrans, Xendit, atau Doku, PayHook memanfaatkan notifikasi dari aplikasi bank dan e-wallet yang sudah ada di HP Anda.

### Perbandingan

| Fitur | Payment Gateway | PayHook |
|-------|----------------|---------|
| Biaya per transaksi | 2-4% | **Rp 0 (Gratis)** |
| Biaya bulanan | Rp 0 - 500rb | **Rp 0** |
| Registrasi | Diperlukan | **Tidak perlu** |
| Dokumen bisnis | Diperlukan | **Tidak perlu** |
| Metode bayar | Terbatas | **Semua bank & e-wallet** |
| Konfirmasi otomatis | Ya | **Ya (via webhook)** |
| Cocok untuk UMKM | Mahal | **Sempurna** |

---

## Cara Kerja

```
Pelanggan Transfer ──→ Notifikasi Bank Masuk ──→ PayHook Baca ──→ Webhook ke Server
         │                      │                      │                    │
    (QRIS/Transfer)      (Push Notification)     (Ekstrak Nominal)   (Konfirmasi Auto)
```

1. **Pelanggan membayar** via transfer bank, QRIS, atau e-wallet ke rekening Anda
2. **Notifikasi masuk** di HP Anda dari aplikasi bank/e-wallet
3. **PayHook mendeteksi** notifikasi dan mengekstrak nominal pembayaran
4. **Webhook dikirim** ke server Anda dengan data pembayaran
5. **Server mengkonfirmasi** pembayaran secara otomatis

---

## Fitur

### 🔗 Multi-Webhook
Kirim notifikasi pembayaran ke banyak server sekaligus. Cocok jika Anda punya beberapa sistem:
- Server utama (website)
- Server backup
- Bot Telegram
- Sistem akuntansi

### 📱 30+ Aplikasi Didukung
Mendukung semua bank dan e-wallet populer di Indonesia, termasuk BCA, BRI, BNI, Mandiri, DANA, GoPay, OVO, ShopeePay, dan banyak lagi.

### 🔐 4 Tipe Autentikasi
- **Bearer Token** — `Authorization: Bearer <token>`
- **API Key** — `X-API-Key: <key>` (atau header custom)
- **Basic Auth** — `Authorization: Basic <base64>`
- **Tanpa Auth** — untuk endpoint publik

### 📊 Activity Log
Semua pembayaran yang terdeteksi dicatat lengkap:
- Nominal, sumber, waktu
- Status pengiriman webhook (berhasil/gagal)
- Response body dari server
- Error message jika gagal

### 🧪 Test Webhook
Test webhook langsung dari aplikasi sebelum go-live. Kirim data pembayaran simulasi untuk memastikan server Anda menerima dan memproses dengan benar.

### 🔒 100% Lokal & Aman
- Semua data di SQLite lokal
- Tidak ada server backend PayHook
- Tidak ada cloud sync
- Tidak ada tracking/analytics
- Tidak perlu login/akun

---

## Aplikasi yang Didukung

### E-Wallet
| Aplikasi | Package | Default |
|----------|---------|---------|
| DANA | `com.dana.id` | ✅ Aktif |
| GoPay (Gojek) | `com.gojek.app` | ✅ Aktif |
| ShopeePay | `com.shopee.id` | ✅ Aktif |
| OVO | `id.co.ovo.app` | ✅ Aktif |
| LinkAja | `com.linkaja` | ✅ Aktif |
| iSaku | `id.co.isaku` | ✅ Aktif |

### Bank
| Aplikasi | Package | Default |
|----------|---------|---------|
| BCA Mobile | `com.bca` | ✅ Aktif |
| myBCA | `com.bca.myBCA` | ✅ Aktif |
| BRImo | `id.co.bri.brimo` | ✅ Aktif |
| BNI Mobile | `com.bni.mobilebanking` | ✅ Aktif |
| wondr (BNI) | `id.co.bni.wondr` | ✅ Aktif |
| Livin' Mandiri | `id.bmri.livin` | ✅ Aktif |
| BSI Mobile | `com.bsi.universalbanking` | ✅ Aktif |
| Jenius (BTPN) | `com.btpn.dc` | ✅ Aktif |
| OCTO CIMB | `id.co.cimbniaga.mobile.android` | Nonaktif |
| Bank Jago | `id.co.bankjago.app` | Nonaktif |
| SeaBank | `id.co.seabank.app` | Nonaktif |

---

## Setup & Instalasi

### Prasyarat
- Android 8.0 (API 26) atau lebih baru
- Aplikasi bank/e-wallet terinstal di perangkat yang sama
- Server/website yang bisa menerima HTTP POST (untuk webhook)

### Langkah Instalasi

#### Opsi A: Install dari APK (Pengguna)

1. **Download APK**
   - Download `PayHook-v1.0.0.apk` dari halaman Releases
   - Atau minta file APK dari developer

2. **Install APK**
   - Buka file APK di HP
   - Jika muncul peringatan "Unknown Sources", ikuti instruksi untuk mengizinkan install dari sumber ini
   - Tap "Install"

3. **Buka PayHook** → Anda akan melihat peringatan "Service Tidak Aktif"

4. **Aktifkan Akses Notifikasi** (WAJIB)
   - Tap tombol **"Aktifkan"** di dashboard, ATAU
   - Pergi manual ke: `Pengaturan Android → Notifikasi → Akses Notifikasi → PayHook → Izinkan`
   - **Tanpa ini, PayHook tidak bisa membaca notifikasi pembayaran**

5. **Tambah Webhook**
   - Tap "Webhook" → tombol **+**
   - Masukkan nama, URL endpoint, dan token (lihat bagian Konfigurasi HMS FREEHOST di bawah)
   - Tap "Test Webhook" untuk verifikasi koneksi
   - Tap "Simpan"

6. **Pilih Aplikasi** (opsional)
   - Pengaturan → Aplikasi Terpantau
   - Aktifkan/nonaktifkan bank & e-wallet sesuai kebutuhan

7. **Selesai!** PayHook akan otomatis mengirim webhook saat ada pembayaran masuk.

#### Opsi B: Build dari Source (Developer)

```bash
# 1. Clone atau copy folder payhook-android
cd payhook-android

# 2. Buka di Android Studio
#    File → Open → pilih folder payhook-android

# 3. Tunggu Gradle sync selesai

# 4. Hubungkan HP Android via USB (aktifkan Developer Options + USB Debugging)
#    atau gunakan Emulator

# 5. Klik Run (▶️) di Android Studio

# 6. Untuk build APK release:
#    Build → Generate Signed Bundle / APK → APK → buat keystore → Finish
#    APK ada di: app/build/outputs/apk/release/
```

### Persyaratan Build
- Android Studio Hedgehog (2023.1.1) atau lebih baru
- JDK 17
- Android SDK 34
- Gradle 8.5

---

## Konfigurasi untuk HMS FREEHOST

Ini adalah panduan khusus untuk menghubungkan PayHook dengan sistem **HMS FREEHOST**.

### URL Webhook HMS FREEHOST

```
URL:   https://DOMAIN-ANDA.com/api/subscription-webhook/payment-notification
Auth:  Bearer Token
Token: (lihat file .env di server, key: SUBSCRIPTION_WEBHOOK_TOKEN)
```

> **Catatan:** Ganti `DOMAIN-ANDA.com` dengan domain sebenarnya dari HMS FREEHOST Anda.
> Contoh: jika server Anda di `https://hms.freehost.my.id`, maka URL-nya:
> `https://hms.freehost.my.id/api/subscription-webhook/payment-notification`

### Cara Mendapatkan Token

Token sudah di-generate dan disimpan di file `.env` server HMS FREEHOST:

```bash
# SSH ke server, lalu:
cat .env | grep SUBSCRIPTION_WEBHOOK_TOKEN
# Output: SUBSCRIPTION_WEBHOOK_TOKEN=3c0ce53ba857930c7290b473a203f38de53dd968fe31e5e3fb48aa01d27ad93f
```

Salin nilai token tersebut dan masukkan di PayHook.

### Langkah Setup di PayHook

1. Buka PayHook → **Webhook** → tap **+**
2. Isi:
   ```
   Nama:         HMS FREEHOST
   URL:          https://DOMAIN-ANDA.com/api/subscription-webhook/payment-notification
   Tipe Auth:    Bearer Token
   Token:        3c0ce53ba857930c7290b473a203f38de53dd968fe31e5e3fb48aa01d27ad93f
   ```
3. Tap **"Test Webhook"** → harus muncul "Berhasil" (response 200 dengan `no_match` itu normal saat test, karena memang tidak ada invoice yang cocok dengan nominal test Rp 10.000)
4. Tap **Simpan**

### Endpoint Lain yang Tersedia

| Endpoint | Method | Kegunaan |
|----------|--------|----------|
| `/api/subscription-webhook/payment-notification` | POST | Webhook utama — terima notifikasi pembayaran |
| `/api/subscription-webhook/pending-invoices` | GET | Lihat daftar invoice yang belum dibayar |
| `/api/subscription-webhook/confirm/{invoice_id}` | POST | Konfirmasi invoice tertentu secara manual |

Semua endpoint menggunakan Bearer token yang sama.

---

## Simulasi Skenario

Berikut simulasi berbagai skenario yang mungkin terjadi, dan bagaimana sistem menanganinya:

### ✅ Skenario 1: Transfer Masuk + Ada Invoice Cocok (HAPPY PATH)

```
Situasi:
- Hotel "Grand Bali" punya invoice subscription pending: Rp 300.456
- Pelanggan transfer Rp 300.456 ke rekening Anda

Alur:
1. Bank kirim notifikasi: "Transfer masuk Rp 300.456 dari PT GRAND BALI"
2. PayHook deteksi → kirim webhook ke HMS: amount=300456
3. HMS cari invoice pending dengan amount=300456
4. Ditemukan 1 invoice! → Auto-confirm ✅
5. Subscription Hotel Grand Bali diperpanjang otomatis
6. Email konfirmasi dikirim ke hotel

Response HMS:
{
    "status": "confirmed",
    "message": "Payment matched and confirmed automatically.",
    "invoice_number": "INV-2026-0042",
    "hotel": "Grand Bali",
    "subscription_ends_at": "2026-06-20"
}
```

### ⚠️ Skenario 2: Transfer Masuk + TIDAK ADA Invoice (Yang Anda Tanyakan)

```
Situasi:
- Tidak ada hotel yang punya tagihan pending
- Seseorang transfer Rp 500.000 ke rekening Anda (mungkin teman, keluarga, atau salah kirim)

Alur:
1. Bank kirim notifikasi: "Transfer masuk Rp 500.000 dari BUDI"
2. PayHook deteksi → kirim webhook ke HMS: amount=500000
3. HMS cari invoice pending dengan amount=500000
4. TIDAK DITEMUKAN ❌
5. HMS return response: status="no_match" (HTTP 200)
6. PayHook catat di Activity Log dengan status "success" (webhook terkirim, tapi no match)

Response HMS:
{
    "status": "no_match",
    "message": "No pending invoice matches the payment amount.",
    "amount": 500000
}

Dampak: ✅ AMAN — Tidak ada aksi apapun di HMS. Tidak ada subscription yang terbuat.
         Transfer uang tetap masuk normal ke rekening Anda.
         Di PayHook, log tercatat sebagai "success" (webhook berhasil dikirim).
```

### ⚠️ Skenario 3: Transfer Masuk + Ada BANYAK Invoice dengan Nominal Sama

```
Situasi:
- Hotel "Maju" punya invoice Rp 300.812
- Hotel "Jaya" punya invoice Rp 300.812 (kebetulan nominal unik sama — sangat jarang)
- Transfer masuk Rp 300.812

Alur:
1. PayHook kirim webhook: amount=300812
2. HMS cari → ditemukan 2 invoice!
3. HMS TIDAK auto-confirm (ambiguous) ⚠️
4. HMS return: status="ambiguous" dengan daftar invoice
5. Admin harus konfirmasi manual via dashboard HMS

Response HMS:
{
    "status": "ambiguous",
    "message": "Multiple pending invoices match this amount. Manual confirmation required.",
    "matching_count": 2,
    "invoices": [
        {"invoice_number": "INV-2026-0043", "hotel": "Maju", "amount": 300812},
        {"invoice_number": "INV-2026-0044", "hotel": "Jaya", "amount": 300812}
    ]
}

Dampak: ✅ AMAN — Tidak ada yang terconfirm otomatis.
         Admin HMS harus pilih invoice mana yang benar.
```

### ⚠️ Skenario 4: Transfer KELUAR (Bayar Sesuatu)

```
Situasi:
- Anda membayar tagihan listrik Rp 200.000 dari BCA

Alur:
1. BCA kirim notifikasi: "Transfer keluar Rp 200.000 ke PLN"
2. PayHook baca notifikasi → deteksi kata "keluar"/"terkirim"/"sent"
3. AmountExtractor.isIncomingPayment() return FALSE
4. Notifikasi DIABAIKAN, webhook TIDAK dikirim ❌

Dampak: ✅ AMAN — PayHook hanya memproses pembayaran MASUK.
         Tidak ada log yang tercatat.
```

### ⚠️ Skenario 5: Notifikasi Non-Keuangan dari Bank

```
Situasi:
- BCA kirim notifikasi promo: "Promo akhir tahun! Cashback 50%"

Alur:
1. PayHook baca notifikasi → coba ekstrak nominal
2. AmountExtractor.extract() return NULL (tidak ada format Rp/IDR)
3. Notifikasi DIABAIKAN, webhook TIDAK dikirim

Dampak: ✅ AMAN — Notifikasi promo/info diabaikan.
```

### ⚠️ Skenario 6: Invoice Sudah Dibayar, Transfer Masuk Lagi (Double Payment)

```
Situasi:
- Hotel "Grand" sudah bayar invoice Rp 300.456 kemarin
- Hari ini ada transfer masuk Rp 300.456 lagi (mungkin salah kirim)

Alur:
1. PayHook kirim webhook: amount=300456
2. HMS cari invoice PENDING dengan amount=300456
3. Invoice lama statusnya sudah "paid" → TIDAK ikut dicari
4. Hasil: no_match (karena tidak ada invoice PENDING yang cocok)

Response HMS:
{
    "status": "no_match",
    "message": "No pending invoice matches the payment amount.",
    "amount": 300456
}

Dampak: ✅ AMAN — Invoice yang sudah paid tidak bisa di-confirm ulang.
```

### ⚠️ Skenario 7: Webhook Gagal (Server Down / Timeout)

```
Situasi:
- Ada transfer masuk Rp 300.456
- Server HMS sedang down/maintenance

Alur:
1. PayHook kirim webhook → timeout / connection refused
2. PayHook catat di Activity Log: status="failed", error="Connection refused"
3. Statistik webhook: failureCount bertambah

Dampak: ⚠️ PEMBAYARAN TIDAK TERKONFIRMASI — tapi tercatat di log PayHook.
         Solusi: Admin bisa lihat log PayHook, lalu konfirmasi manual di HMS.
         Saat ini PayHook TIDAK retry otomatis (fitur untuk versi mendatang).
```

### ⚠️ Skenario 8: Notifikasi dari Aplikasi yang Tidak Dimonitor

```
Situasi:
- Ada transfer masuk di PayPal (yang default-nya nonaktif di PayHook)
- PayPal kirim notifikasi

Alur:
1. PayHook cek package "com.paypal.android.p2pmobile"
2. Package ini ada di daftar tapi isEnabled=false
3. Notifikasi DIABAIKAN

Dampak: ✅ AMAN — Hanya aplikasi yang diaktifkan yang diproses.
```

### Ringkasan Penanganan

| Skenario | Ditangani Oleh | Hasil |
|----------|---------------|-------|
| Ada invoice cocok | HMS FREEHOST | Auto-confirm ✅ |
| Tidak ada invoice | HMS FREEHOST | Return `no_match`, tidak ada aksi |
| Banyak invoice cocok | HMS FREEHOST | Return `ambiguous`, perlu manual |
| Transfer keluar | PayHook | Diabaikan (filter kata kunci) |
| Notifikasi promo | PayHook | Diabaikan (tidak ada nominal) |
| Double payment | HMS FREEHOST | Return `no_match` (invoice lama sudah `paid`) |
| Server down | PayHook | Log sebagai `failed`, admin cek manual |
| App tidak dimonitor | PayHook | Diabaikan (isEnabled=false) |

---

## Tipe Autentikasi

PayHook mendukung 4 tipe autentikasi. Ini untuk memastikan bahwa **server Anda hanya menerima webhook dari PayHook Anda**, bukan dari orang asing.

### Analogi Sederhana

Bayangkan webhook seperti **kurir mengirim paket ke rumah Anda**. Tipe autentikasi adalah **cara kurir membuktikan bahwa dia kurir yang sah**:

- **Bearer Token** = Kurir menunjukkan **kartu akses khusus**
- **API Key** = Kurir menyebutkan **kode rahasia**
- **Basic Auth** = Kurir menunjukkan **username & password**
- **Tanpa Auth** = Siapa saja bisa masuk (tidak disarankan)

### Detail Setiap Tipe

#### 1. Bearer Token (DIREKOMENDASIKAN ✅)

```
Cara kerja:
- PayHook mengirim token di header HTTP "Authorization"
- Format: "Authorization: Bearer abc123xyz..."
- Server Anda cek apakah token sesuai

Contoh request yang dikirim PayHook:
POST /api/webhook HTTP/1.1
Authorization: Bearer 3c0ce53ba857930c7290b473a203f38de53dd968fe31e5e3fb48aa01d27ad93f
Content-Type: application/json

{"amount": 300456, "source": "BCA Mobile", ...}
```

**Ini yang dipakai HMS FREEHOST.** Di server Laravel:
```php
$token = $request->bearerToken();  // Ambil token dari header
if ($token !== config('subscription.webhook_token')) {
    return response()->json(['error' => 'Unauthorized'], 401);
}
```

**Setting di PayHook:**
```
Tipe Auth:    Bearer Token
Token:        (paste token dari .env server)
Nama Header:  (kosongkan, default: Authorization)
```

#### 2. API Key

```
Cara kerja:
- PayHook mengirim token di header HTTP custom (misal "X-API-Key")
- Anda bisa pilih nama header sendiri

Contoh request:
POST /api/webhook HTTP/1.1
X-API-Key: my_secret_api_key_123
Content-Type: application/json

{"amount": 300456, ...}
```

**Kapan dipakai:** Jika server Anda menggunakan API key di header custom (bukan Authorization).

**Setting di PayHook:**
```
Tipe Auth:      API Key
Token:          my_secret_api_key_123
Nama Header:    X-API-Key        ← bisa diganti sesuai server Anda
```

#### 3. Basic Auth

```
Cara kerja:
- PayHook mengirim username:password yang di-encode Base64
- Format: "Authorization: Basic dXNlcjpwYXNz..."

Contoh request:
POST /api/webhook HTTP/1.1
Authorization: Basic dXNlcjpwYXNzd29yZA==
Content-Type: application/json

{"amount": 300456, ...}
```

**Kapan dipakai:** Jika server Anda menggunakan HTTP Basic Authentication.

**Setting di PayHook:**
```
Tipe Auth:    Basic Auth
Token:        username:password     ← format user:pass
```

#### 4. Tanpa Auth

```
Cara kerja:
- Tidak ada header autentikasi yang dikirim
- Siapa saja yang tahu URL bisa mengirim data

Contoh request:
POST /api/webhook HTTP/1.1
Content-Type: application/json

{"amount": 300456, ...}
```

**⚠️ TIDAK DISARANKAN** — tanpa autentikasi, orang lain bisa mengirim data palsu ke server Anda.

**Kapan boleh dipakai:** Hanya untuk testing di localhost.

### Untuk HMS FREEHOST, Pakai Yang Mana?

**Bearer Token.** Ini sudah dikonfigurasi di HMS FREEHOST. Token-nya ada di `.env` server.

---

## Konfigurasi Webhook

### Tambah Webhook Baru

```
Nama:     Server Utama
URL:      https://yourserver.com/api/payment-webhook
Token:    (tap Generate untuk token random)
Auth:     Bearer Token
```

### Beberapa Webhook Sekaligus

Anda bisa menambahkan beberapa webhook. Semua webhook aktif akan menerima notifikasi pembayaran secara bersamaan:

```
Webhook 1: Server Utama (HTTPS)     ✅ Aktif
Webhook 2: Bot Telegram              ✅ Aktif
Webhook 3: Server Staging             ❌ Nonaktif
```

---

## Nominal Unik

### Konsep

Nominal unik adalah teknik untuk **mengidentifikasi pembayaran** tanpa kode referensi. Caranya: tambahkan angka kecil random (Rp 1-999) ke total pembayaran.

### Contoh

| Invoice | Harga Asli | Nominal Unik | Total Bayar |
|---------|-----------|--------------|-------------|
| INV-001 | Rp 100.000 | 347 | **Rp 100.347** |
| INV-002 | Rp 100.000 | 812 | **Rp 100.812** |
| INV-003 | Rp 250.000 | 63 | **Rp 250.063** |

### Alur Pencocokan

```
1. Server membuat invoice Rp 100.347 (100.000 + 347 unik)
2. Pelanggan transfer Rp 100.347
3. Bank kirim notifikasi → PayHook deteksi Rp 100.347
4. Webhook kirim amount: 100347 ke server
5. Server cari invoice dengan unique_amount = 100347
6. Ditemukan! → Konfirmasi pembayaran otomatis ✅
```

### Implementasi Laravel (HMS)

Di sistem HMS FREEHOST, nominal unik sudah diimplementasikan:

```php
// SubscriptionInvoice model
protected static function booted(): void
{
    static::creating(function (SubscriptionInvoice $invoice) {
        // Generate unique amount: base_amount + random(1-999)
        $suffix = random_int(1, 999);
        $invoice->unique_amount = $invoice->amount + $suffix;
    });
}
```

---

## Format Webhook

PayHook mengirim POST request dengan JSON body:

### Request

```
POST https://yourserver.com/api/webhook
Content-Type: application/json
Authorization: Bearer <your-token>
User-Agent: PayHook-Android/1.0
```

### Body

```json
{
    "amount": 100347,
    "source": "BCA Mobile",
    "package_name": "com.bca",
    "notification_title": "Transfer Masuk",
    "notification_text": "Transfer masuk Rp 100.347 dari BUDI SANTOSO",
    "timestamp": 1704067200000,
    "sent_by": "PayHook"
}
```

### Field Description

| Field | Type | Keterangan |
|-------|------|-----------|
| `amount` | integer | Nominal dalam Rupiah (tanpa desimal) |
| `source` | string | Nama aplikasi sumber (BCA Mobile, DANA, dll) |
| `package_name` | string | Android package name aplikasi |
| `notification_title` | string | Judul notifikasi asli |
| `notification_text` | string | Isi notifikasi asli (max 500 char) |
| `timestamp` | long | Unix timestamp (milliseconds) |
| `sent_by` | string | Selalu "PayHook" |

---

## Contoh Integrasi Server

### Laravel

```php
// routes/api.php
Route::post('/payment-webhook', [WebhookController::class, 'handle']);

// app/Http/Controllers/WebhookController.php
class WebhookController extends Controller
{
    public function handle(Request $request): JsonResponse
    {
        // Verifikasi token
        $token = $request->bearerToken();
        if ($token !== config('services.payhook.token')) {
            return response()->json(['error' => 'Unauthorized'], 401);
        }

        $amount = $request->input('amount');
        $source = $request->input('source');

        // Cari invoice berdasarkan nominal unik
        $invoice = Invoice::where('unique_amount', $amount)
            ->where('status', 'pending')
            ->first();

        if ($invoice) {
            $invoice->update([
                'status' => 'paid',
                'paid_at' => now(),
                'payment_source' => $source,
            ]);

            // Kirim notifikasi ke user
            $invoice->user->notify(new PaymentConfirmed($invoice));

            return response()->json(['message' => 'Payment confirmed']);
        }

        return response()->json(['message' => 'No matching invoice'], 404);
    }
}
```

### Express.js (Node.js)

```javascript
app.post('/api/payment-webhook', (req, res) => {
    const token = req.headers['authorization']?.replace('Bearer ', '');
    if (token !== process.env.PAYHOOK_TOKEN) {
        return res.status(401).json({ error: 'Unauthorized' });
    }

    const { amount, source, timestamp } = req.body;
    
    // Cari order berdasarkan nominal
    const order = await Order.findOne({ 
        uniqueAmount: amount, 
        status: 'pending' 
    });
    
    if (order) {
        order.status = 'paid';
        order.paidAt = new Date(timestamp);
        await order.save();
        res.json({ message: 'OK' });
    } else {
        res.status(404).json({ message: 'Not found' });
    }
});
```

---

## Keamanan

### Data Lokal
Semua data PayHook disimpan di **SQLite lokal** di perangkat Anda:
- Konfigurasi webhook
- Log aktivitas
- Daftar aplikasi

**Tidak ada data yang dikirim ke server PayHook.** Kami tidak memiliki server.

### Token Kriptografis
Token di-generate menggunakan `java.security.SecureRandom` — standar kriptografi yang sama digunakan oleh bank.

### Izin Minimal
PayHook hanya memerlukan **satu izin**: `BIND_NOTIFICATION_LISTENER_SERVICE` (membaca notifikasi).

### Tips Keamanan
1. Selalu gunakan **HTTPS** untuk URL webhook
2. Gunakan token yang panjang dan acak (tap Generate)
3. Aktifkan kunci layar (PIN/Sidik Jari) di HP Anda
4. Jangan screenshot halaman yang menampilkan token
5. Verifikasi token di server Anda (jangan hanya percaya request)

---

## FAQ

### Q: Apakah PayHook mengirim data saya ke server lain?
**Tidak.** PayHook hanya mengirim data ke webhook yang ANDA konfigurasi. Tidak ada server PayHook.

### Q: Apakah aman memberi akses notifikasi?
PayHook hanya memproses notifikasi dari aplikasi yang Anda pilih (bank/e-wallet). Notifikasi dari WhatsApp, SMS, gmail, dll diabaikan.

### Q: Apa bedanya dengan Midtrans?
Midtrans menyediakan halaman checkout dan virtual account. PayHook lebih sederhana — Anda terima transfer langsung ke rekening Anda, lalu PayHook memberitahu server Anda. Tanpa biaya.

### Q: Bagaimana jika HP mati?
PayHook butuh HP dalam keadaan menyala dan terhubung internet. Untuk bisnis serius, gunakan HP dedicated yang selalu menyala dan charging.

### Q: Bisa untuk toko online?
Ya! Buat invoice dengan nominal unik di website, minta pembeli transfer, PayHook akan mendeteksi dan mengkonfirmasi otomatis.

### Q: Apakah bisa mendeteksi pembayaran keluar?
Tidak. PayHook menggunakan filter kata kunci untuk hanya mendeteksi **pembayaran masuk** (kredit). Transfer keluar diabaikan.

### Q: Berapa akurat pendeteksian?
Sangat akurat untuk bank dan e-wallet populer. PayHook menggunakan regex pattern yang mendukung berbagai format nominal Indonesia.

---

## Build dari Source

### Prasyarat
- Android Studio Hedgehog (2023.1.1) atau lebih baru
- JDK 17
- Android SDK 34

### Langkah Build

```bash
# Clone repository
git clone https://github.com/your-repo/payhook-android.git
cd payhook-android

# Build debug APK
./gradlew assembleDebug

# APK berada di:
# app/build/outputs/apk/debug/app-debug.apk
```

### Struktur Project

```
payhook-android/
├── app/src/main/java/com/payhook/app/
│   ├── PayHookApp.kt              # Application class
│   ├── MainActivity.kt            # Entry point + Navigation
│   ├── data/
│   │   ├── local/
│   │   │   ├── Daos.kt            # Room DAOs
│   │   │   └── PayHookDatabase.kt # Room Database
│   │   └── model/
│   │       ├── WebhookConfig.kt   # Konfigurasi webhook
│   │       ├── ActivityLog.kt     # Log aktivitas
│   │       └── MonitoredApp.kt    # Aplikasi terpantau
│   ├── service/
│   │   ├── PaymentNotificationService.kt  # Listener notifikasi
│   │   └── WebhookSender.kt              # HTTP client webhook
│   ├── ui/
│   │   ├── components/            # Komponen UI reusable
│   │   ├── navigation/            # Route definitions
│   │   ├── screens/               # Semua layar
│   │   └── theme/                 # Material 3 theme
│   └── util/
│       ├── AmountExtractor.kt     # Parser nominal Rupiah
│       ├── DefaultApps.kt        # Daftar bank & e-wallet
│       └── TokenGenerator.kt     # Crypto token generator
├── app/src/main/res/
│   └── values/
│       ├── strings.xml            # Teks (Bahasa Indonesia)
│       ├── colors.xml             # Warna brand
│       └── themes.xml             # Android theme
└── README.md                      # Dokumentasi ini
```

---

## Tech Stack

- **Kotlin** — Bahasa utama
- **Jetpack Compose** — UI framework modern
- **Material 3** — Design system
- **Room** — Local database (SQLite)
- **OkHttp** — HTTP client
- **Navigation Compose** — Navigation
- **Coroutines + Flow** — Async & reactive

---

## Lisensi

MIT License — Bebas digunakan untuk keperluan pribadi maupun komersial.

---

## Support

Jika PayHook membantu usaha Anda, pertimbangkan untuk:
- ⭐ Beri bintang di GitHub
- 🐛 Laporkan bug di Issues
- 💡 Usulkan fitur baru

**PayHook** — Terima pembayaran, tanpa biaya. 🪝
