package com.mghyf.traveljournal.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mghyf.traveljournal.model.AppUser
import com.mghyf.traveljournal.model.SupabaseSession
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "travel_settings")

class UserPreferencesRepository(private val context: Context) {
    private val gridKey = booleanPreferencesKey("use_grid")
    private val nameKey = stringPreferencesKey("name")
    private val emailKey = stringPreferencesKey("email")
    private val photoKey = stringPreferencesKey("photo")
    private val accessTokenKey = stringPreferencesKey("supabase_access_token")
    private val refreshTokenKey = stringPreferencesKey("supabase_refresh_token")
    private val userIdKey = stringPreferencesKey("supabase_user_id")

    val useGrid: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[gridKey] ?: false
    }

    val user: Flow<AppUser?> = context.dataStore.data.map { preferences ->
        val email = preferences[emailKey]
        val name = preferences[nameKey]
        if (email.isNullOrBlank() || name.isNullOrBlank()) {
            null
        } else {
            AppUser(
                name = name,
                email = email,
                photoUrl = preferences[photoKey]
            )
        }
    }

    suspend fun setUseGrid(value: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[gridKey] = value
        }
    }

    suspend fun saveUser(user: AppUser) {
        context.dataStore.edit { preferences ->
            preferences[nameKey] = user.name
            preferences[emailKey] = user.email
            user.photoUrl?.let { preferences[photoKey] = it } ?: preferences.remove(photoKey)
        }
    }

    suspend fun saveSession(session: SupabaseSession) {
        context.dataStore.edit { preferences ->
            preferences[accessTokenKey] = session.accessToken
            preferences[refreshTokenKey] = session.refreshToken
            preferences[userIdKey] = session.userId
        }
    }

    suspend fun getSession(): SupabaseSession? {
        val preferences = context.dataStore.data.first()
        val accessToken = preferences[accessTokenKey] ?: return null
        val refreshToken = preferences[refreshTokenKey] ?: return null
        val userId = preferences[userIdKey] ?: return null
        return SupabaseSession(accessToken, refreshToken, userId)
    }

    suspend fun clearUser() {
        context.dataStore.edit { preferences ->
            preferences.remove(nameKey)
            preferences.remove(emailKey)
            preferences.remove(photoKey)
            preferences.remove(accessTokenKey)
            preferences.remove(refreshTokenKey)
            preferences.remove(userIdKey)
        }
    }
}
