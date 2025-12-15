package com.example.pariwisataproject.viewmodel

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// ------------------ DataStore Extension ------------------

private val Context.themeDataStore by preferencesDataStore("theme_pref")
private val DARK_MODE_KEY = booleanPreferencesKey("dark_mode")

// ------------------ ViewModel ----------------------------

class SettingViewModel : ViewModel() {

    private lateinit var appContext: Context

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode

    /** Dipanggil sekali dari UI (SettingScreen) */
    fun init(context: Context) {
        if (::appContext.isInitialized) return

        appContext = context.applicationContext

        viewModelScope.launch {
            appContext.themeDataStore.data
                .map { prefs -> prefs[DARK_MODE_KEY] ?: false }
                .collect { isDark ->
                    _isDarkMode.value = isDark
                }
        }
    }

    fun toggleTheme() {
        if (!::appContext.isInitialized) return

        viewModelScope.launch {
            appContext.themeDataStore.edit { prefs ->
                prefs[DARK_MODE_KEY] = !_isDarkMode.value
            }
        }
    }

    fun logout(onLogout: () -> Unit) {
        viewModelScope.launch { onLogout() }
    }
}
