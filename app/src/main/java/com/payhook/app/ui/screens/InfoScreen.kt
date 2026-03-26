package com.payhook.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.payhook.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoScreen(
    type: String,
    onNavigateBack: () -> Unit
) {
    val (title, content) = when (type) {
        "how-it-works" -> "Cara Kerja" to howItWorksContent()
        "unique-amount" -> "Nominal Unik" to uniqueAmountContent()
        "security" -> "Keamanan" to securityContent()
        "server-setup" -> "Persiapan Server" to serverSetupContent()
        "scenarios" -> "Skenario & FAQ" to scenariosContent()
        else -> "Info" to emptyList()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            content.forEach { section ->
                InfoCard(section)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun InfoCard(section: InfoSection) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = section.emoji,
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = section.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = section.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private data class InfoSection(
    val emoji: String,
    val title: String,
    val description: String
)

private fun howItWorksContent() = listOf(
    InfoSection(
        "�",
        "Singkatnya",
        "PayHook membaca notifikasi pembayaran masuk dari aplikasi bank/e-wallet di HP Anda, " +
        "lalu mengirimkan data nominal ke server Anda via webhook. " +
        "Server Anda mencocokkan nominal dengan invoice → pembayaran terkonfirmasi otomatis."
    ),
    InfoSection(
        "💳",
        "Langkah 1 — Pelanggan Membayar",
        "Pelanggan melakukan pembayaran ke rekening bank atau e-wallet Anda. " +
        "Bisa melalui QRIS, transfer bank, atau e-wallet seperti DANA, GoPay, OVO, Superbank, dll.\n\n" +
        "Contoh: Pelanggan scan QRIS di halaman invoice, lalu bayar Rp 300.000 via DANA."
    ),
    InfoSection(
        "🔔",
        "Langkah 2 — HP Menerima Notifikasi",
        "Setelah pembayaran berhasil, aplikasi bank/e-wallet di HP Anda mengirim notifikasi push.\n\n" +
        "Contoh notifikasi dari Superbank:\n" +
        "\"Asik, ada uang masuk dari DARMA RIDUAN. Rp300.000,00 udah masuk ke Tabungan Utama kamu.\"\n\n" +
        "PayHook membaca notifikasi ini secara otomatis di background."
    ),
    InfoSection(
        "🔍",
        "Langkah 3 — PayHook Mengekstrak Data",
        "PayHook menganalisis teks notifikasi dan mengekstrak informasi penting:\n\n" +
        "• Nominal: Rp 300.000 (dikenali dari format Rp/IDR)\n" +
        "• Tipe: Pembayaran MASUK (bukan keluar)\n" +
        "• Sumber: Superbank (nama aplikasi)\n\n" +
        "PayHook mengenali berbagai format: Rp 300.000 / Rp300.000,00 / IDR 300,000 / Rp. 1.500.000"
    ),
    InfoSection(
        "🚀",
        "Langkah 4 — Webhook Dikirim ke Server",
        "PayHook mengirim data ke semua webhook aktif secara bersamaan (paralel).\n\n" +
        "Data yang dikirim (JSON):\n" +
        "• amount: 300000\n" +
        "• source: \"Superbank\"\n" +
        "• reference: \"PH-1711425600000\"\n" +
        "• timestamp: \"2026-03-26 10:26:00\"\n" +
        "• notification_title: judul notifikasi asli\n" +
        "• notification_text: isi notifikasi asli"
    ),
    InfoSection(
        "✅",
        "Langkah 5 — Server Konfirmasi Otomatis",
        "Server Anda menerima data webhook, lalu:\n\n" +
        "1. Verifikasi token (keamanan)\n" +
        "2. Cari invoice pending dengan nominal = Rp 300.000\n" +
        "3. Ditemukan 1 invoice → otomatis dikonfirmasi\n" +
        "4. Invoice berubah jadi \"Paid\"\n" +
        "5. Email konfirmasi dikirim ke pelanggan\n\n" +
        "Semua terjadi dalam hitungan detik — tanpa campur tangan manusia."
    ),
    InfoSection(
        "💡",
        "Kenapa Pakai PayHook?",
        "Payment gateway (Midtrans/Xendit) mengenakan biaya 0.7%–4% per transaksi.\n\n" +
        "Dengan PayHook:\n" +
        "• Biaya: Rp 0 (gratis selamanya)\n" +
        "• Uang langsung masuk ke rekening Anda (tanpa perantara)\n" +
        "• Tidak perlu daftar merchant atau verifikasi bisnis\n" +
        "• Cocok untuk: UMKM, hotel, kost, restoran, toko online, jasa freelance"
    ),
    InfoSection(
        "⚡",
        "Contoh Nyata",
        "Hotel Citra Celebes punya invoice subscription Rp 300.000 di sistem HMS.\n\n" +
        "1. Pelanggan bayar via QRIS → uang masuk ke Superbank\n" +
        "2. Superbank kirim notifikasi ke HP\n" +
        "3. PayHook baca → kirim ke HMS webhook\n" +
        "4. HMS cocokkan → invoice SUB-20260319-0001 dikonfirmasi\n" +
        "5. Subscription diperpanjang sampai 2026-04-26\n\n" +
        "Semua otomatis, tanpa admin harus login ke panel!"
    )
)

private fun uniqueAmountContent() = listOf(
    InfoSection(
        "🎯",
        "Apa itu Nominal Unik?",
        "Nominal unik adalah teknik menambahkan angka kecil acak (Rp 1 – Rp 999) ke total pembayaran " +
        "agar setiap invoice memiliki nominal yang berbeda-beda.\n\n" +
        "Contoh: harga paket Rp 300.000, tapi invoice yang dibuat = Rp 300.472.\n" +
        "Angka 472 itulah yang disebut \"nominal unik\"."
    ),
    InfoSection(
        "❓",
        "Kenapa Perlu Nominal Unik?",
        "Tanpa nominal unik:\n" +
        "• Invoice A: Rp 300.000 (Pelanggan A)\n" +
        "• Invoice B: Rp 300.000 (Pelanggan B)\n" +
        "• Uang masuk Rp 300.000 → milik siapa? ❌ AMBIGU\n\n" +
        "Dengan nominal unik:\n" +
        "• Invoice A: Rp 300.472 (Pelanggan A)\n" +
        "• Invoice B: Rp 300.813 (Pelanggan B)\n" +
        "• Uang masuk Rp 300.472 → pasti Invoice A! ✅"
    ),
    InfoSection(
        "📝",
        "Contoh Lengkap",
        "Paket Bulanan Rp 300.000:\n" +
        "• Hotel Citra → Rp 300.472\n" +
        "• Hotel Melati → Rp 300.159\n" +
        "• Hotel Bintang → Rp 300.837\n\n" +
        "Paket Tahunan Rp 3.000.000:\n" +
        "• Hotel Citra → Rp 3.000.291\n" +
        "• Hotel Melati → Rp 3.000.608\n\n" +
        "Setiap nominal berbeda, jadi PayHook bisa mencocokkan dengan tepat."
    ),
    InfoSection(
        "⚡",
        "Implementasi di Server (Laravel)",
        "Saat membuat invoice, tambahkan angka random:\n\n" +
        "\$baseAmount = 300000;\n" +
        "\$uniqueSuffix = random_int(1, 999);\n" +
        "\$totalAmount = \$baseAmount + \$uniqueSuffix;\n" +
        "// Hasil: Rp 300.472\n\n" +
        "Simpan \$totalAmount sebagai nominal invoice di database.\n" +
        "Saat PayHook kirim webhook, cocokkan field 'amount' dengan kolom nominal di database."
    ),
    InfoSection(
        "🖥️",
        "Tampilan ke Pelanggan",
        "==============================\n" +
        "    INVOICE PEMBAYARAN\n" +
        "==============================\n" +
        "Paket    : Premium Bulanan\n" +
        "Harga    : Rp 300.000\n" +
        "Kode Unik: Rp       472\n" +
        "------------------------------\n" +
        "TOTAL    : Rp 300.472\n" +
        "==============================\n" +
        "Transfer TEPAT Rp 300.472"
    ),
    InfoSection(
        "🏦",
        "Dipakai Payment Gateway Juga",
        "Teknik nominal unik sebenarnya digunakan juga oleh payment gateway besar " +
        "seperti Midtrans dan Xendit untuk transfer bank (VA).\n\n" +
        "Bedanya, mereka mengenakan biaya per transaksi.\n" +
        "Dengan PayHook + nominal unik, Anda bisa menggunakan teknik yang sama — gratis!"
    ),
    InfoSection(
        "💡",
        "Tips",
        "• Pastikan range nominal unik cukup besar (1–999) agar jarang bentrok\n" +
        "• Jangan gunakan nominal unik yang sama untuk invoice yang masih pending\n" +
        "• Invoice yang sudah expired/dibayar bisa di-recycle nominal uniknya\n" +
        "• Beritahu pelanggan untuk transfer TEPAT sesuai nominal di invoice"
    )
)

private fun securityContent() = listOf(
    InfoSection(
        "🔒",
        "Data 100% Lokal",
        "Semua data PayHook (konfigurasi webhook, token, daftar app, log aktivitas) " +
        "tersimpan di database SQLite di perangkat Anda.\n\n" +
        "PayHook TIDAK memiliki server backend. Tidak ada data yang dikirim ke kami. " +
        "Kami bahkan tidak tahu siapa yang menginstall PayHook."
    ),
    InfoSection(
        "🌐",
        "HTTPS Only",
        "PayHook hanya mengizinkan webhook ke URL https:// (terenkripsi).\n\n" +
        "URL http:// (tanpa enkripsi) DITOLAK untuk mencegah data pembayaran " +
        "dibaca oleh pihak ketiga saat transit di jaringan.\n\n" +
        "Jika server Anda belum HTTPS, gunakan Let's Encrypt (gratis) untuk mengaktifkannya."
    ),
    InfoSection(
        "🔑",
        "Token Autentikasi",
        "Setiap webhook dilindungi oleh token yang di-generate secara kriptografis aman.\n\n" +
        "Cara kerjanya:\n" +
        "1. Anda buat token random (bisa generate dari PayHook via tombol 🔄)\n" +
        "2. Token yang SAMA disimpan di server (file .env)\n" +
        "3. Saat kirim webhook, PayHook sertakan token di header HTTP\n" +
        "4. Server Anda verifikasi: token cocok? → proses. Tidak cocok? → tolak.\n\n" +
        "Jadi walaupun seseorang tahu URL webhook Anda, " +
        "tanpa token yang benar, data palsu akan DITOLAK."
    ),
    InfoSection(
        "�",
        "4 Tipe Autentikasi",
        "PayHook mendukung 4 tipe autentikasi webhook:\n\n" +
        "1. Bearer Token\n" +
        "   Header: Authorization: Bearer <token>\n" +
        "   Paling umum digunakan.\n\n" +
        "2. API Key\n" +
        "   Header: X-API-Key: <token>\n" +
        "   Alternatif jika server pakai custom API key.\n\n" +
        "3. Basic Auth\n" +
        "   Header: Authorization: Basic <base64>\n" +
        "   Isi token dengan format user:password\n\n" +
        "4. None (Tanpa Auth)\n" +
        "   Tidak ada header autentikasi.\n" +
        "   Hanya untuk endpoint publik / testing.\n\n" +
        "⚠️ PENTING: Tipe auth di PayHook dan di server HARUS sama. " +
        "Jika server pakai Bearer Token, PayHook juga harus dipilih Bearer Token dengan token yang sama."
    ),
    InfoSection(
        "�📱",
        "Izin yang Digunakan",
        "PayHook hanya meminta izin yang benar-benar dibutuhkan:\n\n" +
        "• Notification Listener — untuk membaca notifikasi pembayaran\n" +
        "• Internet — untuk mengirim data ke webhook Anda\n" +
        "• Daftar Aplikasi — untuk menampilkan daftar app yang bisa dipantau\n\n" +
        "PayHook TIDAK meminta izin:\n" +
        "❌ Kontak ❌ Kamera ❌ Lokasi ❌ Mikrofon ❌ SMS ❌ Telepon"
    ),
    InfoSection(
        "🛡️",
        "Tanpa Cloud & Tanpa Akun",
        "PayHook tidak memerlukan registrasi, login, atau pembuatan akun.\n" +
        "Semua berjalan offline — tanpa server kami di belakangnya.\n\n" +
        "Yang TIDAK ada di PayHook:\n\n" +
        "  ❌  Cloud sync\n" +
        "  ❌  Analytics / tracking\n" +
        "  ❌  Iklan\n" +
        "  ❌  In-app purchase\n" +
        "  ❌  Pengumpulan data pengguna\n\n" +
        "Semua konfigurasi Anda sepenuhnya lokal dan privat. " +
        "Bahkan kami tidak tahu siapa yang menginstall PayHook."
    ),
    InfoSection(
        "📤",
        "Kontrol Penuh di Tangan Anda",
        "Anda memiliki kontrol penuh atas:\n\n" +
        "• Aplikasi mana yang dipantau (bisa on/off per aplikasi)\n" +
        "• Ke mana webhook dikirim (URL & token Anda sendiri)\n" +
        "• Kapan webhook aktif/nonaktif (toggle on/off)\n" +
        "• Berapa lama log disimpan (otomatis hapus setelah 30 hari)\n" +
        "• Bisa hapus semua log aktivitas kapan saja"
    ),
    InfoSection(
        "🔐",
        "Tips Keamanan",
        "1. Kunci HP Anda dengan PIN/sidik jari/face unlock\n" +
        "   → siapa pun yang buka HP bisa lihat konfigurasi webhook\n\n" +
        "2. Jangan screenshot layar yang menampilkan token\n\n" +
        "3. Gunakan token minimal 32 karakter (PayHook generate 64 karakter)\n\n" +
        "4. Ganti token secara berkala (misal setiap 6 bulan)\n\n" +
        "5. Aktifkan rate-limiting di server (batasi maks 30 request/menit)\n\n" +
        "6. Jika token bocor, segera ganti di server DAN di PayHook"
    ),
    InfoSection(
        "⚠️",
        "Penting Diingat",
        "PayHook mengirim data notifikasi ke webhook yang ANDA konfigurasi. " +
        "Pastikan URL webhook mengarah ke server milik Anda sendiri.\n\n" +
        "Jangan memasukkan URL webhook dari pihak yang tidak Anda percaya — " +
        "data pembayaran Anda bisa terkirim ke server orang lain."
    )
)

private fun serverSetupContent() = listOf(
    InfoSection(
        "�",
        "Ringkasan",
        "Untuk menggunakan PayHook, Anda perlu menyiapkan server yang bisa menerima " +
        "data webhook dari PayHook. Panduan ini menjelaskan langkah-langkahnya.\n\n" +
        "Jika Anda belum punya server/website, Anda bisa mulai dengan shared hosting " +
        "(mulai Rp 10.000/bulan) yang mendukung PHP & HTTPS."
    ),
    InfoSection(
        "🖥️",
        "Yang Perlu Disiapkan",
        "1. Domain/server dengan HTTPS (wajib)\n" +
        "2. Endpoint POST (URL untuk menerima webhook)\n" +
        "3. Token autentikasi (string random 32+ karakter)\n" +
        "4. Tabel invoice di database (kolom amount & status)\n" +
        "5. Logic pencocokan nominal\n\n" +
        "Tidak butuh server kuat — shared hosting dengan PHP & MySQL sudah cukup."
    ),
    InfoSection(
        "🔗",
        "Langkah 1 — Buat Endpoint Webhook",
        "Buat URL yang menerima HTTP POST dengan body JSON.\n\n" +
        "Contoh URL:\n" +
        "• Laravel: https://domain.com/api/payhook/payment\n" +
        "• Node.js: https://domain.com/webhook/payhook\n" +
        "• PHP: https://domain.com/payhook-webhook.php\n\n" +
        "Data JSON yang akan diterima dari PayHook:\n" +
        "{\n" +
        "  \"amount\": 300000,\n" +
        "  \"source\": \"Superbank\",\n" +
        "  \"reference\": \"PH-1711425600000\",\n" +
        "  \"timestamp\": \"2026-03-26 10:26:00\",\n" +
        "  \"package_name\": \"id.co.bankfama.android\",\n" +
        "  \"notification_title\": \"Uang masuk...\",\n" +
        "  \"notification_text\": \"Rp300.000...\",\n" +
        "  \"sent_by\": \"PayHook\"\n" +
        "}"
    ),
    InfoSection(
        "🔑",
        "Langkah 2 — Siapkan Token",
        "Buat token random yang panjang (minimal 32 karakter). " +
        "Anda bisa generate dari PayHook saat membuat webhook (tombol 🔄).\n\n" +
        "Simpan di server (contoh Laravel .env):\n" +
        "PAYHOOK_WEBHOOK_TOKEN=6c00ef71aed5952eaa714f6c...\n\n" +
        "Di endpoint, verifikasi token:\n" +
        "\$token = \$request->bearerToken();\n" +
        "if (!hash_equals(config('payhook.token'), \$token))\n" +
        "    return response 401;\n\n" +
        "Lalu masukkan token yang SAMA di PayHook."
    ),
    InfoSection(
        "💰",
        "Langkah 3 — Nominal Unik (Disarankan)",
        "Agar pencocokan otomatis akurat, tambahkan angka random Rp 1–999 ke setiap invoice.\n\n" +
        "Contoh (harga paket Rp 300.000):\n" +
        "• Invoice Hotel Citra: Rp 300.472\n" +
        "• Invoice Hotel Melati: Rp 300.159\n\n" +
        "Saat PayHook kirim amount = 300472, server langsung tahu ini untuk Hotel Citra.\n\n" +
        "(Lihat menu \"Nominal Unik\" untuk penjelasan lebih detail)"
    ),
    InfoSection(
        "🔍",
        "Langkah 4 — Logic Pencocokan",
        "Saat menerima webhook dari PayHook:\n\n" +
        "1. Verifikasi token Bearer → tolak jika tidak cocok\n" +
        "2. Ambil field 'amount' dari JSON\n" +
        "3. Cari di database:\n" +
        "   SELECT * FROM invoices\n" +
        "   WHERE status = 'pending' AND amount = 300000\n" +
        "4. Hasil:\n" +
        "   • Ditemukan 1 → auto-confirm ✅\n" +
        "   • Ditemukan >1 → tandai 'ambiguous' (review manual)\n" +
        "   • Tidak ada → response 'no_match' (bukan pembayaran invoice)"
    ),
    InfoSection(
        "📋",
        "Langkah 5 — Response ke PayHook",
        "PayHook mencatat response dari server Anda di Activity Log. Format bebas, tapi disarankan:\n\n" +
        "✅ Berhasil dikonfirmasi:\n" +
        "HTTP 200 {\"status\": \"confirmed\", \"invoice_number\": \"INV-001\"}\n\n" +
        "📭 Tidak ada invoice cocok:\n" +
        "HTTP 200 {\"status\": \"no_match\"}\n\n" +
        "👥 Ambigu (>1 invoice cocok):\n" +
        "HTTP 200 {\"status\": \"ambiguous\", \"matching_count\": 2}\n\n" +
        "🔒 Token salah:\n" +
        "HTTP 401 {\"error\": \"Unauthorized\"}"
    ),
    InfoSection(
        "🧩",
        "Contoh Controller Laravel Lengkap",
        "// routes/api.php\n" +
        "Route::post('/payhook/payment', [PayHookController::class, 'handle']);\n\n" +
        "// Controller\n" +
        "public function handle(Request \$request) {\n" +
        "    // Verifikasi token\n" +
        "    \$token = \$request->bearerToken();\n" +
        "    if (!hash_equals(config('payhook.token'), \$token))\n" +
        "        return response()->json(['error' => 'Unauthorized'], 401);\n\n" +
        "    // Validasi & cari invoice\n" +
        "    \$amount = (int) \$request->input('amount');\n" +
        "    \$invoice = Invoice::where('status', 'pending')\n" +
        "        ->where('amount', \$amount)->first();\n\n" +
        "    if (!\$invoice)\n" +
        "        return response()->json(['status' => 'no_match']);\n\n" +
        "    // Auto-confirm\n" +
        "    \$invoice->update(['status' => 'paid', 'paid_at' => now()]);\n" +
        "    return response()->json(['status' => 'confirmed']);\n" +
        "}"
    ),
    InfoSection(
        "🌐",
        "Integrasi Non-Laravel",
        "PayHook bisa diintegrasikan dengan framework/bahasa apapun selama " +
        "bisa menerima HTTP POST + JSON:\n\n" +
        "• Node.js (Express) — app.post('/webhook', ...)\n" +
        "• Python (Flask/Django) — @app.route('/webhook', methods=['POST'])\n" +
        "• PHP Native — file_get_contents('php://input')\n" +
        "• Go, Ruby, Java — sesuai framework masing-masing\n\n" +
        "Yang penting: verifikasi Bearer Token dan proses field 'amount'."
    )
)

private fun scenariosContent() = listOf(
    InfoSection(
        "📖",
        "Tentang Skenario",
        "Berikut adalah skenario-skenario yang mungkin terjadi saat menggunakan PayHook. " +
        "Setiap skenario menjelaskan kondisi, apa yang PayHook lakukan, dan apakah aman."
    ),
    InfoSection(
        "✅",
        "Pembayaran Cocok (Happy Path)",
        "Kondisi: Ada invoice pending Rp 300.000 untuk Hotel Citra Celebes.\n" +
        "Kejadian: Pelanggan transfer Rp 300.000 via QRIS.\n\n" +
        "1. Superbank kirim notifikasi ke HP\n" +
        "2. PayHook baca → nominal Rp 300.000\n" +
        "3. Kirim ke webhook → server cari invoice pending Rp 300.000\n" +
        "4. Ditemukan 1 → auto-confirm ✅\n" +
        "5. Invoice: Paid, subscription diperpanjang\n\n" +
        "Ini skenario ideal — semua berjalan otomatis."
    ),
    InfoSection(
        "📭",
        "Tidak Ada Invoice Cocok",
        "Kondisi: Tidak ada invoice pending Rp 100.000.\n" +
        "Kejadian: Teman transfer Rp 100.000 ke rekening Anda.\n\n" +
        "1. PayHook baca → nominal Rp 100.000\n" +
        "2. Kirim ke webhook → server cari invoice\n" +
        "3. Tidak ditemukan → response 'no_match'\n" +
        "4. Tidak ada aksi apapun\n\n" +
        "✅ AMAN — uang tetap masuk normal, tidak ada invoice yang berubah status."
    ),
    InfoSection(
        "👥",
        "Banyak Invoice Nominal Sama (Ambiguous)",
        "Kondisi: 2 invoice pending sama-sama Rp 300.000.\n" +
        "Kejadian: Pembayaran masuk Rp 300.000.\n\n" +
        "1. Server menemukan 2 invoice cocok\n" +
        "2. Tidak tahu milik siapa → response 'ambiguous'\n" +
        "3. TIDAK ada yang di-auto-confirm\n" +
        "4. Admin harus konfirmasi manual\n\n" +
        "✅ AMAN — tidak ada yang terkonfirmasi otomatis.\n" +
        "💡 SOLUSI — gunakan teknik Nominal Unik agar setiap invoice berbeda."
    ),
    InfoSection(
        "📤",
        "Transfer Keluar / Bayar Tagihan",
        "Kejadian: Anda bayar listrik Rp 500.000 dari m-banking.\n\n" +
        "1. Bank kirim notifikasi: \"Transfer keluar Rp 500.000 berhasil\"\n" +
        "2. PayHook deteksi kata \"keluar\" → DIABAIKAN\n" +
        "3. Webhook TIDAK dikirim\n\n" +
        "✅ AMAN — PayHook hanya memproses uang MASUK.\n\n" +
        "Kata kunci yang memicu diabaikan: \"keluar\", \"terkirim\", \"sent\", " +
        "\"debit\", \"bayar\", \"penarikan\", \"withdraw\"."
    ),
    InfoSection(
        "📢",
        "Notifikasi Promo / Info Bank",
        "Kejadian: Bank kirim notifikasi \"Cashback 50%! Belanja di merchant partner.\"\n\n" +
        "1. PayHook coba ekstrak nominal → tidak ditemukan format Rp/IDR yang valid\n" +
        "2. DIABAIKAN — webhook tidak dikirim\n\n" +
        "✅ AMAN — notifikasi promo dan info non-keuangan tidak diproses."
    ),
    InfoSection(
        "🔄",
        "Double Payment (Bayar 2 Kali)",
        "Kondisi: Invoice Rp 300.472 sudah \"paid\" kemarin.\n" +
        "Kejadian: Hari ini ada transfer masuk Rp 300.472 lagi.\n\n" +
        "1. PayHook kirim webhook → amount: 300472\n" +
        "2. Server cari invoice PENDING dengan nominal itu\n" +
        "3. Invoice lama sudah \"paid\" → tidak masuk hasil pencarian\n" +
        "4. Response: 'no_match'\n\n" +
        "✅ AMAN — invoice yang sudah paid tidak bisa dikonfirmasi ulang."
    ),
    InfoSection(
        "🔌",
        "Server Down / Timeout",
        "Kejadian: Ada pembayaran masuk, tapi server Anda sedang maintenance.\n\n" +
        "1. PayHook baca notifikasi → kirim webhook\n" +
        "2. Server tidak merespons dalam 15 detik → timeout\n" +
        "3. Dicatat di Activity Log sebagai 'failed'\n\n" +
        "⚠️ Pembayaran TIDAK terkonfirmasi otomatis.\n\n" +
        "Solusi:\n" +
        "• Cek Activity Log di PayHook untuk lihat data pembayaran\n" +
        "• Setelah server up, konfirmasi manual di panel admin\n" +
        "• PayHook tidak auto-retry, jadi tidak ada request ganda"
    ),
    InfoSection(
        "📵",
        "HP Mati / Tidak Ada Internet",
        "Kejadian: HP yang menjalankan PayHook kehabisan baterai.\n\n" +
        "1. Notifikasi pembayaran masuk ke HP, tapi tidak terbaca\n" +
        "2. Webhook tidak terkirim\n\n" +
        "Solusi — gunakan HP dedicated yang:\n" +
        "• Selalu terhubung charger\n" +
        "• Terhubung WiFi yang stabil\n" +
        "• Battery optimization dimatikan untuk PayHook\n" +
        "• Autostart diaktifkan (untuk HP Xiaomi/OPPO/Vivo)"
    ),
    InfoSection(
        "🎭",
        "Token Salah / Bocor",
        "Token salah:\n" +
        "→ Server menolak semua webhook dari PayHook (401 Unauthorized)\n" +
        "→ Solusi: pastikan token di PayHook = token di server\n\n" +
        "Token bocor:\n" +
        "→ Orang lain bisa kirim data palsu ke server Anda\n" +
        "→ Solusi: segera ganti token di server (.env) DAN di PayHook\n\n" +
        "Tips: jangan screenshot layar yang menampilkan token."
    ),
    InfoSection(
        "📱",
        "PayHook Di-kill Sistem (Xiaomi/OPPO/Vivo)",
        "Beberapa HP agresif mematikan aplikasi background.\n\n" +
        "Solusi:\n" +
        "1. Settings → Apps → PayHook → Battery → No Restrictions\n" +
        "2. Settings → Apps → PayHook → Autostart → Enable\n" +
        "3. Kunci PayHook di Recent Apps (swipe lock / tap gembok)\n" +
        "4. Xiaomi: Security → Manage Apps → PayHook → Autostart ON\n" +
        "5. OPPO/Vivo: Settings → Battery → Background Power Consumption → PayHook → Allow"
    ),

    // FAQ
    InfoSection(
        "❓",
        "FAQ: Apakah PayHook gratis?",
        "Ya, 100% gratis. Tidak ada biaya, tidak ada iklan, tidak ada in-app purchase. " +
        "PayHook mengirim data langsung ke server ANDA — bukan ke server kami."
    ),
    InfoSection(
        "❓",
        "FAQ: Apakah bisa kirim ke banyak webhook?",
        "Ya! Anda bisa menambahkan banyak webhook sekaligus. " +
        "Semua webhook aktif akan menerima data secara bersamaan (paralel).\n\n" +
        "Contoh:\n" +
        "• Webhook 1 → Server billing (konfirmasi invoice)\n" +
        "• Webhook 2 → Telegram bot (notifikasi admin)\n" +
        "• Webhook 3 → Google Sheets (pencatatan)"
    ),
    InfoSection(
        "❓",
        "FAQ: Apakah PayHook bisa deteksi QRIS?",
        "PayHook TIDAK membaca QR code. Yang dibaca adalah NOTIFIKASI setelah pembayaran QRIS berhasil.\n\n" +
        "Alurnya:\n" +
        "1. Pelanggan scan QRIS → bayar via DANA/GoPay/bank\n" +
        "2. Uang masuk ke rekening Anda\n" +
        "3. Bank/e-wallet kirim notifikasi ke HP\n" +
        "4. PayHook baca notifikasi itu → kirim webhook"
    ),
    InfoSection(
        "❓",
        "FAQ: Berapa lama log disimpan?",
        "Log aktivitas otomatis dihapus setelah 30 hari.\n" +
        "Anda juga bisa menghapus semua log kapan saja dari menu Activity Log."
    ),
    InfoSection(
        "❓",
        "FAQ: Test Webhook dapat 'no_match'?",
        "Itu normal! Test webhook mengirim amount Rp 10.000.\n" +
        "Jika server Anda tidak punya invoice pending Rp 10.000, hasilnya memang 'no_match'.\n\n" +
        "Yang penting: response code = 200. Itu artinya koneksi berhasil dan token benar."
    ),
    InfoSection(
        "❓",
        "FAQ: Webhook gagal 'HTTP 401'?",
        "Token di PayHook TIDAK COCOK dengan token di server.\n\n" +
        "Periksa:\n" +
        "• Token di PayHook persis sama dengan di file .env server\n" +
        "• Tidak ada spasi di awal/akhir token\n" +
        "• Di Laravel, pastikan config sudah di-clear: php artisan config:clear"
    ),
    InfoSection(
        "❓",
        "FAQ: Webhook gagal 'HTTP 422'?",
        "Format data tidak sesuai validasi server.\n\n" +
        "PayHook mengirim field 'timestamp' dalam format string \"2026-03-26 10:00:00\".\n" +
        "Pastikan validasi di server menerima format ini.\n\n" +
        "Contoh validasi Laravel yang benar:\n" +
        "'timestamp' => 'nullable|date'"
    )
)


