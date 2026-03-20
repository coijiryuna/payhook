package com.payhook.app.data.local

import androidx.room.*
import com.payhook.app.data.model.ActivityLog
import com.payhook.app.data.model.MonitoredApp
import com.payhook.app.data.model.WebhookConfig
import kotlinx.coroutines.flow.Flow

@Dao
interface WebhookDao {
    @Query("SELECT * FROM webhooks ORDER BY createdAt DESC")
    fun getAllWebhooks(): Flow<List<WebhookConfig>>

    @Query("SELECT * FROM webhooks WHERE isEnabled = 1")
    suspend fun getEnabledWebhooks(): List<WebhookConfig>

    @Query("SELECT * FROM webhooks WHERE id = :id")
    suspend fun getWebhookById(id: String): WebhookConfig?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWebhook(webhook: WebhookConfig)

    @Update
    suspend fun updateWebhook(webhook: WebhookConfig)

    @Delete
    suspend fun deleteWebhook(webhook: WebhookConfig)

    @Query("UPDATE webhooks SET successCount = successCount + 1, lastUsedAt = :timestamp WHERE id = :id")
    suspend fun incrementSuccess(id: String, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE webhooks SET failureCount = failureCount + 1, lastUsedAt = :timestamp WHERE id = :id")
    suspend fun incrementFailure(id: String, timestamp: Long = System.currentTimeMillis())
}

@Dao
interface ActivityLogDao {
    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentLogs(limit: Int = 500): Flow<List<ActivityLog>>

    @Query("SELECT * FROM activity_logs WHERE webhookId = :webhookId ORDER BY timestamp DESC LIMIT :limit")
    fun getLogsByWebhook(webhookId: String, limit: Int = 100): Flow<List<ActivityLog>>

    @Insert
    suspend fun insertLog(log: ActivityLog)

    @Query("SELECT * FROM activity_logs WHERE id = :id")
    suspend fun getLogById(id: String): ActivityLog?

    @Query("DELETE FROM activity_logs WHERE timestamp < :before")
    suspend fun deleteOldLogs(before: Long)

    @Query("DELETE FROM activity_logs")
    suspend fun clearAllLogs()

    @Query("SELECT COUNT(*) FROM activity_logs WHERE status = 'success' AND timestamp > :since")
    suspend fun getSuccessCountSince(since: Long): Int

    @Query("SELECT COUNT(*) FROM activity_logs WHERE status = 'failed' AND timestamp > :since")
    suspend fun getFailureCountSince(since: Long): Int

    @Query("SELECT COUNT(*) FROM activity_logs WHERE timestamp > :since")
    suspend fun getTotalCountSince(since: Long): Int
}

@Dao
interface MonitoredAppDao {
    @Query("SELECT * FROM monitored_apps ORDER BY category, displayName")
    fun getAllApps(): Flow<List<MonitoredApp>>

    @Query("SELECT * FROM monitored_apps WHERE isEnabled = 1")
    suspend fun getEnabledApps(): List<MonitoredApp>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApp(app: MonitoredApp)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApps(apps: List<MonitoredApp>)

    @Update
    suspend fun updateApp(app: MonitoredApp)

    @Query("UPDATE monitored_apps SET isEnabled = :isEnabled WHERE packageName = :packageName")
    suspend fun setEnabled(packageName: String, isEnabled: Boolean)

    @Query("DELETE FROM monitored_apps WHERE packageName = :packageName")
    suspend fun deleteByPackageName(packageName: String)

    @Delete
    suspend fun deleteApp(app: MonitoredApp)

    @Query("SELECT COUNT(*) FROM monitored_apps")
    suspend fun getCount(): Int
}
