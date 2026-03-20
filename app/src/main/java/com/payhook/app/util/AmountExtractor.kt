package com.payhook.app.util

import java.util.regex.Pattern

/**
 * Utilitas untuk mengekstrak nominal Rupiah dari teks notifikasi pembayaran.
 * Mendukung berbagai format yang digunakan bank dan e-wallet Indonesia.
 *
 * Format yang didukung:
 * - Rp 100.000
 * - Rp100.000
 * - Rp 100,000
 * - Rp. 100.000
 * - IDR 100,000
 * - IDR 100.000,00
 * - 100000
 * - Rp 1.234.567
 * - Rp1.234.567,89
 */
object AmountExtractor {

    // Pattern utama: Rp/IDR diikuti angka dengan separator titik/koma
    private val RUPIAH_PATTERNS = listOf(
        // Rp. 1.234.567,89 atau Rp 1.234.567 atau Rp1.234.567
        Pattern.compile("""(?:Rp\.?\s*)(\d{1,3}(?:\.\d{3})+(?:,\d{1,2})?)""", Pattern.CASE_INSENSITIVE),
        // Rp. 1,234,567.89 (format koma ribuan, titik desimal)
        Pattern.compile("""(?:Rp\.?\s*)(\d{1,3}(?:,\d{3})+(?:\.\d{1,2})?)""", Pattern.CASE_INSENSITIVE),
        // Rp 100000 (tanpa separator)
        Pattern.compile("""(?:Rp\.?\s*)(\d{4,})""", Pattern.CASE_INSENSITIVE),
        // IDR 1.234.567,89
        Pattern.compile("""(?:IDR\s*)(\d{1,3}(?:\.\d{3})+(?:,\d{1,2})?)""", Pattern.CASE_INSENSITIVE),
        // IDR 1,234,567.89
        Pattern.compile("""(?:IDR\s*)(\d{1,3}(?:,\d{3})+(?:\.\d{1,2})?)""", Pattern.CASE_INSENSITIVE),
        // IDR 100000
        Pattern.compile("""(?:IDR\s*)(\d{4,})""", Pattern.CASE_INSENSITIVE),
    )

    // Pattern untuk nominal tanpa prefix mata uang (fallback)
    private val PLAIN_NUMBER_PATTERN = Pattern.compile("""(\d{1,3}(?:\.\d{3})+)""")

    /**
     * Mengekstrak nominal dari teks notifikasi.
     * @return nominal dalam satuan Rupiah (integer), atau null jika tidak ditemukan.
     */
    fun extract(text: String): Long? {
        // Coba setiap pattern Rupiah
        for (pattern in RUPIAH_PATTERNS) {
            val matcher = pattern.matcher(text)
            if (matcher.find()) {
                val raw = matcher.group(1) ?: continue
                return parseAmount(raw)
            }
        }

        // Fallback: cari angka bertitik (format Indonesia, misal 100.000)
        val fallbackMatcher = PLAIN_NUMBER_PATTERN.matcher(text)
        if (fallbackMatcher.find()) {
            val raw = fallbackMatcher.group(1) ?: return null
            return parseAmount(raw)
        }

        return null
    }

    /**
     * Parse string angka ke Long.
     * Menangani format Indonesia (titik = ribuan, koma = desimal)
     * dan format internasional (koma = ribuan, titik = desimal).
     */
    private fun parseAmount(raw: String): Long? {
        return try {
            val cleaned = when {
                // Format Indonesia: 1.234.567,89 → hapus titik, ambil integer
                raw.contains('.') && raw.contains(',') && raw.lastIndexOf(',') > raw.lastIndexOf('.') -> {
                    raw.replace(".", "").substringBefore(',')
                }
                // Format internasional: 1,234,567.89 → hapus koma, ambil integer
                raw.contains(',') && raw.contains('.') && raw.lastIndexOf('.') > raw.lastIndexOf(',') -> {
                    raw.replace(",", "").substringBefore('.')
                }
                // Hanya titik sebagai ribuan: 1.234.567 → hapus titik
                raw.contains('.') && raw.count { it == '.' } >= 2 -> {
                    raw.replace(".", "")
                }
                // Hanya koma sebagai ribuan: 1,234,567 → hapus koma
                raw.contains(',') && raw.count { it == ',' } >= 2 -> {
                    raw.replace(",", "")
                }
                // Satu titik bisa desimal atau ribuan → cek posisi
                raw.contains('.') -> {
                    val afterDot = raw.substringAfter('.')
                    if (afterDot.length == 3) {
                        // 100.000 → ribuan
                        raw.replace(".", "")
                    } else {
                        // 100.50 → desimal, ambil integer
                        raw.substringBefore('.')
                    }
                }
                // Satu koma bisa desimal: 100,50
                raw.contains(',') -> {
                    raw.substringBefore(',')
                }
                else -> raw
            }
            cleaned.toLongOrNull()
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Cek apakah notifikasi adalah pembayaran masuk (bukan keluar).
     * Menggunakan kata kunci umum dari aplikasi bank/e-wallet Indonesia.
     */
    fun isIncomingPayment(title: String, text: String): Boolean {
        val combined = "$title $text".lowercase()
        val incomingKeywords = listOf(
            "diterima", "masuk", "received", "incoming", "terima",
            "credit", "cr", "transfer masuk", "dana masuk",
            "pembayaran diterima", "payment received",
            "berhasil diterima", "saldo bertambah",
            "top up berhasil", "topup berhasil",
        )
        val outgoingKeywords = listOf(
            "terkirim", "keluar", "sent", "outgoing", "kirim",
            "debit", "db", "transfer keluar", "bayar",
            "pembayaran berhasil", "payment sent",
            "berhasil dikirim", "saldo berkurang",
            "penarikan", "withdraw",
        )

        val hasIncoming = incomingKeywords.any { combined.contains(it) }
        val hasOutgoing = outgoingKeywords.any { combined.contains(it) }

        // Jika ada kata masuk dan tidak ada kata keluar → incoming
        if (hasIncoming && !hasOutgoing) return true
        // Jika ada kata keluar → bukan incoming
        if (hasOutgoing) return false
        // Jika tidak jelas, ABAIKAN untuk menghindari false positive
        return false
    }

    /**
     * Format nominal ke format Rupiah Indonesia.
     */
    fun formatRupiah(amount: Long): String {
        val formatted = String.format(java.util.Locale.US, "%,d", amount).replace(',', '.')
        return "Rp $formatted"
    }
}
