package com.shirakalu.manager.data.store

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.shirakalu.manager.data.network.model.AuthUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth")

class AuthDataStore(private val context: Context) {

    private val gson = Gson()

    companion object {
        private val KEY_TOKEN = stringPreferencesKey("token")
        private val KEY_USER  = stringPreferencesKey("user")
    }

    val token: Flow<String?> = context.dataStore.data.map { it[KEY_TOKEN] }

    val user: Flow<AuthUser?> = context.dataStore.data.map { prefs ->
        prefs[KEY_USER]?.let { gson.fromJson(it, AuthUser::class.java) }
    }

    suspend fun save(token: String, user: AuthUser) {
        context.dataStore.edit { prefs ->
            prefs[KEY_TOKEN] = token
            prefs[KEY_USER]  = gson.toJson(user)
        }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
