package com.payhook.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.payhook.app.PayHookApp
import com.payhook.app.data.model.WebhookConfig
import com.payhook.app.service.WebhookSender
import com.payhook.app.ui.theme.Error
import com.payhook.app.util.TokenGenerator
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditWebhookScreen(
    webhookId: String?,
    onNavigateBack: () -> Unit
) {
    val db = PayHookApp.instance.database
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var token by remember { mutableStateOf("") }
    var authType by remember { mutableStateOf("bearer") }
    var authHeaderName by remember { mutableStateOf("") }
    var isEnabled by remember { mutableStateOf(true) }
    var isLoading by remember { mutableStateOf(false) }
    var isTesting by remember { mutableStateOf(false) }
    var testResult by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var existingCreatedAt by remember { mutableStateOf(0L) }
    var existingSuccessCount by remember { mutableIntStateOf(0) }
    var existingFailureCount by remember { mutableIntStateOf(0) }
    var existingLastUsedAt by remember { mutableStateOf<Long?>(null) }

    val isEditing = webhookId != null

    // Load webhook data saat edit
    LaunchedEffect(webhookId) {
        if (webhookId != null) {
            val webhook = db.webhookDao().getWebhookById(webhookId)
            if (webhook != null) {
                name = webhook.name
                url = webhook.url
                token = webhook.token
                authType = webhook.authType
                authHeaderName = webhook.authHeaderName
                isEnabled = webhook.isEnabled
                existingCreatedAt = webhook.createdAt
                existingSuccessCount = webhook.successCount
                existingFailureCount = webhook.failureCount
                existingLastUsedAt = webhook.lastUsedAt
            }
        }
    }

    // Validation
    val nameError = name.isBlank()
    val urlError = url.isBlank() || !url.trimStart().startsWith("https://")
    val canSave = name.isNotBlank() && url.isNotBlank() && url.trimStart().startsWith("https://")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditing) "Edit Webhook" else "Tambah Webhook",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Kembali")
                    }
                },
                actions = {
                    if (isEditing) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, "Hapus", tint = Error)
                        }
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Name
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nama Webhook") },
                placeholder = { Text("contoh: Server Utama") },
                singleLine = true,
                isError = name.isNotEmpty() && nameError,
                modifier = Modifier.fillMaxWidth()
            )

            // URL
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text("URL Endpoint") },
                placeholder = { Text("https://example.com/api/webhook") },
                singleLine = true,
                isError = url.isNotEmpty() && urlError,
                supportingText = {
                    if (url.isNotEmpty() && urlError) {
                        Text("URL harus diawali http:// atau https://")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            // Auth Type
            Text(
                "Tipe Autentikasi",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium
            )

            val authOptions = listOf(
                "bearer" to "Bearer Token",
                "api_key" to "API Key",
                "basic" to "Basic Auth",
                "none" to "Tanpa Auth"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                authOptions.forEach { (value, label) ->
                    FilterChip(
                        selected = authType == value,
                        onClick = { authType = value },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Token
            if (authType != "none") {
                OutlinedTextField(
                    value = token,
                    onValueChange = { token = it },
                    label = {
                        Text(
                            when (authType) {
                                "bearer" -> "Bearer Token"
                                "api_key" -> "API Key"
                                "basic" -> "Username:Password"
                                else -> "Token"
                            }
                        )
                    },
                    placeholder = { Text("Token autentikasi") },
                    singleLine = true,
                    trailingIcon = {
                        Row {
                            IconButton(onClick = {
                                clipboardManager.setText(AnnotatedString(token))
                                Toast.makeText(context, "Token disalin!", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Default.Share, "Salin")
                            }
                            IconButton(onClick = {
                                token = TokenGenerator.generateHexToken()
                            }) {
                                Icon(Icons.Default.Refresh, "Generate")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                // Custom header name
                if (authType == "api_key") {
                    OutlinedTextField(
                        value = authHeaderName,
                        onValueChange = { authHeaderName = it },
                        label = { Text("Nama Header") },
                        placeholder = { Text("X-API-Key") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Enabled toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Status Webhook", fontWeight = FontWeight.Medium)
                    Text(
                        if (isEnabled) "Aktif - menerima notifikasi" else "Nonaktif",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = isEnabled, onCheckedChange = { isEnabled = it })
            }

            Divider()

            // Test Webhook
            OutlinedButton(
                onClick = {
                    if (canSave) {
                        scope.launch {
                            isTesting = true
                            testResult = null
                            val sender = WebhookSender()
                            val config = WebhookConfig(
                                id = webhookId ?: UUID.randomUUID().toString(),
                                name = name,
                                url = url,
                                token = token,
                                authType = authType,
                                authHeaderName = authHeaderName.ifBlank {
                                    when (authType) {
                                        "bearer" -> "Authorization"
                                        "api_key" -> "X-API-Key"
                                        else -> ""
                                    }
                                },
                                isEnabled = isEnabled
                            )
                            val payload = WebhookSender.WebhookPayload(
                                amount = 10000,
                                source = "PayHook Test",
                                packageName = "com.payhook.app",
                                notificationTitle = "Test Pembayaran",
                                notificationText = "Ini adalah test webhook dari PayHook"
                            )
                            val result = sender.send(config, payload)
                            testResult = if (result.success) {
                                "✅ Berhasil! Response: ${result.responseCode}\n${result.responseBody}"
                            } else {
                                "❌ Gagal: ${result.errorMessage}\n${result.responseBody}"
                            }
                            isTesting = false
                        }
                    }
                },
                enabled = canSave && !isTesting,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isTesting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Mengirim test...")
                } else {
                    Icon(Icons.Default.Send, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Test Webhook")
                }
            }

            if (testResult != null) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Text(
                        text = testResult!!,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Save Button
            Button(
                onClick = {
                    scope.launch {
                        isLoading = true
                        val webhook = WebhookConfig(
                            id = webhookId ?: UUID.randomUUID().toString(),
                            name = name.trim(),
                            url = url.trim(),
                            token = token,
                            authType = authType,
                            authHeaderName = authHeaderName.ifBlank {
                                when (authType) {
                                    "bearer" -> "Authorization"
                                    "api_key" -> "X-API-Key"
                                    else -> ""
                                }
                            },
                            isEnabled = isEnabled,
                            createdAt = if (isEditing) existingCreatedAt else System.currentTimeMillis(),
                            successCount = if (isEditing) existingSuccessCount else 0,
                            failureCount = if (isEditing) existingFailureCount else 0,
                            lastUsedAt = if (isEditing) existingLastUsedAt else null
                        )
                        db.webhookDao().insertWebhook(webhook)
                        isLoading = false
                        onNavigateBack()
                    }
                },
                enabled = canSave && !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Simpan", fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Delete confirmation dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Webhook") },
            text = { Text("Yakin ingin menghapus webhook \"$name\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            webhookId?.let { id ->
                                db.webhookDao().getWebhookById(id)?.let { webhook ->
                                    db.webhookDao().deleteWebhook(webhook)
                                }
                            }
                            showDeleteDialog = false
                            onNavigateBack()
                        }
                    }
                ) {
                    Text("Hapus", color = Error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}
