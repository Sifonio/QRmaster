package com.example.qrmaster.data.local

data class UserEntity(
    val id: Long = 0,
    val username: String,
    val email: String,
    val isBiometricEnabled: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

enum class QrActionType { SCANNED, GENERATED }

data class QrCodeEntity(
    val id: Long = 0,
    val userId: Long,
    val content: String,
    val actionType: String,
    val category: String,
    val isFavorite: Boolean = false,
    val isProtected: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)