package com.shirakalu.manager.ui.main

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import com.shirakalu.manager.ShirakaluApp
import com.shirakalu.manager.ui.common.FormDataViewModel
import com.shirakalu.manager.ui.expense.ExpenseScreen
import com.shirakalu.manager.ui.income.IncomeScreen
import com.shirakalu.manager.ui.produce.ProduceScreen
import com.shirakalu.manager.ui.repair.RepairScreen
import com.shirakalu.manager.ui.settings.SettingsScreen

private enum class Tab(val label: String, val icon: ImageVector) {
    EXPENSE("Expense",  Icons.Default.Receipt),
    INCOME( "Income",   Icons.Default.TrendingUp),
    PRODUCE("Produce",  Icons.Default.Grass),
    REPAIR( "Repair",   Icons.Default.Build),
    SETTINGS("Settings", Icons.Default.Settings),
}

@Composable
fun MainScreen(onLogout: () -> Unit) {
    val app = LocalContext.current.applicationContext as ShirakaluApp
    val formDataVm = remember { FormDataViewModel(app.api) }
    var selectedTab by remember { mutableStateOf(Tab.EXPENSE) }

    Scaffold(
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
