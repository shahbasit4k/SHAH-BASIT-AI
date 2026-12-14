package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "shah_basit_prefs")

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val ACTIVE_UID = stringPreferencesKey("active_uid")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val OWNER_VERIFIED = booleanPreferencesKey("owner_verified")
    }

    val activeUid: Flow<String?> = context.dataStore.data.map { it[Keys.ACTIVE_UID] }
    val isDarkTheme: Flow<Boolean> = context.dataStore.data.map { it[Keys.DARK_THEME] ?: true }
    val isOwnerVerified: Flow<Boolean> = context.dataStore.data.map { it[Keys.OWNER_VERIFIED] ?: false }

    suspend fun setActiveUid(uid: String?) {
        context.dataStore.edit { prefs ->
            if (uid == null) {
                prefs.remove(Keys.ACTIVE_UID)
                prefs[Keys.OWNER_VERIFIED] = false
            } else {
                prefs[Keys.ACTIVE_UID] = uid
            }
        }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setOwnerVerified(verified: Boolean) {
        context.dataStore.edit { it[Keys.OWNER_VERIFIED] = verified }
    }
}
