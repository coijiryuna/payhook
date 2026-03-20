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
        "💳",
        "1. Pelanggan Membayar",
        "Pelanggan melakukan transfer ke rekening bank atau e-wallet Anda. " +
        "Bisa melalui QRIS, transfer bank, atau e-wallet seperti DANA, GoPay, OVO, dll."
    ),
    InfoSection(
        "🔔",
        "2. Notifikasi Masuk",
        "Aplikasi bank atau e-wallet Anda mengirim notifikasi push tentang pembayaran masuk. " +
        "PayHook membaca notifikasi ini dan mengekstrak nominal pembayaran secara otomatis."
    ),
    InfoSection(
        "🚀",
        "3. Webhook Dikirim",
        "PayHook mengirim data pembayaran ke semua webhook yang Anda konfigurasi. " +
        "Data yang dikirim meliputi nominal, sumber pembayaran, dan waktu transaksi."
    ),
    InfoSection(
        "✅",
        "4. Konfirmasi Otomatis",
        "Server Anda menerima webhook dan bisa langsung mengkonfirmasi pembayaran. " +
        "Dengan teknik Nominal Unik, server bisa mencocokkan pembayaran dengan invoice yang benar."
    ),
    InfoSection(
        "💡",
        "Kenapa Ini Berguna?",
        "Payment gateway seperti Midtrans atau Xendit mengenakan biaya per transaksi. " +
        "Dengan PayHook, Anda menerima pembayaran langsung ke rekening Anda sendiri — tanpa biaya apapun. " +
        "Cocok untuk usaha kecil, hotel, restoran, atau toko online."
    )
)

private fun uniqueAmountContent() = listOf(
    InfoSection(
        "🎯",
        "Apa itu Nominal Unik?",
        "Nominal unik adalah teknik menambahkan angka kecil acak (Rp 1 – Rp 999) ke total pembayaran " +
        "agar setiap transaksi memiliki nominal yang berbeda."
    ),
    InfoSection(
        "📝",
        "Contoh",
        "Paket Basic Rp 100.000 → Rp 100.347\n" +
        "Paket Premium Rp 250.000 → Rp 250.812\n" +
        "Checkout Rp 75.000 → Rp 75.463\n\n" +
        "Angka tambahan (347, 812, 463) adalah nominal unik yang dibuat secara acak untuk setiap transaksi."
    ),
    InfoSection(
        "🔗",
        "Cara Mencocokkan",
        "Saat PayHook mendeteksi pembayaran masuk sebesar Rp 100.347, server Anda bisa " +
        "mencari invoice dengan nominal yang sama untuk mengkonfirmasi pembayaran.\n\n" +
        "Karena setiap invoice memiliki nominal yang berbeda, pencocokan menjadi sangat akurat."
    ),
    InfoSection(
        "⚡",
        "Implementasi di Server",
        "Di server Laravel (HMS), nominal unik sudah diimplementasikan secara otomatis. " +
        "Setiap invoice subscription dibuat dengan suffix acak Rp 1-999.\n\n" +
        "Webhook dari PayHook berisi field 'amount' yang bisa dicocokkan dengan kolom 'unique_amount' di database."
    ),
    InfoSection(
        "🏦",
        "Dipakai Payment Gateway Juga",
        "Teknik ini sebenarnya digunakan juga oleh payment gateway seperti Midtrans dan Xendit " +
        "untuk transfer bank (VA). PayHook memungkinkan Anda menggunakan teknik yang sama — secara gratis."
    )
)

private fun securityContent() = listOf(
    InfoSection(
        "🔒",
        "Data Tersimpan Lokal",
        "Semua data PayHook tersimpan di database SQLite di perangkat Anda. " +
        "Tidak ada data yang dikirim ke server PayHook. Kami tidak memiliki server backend."
    ),
    InfoSection(
        "🔑",
        "Token Autentikasi",
        "Setiap webhook dilindungi oleh token autentikasi yang di-generate secara kriptografis. " +
        "Token ini dikirim di header HTTP saat mengirim webhook, sehingga server Anda bisa memverifikasi " +
        "bahwa request berasal dari PayHook Anda."
    ),
    InfoSection(
        "📱",
        "Izin Minimal",
        "PayHook hanya memerlukan satu izin: membaca notifikasi. " +
        "Kami tidak meminta izin kontak, kamera, lokasi, atau izin sensitif lainnya."
    ),
    InfoSection(
        "🛡️",
        "Tanpa Cloud & Tanpa Akun",
        "PayHook tidak memerlukan registrasi atau login. " +
        "Tidak ada data akun, tidak ada cloud sync, tidak ada tracking. " +
        "Konfigurasi Anda sepenuhnya lokal di perangkat."
    ),
    InfoSection(
        "📤",
        "Kontrol Penuh",
        "Anda memiliki kontrol penuh atas:\n" +
        "• Aplikasi mana yang dipantau\n" +
        "• Ke mana webhook dikirim\n" +
        "• Token autentikasi apa yang digunakan\n" +
        "• Data log bisa dihapus kapan saja"
    ),
    InfoSection(
        "⚠️",
        "Penting Diingat",
        "Pastikan perangkat Anda aman dengan kunci layar (PIN/sidik jari). " +
        "Siapa pun yang memiliki akses ke perangkat bisa melihat konfigurasi webhook dan log aktivitas. " +
        "Jangan share screenshot yang memperlihatkan token Anda."
    )
)

private fun serverSetupContent() = listOf(
    InfoSection(
        "🖥️",
        "Yang Perlu Disiapkan di Server",
        "Sebelum menggunakan PayHook, server/website Anda perlu menyiapkan beberapa hal:\n\n" +
        "1. Endpoint webhook (URL yang menerima POST request)\n" +
        "2. Token autentikasi (untuk keamanan)\n" +
        "3. Sistem nominal unik (agar bisa mencocokkan pembayaran)\n" +
        "4. Logic pencocokan invoice berdasarkan nominal"
    ),
    InfoSection(
        "🔗",
        "1. Buat Endpoint Webhook",
        "Server Anda harus mempunyai URL yang bisa menerima HTTP POST. " +
        "Contoh: https://domain.com/api/payment-webhook\n\n" +
        "Endpoint ini akan menerima JSON berisi:\n" +
        "• amount — nominal pembayaran (integer)\n" +
        "• source — nama aplikasi (BCA, DANA, dll)\n" +
        "• notification_title — judul notifikasi\n" +
        "• notification_text — isi notifikasi\n" +
        "• timestamp — waktu deteksi"
    ),
    InfoSection(
        "🔑",
        "2. Siapkan Token Autentikasi",
        "Buat token random yang panjang (minimal 32 karakter) di server Anda. " +
        "Simpan token di environment variable (.env) server.\n\n" +
        "Contoh di Laravel:\n" +
        "Tambahkan di .env:\n" +
        "WEBHOOK_TOKEN=token_random_anda_disini\n\n" +
        "Di endpoint, verifikasi token:\n" +
        "if (\$request->bearerToken() !== config('app.webhook_token'))\n" +
        "    return response 401 Unauthorized\n\n" +
        "Lalu masukkan token yang sama di PayHook saat menambah webhook."
    ),
    InfoSection(
        "💰",
        "3. Implementasi Nominal Unik",
        "Agar bisa mencocokkan pembayaran otomatis, setiap invoice harus punya nominal yang berbeda.\n\n" +
        "Caranya: tambahkan angka random Rp 1-999 ke setiap invoice.\n\n" +
        "Contoh:\n" +
        "• Harga paket Rp 100.000 → invoice Rp 100.347\n" +
        "• Harga paket Rp 100.000 → invoice Rp 100.812\n\n" +
        "Simpan nominal unik di database (misal kolom 'unique_amount')."
    ),
    InfoSection(
        "🔍",
        "4. Logic Pencocokan",
        "Saat menerima webhook dari PayHook, cari invoice pending yang nominalnya cocok:\n\n" +
        "1. Terima amount dari webhook\n" +
        "2. Cari di database: invoice dengan status='pending' DAN amount=webhook_amount\n" +
        "3. Jika ditemukan 1 → konfirmasi otomatis\n" +
        "4. Jika ditemukan >1 → tandai untuk review manual\n" +
        "5. Jika tidak ditemukan → abaikan (bukan pembayaran invoice)"
    ),
    InfoSection(
        "📋",
        "Contoh Response yang Diharapkan",
        "PayHook tidak mewajibkan format response tertentu, tapi disarankan:\n\n" +
        "Sukses: HTTP 200 {\"status\": \"confirmed\"}\n" +
        "Tidak cocok: HTTP 200 {\"status\": \"no_match\"}\n" +
        "Ambiguous: HTTP 200 {\"status\": \"ambiguous\"}\n" +
        "Token salah: HTTP 401 {\"error\": \"Unauthorized\"}\n\n" +
        "PayHook mencatat response di Activity Log untuk debugging."
    )
)

private fun scenariosContent() = listOf(
    InfoSection(
        "✅",
        "Transfer Masuk + Ada Invoice Cocok",
        "Pelanggan transfer sesuai nominal unik invoice.\n" +
        "→ PayHook kirim webhook → server cocokkan → auto-confirm.\n" +
        "Ini adalah skenario ideal (happy path)."
    ),
    InfoSection(
        "📭",
        "Transfer Masuk + Tidak Ada Invoice",
        "Ada transfer masuk tapi tidak ada invoice pending yang cocok. " +
        "Contoh: teman/keluarga transfer ke rekening Anda.\n\n" +
        "→ PayHook tetap kirim webhook → server jawab 'no_match' → tidak ada aksi.\n" +
        "✅ AMAN — uang tetap masuk normal, tidak ada invoice yang terkonfirmasi."
    ),
    InfoSection(
        "👥",
        "Banyak Invoice Nominal Sama",
        "Sangat jarang, tapi bisa terjadi jika 2 invoice punya nominal unik sama.\n\n" +
        "→ Server mendeteksi multiple match → tandai 'ambiguous' → admin review manual.\n" +
        "✅ AMAN — tidak ada yang terkonfirmasi otomatis."
    ),
    InfoSection(
        "📤",
        "Transfer Keluar / Bayar Tagihan",
        "Anda membayar sesuatu dari rekening → bank kirim notifikasi transfer keluar.\n\n" +
        "→ PayHook mendeteksi kata 'keluar'/'terkirim'/'sent'/'debit' → DIABAIKAN.\n" +
        "✅ AMAN — hanya pembayaran MASUK yang diproses."
    ),
    InfoSection(
        "📢",
        "Notifikasi Promo / Info Bank",
        "Bank kirim notifikasi promo 'Cashback 50%!' atau info saldo.\n\n" +
        "→ PayHook coba ekstrak nominal → tidak ditemukan format Rp/IDR yang valid → DIABAIKAN.\n" +
        "✅ AMAN — notifikasi non-keuangan tidak diproses."
    ),
    InfoSection(
        "🔄",
        "Double Payment (Bayar 2x)",
        "Invoice sudah dibayar kemarin, tapi ada transfer masuk dengan nominal sama hari ini.\n\n" +
        "→ Server cari invoice PENDING → invoice lama sudah 'paid' → 'no_match'.\n" +
        "✅ AMAN — invoice yang sudah paid tidak bisa dikonfirmasi ulang."
    ),
    InfoSection(
        "🔌",
        "Server Down / Timeout",
        "Ada transfer masuk tapi server Anda sedang down.\n\n" +
        "→ PayHook gagal kirim webhook → dicatat di Activity Log sebagai 'failed'.\n" +
        "⚠️ Pembayaran tidak terkonfirmasi otomatis.\n" +
        "Solusi: cek Activity Log, lalu konfirmasi manual di server setelah up."
    ),
    InfoSection(
        "📵",
        "HP Mati / Tidak Ada Internet",
        "PayHook butuh HP menyala dan terhubung internet.\n\n" +
        "→ Jika HP mati, notifikasi tidak terbaca, webhook tidak terkirim.\n" +
        "Solusi: gunakan HP dedicated yang selalu charging dan terhubung WiFi."
    ),
    InfoSection(
        "🎭",
        "Token Salah / Bocor",
        "Jika token di PayHook tidak sama dengan di server → server reject (401 Unauthorized).\n" +
        "Jika token bocor → orang lain bisa kirim data palsu ke server Anda.\n\n" +
        "Solusi: generate token baru di server & update di PayHook."
    )
)


