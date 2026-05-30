package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val VaultColorScheme = darkColorScheme(
    primary = EmeraldGreen,
    onPrimary = PureBlack,
    primaryContainer = SurfaceGray,
    onPrimaryContainer = TextWhite,
    secondary = TextLightGray,
    onSecondary = PureBlack,
    background = PureBlack,
    onBackground = TextWhite,
    surface = SurfaceGray,
    onSurface = TextWhite,
    surfaceVariant = SurfaceGray,
    onSurfaceVariant = TextLightGray,
    outline = BorderGray,
    error = ErrorRed,
    onError = PureBlack
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force premium dark layout
    dynamicColor: Boolean = false, // Disable dynamic colors to keep Vault's cohesive brand identity
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = VaultColorScheme,
        typography = Typography,
        content = content
    )
}
