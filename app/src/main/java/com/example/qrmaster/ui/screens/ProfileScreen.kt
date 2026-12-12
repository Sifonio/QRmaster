package com.example.qrmaster.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.qrmaster.data.local.UserEntity
import com.example.qrmaster.util.BiometricHelper

@Composable
fun ProfileScreen(
    user: UserEntity?,
    totalCodesCount: Int,
    onSaveProfile: (username: String, email: String, biometricEnabled: Boolean) -> Unit
) {
    val context = LocalContext.current
    var username by remember(user) { mutableStateOf(user?.username ?: "") }
    var email by remember(user) { mutableStateOf(user?.email ?: "") }
    var biometricEnabled by remember(user) { mutableStateOf(user?.isBiometricEnabled ?: false) }
    val biometricSupported = remember { BiometricHelper.isAvailable(context) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Профіль та захист", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Ім'я користувача") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Блокування додатку")
                Text(
                    text = if (biometricSupported) "Запит біометрії або PIN при вході"
                    else "Налаштуйте блокування екрана в системі",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Switch(
                checked = biometricEnabled,
                enabled = biometricSupported,
                onCheckedChange = { biometricEnabled = it }
            )
        }

        Spacer(Modifier.height(16.dp))
        Text("Збережено QR-кодів у базі даних: $totalCodesCount")

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = {
                onSaveProfile(username, email, biometricEnabled)
                Toast.makeText(context, "Налаштування збережено", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Зберегти профіль")
        }
    }
}