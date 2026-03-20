package com.payhook.app.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.payhook.app.PayHookApp
import com.payhook.app.data.model.ActivityLog
import com.payhook.app.util.AmountExtractor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.Collections
import java.util.UUID

/**
 * Service listener yang membaca notifikasi dari aplikasi pembayaran.
 * Mendeteksi nominal Rupiah dan mengirimkan ke semua webhook yang aktif.
 */
class PaymentNotificationService : NotificationListenerService() {

    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(serviceJob + Dispatchers.IO)
    private val webhookSender = WebhookSender()

    // Deduplication: track recently processed notifications
    private val processedNotifications = Collections.synchronizedSet(
        LinkedHashSet<String>()
    )

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return

        val packageName = sbn.packageName ?: return

        // Deduplicate notifications
        val notifKey = "${packageName}:${sbn.id}:${sbn.postTime}"
        if (!processedNotifications.add(notifKey)) return
        // Limit cache size to prevent unbounded growth
        if (processedNotifications.size > 500) {
            val iterator = processedNotifications.iterator()
            if (iterator.hasNext()) { iterator.next(); iterator.remove() }
        }

        serviceScope.launch {
            try {
                processNotification(sbn, packageName)
            } catch (e: Exception) {
                Log.e(TAG, "Error memproses notifikasi dari $packageName", e)
            }
        }
    }

    private suspend fun processNotification(sbn: StatusBarNotification, packageName: String) {
        val db = PayHookApp.instance.database

        // Cek apakah package ini dimonitor dan aktif
        val enabledApps = db.monitoredAppDao().getEnabledApps()
        val monitoredApp = enabledApps.find { it.packageName == packageName } ?: return

        // Ekstrak konten notifikasi
        val extras = sbn.notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: ""
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString() ?: ""

        // Gunakan bigText jika tersedia, karena biasanya lebih lengkap
        val fullText = bigText.ifBlank { text }

        if (fullText.isBlank()) return

        // Cek apakah ini pembayaran masuk
        if (!AmountExtractor.isIncomingPayment(title, fullText)) {
            Log.d(TAG, "Notifikasi keluar diabaikan: $title")
            return
        }

        // Ekstrak nominal
        val amount = AmountExtractor.extract(fullText)
        if (amount == null || amount <= 0) {
            Log.d(TAG, "Tidak ada nominal ditemukan: $fullText")
            return
        }

        val sourceName = monitoredApp.displayName
        Log.i(TAG, "Pembayaran terdeteksi: $sourceName - ${AmountExtractor.formatRupiah(amount)}")

        // Ambil semua webhook aktif
        val enabledWebhooks = db.webhookDao().getEnabledWebhooks()
        if (enabledWebhooks.isEmpty()) {
            // Log tapi tidak kirim
            db.activityLogDao().insertLog(
                ActivityLog(
                    id = UUID.randomUUID().toString(),
                    amount = amount,
                    source = sourceName,
                    packageName = packageName,
                    notificationTitle = title,
                    notificationText = fullText.take(500),
                    webhookId = "",
                    webhookName = "",
                    webhookUrl = "",
                    status = "skipped",
                    responseCode = 0,
                    responseBody = "",
                    errorMessage = "Tidak ada webhook aktif"
                )
            )
            return
        }

        // Buat payload
        val payload = WebhookSender.WebhookPayload(
            amount = amount,
            source = sourceName,
            packageName = packageName,
            notificationTitle = title,
            notificationText = fullText.take(500),
        )

        // Kirim ke semua webhook
        val results = webhookSender.sendToAll(enabledWebhooks, payload)

        // Simpan log untuk setiap webhook
        val webhookMap = enabledWebhooks.associateBy { it.id }
        for ((webhookId, result) in results) {
            val webhook = webhookMap[webhookId] ?: continue

            // Update statistik webhook
            if (result.success) {
                db.webhookDao().incrementSuccess(webhookId)
            } else {
                db.webhookDao().incrementFailure(webhookId)
            }

            // Simpan activity log
            db.activityLogDao().insertLog(
                ActivityLog(
                    id = UUID.randomUUID().toString(),
                    amount = amount,
                    source = sourceName,
                    packageName = packageName,
                    notificationTitle = title,
                    notificationText = fullText.take(500),
                    webhookId = webhookId,
                    webhookName = webhook.name,
                    webhookUrl = webhook.url,
                    status = if (result.success) "success" else "failed",
                    responseCode = result.responseCode,
                    responseBody = result.responseBody.take(500),
                    errorMessage = result.errorMessage
                )
            )
        }

        // Cleanup old logs (> 30 days)
        val thirtyDaysAgo = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)
        db.activityLogDao().deleteOldLogs(thirtyDaysAgo)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        // Tidak perlu aksi saat notifikasi dihapus
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        serviceJob.cancel()
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceJob.cancel()
    }

    companion object {
        private const val TAG = "PayHookService"
    }
}
