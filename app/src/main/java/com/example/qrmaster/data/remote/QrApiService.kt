package com.example.qrmaster.data.remote

import com.example.qrmaster.data.local.QrCodeEntity
import com.example.qrmaster.data.local.UserEntity
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

data class UpdateUserRequest(
    val username: String,
    val email: String,
    val isBiometricEnabled: Boolean
)

data class CreateQrRequest(
    val userId: Long,
    val content: String,
    val actionType: String,
    val category: String,
    val isProtected: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

interface QrApiService {
    @POST("api/users/default")
    suspend fun ensureDefaultUser(): UserEntity

    @PUT("api/users/{id}")
    suspend fun updateUser(
        @Path("id") userId: Long,
        @Body request: UpdateUserRequest
    ): UserEntity

    @GET("api/users/{userId}/qrcodes")
    suspend fun getHistory(@Path("userId") userId: Long): List<QrCodeEntity>

    @POST("api/qrcodes")
    suspend fun createQr(@Body request: CreateQrRequest): QrCodeEntity

    @PATCH("api/qrcodes/{id}/favorite")
    suspend fun toggleFavorite(@Path("id") qrId: Long): QrCodeEntity

    @DELETE("api/qrcodes/{id}")
    suspend fun deleteQr(@Path("id") qrId: Long): Response<Unit>

    @DELETE("api/users/{userId}/qrcodes")
    suspend fun clearHistory(@Path("userId") userId: Long): Response<Unit>
}

object ApiClient {
    private const val BASE_URL = "http://127.0.0.1:8080/"

    val api: QrApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(QrApiService::class.java)
    }
}