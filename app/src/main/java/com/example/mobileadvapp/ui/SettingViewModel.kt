package com.example.mobileadvapp.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.mobileadvapp.data.local.SettingPreferences
import com.example.mobileadvapp.data.local.UserProfile
import kotlinx.coroutines.launch

class SettingViewModel(private val pref: SettingPreferences) : ViewModel() {

    fun getThemeSettings(): LiveData<Boolean> = pref.getThemeSetting().asLiveData()

    fun saveThemeSetting(isDarkModeActive: Boolean) {
        viewModelScope.launch { pref.saveThemeSetting(isDarkModeActive) }
    }

    fun getUserSession(): LiveData<Pair<String, String>> = pref.getUserSession().asLiveData()

    fun saveUserSession(token: String, name: String) {
        viewModelScope.launch { pref.saveUserSession(token, name) }
    }

    fun getUserProfile(): LiveData<UserProfile> = pref.getUserProfile().asLiveData()

    fun saveUserProfile(name: String, username: String, bio: String, email: String, imageUri: String) {
        viewModelScope.launch {
            pref.saveUserProfile(name, username, bio, email, imageUri)
        }
    }

    fun clearUserSession() {
        viewModelScope.launch { pref.clearUserSession() }
    }

    // Membaca URI foto profil
    fun getProfileImageUri(): LiveData<String> {
        return pref.getProfileImageUri().asLiveData()
    }

    // Menyimpan URI foto profil
    fun saveProfileImageUri(uri: String) {
        viewModelScope.launch {
            pref.saveProfileImageUri(uri)
        }
    }
}