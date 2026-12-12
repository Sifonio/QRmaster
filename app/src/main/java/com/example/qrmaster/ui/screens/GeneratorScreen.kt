package com.example.qrmaster.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.qrmaster.util.QrGenerator
import com.example.qrmaster.util.ShareUtils

@Composable
fun GeneratorScreen(onQrGenerated: (content: String, isProtected: Boolean) -> Unit) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    var isProtected by remember { mutableStateOf(false) }
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var lastSaved by remember { mutableStateOf<Pair<String, Boolean>?>(null) }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Генератор QR-кодів", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            label = { Text("Введіть текст, URL або Wi-Fi дані") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Позначити як захищений в історії")
            Switch(checked = isProtected, onCheckedChange = { isProtected = it })
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                val text = inputText.trim()
                val bmp = QrGenerator.generate(text)
                if (bmp != null) {
                    qrBitmap = bmp
                    val currentKey = text to isProtected
                    if (lastSaved != currentKey) {
                        lastSaved = currentKey
                        onQrGenerated(text, isProtected)
                    }
                }
            },
            enabled = inputText.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Створити QR-код")
        }

        qrBitmap?.let { bitmap ->
            Spacer(Modifier.height(24.dp))
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Згенерований QR-код",
                modifier = Modifier.size(240.dp)
            )
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = { ShareUtils.shareQrBitmap(context, bitmap, inputText) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Поділитися зображенням QR-коду")
            }
        }
    }
}