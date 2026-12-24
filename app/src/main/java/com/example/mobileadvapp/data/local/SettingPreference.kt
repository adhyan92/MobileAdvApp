package com.example.mobileadvapp.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

data class UserProfile(
    val name: String,
    val username: String,
    val bio: String,
    val email: String,
    val imageUri: String
)

class SettingPreferences private constructor(private val dataStore: DataStore<Preferences>) {
    private val THEME_KEY = booleanPreferencesKey("theme_setting")
    private val USER_TOKEN_KEY = stringPreferencesKey("user_token")
    private val USER_NAME_KEY = stringPreferencesKey("user_name")
    private val USER_USERNAME_KEY = stringPreferencesKey("user_username")
    private val USER_BIO_KEY = stringPreferencesKey("user_bio")
    private val USER_EMAIL_KEY = stringPreferencesKey("user_email")
    private val PROFILE_IMAGE_URI_KEY = stringPreferencesKey("profile_image_uri")

    fun getThemeSetting(): Flow<Boolean> {
        return dataStore.data.map { preferences ->
            preferences[THEME_KEY] ?: false
        }
    }

    suspend fun saveThemeSetting(isDarkModeActive: Boolean) {
        dataStore.edit { preferences ->
            preferences[THEME_KEY] = isDarkModeActive
        }
    }

    fun getUserSession(): Flow<Pair<String, String>> {
        return dataStore.data.map { preferences ->
            val token = preferences[USER_TOKEN_KEY] ?: ""
            val name = preferences[USER_NAME_KEY] ?: ""
            Pair(token, name)
        }
    }

    suspend fun saveUserSession(token: String, name: String) {
        dataStore.edit { preferences ->
            preferences[USER_TOKEN_KEY] = token
            preferences[USER_NAME_KEY] = name
        }
    }

    fun getUserProfile(): Flow<UserProfile> {
        return dataStore.data.map { preferences ->
            val name = preferences[USER_NAME_KEY] ?: ""
            val username = preferences[USER_USERNAME_KEY] ?: ""
            val bio = preferences[USER_BIO_KEY] ?: ""
            val email = preferences[USER_EMAIL_KEY] ?: ""
            val imageUri = preferences[PROFILE_IMAGE_URI_KEY] ?: ""
            UserProfile(name, username, bio, email, imageUri)
        }
    }

    suspend fun saveUserProfile(name: String, username: String, bio: String, email: String, imageUri: String) {
        dataStore.edit { preferences ->
            preferences[USER_NAME_KEY] = name
            preferences[USER_USERNAME_KEY] = username.lowercase()
            preferences[USER_BIO_KEY] = bio
            preferences[USER_EMAIL_KEY] = email
            preferences[PROFILE_IMAGE_URI_KEY] = imageUri
        }
    }

    suspend fun clearUserSession() {
        dataStore.edit { preferences ->
            preferences.remove(USER_TOKEN_KEY)
            preferences.remove(USER_NAME_KEY)
            preferences.remove(USER_USERNAME_KEY)
            preferences.remove(USER_BIO_KEY)
            preferences.remove(USER_EMAIL_KEY)
            preferences.remove(PROFILE_IMAGE_URI_KEY)
        }
    }

    // Membaca URI foto profil (string kosong jika belum ada)
    fun getProfileImageUri(): Flow<String> {
        return dataStore.data.map { preferences ->
            preferences[PROFILE_IMAGE_URI_KEY] ?: ""
        }
    }

    // Menyimpan URI foto profil
    suspend fun saveProfileImageUri(uri: String) {
        dataStore.edit { preferences ->
            preferences[PROFILE_IMAGE_URI_KEY] = uri
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: SettingPreferences? = null

        fun getInstance(dataStore: DataStore<Preferences>): SettingPreferences {
            return INSTANCE ?: synchronized(this) {
                val instance = SettingPreferences(dataStore)
                INSTANCE = instance
                instance
            }
        }
    }
}