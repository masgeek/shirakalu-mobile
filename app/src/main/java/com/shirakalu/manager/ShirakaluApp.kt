package com.shirakalu.manager

import android.app.Application
import com.google.gson.Gson
import com.shirakalu.manager.data.local.AppDatabase
import com.shirakalu.manager.data.network.ApiClient
import com.shirakalu.manager.data.network.ApiService
import com.shirakalu.manager.data.network.ConnectivityMonitor
import com.shirakalu.manager.data.repository.LookupRepository
import com.shirakalu.manager.data.repository.OperationRepository
import com.shirakalu.manager.data.store.AuthDataStore
import com.shirakalu.manager.data.store.ThemeDataStore
import com.shirakalu.manager.data.sync.SyncManager

class ShirakaluApp : Application() {

    val authDataStore by lazy { AuthDataStore(this) }
    val themeDataStore by lazy { ThemeDataStore(this) }
    val api: ApiService by lazy { ApiClient.build(authDataStore) }
    val connectivity by lazy { ConnectivityMonitor(this) }

    private val db by lazy { AppDatabase.getInstance(this) }
    private val gson by lazy { Gson() }

    val lookupRepo by lazy {
        LookupRepository(
            categoryDao    = db.expenseCategoryDao(),
            seasonDao      = db.seasonDao(),
            assetDao       = db.assetDao(),
            lookupValueDao = db.lookupValueDao(),
            api            = api,
            connectivity   = connectivity,
        )
    }

    val operationRepo by lazy {
        OperationRepository(
            pendingDao   = db.pendingOperationDao(),
            api          = api,
            gson         = gson,
            connectivity = connectivity,
        )
    }

    private val syncManager by lazy {
        SyncManager(
            operationRepo = operationRepo,
            lookupRepo    = lookupRepo,
            pendingDao    = db.pendingOperationDao(),
            connectivity  = connectivity,
        )
    }

    override fun onCreate() {
        super.onCreate()
        syncManager.start()
    }
}
