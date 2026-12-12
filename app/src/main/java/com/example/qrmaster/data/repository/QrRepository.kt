package com.example.qrmaster.data.repository

import android.util.Log
import com.example.qrmaster.data.local.*
import com.example.qrmaster.data.remote.CreateQrRequest
import com.example.qrmaster.data.remote.QrApiService
import com.example.qrmaster.data.remote.UpdateUserRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext

class QrRepository(private val api: QrApiService) {

    private val userFlow = MutableStateFlow<UserEntity?>(null)
    private val historyFlow = MutableStateFlow<List<QrCodeEntity>>(emptyList())

    fun observeUser(): Flow<UserEntity?> = userFlow

    suspend fun ensureDefaultUser(): UserEntity = withContext(Dispatchers.IO) {
        try {
            val user = api.ensureDefaultUser()
            userFlow.value = user
            historyFlow.value = api.getHistory(user.id)
            user
        } catch (e: Exception) {
            Log.e("QrRepository", "Не вдалося підключитися до сервера MySQL", e)
            val fallback = UserEntity(
                id = 1L,
                username = "Користувач (офлайн)",
                email = "user@example.com",
                isBiometricEnabled = false
            )
            userFlow.value = fallback
            fallback
        }
    }

    suspend fun updateUser(user: UserEntity) = withContext(Dispatchers.IO) {
        try {
            val updated = api.updateUser(
                userId = user.id,
                request = UpdateUserRequest(
                    username = user.username,
                    email = user.email,
                    isBiometricEnabled = user.isBiometricEnabled
                )
            )
            userFlow.value = updated
        } catch (e: Exception) {
            Log.e("QrRepository", "Помилка оновлення профілю", e)
        }
    }

    fun observeHistory(userId: Long): Flow<List<QrCodeEntity>> = historyFlow

    suspend fun saveQrCode(
        userId: Long,
        content: String,
        type: QrActionType,
        isProtected: Boolean = false
    ) = withContext(Dispatchers.IO) {
        try {
            api.createQr(
                CreateQrRequest(
                    userId = userId,
                    content = content,
                    actionType = type.name,
                    category = detectCategory(content),
                    isProtected = isProtected
                )
            )
            historyFlow.value = api.getHistory(userId)
        } catch (e: Exception) {
            Log.e("QrRepository", "Помилка збереження QR-коду", e)
        }
    }

    suspend fun toggleFavorite(qr: QrCodeEntity) = withContext(Dispatchers.IO) {
        try {
            api.toggleFavorite(qr.id)
            historyFlow.value = api.getHistory(qr.userId)
        } catch (e: Exception) {
            Log.e("QrRepository", "Помилка оновлення обраного", e)
        }
    }

    suspend fun deleteQr(qr: QrCodeEntity) = withContext(Dispatchers.IO) {
        try {
            api.deleteQr(qr.id)
            historyFlow.value = api.getHistory(qr.userId)
        } catch (e: Exception) {
            Log.e("QrRepository", "Помилка видалення QR-коду", e)
        }
    }

    suspend fun clearHistory(userId: Long) = withContext(Dispatchers.IO) {
        try {
            api.clearHistory(userId)
            historyFlow.value = emptyList()
        } catch (e: Exception) {
            Log.e("QrRepository", "Помилка очищення історії", e)
        }
    }

    private fun detectCategory(content: String): String = when {
        content.startsWith("http://", ignoreCase = true) ||
                content.startsWith("https://", ignoreCase = true) -> "URL"
        content.startsWith("WIFI:", ignoreCase = true) -> "WIFI"
        content.startsWith("mailto:", ignoreCase = true) ||
                (content.contains("@") && !content.contains(" ")) -> "EMAIL"
        else -> "TEXT"
    }
}