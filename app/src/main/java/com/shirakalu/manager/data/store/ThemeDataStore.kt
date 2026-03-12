package com.shirakalu.manager.data.store

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences

private val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore(name = "theme")

enum class ThemePreference { LIGHT, DARK, SYSTEM }

class ThemeDataStore(private val context: Context) {

    companion object {
        private val KEY_THEME = stringPreferencesKey("theme_preference")
    }

    val preference: Flow<ThemePreference> = context.themeDataStore.data.map { prefs ->
        when (prefs[KEY_THEME]) {
            "LIGHT"  -> ThemePreference.LIGHT
            "DARK"   -> ThemePreference.DARK
            else     -> ThemePreference.SYSTEM
        }
    }

    suspend fun set(pref: ThemePreference) {
        context.themeDataStore.edit { it[KEY_THEME] = pref.name }
    }
}
