package com.shirakalu.manager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.rememberNavController
import com.shirakalu.manager.data.store.ThemePreference
import com.shirakalu.manager.navigation.AppNavigation
import com.shirakalu.manager.ui.theme.ShirakaluTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as ShirakaluApp

        setContent {
            val theme by app.themeDataStore.preference.collectAsState(initial = ThemePreference.SYSTEM)

            ShirakaluTheme(preference = theme) {
                val navController = rememberNavController()
                AppNavigation(
                    navController = navController,
                    authDataStore = app.authDataStore,
                )
            }
        }
    }
}
