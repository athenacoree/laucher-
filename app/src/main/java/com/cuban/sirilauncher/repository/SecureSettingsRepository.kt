package com.cuban.sirilauncher.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SecureSettingsRepository(context: Context) {
    private val sharedPreferences: SharedPreferences

    companion object {
        private const val PREFS_FILE = "secure_launcher_prefs"
        private const val KEY_API_KEY = "openrouter_api_key"

        // Removed hardcoded key from source code to ensure 100% repository security.
        // The user can enter their own key in Settings -> Cloud AI or via local.properties during development.
        private const val DEFAULT_API_KEY = ""
    }

    init {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        sharedPreferences = EncryptedSharedPreferences.create(
            context,
            PREFS_FILE,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun getApiKey(): String {
        val key = sharedPreferences.getString(KEY_API_KEY, null)
        if (key.isNullOrBlank()) {
            return DEFAULT_API_KEY
        }
        return key
    }

    fun saveApiKey(key: String) {
        sharedPreferences.edit()
            .putString(KEY_API_KEY, key)
            .apply()
    }

    fun clearApiKey() {
        sharedPreferences.edit()
            .remove(KEY_API_KEY)
            .apply()
    }
}
