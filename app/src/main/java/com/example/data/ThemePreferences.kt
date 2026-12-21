package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studyDataStore by preferencesDataStore(name = "mudarak_prefs")

class ThemePreferences(private val context: Context) {
    private val darkModeKey = booleanPreferencesKey("is_dark_mode")

    val isDarkMode: Flow<Boolean?> = context.studyDataStore.data.map { prefs ->
        prefs[darkModeKey]
    }

    suspend fun setDarkMode(dark: Boolean) {
        context.studyDataStore.edit { prefs ->
            prefs[darkModeKey] = dark
        }
    }
}
