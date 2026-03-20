package com.payhook.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.payhook.app.data.model.ActivityLog
import com.payhook.app.data.model.MonitoredApp
import com.payhook.app.data.model.WebhookConfig

@Database(
    entities = [WebhookConfig::class, ActivityLog::class, MonitoredApp::class],
    version = 2,
    exportSchema = false
)
abstract class PayHookDatabase : RoomDatabase() {

    abstract fun webhookDao(): WebhookDao
    abstract fun activityLogDao(): ActivityLogDao
    abstract fun monitoredAppDao(): MonitoredAppDao

    companion object {
        @Volatile
        private var INSTANCE: PayHookDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_activity_logs_timestamp` ON `activity_logs` (`timestamp`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_activity_logs_webhookId` ON `activity_logs` (`webhookId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_activity_logs_status` ON `activity_logs` (`status`)")
            }
        }

        fun getInstance(context: Context): PayHookDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PayHookDatabase::class.java,
                    "payhook_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigrationOnDowngrade()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
