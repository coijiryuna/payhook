package com.payhook.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.payhook.app.PayHookApp
import com.payhook.app.data.model.WebhookConfig
import com.payhook.app.ui.components.EmptyState
import com.payhook.app.ui.components.WebhookListItem
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebhookListScreen(
    onNavigateBack: () -> Unit,
    onAddWebhook: () -> Unit,
    onEditWebhook: (String) -> Unit
) {
    val db = PayHookApp.instance.database
    val scope = rememberCoroutineScope()
    val webhooks by db.webhookDao().getAllWebhooks().collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Webhook", fontWeight = FontWeight.Bold) },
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
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddWebhook,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, "Tambah Webhook")
            }
        }
    ) { paddingValues ->
        if (webhooks.isEmpty()) {
            EmptyState(
                icon = Icons.Default.Send,
                title = "Belum Ada Webhook",
                description = "Tambahkan webhook pertama Anda untuk mulai menerima notifikasi pembayaran secara otomatis.",
                modifier = Modifier.padding(paddingValues),
                action = {
                    Button(onClick = onAddWebhook) {
                        Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Tambah Webhook")
                    }
                }
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { Spacer(modifier = Modifier.height(8.dp)) }

                items(webhooks) { webhook ->
                    WebhookListItem(
                        name = webhook.name,
                        url = webhook.url,
                        isEnabled = webhook.isEnabled,
                        successCount = webhook.successCount,
                        failureCount = webhook.failureCount,
                        onToggle = { enabled ->
                            scope.launch {
                                db.webhookDao().updateWebhook(webhook.copy(isEnabled = enabled))
                            }
                        },
                        onClick = { onEditWebhook(webhook.id) }
                    )
                }

                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }
}
