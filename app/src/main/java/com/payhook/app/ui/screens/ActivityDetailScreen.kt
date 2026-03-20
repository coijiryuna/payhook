package com.payhook.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.payhook.app.PayHookApp
import com.payhook.app.data.model.ActivityLog
import com.payhook.app.ui.components.StatusBadge
import com.payhook.app.util.AmountExtractor
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityDetailScreen(
    logId: String,
    onNavigateBack: () -> Unit
) {
    val db = PayHookApp.instance.database
    var log by remember { mutableStateOf<ActivityLog?>(null) }

    LaunchedEffect(logId) {
        log = db.activityLogDao().getLogById(logId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Aktivitas", fontWeight = FontWeight.Bold) },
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
        val currentLog = log
        if (currentLog == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Amount & Status
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Nominal",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            StatusBadge(status = currentLog.status)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = AmountExtractor.formatRupiah(currentLog.amount),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Source Info
                DetailSection("Sumber Pembayaran") {
                    DetailRow("Aplikasi", currentLog.source)
                    DetailRow("Package", currentLog.packageName)
                }

                // Webhook Info
                if (!currentLog.webhookId.isNullOrBlank()) {
                    DetailSection("Webhook") {
                        DetailRow("Nama", currentLog.webhookName ?: "-")
                        DetailRow("URL", currentLog.webhookUrl ?: "-")
                        DetailRow("Response Code", "${currentLog.responseCode}")
                    }
                }

                // Notification Content
                DetailSection("Konten Notifikasi") {
                    DetailRow("Judul", currentLog.notificationTitle)
                    DetailRow("Teks", currentLog.notificationText)
                }

                // Response / Error
                if (!currentLog.responseBody.isNullOrBlank()) {
                    DetailSection("Response Body") {
                        Text(
                            text = currentLog.responseBody ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(8.dp),
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                        )
                    }
                }

                if (!currentLog.errorMessage.isNullOrBlank()) {
                    DetailSection("Error") {
                        Text(
                            text = currentLog.errorMessage ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                // Timestamp
                DetailSection("Waktu") {
                    val sdf = SimpleDateFormat("dd MMMM yyyy, HH:mm:ss", Locale("id", "ID"))
                    DetailRow("Tanggal", sdf.format(Date(currentLog.timestamp)))
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun DetailSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value.ifBlank { "-" },
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
