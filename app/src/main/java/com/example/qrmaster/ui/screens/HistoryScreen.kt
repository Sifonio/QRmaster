package com.example.qrmaster.ui.screens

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
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.example.qrmaster.data.local.QrCodeEntity
import com.example.qrmaster.util.BiometricHelper
import com.example.qrmaster.util.ShareUtils
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(
    items: List<QrCodeEntity>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onToggleFavorite: (QrCodeEntity) -> Unit,
    onDelete: (QrCodeEntity) -> Unit,
    onClearAll: () -> Unit
) {
    val context = LocalContext.current
    val unlockedIds = remember { mutableStateListOf<Long>() }
    val dateFormat = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Історія QR-кодів", style = MaterialTheme.typography.headlineSmall)
            if (items.isNotEmpty()) {
                TextButton(onClick = onClearAll) { Text("Очистити") }
            }
        }

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Пошук в історії...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Історія порожня")
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items, key = { it.id }) { qr ->
                    val isHidden = qr.isProtected && !unlockedIds.contains(qr.id)
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${qr.actionType} - ${qr.category}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = dateFormat.format(Date(qr.timestamp)),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }

                            Spacer(Modifier.height(6.dp))

                            if (isHidden) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Lock, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Захищений вміст")
                                    Spacer(Modifier.weight(1f))
                                    TextButton(onClick = {
                                        val activity = context as? FragmentActivity
                                        if (activity != null && BiometricHelper.isAvailable(context)) {
                                            BiometricHelper.authenticate(
                                                activity = activity,
                                                title = "Доступ до запису",
                                                onSuccess = { unlockedIds.add(qr.id) },
                                                onError = {}
                                            )
                                        } else {
                                            unlockedIds.add(qr.id)
                                        }
                                    }) { Text("Показати") }
                                }
                            } else {
                                Text(qr.content, style = MaterialTheme.typography.bodyMedium)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                IconButton(onClick = { onToggleFavorite(qr) }) {
                                    Icon(
                                        imageVector = if (qr.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                        contentDescription = "Обране"
                                    )
                                }
                                IconButton(
                                    enabled = !isHidden,
                                    onClick = { ShareUtils.shareText(context, qr.content) }
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = "Поділитися")
                                }
                                IconButton(onClick = { onDelete(qr) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Видалити")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}