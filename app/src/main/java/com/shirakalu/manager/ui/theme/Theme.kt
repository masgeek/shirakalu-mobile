package com.shirakalu.manager.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.shirakalu.manager.data.store.ThemePreference

private val LightColors = lightColorScheme(
    primary                = FarmGreen,
    onPrimary              = CardLight,
    primaryContainer       = FarmGreenLight,
    onPrimaryContainer     = FarmGreenDeep,
    background             = SurfaceLight,
    onBackground           = OnSurfaceLight,
    surface                = CardLight,
    onSurface              = OnSurfaceLight,
    surfaceVariant         = SurfaceVariantLight,
    onSurfaceVariant       = OnSurfaceVarLight,
    outline                = OutlineLight,
    outlineVariant         = OutlineVarLight,
    error                  = ErrorRed,
    onError                = CardLight,
)

private val DarkColors = darkColorScheme(
    primary                = FarmGreenDark,
    onPrimary              = FarmGreenDeep,
    primaryContainer       = FarmGreenDeep,
    onPrimaryContainer     = FarmGreenDark,
    background             = SurfaceDark,
    onBackground           = OnSurfaceDark,
    surface                = CardDark,
    onSurface              = OnSurfaceDark,
    surfaceVariant         = SurfaceVariantDark,
    onSurfaceVariant       = OnSurfaceVarDark,
    outline                = OutlineDark,
    outlineVariant         = OutlineVarDark,
    error                  = ErrorRedDark,
    onError                = SurfaceDark,
)
@Composable
fun ShirakaluTheme(
    preference: ThemePreference = ThemePreference.SYSTEM,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (preference) {
        ThemePreference.DARK   -> true
        ThemePreference.LIGHT  -> false
        ThemePreference.SYSTEM -> systemDark
    }

    val colors = if (useDark) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colors,
        typography  = Typography(),
        content     = content,
    )
}
