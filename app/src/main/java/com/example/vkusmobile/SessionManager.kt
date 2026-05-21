package com.example.vkusmobile

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SessionManager(context: Context) {

    companion object {
        private const val PREFS_NAME = "vkus_session_secure"

        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_FULL_NAME = "full_name"
        private const val KEY_EMAIL = "email"
        private const val KEY_ROLES = "roles"
        private const val KEY_DEFAULT_BUFFET_ID = "default_buffet_id"
        private const val KEY_LAST_NOTIFIED_NOTIFICATION_ID = "last_notified_notification_id"

        private const val NO_BUFFET_ID = -1L
    }

    private val prefs: SharedPreferences

    init {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        prefs = EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun saveAuth(
        accessToken: String,
        fullName: String,
        email: String,
        roles: List<String>,
        defaultBuffetId: Long? = null
    ) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_FULL_NAME, fullName)
            .putString(KEY_EMAIL, email)
            .putString(KEY_ROLES, roles.joinToString(","))
            .putLong(KEY_DEFAULT_BUFFET_ID, defaultBuffetId ?: NO_BUFFET_ID)
            .apply()
    }

    fun getAccessToken(): String? =
        prefs.getString(KEY_ACCESS_TOKEN, null)

    fun getFullName(): String =
        prefs.getString(KEY_FULL_NAME, "") ?: ""

    fun getEmail(): String =
        prefs.getString(KEY_EMAIL, "") ?: ""

    fun getRoles(): List<String> =
        prefs.getString(KEY_ROLES, "")
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() }
            ?: emptyList()

    fun getDefaultBuffetId(): Long? {
        val value = prefs.getLong(KEY_DEFAULT_BUFFET_ID, NO_BUFFET_ID)
        return if (value == NO_BUFFET_ID) null else value
    }

    fun getLastNotifiedNotificationId(): Long =
        prefs.getLong(KEY_LAST_NOTIFIED_NOTIFICATION_ID, 0L)

    fun setLastNotifiedNotificationId(notificationId: Long) {
        prefs.edit()
            .putLong(KEY_LAST_NOTIFIED_NOTIFICATION_ID, notificationId)
            .apply()
    }

    fun isLoggedIn(): Boolean =
        !getAccessToken().isNullOrBlank()

    fun clear() {
        prefs.edit().clear().apply()
    }
}