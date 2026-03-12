package com.shirakalu.manager

import android.app.Application
import com.shirakalu.manager.data.network.ApiClient
import com.shirakalu.manager.data.network.ApiService
import com.shirakalu.manager.data.store.AuthDataStore
import com.shirakalu.manager.data.store.ThemeDataStore

class ShirakaluApp : Application() {

    val authDataStore by lazy { AuthDataStore(this) }
    val themeDataStore by lazy { ThemeDataStore(this) }
    val api: ApiService by lazy { ApiClient.build(authDataStore) }
}
