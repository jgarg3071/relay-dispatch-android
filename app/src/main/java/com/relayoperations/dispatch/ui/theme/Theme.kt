package com.relayoperations.dispatch.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = RelayBlue,
    onPrimary = LightSurface,
    primaryContainer = ColorTokens.BlueWash,
    onPrimaryContainer = ColorTokens.DeepBlue,
    background = LightCanvas,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightSurfaceMuted,
    onSurfaceVariant = LightSlate,
    outline = LightOutline,
    outlineVariant = ColorTokens.LightDivider,
    error = StatusRed,
    onError = LightSurface,
    errorContainer = ColorTokens.RedWash,
    onErrorContainer = StatusRed,
)

private val DarkColors = darkColorScheme(
    primary = RelayBlueDark,
    onPrimary = ColorTokens.DeepBlue,
    primaryContainer = ColorTokens.DarkBlueWash,
    onPrimaryContainer = ColorTokens.PaleBlue,
    background = DarkCanvas,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceMuted,
    onSurfaceVariant = DarkSlate,
    outline = DarkOutline,
    outlineVariant = ColorTokens.DarkDivider,
    error = StatusRedDark,
    onError = ColorTokens.DarkRed,
    errorContainer = ColorTokens.DarkRedWash,
    onErrorContainer = ColorTokens.PaleRed,
)

private object ColorTokens {
    val BlueWash = androidx.compose.ui.graphics.Color(0xFFE8EDFF)
    val DeepBlue = androidx.compose.ui.graphics.Color(0xFF102469)
    val LightDivider = androidx.compose.ui.graphics.Color(0xFFE8ECF2)
    val RedWash = androidx.compose.ui.graphics.Color(0xFFFFE9EA)
    val DarkBlueWash = androidx.compose.ui.graphics.Color(0xFF24355F)
    val PaleBlue = androidx.compose.ui.graphics.Color(0xFFDCE5FF)
    val DarkDivider = androidx.compose.ui.graphics.Color(0xFF273246)
    val DarkRed = androidx.compose.ui.graphics.Color(0xFF5E0710)
    val DarkRedWash = androidx.compose.ui.graphics.Color(0xFF4B2027)
    val PaleRed = androidx.compose.ui.graphics.Color(0xFFFFDADB)
}

@Composable
fun RelayDispatchTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = RelayTypography,
        content = content,
    )
}
