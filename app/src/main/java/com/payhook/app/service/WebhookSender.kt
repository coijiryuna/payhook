package com.payhook.app.service

import android.util.Log
import com.payhook.app.data.model.WebhookConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Mengirim data pembayaran ke webhook endpoint.
 * Mendukung 4 tipe autentikasi: Bearer, API Key, Basic, None.
 */
class WebhookSender {

    companion object {
        private const val TAG = "WebhookSender"

        private val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    data class WebhookPayload(
        val amount: Long,
        val source: String,
        val packageName: String,
        val notificationTitle: String,
        val notificationText: String,
        val timestamp: Long = System.currentTimeMillis(),
        val reference: String = "",
    )

    data class WebhookResult(
        val success: Boolean,
        val responseCode: Int = 0,
        val responseBody: String = "",
        val errorMessage: String = "",
    )

    /**
     * Kirim payload ke satu webhook.
     */
    suspend fun send(config: WebhookConfig, payload: WebhookPayload): WebhookResult {
        return withContext(Dispatchers.IO) {
            try {
                val json = buildJsonPayload(payload)
                val body = json.toString().toRequestBody("application/json".toMediaType())

                val requestBuilder = Request.Builder()
                    .url(config.url)
                    .post(body)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Accept", "application/json")
                    .addHeader("User-Agent", "PayHook-Android/1.0")

                // Terapkan autentikasi sesuai tipe
                applyAuth(requestBuilder, config)

                client.newCall(requestBuilder.build()).execute().use { response ->
                    val responseBody = response.body?.string() ?: ""

                    WebhookResult(
                        success = response.isSuccessful,
                        responseCode = response.code,
                        responseBody = responseBody.take(1000), // Batasi ukuran
                        errorMessage = if (!response.isSuccessful) "HTTP ${response.code}" else ""
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Webhook gagal: ${config.name}", e)
                WebhookResult(
                    success = false,
                    errorMessage = e.message ?: "Unknown error"
                )
            }
        }
    }

    /**
     * Kirim payload ke semua webhook yang aktif secara paralel.
     */
    suspend fun sendToAll(
        webhooks: List<WebhookConfig>,
        payload: WebhookPayload
    ): Map<String, WebhookResult> = coroutineScope {
        webhooks.filter { it.isEnabled }
            .map { webhook -> async { webhook.id to send(webhook, payload) } }
            .awaitAll()
            .toMap()
    }

    private fun buildJsonPayload(payload: WebhookPayload): JSONObject {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val formattedTimestamp = dateFormat.format(Date(payload.timestamp))
        val reference = payload.reference.ifBlank {
            "PH-${payload.timestamp}"
        }

        return JSONObject().apply {
            put("amount", payload.amount)
            put("source", payload.source)
            put("reference", reference)
            put("timestamp", formattedTimestamp)
            put("package_name", payload.packageName)
            put("notification_title", payload.notificationTitle)
            put("notification_text", payload.notificationText)
            put("sent_by", "PayHook")
        }
    }

    private fun applyAuth(builder: Request.Builder, config: WebhookConfig) {
        when (config.authType) {
            "bearer" -> {
                builder.addHeader(
                    config.authHeaderName.ifBlank { "Authorization" },
                    "Bearer ${config.token}"
                )
            }
            "api_key" -> {
                builder.addHeader(
                    config.authHeaderName.ifBlank { "X-API-Key" },
                    config.token
                )
            }
            "basic" -> {
                val encoded = android.util.Base64.encodeToString(
                    config.token.toByteArray(),
                    android.util.Base64.NO_WRAP
                )
                builder.addHeader("Authorization", "Basic $encoded")
            }
            "none" -> {
                // Tidak ada autentikasi
            }
        }
    }
}