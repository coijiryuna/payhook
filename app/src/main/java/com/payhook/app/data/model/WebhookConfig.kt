package com.payhook.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Webhook endpoint configuration.
 * Each user can have multiple webhooks for different systems.
 */
@Entity(tableName = "webhooks")
data class WebhookConfig(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val name: String,                    // e.g. "HMS FREEHOST", "Toko Online Saya"
    val url: String,                     // e.g. "https://domain.com/api/webhook/payment"
    val token: String,                   // Bearer token for authentication
    val authType: String = "bearer",     // "bearer", "api_key", "basic", "none"
    val authHeaderName: String = "Authorization", // Custom header name for api_key
    val isEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val lastUsedAt: Long? = null,
    val successCount: Int = 0,
    val failureCount: Int = 0,
)
