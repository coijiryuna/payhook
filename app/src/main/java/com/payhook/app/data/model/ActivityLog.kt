package com.payhook.app.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Activity log entry — records every payment notification captured
 * and the result of forwarding it to webhook(s).
 */
@Entity(
    tableName = "activity_logs",
    indices = [
        Index("timestamp"),
        Index("webhookId"),
        Index("status")
    ]
)
data class ActivityLog(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val amount: Long,
    val source: String,          // "BCA Mobile", "DANA", etc.
    val packageName: String,     // Android package name
    val notificationTitle: String,
    val notificationText: String,
    val webhookId: String?,      // null if no webhook matched
    val webhookName: String?,
    val webhookUrl: String?,
    val status: String,          // "success", "failed", "no_match", "skipped"
    val responseCode: Int = 0,
    val responseBody: String?,
    val errorMessage: String?,
    val timestamp: Long = System.currentTimeMillis(),
)
