# Panduan Lengkap Penggunaan PayHook

**Versi:** 1.0.0 | **Terakhir diperbarui:** Maret 2026

> PayHook adalah aplikasi Android gratis yang membaca notifikasi pembayaran masuk dari aplikasi
> bank/e-wallet di HP Anda, lalu mengirimkan data pembayaran ke server Anda secara otomatis
> melalui webhook. Bayangkan seperti "penghubung" antara notifikasi HP dan sistem billing Anda.

---

## Daftar Isi

1. [Apa Itu PayHook?](#1-apa-itu-payhook)
2. [Cara Kerja PayHook](#2-cara-kerja-payhook)
3. [Instalasi & Setup Awal](#3-instalasi--setup-awal)
4. [Konfigurasi Webhook](#4-konfigurasi-webhook)
5. [Menambah Aplikasi Terpantau](#5-menambah-aplikasi-terpantau)
6. [Integrasi dengan Laravel](#6-integrasi-dengan-laravel)
7. [Integrasi dengan Framework Lain](#7-integrasi-dengan-framework-lain)
8. [Persiapan Server](#8-persiapan-server)
9. [Teknik Nominal Unik](#9-teknik-nominal-unik)
10. [Keamanan](#10-keamanan)
11. [Skenario Penggunaan](#11-skenario-penggunaan)
12. [FAQ (Pertanyaan Umum)](#12-faq-pertanyaan-umum)

---

## 1. Apa Itu PayHook?

### Masalah yang Diselesaikan

Kalau Anda punya toko online, hotel, atau bisnis apapun yang menerima pembayaran via transfer
bank atau QRIS, Anda pasti pernah mengalami ini:

1. Pelanggan bayar via transfer/QRIS
2. Anda harus **cek manual** apakah uang sudah masuk
3. Lalu **konfirmasi manual** pesanan/invoice pelanggan

Proses ini memakan waktu, rawan terlewat, dan tidak bisa dilakukan 24 jam.

### Solusi PayHook

PayHook mengotomasi proses ini:

1. Pelanggan bayar → uang masuk ke rekening/e-wallet Anda
2. HP Anda menerima notifikasi "Uang masuk Rp 300.000"
3. **PayHook membaca notifikasi** itu dan mengekstrak nominal (Rp 300.000)
4. **PayHook mengirim data** ke server Anda via webhook
5. **Server Anda mencocokkan** nominal dengan invoice → **auto-confirm**

**Hasilnya:** Konfirmasi pembayaran otomatis, tanpa biaya payment gateway, langsung ke rekening Anda.

### Kenapa Bukan Pakai Payment Gateway?

| Aspek | Payment Gateway (Midtrans/Xendit) | PayHook |
|-------|----------------------------------|---------|
| Biaya per transaksi | 0.7% - 4% | **Gratis** |
| Uang masuk ke | Rekening perantara (T+1 s/d T+3) | **Langsung ke rekening Anda** |
| Setup | Daftar, verifikasi, integrasi API | Install app, buat webhook |
| Cocok untuk | Bisnis besar, e-commerce | **UMKM, hotel kecil, toko online** |

---

## 2. Cara Kerja PayHook

### Diagram Alur

```
┌──────────────────────────────────────────────────────────────────────┐
│                                                                      │
│  [Pelanggan]                                                         │
│       │                                                              │
│       │ 1. Bayar via QRIS / Transfer                                 │
│       ▼                                                              │
│  [Bank/E-Wallet Anda]                                                │
│       │                                                              │
│       │ 2. Kirim notifikasi ke HP                                    │
│       │    "Uang masuk Rp 300.000 dari DARMA RIDUAN"                 │
│       ▼                                                              │
│  [PayHook di HP Anda]                                                │
│       │                                                              │
│       │ 3. Baca notifikasi                                           │
│       │ 4. Ekstrak nominal → Rp 300.000                              │
│       │ 5. Deteksi: pembayaran MASUK (bukan keluar)                  │
│       │                                                              │
│       │ 6. Kirim POST request ke webhook                             │
│       ▼                                                              │
│  [Server Anda]                                                       │
│       │                                                              │
│       │ 7. Terima data: amount=300000, source="Superbank"            │
│       │ 8. Cari invoice pending dengan nominal Rp 300.000            │
│       │ 9. Ditemukan! → Update status jadi "Paid"                    │
│       │ 10. Kirim email konfirmasi ke pelanggan                      │
│       ▼                                                              │
│  [✅ Selesai - Pembayaran terkonfirmasi otomatis]                    │
│                                                                      │
└──────────────────────────────────────────────────────────────────────┘
```

### Data yang Dikirim PayHook (JSON)

Setiap kali mendeteksi pembayaran masuk, PayHook mengirim POST request seperti ini:

```http
POST https://server-anda.com/api/webhook/payment
Headers:
  Authorization: Bearer token_anda_disini
  Content-Type: application/json
  User-Agent: PayHook-Android/1.0

Body:
{
  "amount": 300000,
  "source": "Superbank",
  "reference": "PH-1711425600000",
  "timestamp": "2026-03-26 10:26:00",
  "package_name": "id.co.bankfama.android",
  "notification_title": "Asik, ada uang masuk dari DARMA RIDUAN",
  "notification_text": "Rp300.000,00 udah masuk ke Tabungan Utama kamu.",
  "sent_by": "PayHook"
}
```

**Penjelasan field:**

| Field | Tipe | Penjelasan |
|-------|------|------------|
| `amount` | integer | Nominal pembayaran dalam Rupiah (tanpa desimal) |
| `source` | string | Nama aplikasi sumber (nama yang tampil di PayHook) |
| `reference` | string | ID referensi unik, format `PH-{unix_timestamp}` |
| `timestamp` | string | Waktu deteksi, format `YYYY-MM-DD HH:mm:ss` |
| `package_name` | string | Package Android aplikasi sumber, misal `id.dana` |
| `notification_title` | string | Judul notifikasi asli dari bank/e-wallet |
| `notification_text` | string | Isi teks notifikasi (maks. 500 karakter) |
| `sent_by` | string | Selalu `"PayHook"` (identifikasi pengirim) |

### Format Nominal yang Dikenali

PayHook bisa membaca berbagai format nominal Rupiah:

| Format | Contoh | Hasil |
|--------|--------|-------|
| Rp + titik ribuan | Rp 300.000 | 300000 |
| Rp + titik + koma desimal | Rp300.000,00 | 300000 |
| Rp. (dengan titik) | Rp. 1.500.000 | 1500000 |
| IDR | IDR 300,000 | 300000 |
| Tanpa prefix | 300.000 | 300000 |
| Jutaan | Rp 1.234.567 | 1234567 |

### Filter Cerdas: Hanya Uang Masuk

PayHook **tidak** memproses notifikasi uang keluar. Ia mendeteksi kata kunci:

| Diproses (Uang Masuk) | Diabaikan (Uang Keluar) |
|------------------------|------------------------|
| "diterima", "masuk", "terima" | "terkirim", "keluar", "kirim" |
| "received", "incoming", "credit" | "sent", "outgoing", "debit" |
| "saldo bertambah", "transfer masuk" | "saldo berkurang", "bayar", "penarikan" |

---

## 3. Instalasi & Setup Awal

### Langkah 1: Install PayHook

Install APK di HP Android Anda (minSdk 26 = Android 8.0+).

### Langkah 2: Aktifkan Notification Listener

Ini adalah langkah **paling penting**. Tanpa ini, PayHook tidak bisa membaca notifikasi.

1. Buka PayHook → di Home Screen, ada peringatan **"Notification Listener belum aktif"**
2. Tap peringatan tersebut → akan membuka **Settings Android**
3. Cari **"PayHook"** di daftar → **aktifkan toggle**
4. Konfirmasi dialog izin
5. Kembali ke PayHook → status berubah jadi **"Aktif"**

> ⚠️ **Catatan:** Beberapa HP (Xiaomi, OPPO, Vivo) perlu pengaturan tambahan agar PayHook
> tidak di-kill oleh sistem. Masuk ke Settings → Battery → PayHook → matikan "Battery Optimization".

### Langkah 3: Setup Selesai

Setelah Notification Listener aktif, PayHook sudah siap. Selanjutnya:
1. Tambahkan **webhook** (tujuan pengiriman data)
2. Tambahkan **aplikasi terpantau** (aplikasi bank/e-wallet yang mau dibaca)

---

## 4. Konfigurasi Webhook

### Menambah Webhook Baru

1. Buka PayHook → tap **"Kelola Webhook"** atau ikon **+**
2. Isi form:

| Field | Contoh | Penjelasan |
|-------|--------|------------|
| Nama Webhook | HMS Payment Auto-Confirm | Label untuk Anda, bebas |
| URL Endpoint | `https://hms.freehost.id/api/subscription-webhook/payment-notification` | URL server yang menerima data |
| Tipe Autentikasi | Bearer Token | Pilih sesuai server Anda |
| Bearer Token | `6c00ef71aed5952e...` | Token yang sama dengan di server |
| Status | Aktif | Toggle on/off |

3. Tap **"Test Webhook"** untuk memastikan koneksi ke server berhasil
4. Tap **"Simpan"**

### 4 Tipe Autentikasi

| Tipe | Header yang Dikirim | Cocok Untuk |
|------|---------------------|-------------|
| **Bearer Token** | `Authorization: Bearer <token>` | Laravel, Node.js, umumnya API modern |
| **API Key** | `X-API-Key: <token>` (bisa custom header) | API Gateway, beberapa REST API |
| **Basic Auth** | `Authorization: Basic <base64>` | Server lama, Jenkins, Grafana |
| **Tanpa Auth** | Tidak ada header auth | Testing, server internal |

### Multiple Webhook

Anda bisa menambahkan **banyak webhook** sekaligus. Semua webhook aktif akan menerima data
secara bersamaan (paralel). Contoh penggunaan:

- Webhook 1 → Server billing (konfirmasi pembayaran)
- Webhook 2 → Telegram bot (notifikasi ke admin)
- Webhook 3 → Google Sheets (pencatatan)

### Test Webhook

Saat Anda klik **"Test Webhook"**, PayHook mengirim data dummy:

```json
{
  "amount": 10000,
  "source": "PayHook Test",
  "reference": "PH-1711425600000",
  "timestamp": "2026-03-26 10:00:00",
  "package_name": "com.payhook.app",
  "notification_title": "Test Pembayaran",
  "notification_text": "Ini adalah test webhook dari PayHook",
  "sent_by": "PayHook"
}
```

**Hasil yang diharapkan:**

| Response | Arti |
|----------|------|
| ✅ 200 `{"status": "no_match"}` | Koneksi **berhasil**. Tidak ada invoice Rp 10.000 yang pending — normal |
| ✅ 200 `{"status": "confirmed"}` | Koneksi berhasil. Kebetulan ada invoice Rp 10.000 yang cocok |
| ❌ 401 Unauthorized | Token **salah** — periksa token di server dan di PayHook |
| ❌ 404 Not Found | URL **salah** — periksa endpoint URL |
| ❌ 422 Unprocessable | Format payload **tidak sesuai** — periksa validasi di server |
| ❌ 500 Internal Server Error | Ada **bug di server** — cek log server |
| ❌ Connection timeout | Server **tidak bisa dijangkau** — cek URL, DNS, firewall |

---

## 5. Menambah Aplikasi Terpantau

### Langkah-langkah

1. Buka PayHook → tap **"Aplikasi Terpantau"** di Home
2. Tap tombol **"+ Tambah Aplikasi"**
3. Akan muncul daftar semua aplikasi di HP Anda
4. Cari dan pilih aplikasi bank/e-wallet yang ingin dipantau
5. Aplikasi langsung aktif dengan toggle ON

### Aplikasi yang Disarankan untuk Dipantau

| Aplikasi | Package Name | Keterangan |
|----------|-------------|------------|
| DANA | `id.dana` | E-wallet, QRIS |
| GoPay (Gojek) | `com.gojek.app` | E-wallet, QRIS |
| OVO | `com.ovo.facebank` | E-wallet |
| ShopeePay | `com.shopee.id` | E-wallet |
| BCA Mobile | `com.bca.bca` | M-banking |
| BRI Mobile | `id.co.bri.brimo` | M-banking |
| BNI Mobile | `src.com.bni` | M-banking |
| Mandiri Livin | `id.co.mandiri.mandirilivin` | M-banking |
| Bank Jago | `id.co.bankjago.app` | Digital bank |
| Superbank | `id.co.bankfama.android` | Digital bank |

> **Catatan:** Anda hanya perlu menambahkan aplikasi bank/e-wallet yang **Anda gunakan
> untuk menerima pembayaran**. Tidak perlu semua.

### Toggle On/Off

Setiap aplikasi terpantau bisa di-toggle on/off tanpa menghapusnya. Berguna jika Anda
ingin sementara berhenti memantau aplikasi tertentu.

---

## 6. Integrasi dengan Laravel

Ini adalah panduan step-by-step untuk menghubungkan PayHook dengan aplikasi Laravel Anda.

### Langkah 1: Tambahkan Konfigurasi Token

**File:** `.env`
```env
PAYHOOK_WEBHOOK_TOKEN=token_random_yang_aman_minimal_32_karakter
```

**File:** `config/payhook.php` (buat baru)
```php
<?php

return [
    'webhook_token' => env('PAYHOOK_WEBHOOK_TOKEN'),
    'amount_tolerance' => env('PAYHOOK_AMOUNT_TOLERANCE', 0),
];
```

### Langkah 2: Buat Route

**File:** `routes/api.php`
```php
use App\Http\Controllers\Api\PayHookWebhookController;

Route::post('/payhook/payment', [PayHookWebhookController::class, 'handlePayment']);
Route::get('/payhook/pending-invoices', [PayHookWebhookController::class, 'pendingInvoices']);
Route::post('/payhook/confirm/{invoice}', [PayHookWebhookController::class, 'confirmInvoice']);
```

> Route ini **tidak boleh** dilindungi middleware `auth` biasa karena request datang dari HP,
> bukan browser. Autentikasi pakai Bearer Token.

### Langkah 3: Buat Controller

**File:** `app/Http/Controllers/Api/PayHookWebhookController.php`

```php
<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Invoice;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Log;

class PayHookWebhookController extends Controller
{
    /**
     * Terima notifikasi pembayaran dari PayHook.
     *
     * PayHook mengirim POST setiap kali mendeteksi pembayaran masuk
     * di HP yang menjalankan PayHook.
     */
    public function handlePayment(Request $request): JsonResponse
    {
        // ==========================================
        // STEP 1: Verifikasi token
        // ==========================================
        $token = $request->bearerToken();
        $expected = config('payhook.webhook_token');

        if (!$expected || !$token || !hash_equals($expected, $token)) {
            Log::warning('PayHook webhook: token tidak valid', [
                'ip' => $request->ip(),
            ]);
            return response()->json(['error' => 'Unauthorized'], 401);
        }

        // ==========================================
        // STEP 2: Validasi data
        // ==========================================
        $validated = $request->validate([
            'amount'    => 'required|integer|min:1',
            'source'    => 'nullable|string|max:100',
            'reference' => 'nullable|string|max:255',
            'timestamp' => 'nullable|date',
        ]);
        // Field lain (package_name, notification_title, dll)
        // boleh diabaikan atau disimpan untuk keperluan log.

        $amount = (int) $validated['amount'];

        Log::info('PayHook: pembayaran diterima', [
            'amount'    => $amount,
            'source'    => $validated['source'] ?? '-',
            'reference' => $validated['reference'] ?? '-',
        ]);

        // ==========================================
        // STEP 3: Cari invoice yang cocok
        // ==========================================
        $tolerance = (int) config('payhook.amount_tolerance', 0);

        $query = Invoice::where('status', 'pending');

        if ($tolerance > 0) {
            $query->whereBetween('amount', [$amount - $tolerance, $amount + $tolerance]);
        } else {
            $query->where('amount', $amount);
        }

        $matches = $query->orderBy('created_at')->get();

        // ==========================================
        // STEP 4: Proses hasil
        // ==========================================

        // Tidak ada yang cocok
        if ($matches->isEmpty()) {
            return response()->json([
                'status'  => 'no_match',
                'message' => 'Tidak ada invoice pending dengan nominal ini.',
                'amount'  => $amount,
            ]);
        }

        // Tepat 1 invoice cocok → auto-confirm
        if ($matches->count() === 1) {
            $invoice = $matches->first();

            $invoice->update([
                'status'       => 'paid',
                'paid_at'      => now(),
                'paid_via'     => $validated['source'] ?? 'payhook',
                'reference'    => $validated['reference'] ?? null,
                'confirmed_by' => 'payhook|auto',
            ]);

            // Kirim email/notifikasi ke pelanggan (opsional)
            // Mail::to($invoice->customer_email)->send(new PaymentConfirmed($invoice));

            Log::info('PayHook: invoice dikonfirmasi otomatis', [
                'invoice_id'     => $invoice->id,
                'invoice_number' => $invoice->invoice_number,
                'amount'         => $invoice->amount,
            ]);

            return response()->json([
                'status'         => 'confirmed',
                'message'        => 'Pembayaran cocok dan dikonfirmasi otomatis.',
                'invoice_number' => $invoice->invoice_number,
            ]);
        }

        // Lebih dari 1 invoice cocok → butuh review manual
        Log::warning('PayHook: multiple invoice cocok', [
            'amount' => $amount,
            'count'  => $matches->count(),
        ]);

        return response()->json([
            'status'         => 'ambiguous',
            'message'        => 'Ada beberapa invoice dengan nominal sama. Perlu konfirmasi manual.',
            'matching_count' => $matches->count(),
            'invoices'       => $matches->map(fn ($inv) => [
                'id'             => $inv->id,
                'invoice_number' => $inv->invoice_number,
                'amount'         => $inv->amount,
                'customer'       => $inv->customer_name ?? null,
            ]),
        ]);
    }

    /**
     * Lihat daftar invoice pending (opsional, untuk monitoring).
     */
    public function pendingInvoices(Request $request): JsonResponse
    {
        // Verifikasi token (sama seperti di atas)
        $token = $request->bearerToken();
        $expected = config('payhook.webhook_token');

        if (!$expected || !$token || !hash_equals($expected, $token)) {
            return response()->json(['error' => 'Unauthorized'], 401);
        }

        $invoices = Invoice::where('status', 'pending')
            ->orderBy('created_at')
            ->get(['id', 'invoice_number', 'customer_name', 'amount', 'created_at']);

        return response()->json([
            'status'   => 'success',
            'count'    => $invoices->count(),
            'invoices' => $invoices,
        ]);
    }

    /**
     * Konfirmasi manual invoice tertentu (untuk kasus ambiguous).
     */
    public function confirmInvoice(Request $request, Invoice $invoice): JsonResponse
    {
        $token = $request->bearerToken();
        $expected = config('payhook.webhook_token');

        if (!$expected || !$token || !hash_equals($expected, $token)) {
            return response()->json(['error' => 'Unauthorized'], 401);
        }

        if ($invoice->status === 'paid') {
            return response()->json([
                'status'  => 'already_paid',
                'message' => 'Invoice sudah dibayar.',
            ], 409);
        }

        $invoice->update([
            'status'       => 'paid',
            'paid_at'      => now(),
            'paid_via'     => $request->input('source', 'payhook_manual'),
            'confirmed_by' => 'payhook|manual',
        ]);

        return response()->json([
            'status'         => 'confirmed',
            'invoice_number' => $invoice->invoice_number,
        ]);
    }
}
```

### Langkah 4: Migration Tabel Invoice (jika belum ada)

```php
Schema::create('invoices', function (Blueprint $table) {
    $table->id();
    $table->string('invoice_number')->unique();
    $table->string('customer_name');
    $table->string('customer_email')->nullable();
    $table->integer('amount');                      // Nominal termasuk unik
    $table->string('status')->default('pending');   // pending, paid, cancelled
    $table->timestamp('paid_at')->nullable();
    $table->string('paid_via')->nullable();         // DANA, BCA, payhook, dll
    $table->string('reference')->nullable();        // Referensi dari PayHook
    $table->string('confirmed_by')->nullable();     // payhook|auto, payhook|manual, admin
    $table->timestamps();
});
```

### Langkah 5: Konfigurasi di PayHook (HP Android)

| Field | Isi |
|-------|-----|
| Nama Webhook | Server Laravel Saya |
| URL Endpoint | `https://domain-anda.com/api/payhook/payment` |
| Tipe Autentikasi | Bearer Token |
| Token | *(sama persis dengan `PAYHOOK_WEBHOOK_TOKEN` di .env server)* |
| Status | Aktif |

### Langkah 6: Test

1. Klik **"Test Webhook"** di PayHook → harus dapat response 200
2. Buat invoice pending di server → bayar dengan nominal yang sama → cek apakah auto-confirm

---

## 7. Integrasi dengan Framework Lain

### Node.js (Express)

```javascript
const express = require('express');
const app = express();
app.use(express.json());

const WEBHOOK_TOKEN = process.env.PAYHOOK_WEBHOOK_TOKEN;

app.post('/api/payhook/payment', (req, res) => {
    // Verifikasi token
    const token = req.headers.authorization?.replace('Bearer ', '');
    if (!token || token !== WEBHOOK_TOKEN) {
        return res.status(401).json({ error: 'Unauthorized' });
    }

    const { amount, source, reference, timestamp } = req.body;
    console.log(`Pembayaran diterima: Rp ${amount} dari ${source}`);

    // Cari invoice pending yang cocok...
    // db.invoices.findOne({ status: 'pending', amount: amount })
    //   .then(invoice => { ... })

    res.json({ status: 'no_match', amount });
});

app.listen(3000);
```

### Python (Flask)

```python
from flask import Flask, request, jsonify
import os

app = Flask(__name__)
WEBHOOK_TOKEN = os.environ.get('PAYHOOK_WEBHOOK_TOKEN')

@app.route('/api/payhook/payment', methods=['POST'])
def handle_payment():
    # Verifikasi token
    auth = request.headers.get('Authorization', '')
    token = auth.replace('Bearer ', '') if auth.startswith('Bearer ') else ''

    if not token or token != WEBHOOK_TOKEN:
        return jsonify({'error': 'Unauthorized'}), 401

    data = request.get_json()
    amount = data.get('amount', 0)
    source = data.get('source', 'unknown')

    print(f'Pembayaran diterima: Rp {amount} dari {source}')

    # Cari invoice pending yang cocok...
    # invoice = Invoice.query.filter_by(status='pending', amount=amount).first()

    return jsonify({'status': 'no_match', 'amount': amount})
```

### PHP Native (tanpa framework)

```php
<?php
header('Content-Type: application/json');

$expectedToken = 'token_anda_disini';

// Verifikasi token
$headers = getallheaders();
$auth = $headers['Authorization'] ?? '';
$token = str_replace('Bearer ', '', $auth);

if (!$token || !hash_equals($expectedToken, $token)) {
    http_response_code(401);
    echo json_encode(['error' => 'Unauthorized']);
    exit;
}

// Baca payload
$payload = json_decode(file_get_contents('php://input'), true);
$amount = (int) ($payload['amount'] ?? 0);
$source = $payload['source'] ?? 'unknown';

// Cari invoice di database...
// $stmt = $pdo->prepare("SELECT * FROM invoices WHERE status='pending' AND amount=?");
// $stmt->execute([$amount]);

echo json_encode(['status' => 'no_match', 'amount' => $amount]);
```

### Webhook ke Telegram Bot

Anda bisa juga kirim notifikasi ke Telegram saat ada pembayaran masuk. Buat endpoint di
server yang meneruskan ke Telegram API:

```php
// Di controller Laravel
public function handlePayment(Request $request)
{
    // ... (verifikasi token & proses invoice seperti biasa)

    // Kirim notifikasi ke Telegram
    $chatId = config('payhook.telegram_chat_id');
    $botToken = config('payhook.telegram_bot_token');
    $amount = number_format($request->input('amount'), 0, ',', '.');
    $source = $request->input('source', 'Unknown');

    $message = "💰 *Pembayaran Masuk*\n"
             . "Nominal: Rp {$amount}\n"
             . "Sumber: {$source}\n"
             . "Waktu: {$request->input('timestamp')}";

    Http::post("https://api.telegram.org/bot{$botToken}/sendMessage", [
        'chat_id'    => $chatId,
        'text'       => $message,
        'parse_mode' => 'Markdown',
    ]);

    // ... return response
}
```

---

## 8. Persiapan Server

### Checklist Server

| # | Item | Keterangan |
|---|------|------------|
| 1 | **HTTPS** | Wajib. PayHook hanya mengirim ke URL `https://`. Gunakan Let's Encrypt (gratis). |
| 2 | **Endpoint POST** | URL yang bisa menerima HTTP POST dengan body JSON. |
| 3 | **Bearer Token** | Token random minimal 32 karakter. Simpan di `.env`. |
| 4 | **Tabel Invoice** | Tabel/kolom dengan field `amount` (integer) dan `status` (`pending`/`paid`). |
| 5 | **Validasi Input** | Validasi `amount` (integer > 0), sanitize semua input dari webhook. |
| 6 | **Logging** | Catat semua request webhook untuk debugging. |

### Contoh VPS yang Bisa Dipakai

| Provider | Harga Mulai | Cocok Untuk |
|----------|------------|-------------|
| DigitalOcean | $4/bulan | Developer |
| Hetzner | €3.29/bulan | Budget-friendly |
| Niagahoster VPS | Rp 55.000/bulan | Indonesia, support lokal |
| IDCloudHost | Rp 35.000/bulan | Indonesia |
| Shared Hosting | Rp 10.000/bulan | Sudah cukup jika ada PHP & HTTPS |

> PayHook hanya mengirim POST request biasa. Tidak butuh server kuat — shared hosting
> dengan PHP & MySQL sudah cukup.

### Timeout & Retry

PayHook menggunakan timeout 15 detik per request. Jika server tidak merespons dalam
15 detik, request dianggap gagal dan dicatat di Activity Log.

PayHook **tidak** melakukan auto-retry. Jika webhook gagal, Anda perlu:
1. Cek penyebab di Activity Log PayHook
2. Perbaiki masalah (server down, token expired, dll)
3. Konfirmasi pembayaran secara manual di server

---

## 9. Teknik Nominal Unik

### Apa itu Nominal Unik?

Teknik **menambahkan angka kecil acak (Rp 1 – Rp 999)** ke total pembayaran agar setiap
transaksi memiliki nominal yang berbeda.

### Kenapa Perlu?

Tanpa nominal unik:
```
Invoice A: Rp 300.000 ← pelanggan A
Invoice B: Rp 300.000 ← pelanggan B

Uang masuk Rp 300.000 → invoice mana? ❌ AMBIGU
```

Dengan nominal unik:
```
Invoice A: Rp 300.472 ← pelanggan A
Invoice B: Rp 300.813 ← pelanggan B

Uang masuk Rp 300.472 → Invoice A! ✅ PASTI
```

### Implementasi di Laravel

```php
// Saat membuat invoice baru
$baseAmount = 300000; // Harga paket
$uniqueSuffix = random_int(1, 999); // Angka unik
$totalAmount = $baseAmount + $uniqueSuffix;

$invoice = Invoice::create([
    'invoice_number' => 'INV-' . now()->format('Ymd') . '-' . str_pad(random_int(1, 9999), 4, '0', STR_PAD_LEFT),
    'customer_name'  => $customer->name,
    'customer_email' => $customer->email,
    'amount'         => $totalAmount, // Rp 300.472
    'status'         => 'pending',
]);
```

### Tampilan ke Pelanggan

```
================================
       INVOICE PEMBAYARAN
================================
Paket    : Premium
Harga    : Rp 300.000
Kode Unik: Rp       472
--------------------------------
TOTAL    : Rp 300.472
================================
Transfer TEPAT Rp 300.472
ke Bank BCA 123-456-789
================================
```

### Toleransi Amount (Opsional)

Jika Anda ingin mentoleransi selisih kecil (misal bank memotong biaya admin):

```env
# di .env
PAYHOOK_AMOUNT_TOLERANCE=500
```

Artinya: invoice Rp 300.472 akan cocok jika uang masuk antara Rp 299.972 – Rp 300.972.

> ⚠️ Hati-hati menaikkan toleransi terlalu tinggi — bisa menyebabkan false match.
> Disarankan: 0 (default, cocok persis) atau maksimal 500.

---

## 10. Keamanan

### Data Tersimpan 100% Lokal

PayHook **tidak memiliki server backend**. Semua konfigurasi (webhook, token, daftar app,
log) tersimpan di database SQLite di dalam HP Anda. Tidak ada yang dikirim ke server PayHook.

### HTTPS Only

PayHook menolak URL HTTP (tanpa S). Semua data dikirim melalui koneksi terenkripsi HTTPS.
Pengaturan `usesCleartextTraffic="false"` di app memastikan ini.

### Token Autentikasi

Token berfungsi seperti "password" antara PayHook dan server Anda:

```
PayHook mengirim:  Authorization: Bearer abc123...
Server mengecek:   Apakah token == token yang disimpan di .env?
                   Ya → proses data
                   Tidak → tolak (401 Unauthorized)
```

**Tips keamanan token:**
- Gunakan token minimal 32 karakter (PayHook bisa generate otomatis via tombol 🔄)
- Simpan di `.env` server, **jangan hardcode** di source code
- Ganti token secara berkala (misal setiap 6 bulan)
- Gunakan `hash_equals()` di server untuk mencegah timing attack

### Perlindungan di Server

Tambahkan perlindungan berikut di server Anda:

```php
// 1. Rate limiting — batasi request per menit
Route::post('/api/payhook/payment', [PayHookWebhookController::class, 'handlePayment'])
    ->middleware('throttle:30,1'); // Maks 30 request per menit

// 2. IP Whitelist (opsional, jika IP HP tetap)
// Periksa $request->ip() di controller

// 3. Logging semua request
Log::info('PayHook webhook', [
    'ip'     => $request->ip(),
    'amount' => $request->input('amount'),
    'source' => $request->input('source'),
]);
```

### Lock Perangkat

Siapa pun yang bisa membuka HP Anda bisa melihat konfigurasi webhook dan token.
Pastikan HP dilindungi dengan PIN/sidik jari/face unlock.

### Jangan Bagikan Token

Jangan screenshot layar konfigurasi webhook yang memperlihatkan token. Jika token bocor,
segera ganti di server dan di PayHook.

---

## 11. Skenario Penggunaan

### ✅ Skenario 1: Pembayaran Cocok (Happy Path)

```
Kondisi: Ada invoice pending Rp 300.472 untuk Hotel Citra Celebes
Kejadian: Pelanggan transfer Rp 300.472 via QRIS

1. Bank Superbank kirim notifikasi:
   "Asik, ada uang masuk dari DARMA RIDUAN. Rp300.000,00 udah masuk"

2. PayHook membaca → ekstrak Rp 300.000 → kirim ke webhook
   amount: 300000, source: "Superbank"

3. Server cari invoice pending Rp 300.000 → ditemukan 1
   → auto-confirm ✅
   → invoice status: paid
   → email konfirmasi terkirim
```

### 📭 Skenario 2: Tidak Ada Invoice Cocok

```
Kondisi: Tidak ada invoice pending Rp 100.000
Kejadian: Teman transfer Rp 100.000 ke rekening Anda

1. PayHook membaca notifikasi → kirim ke webhook
   amount: 100000, source: "Superbank"

2. Server cari invoice pending Rp 100.000 → tidak ada
   → response: {"status": "no_match"}
   → tidak ada aksi

✅ AMAN: uang tetap masuk normal, tidak ada invoice yang berubah
```

### 👥 Skenario 3: Banyak Invoice Nominal Sama (Ambiguous)

```
Kondisi: Ada 2 invoice pending Rp 300.000 (tanpa nominal unik)
Kejadian: Pembayaran masuk Rp 300.000

1. PayHook kirim ke webhook → amount: 300000
2. Server menemukan 2 invoice cocok
   → response: {"status": "ambiguous", "matching_count": 2}
   → TIDAK auto-confirm
   → Admin harus konfirmasi manual

✅ AMAN: tidak ada yang terkonfirmasi otomatis
💡 SOLUSI: gunakan nominal unik agar ini tidak terjadi
```

### 📤 Skenario 4: Transfer Keluar

```
Kejadian: Anda bayar listrik Rp 500.000 dari m-banking

1. Bank kirim notifikasi: "Transfer keluar Rp 500.000 berhasil"
2. PayHook mendeteksi kata "keluar" → DIABAIKAN
3. Webhook TIDAK dikirim

✅ AMAN: hanya uang MASUK yang diproses
```

### 🔌 Skenario 5: Server Down

```
Kejadian: Pembayaran masuk, tapi server Anda sedang maintenance

1. PayHook baca notifikasi → kirim webhook → timeout/error
2. Dicatat di Activity Log sebagai "failed"
3. Pembayaran TIDAK terkonfirmasi otomatis

⚠️ TINDAKAN: setelah server up, cek Activity Log di PayHook,
   lalu konfirmasi manual di server
```

### 📵 Skenario 6: HP Mati / Tidak Ada Internet

```
Kejadian: HP yang menjalankan PayHook kehabisan baterai

1. Notifikasi pembayaran tidak terbaca
2. Webhook tidak terkirim
3. Pembayaran harus dikonfirmasi manual

💡 SOLUSI: gunakan HP dedicated yang selalu:
   - Dalam keadaan charging
   - Terhubung WiFi
   - Battery optimization dimatikan untuk PayHook
```

### 🔄 Skenario 7: Pembayaran Ganda (Double Payment)

```
Kondisi: Invoice A (Rp 300.472) sudah "paid" kemarin
Kejadian: Hari ini ada transfer masuk Rp 300.472 lagi

1. PayHook kirim webhook → amount: 300472
2. Server cari invoice PENDING → invoice A sudah "paid"
   → tidak ditemukan invoice pending yang cocok
   → response: "no_match"

✅ AMAN: invoice yang sudah paid tidak terkonfirmasi ulang
```

---

## 12. FAQ (Pertanyaan Umum)

### Umum

**Q: Apakah PayHook gratis?**
A: Ya, 100% gratis. Tidak ada biaya, tidak ada iklan, tidak ada in-app purchase.

**Q: Apakah PayHook aman?**
A: Ya. Semua data tersimpan lokal di HP Anda. PayHook tidak memiliki server, tidak ada cloud,
tidak ada tracking. Data hanya dikirim ke webhook yang **Anda sendiri** konfigurasi.

**Q: HP apa yang bisa pakai PayHook?**
A: Semua HP Android versi 8.0 (Oreo) ke atas. Tidak tersedia untuk iPhone.

**Q: Apakah harus pakai HP khusus?**
A: Tidak wajib, tapi **sangat disarankan** untuk lingkungan produksi. HP dedicated yang selalu
on dan terhubung WiFi membuat proses lebih andal.

### Teknis

**Q: Kenapa Test Webhook dapat "no_match"?**
A: Itu **normal**. Test webhook mengirim amount Rp 10.000. Jika server Anda tidak punya
invoice pending Rp 10.000, hasilnya memang "no_match". Yang penting response code-nya 200.

**Q: Kenapa PayHook mati sendiri di HP Xiaomi/OPPO/Vivo?**
A: HP-HP ini agresif mematikan background service. Solusi:
1. Settings → Apps → PayHook → Battery → No Restrictions
2. Settings → Apps → PayHook → Autostart → Enable
3. Kunci PayHook di Recent Apps (swipe down / tap gembok)
4. Di Xiaomi: Security → Manage Apps → PayHook → Enable Autostart

**Q: Apakah PayHook bisa mendeteksi notifikasi saat HP dalam keadaan terkunci?**
A: Ya, selama Notification Listener aktif dan PayHook tidak di-kill oleh sistem.

**Q: Berapa lama log aktivitas disimpan?**
A: Log otomatis dihapus setelah **30 hari** untuk menjaga privasi dan performa.

**Q: Bisa kirim ke banyak webhook sekaligus?**
A: Ya. Semua webhook aktif menerima data secara **paralel** (bersamaan). Anda bisa setup
webhook ke server billing, Telegram bot, dan Google Sheets sekaligus.

**Q: Apakah PayHook bisa mendeteksi QRIS?**
A: PayHook **tidak** membaca QR code. Yang dibaca adalah **notifikasi** setelah pembayaran
QRIS berhasil. Jadi alurnya: pelanggan scan QRIS → bayar → bank kirim notifikasi ke HP
→ PayHook baca notifikasi itu.

### Masalah Umum

**Q: Test Webhook gagal "Connection timeout"**
A: Server Anda tidak bisa dijangkau dari HP. Periksa:
- URL sudah benar `https://...`?
- Server hidup dan accessible dari internet?
- Tidak diblokir firewall?
- DNS sudah benar? (coba buka URL di browser HP)

**Q: Test Webhook gagal "HTTP 401"**
A: Token di PayHook **tidak cocok** dengan token di server. Pastikan:
- Token persis sama (copy-paste, jangan ketik manual)
- Tidak ada spasi di awal/akhir
- Di server, token tersimpan di `.env` dan config sudah di-cache (`php artisan config:clear`)

**Q: Test Webhook gagal "HTTP 422"**
A: Format data tidak sesuai validasi server. Periksa validasi di controller server Anda.
Pastikan rule `timestamp` menerima format `"YYYY-MM-DD HH:mm:ss"`.

**Q: Pembayaran masuk tapi webhook tidak terkirim**
A: Periksa berurutan:
1. Apakah Notification Listener aktif? (cek di Settings HP)
2. Apakah aplikasi bank sudah ditambahkan ke **Aplikasi Terpantau**?
3. Apakah toggle aplikasi tersebut **ON**?
4. Apakah ada webhook yang **aktif**?
5. Apakah PayHook tidak di-kill oleh battery optimization?

**Q: Nominal yang terdeteksi salah**
A: Bisa terjadi jika format notifikasi bank tidak standar. Cek di Activity Log, lihat
field "Konten Notifikasi" untuk melihat teks asli yang dibaca PayHook. Laporkan format
yang salah agar bisa ditambahkan support-nya.

---

> **Butuh bantuan?** Hubungi via:
> - Email: DharmaKhiduwhan@gmail.com
> - Website: https://www.freehost.id
