package com.payhook.app.ui.screens

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.payhook.app.PayHookApp
import com.payhook.app.data.model.ActivityLog
import com.payhook.app.service.PaymentNotificationService
import com.payhook.app.ui.components.*
import com.payhook.app.ui.theme.*
import com.payhook.app.util.AmountExtractor
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToWebhooks: () -> Unit,
    onNavigateToActivity: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onActivityClick: (String) -> Unit
) {
    val context = LocalContext.current
    val db = PayHookApp.instance.database
    val scope = rememberCoroutineScope()

    var isServiceEnabled by remember { mutableStateOf(isNotificationServiceEnabled(context)) }
    var todaySuccess by remember { mutableIntStateOf(0) }
    var todayFailed by remember { mutableIntStateOf(0) }
    var todayTotal by remember { mutableIntStateOf(0) }
    val recentLogs by db.activityLogDao().getRecentLogs(10).collectAsState(initial = emptyList())

    // Refresh service status saat kembali ke foreground
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isServiceEnabled = isNotificationServiceEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Hitung statistik hari ini
    LaunchedEffect(recentLogs) {
        val startOfDay = getStartOfDay()
        todaySuccess = db.activityLogDao().getSuccessCountSince(startOfDay)
        todayFailed = db.activityLogDao().getFailureCountSince(startOfDay)
        todayTotal = db.activityLogDao().getTotalCountSince(startOfDay)
    }

    // Refresh status service saat kembali ke layar
    LaunchedEffect(Unit) {
        isServiceEnabled = isNotificationServiceEnabled(context)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("PAYHOOK", fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, "Pengaturan")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Service Status Card
            item {
                Spacer(modifier = Modifier.height(8.dp))
                ServiceStatusCard(
                    isEnabled = isServiceEnabled,
                    onEnableClick = {
                        openNotificationSettings(context)
                    }
                )
            }

            // Stats
            item {
                SectionHeader("Hari Ini")
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatCard(
                        title = "Berhasil",
                        value = "$todaySuccess",
                        icon = Icons.Default.CheckCircle,
                        color = Success,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Gagal",
                        value = "$todayFailed",
                        icon = Icons.Default.Warning,
                        color = Error,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Total",
                        value = "$todayTotal",
                        icon = Icons.Default.Notifications,
                        color = Info,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Quick Actions
            item {
                SectionHeader("Aksi Cepat")
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onNavigateToWebhooks,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Send, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Webhook")
                    }
                    OutlinedButton(
                        onClick = onNavigateToActivity,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.List, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Log")
                    }
                }
            }

            // Recent Activity
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionHeader("Aktivitas Terbaru")
                    if (recentLogs.isNotEmpty()) {
                        TextButton(onClick = onNavigateToActivity) {
                            Text("Lihat Semua")
                        }
                    }
                }
            }

            if (recentLogs.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Default.Notifications,
                        title = "Belum Ada Aktivitas",
                        description = "Pembayaran yang terdeteksi akan muncul di sini"
                    )
                }
            } else {
                items(recentLogs.take(5)) { log ->
                    ActivityLogItem(
                        amount = log.amount,
                        source = log.source,
                        webhookName = (log.webhookName ?: "").ifBlank { "-" },
                        status = log.status,
                        timestamp = log.timestamp,
                        onClick = { onActivityClick(log.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun ServiceStatusCard(
    isEnabled: Boolean,
    onEnableClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isEnabled)
                Success.copy(alpha = 0.1f)
            else
                Error.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isEnabled) Icons.Default.CheckCircle else Icons.Default.Warning,
                contentDescription = null,
                tint = if (isEnabled) Success else Error,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isEnabled) "Service Aktif" else "Service Tidak Aktif",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isEnabled) Success else Error
                )
                Text(
                    text = if (isEnabled)
                        "PayHook sedang memantau notifikasi pembayaran"
                    else
                        "Aktifkan akses notifikasi untuk mulai",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!isEnabled) {
                FilledTonalButton(onClick = onEnableClick) {
                    Text("Aktifkan")
                }
            }
        }
    }
}

fun isNotificationServiceEnabled(context: Context): Boolean {
    val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
    if (flat.isNullOrEmpty()) return false
    val componentName = ComponentName(context, PaymentNotificationService::class.java).flattenToString()
    return flat.contains(componentName)
}

fun openNotificationSettings(context: Context) {
    val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}

private fun getStartOfDay(): Long {
    val cal = java.util.Calendar.getInstance()
    cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
    cal.set(java.util.Calendar.MINUTE, 0)
    cal.set(java.util.Calendar.SECOND, 0)
    cal.set(java.util.Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}
