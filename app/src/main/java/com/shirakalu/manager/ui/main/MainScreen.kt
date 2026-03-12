package com.shirakalu.manager.ui.main

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import com.shirakalu.manager.ShirakaluApp
import com.shirakalu.manager.ui.common.FormDataViewModel
import com.shirakalu.manager.ui.common.OfflineBanner
import com.shirakalu.manager.ui.expense.ExpenseScreen
import com.shirakalu.manager.ui.income.IncomeScreen
import com.shirakalu.manager.ui.produce.ProduceScreen
import com.shirakalu.manager.ui.repair.RepairScreen
import com.shirakalu.manager.ui.settings.SettingsScreen
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter

private enum class Tab(val label: String, val icon: ImageVector) {
    EXPENSE( "Expense",  Icons.Default.Receipt),
    INCOME(  "Income",   Icons.Default.TrendingUp),
    PRODUCE( "Produce",  Icons.Default.Grass),
    REPAIR(  "Repair",   Icons.Default.Build),
    SETTINGS("Settings", Icons.Default.Settings),
}

@Composable
fun MainScreen(onLogout: () -> Unit) {
    val app = LocalContext.current.applicationContext as ShirakaluApp
    val formDataVm = remember { FormDataViewModel(app.lookupRepo) }
    var selectedTab by remember { mutableStateOf(Tab.EXPENSE) }

    val isOnline by app.connectivity.isOnline.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Show a brief "Back online" snackbar each time connectivity is restored
    LaunchedEffect(Unit) {
        app.connectivity.isOnline
            .drop(1)        // skip the initial value — only react to changes
            .filter { it }  // only when transitioning to online
            .collect { snackbarHostState.showSnackbar("Back online — syncing changes…") }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column { OfflineBanner(isOnline = isOnline) }
        },
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected  = selectedTab == tab,
                        onClick   = { selectedTab = tab },
                        icon      = { Icon(tab.icon, contentDescription = tab.label) },
                        label     = { Text(tab.label) },
                    )
                }
            }
        },
    ) { padding ->
        when (selectedTab) {
            Tab.EXPENSE  -> ExpenseScreen(formDataVm = formDataVm, padding = padding)
            Tab.INCOME   -> IncomeScreen(formDataVm = formDataVm, padding = padding)
            Tab.PRODUCE  -> ProduceScreen(formDataVm = formDataVm, padding = padding)
            Tab.REPAIR   -> RepairScreen(formDataVm = formDataVm, padding = padding)
            Tab.SETTINGS -> SettingsScreen(padding = padding, onLogout = onLogout)
        }
    }
}
