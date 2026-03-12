package com.shirakalu.manager.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shirakalu.manager.BuildConfig
import com.shirakalu.manager.ShirakaluApp
import com.shirakalu.manager.data.store.ThemePreference
import com.shirakalu.manager.ui.theme.FarmGreen
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(padding: PaddingValues, onLogout: () -> Unit) {
    val app = LocalContext.current.applicationContext as ShirakaluApp
    val scope = rememberCoroutineScope()
    val user by app.authDataStore.user.collectAsState(initial = null)
    val theme by app.themeDataStore.preference.collectAsState(initial = ThemePreference.SYSTEM)
    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Sign Out") },
            text = { Text("Are you sure you want to sign out?") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    scope.launch { app.authDataStore.clear(); onLogout() }
                }) { Text("Sign Out", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") }
            },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState()),
    ) {
        HorizontalDivider()
        Text(
            "Settings", fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(20.dp),
        )
        HorizontalDivider()

        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {

            // ── User card ────────────────────────────────────────────────────
            user?.let { u ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier.size(52.dp),
                            shape = MaterialTheme.shapes.extraLarge,
                            color = FarmGreen,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    u.name.first().uppercaseChar().toString(),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(u.name, fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.bodyLarge)
                            Text("@${u.username}", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = MaterialTheme.shapes.extraSmall,
                                modifier = Modifier.padding(top = 4.dp),
                            ) {
                                Text(
                                    if (u.role == "admin") "Administrator" else "User",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                }
            }

            // ── Appearance ───────────────────────────────────────────────────
            Text("APPEARANCE", style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Theme", style = MaterialTheme.typography.bodyMedium)
                    Row {
                        ThemePreference.entries.forEach { pref ->
                            FilterChip(
                                selected = theme == pref,
                                onClick = { scope.launch { app.themeDataStore.set(pref) } },
                                label = {
                                    Text(pref.name.lowercase().replaceFirstChar { it.uppercase() },
                                        style = MaterialTheme.typography.labelSmall)
                                },
                                modifier = Modifier.padding(start = 4.dp),
                            )
                        }
                    }
                }
            }

            // ── App info ─────────────────────────────────────────────────────
            Text("APP INFO", style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    ListItem(headlineContent = { Text("Version") },
                        trailingContent = { Text("1.0.0") })
                    HorizontalDivider()
                    ListItem(headlineContent = { Text("Server") },
                        trailingContent = { Text(BuildConfig.API_BASE_URL,
                            style = MaterialTheme.typography.bodySmall) })
                }
            }

            // ── Sign out ─────────────────────────────────────────────────────
            Button(
                onClick = { showLogoutDialog = true },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor   = MaterialTheme.colorScheme.error,
                ),
            ) {
                Text("Sign Out", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
