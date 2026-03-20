package com.payhook.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Monitored app — represents a banking/e-wallet app whose
 * notifications should be captured.
 */
@Entity(tableName = "monitored_apps")
data class MonitoredApp(
    @PrimaryKey
    val packageName: String,
    val displayName: String,
    val isEnabled: Boolean = true,
    val category: String = "other",  // "ewallet", "bank", "other"
)
