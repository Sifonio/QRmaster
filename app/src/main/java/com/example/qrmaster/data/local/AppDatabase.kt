package com.example.qrmaster.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AppDatabase private constructor(context: Context) :
    SQLiteOpenHelper(context.applicationContext, "qr_master_db", null, 1) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL,
                email TEXT NOT NULL,
                is_biometric_enabled INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE qr_codes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                content TEXT NOT NULL,
                action_type TEXT NOT NULL,
                category TEXT NOT NULL,
                is_favorite INTEGER NOT NULL DEFAULT 0,
                is_protected INTEGER NOT NULL DEFAULT 0,
                timestamp INTEGER NOT NULL,
                FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS qr_codes")
        db.execSQL("DROP TABLE IF EXISTS users")
        onCreate(db)
    }

    fun getCurrentUser(): UserEntity? {
        readableDatabase.rawQuery("SELECT * FROM users LIMIT 1", null).use { c ->
            if (!c.moveToFirst()) return null
            return UserEntity(
                id = c.getLong(c.getColumnIndexOrThrow("id")),
                username = c.getString(c.getColumnIndexOrThrow("username")),
                email = c.getString(c.getColumnIndexOrThrow("email")),
                isBiometricEnabled = c.getInt(c.getColumnIndexOrThrow("is_biometric_enabled")) == 1,
                createdAt = c.getLong(c.getColumnIndexOrThrow("created_at"))
            )
        }
    }

    fun insertUser(user: UserEntity): Long {
        val values = ContentValues().apply {
            put("username", user.username)
            put("email", user.email)
            put("is_biometric_enabled", if (user.isBiometricEnabled) 1 else 0)
            put("created_at", user.createdAt)
        }
        return writableDatabase.insert("users", null, values)
    }

    fun updateUser(user: UserEntity) {
        val values = ContentValues().apply {
            put("username", user.username)
            put("email", user.email)
            put("is_biometric_enabled", if (user.isBiometricEnabled) 1 else 0)
        }
        writableDatabase.update("users", values, "id = ?", arrayOf(user.id.toString()))
    }

    fun getHistory(userId: Long): List<QrCodeEntity> {
        val result = mutableListOf<QrCodeEntity>()
        readableDatabase.rawQuery(
            "SELECT * FROM qr_codes WHERE user_id = ? ORDER BY timestamp DESC",
            arrayOf(userId.toString())
        ).use { c ->
            while (c.moveToNext()) {
                result.add(
                    QrCodeEntity(
                        id = c.getLong(c.getColumnIndexOrThrow("id")),
                        userId = c.getLong(c.getColumnIndexOrThrow("user_id")),
                        content = c.getString(c.getColumnIndexOrThrow("content")),
                        actionType = c.getString(c.getColumnIndexOrThrow("action_type")),
                        category = c.getString(c.getColumnIndexOrThrow("category")),
                        isFavorite = c.getInt(c.getColumnIndexOrThrow("is_favorite")) == 1,
                        isProtected = c.getInt(c.getColumnIndexOrThrow("is_protected")) == 1,
                        timestamp = c.getLong(c.getColumnIndexOrThrow("timestamp"))
                    )
                )
            }
        }
        return result
    }

    fun insertQr(qr: QrCodeEntity) {
        val values = ContentValues().apply {
            put("user_id", qr.userId)
            put("content", qr.content)
            put("action_type", qr.actionType)
            put("category", qr.category)
            put("is_favorite", if (qr.isFavorite) 1 else 0)
            put("is_protected", if (qr.isProtected) 1 else 0)
            put("timestamp", qr.timestamp)
        }
        writableDatabase.insert("qr_codes", null, values)
    }

    fun updateQr(qr: QrCodeEntity) {
        val values = ContentValues().apply {
            put("is_favorite", if (qr.isFavorite) 1 else 0)
            put("is_protected", if (qr.isProtected) 1 else 0)
        }
        writableDatabase.update("qr_codes", values, "id = ?", arrayOf(qr.id.toString()))
    }

    fun deleteQr(id: Long) {
        writableDatabase.delete("qr_codes", "id = ?", arrayOf(id.toString()))
    }

    fun clearAll(userId: Long) {
        writableDatabase.delete("qr_codes", "user_id = ?", arrayOf(userId.toString()))
    }

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                AppDatabase(context).also { INSTANCE = it }
            }
        }
    }
}