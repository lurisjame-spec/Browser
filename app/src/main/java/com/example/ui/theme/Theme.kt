package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val VelaLightColorScheme = lightColorScheme(
    primary = VelaTealPrimary,
    onPrimary = VelaOnPrimary,
    primaryContainer = VelaPrimaryContainer,
    onPrimaryContainer = VelaOnPrimaryContainer,
    secondary = VelaCobaltSecondary,
    onSecondary = VelaOnSecondary,
    secondaryContainer = VelaSecondaryContainer,
    onSecondaryContainer = VelaOnSecondaryContainer,
    tertiary = VelaEmeraldTertiary,
    onTertiary = VelaOnTertiary,
    tertiaryContainer = VelaTertiaryContainer,
    onTertiaryContainer = VelaOnTertiaryContainer,
    background = VelaLightBg,
    onBackground = VelaLightOnBg,
    surface = VelaLightSurface,
    onSurface = VelaLightOnBg,
    surfaceVariant = VelaLightSurfaceVar,
    onSurfaceVariant = VelaLightOnSurfaceVar,
    outline = VelaLightOutline,
    error = VelaErrorRed,
    errorContainer = VelaErrorContainerLight
)

private val VelaDarkColorScheme = darkColorScheme(
    primary = VelaTealDark,
    onPrimary = VelaOnPrimaryDark,
    primaryContainer = VelaPrimaryContainerDark,
    onPrimaryContainer = VelaOnPrimaryContainerDark,
    secondary = VelaCobaltDark,
    onSecondary = VelaOnPrimaryDark,
    secondaryContainer = VelaSecondaryContainerDark,
    onSecondaryContainer = VelaOnSecondaryContainerDark,
    tertiary = VelaEmeraldDark,
    onTertiary = VelaOnPrimaryDark,
    tertiaryContainer = VelaTertiaryContainerDark,
    onTertiaryContainer = VelaOnTertiaryContainerDark,
    background = VelaDarkBg,
    onBackground = VelaDarkOnBg,
    surface = VelaDarkSurface,
    onSurface = VelaDarkOnBg,
    surfaceVariant = VelaDarkSurfaceVar,
    onSurfaceVariant = VelaDarkOnSurfaceVar,
    outline = VelaDarkOutline,
    error = VelaErrorRed,
    errorContainer = VelaErrorContainerDark
)

private val VelaIncognitoColorScheme = darkColorScheme(
    primary = IncognitoPrimary,
    onPrimary = IncognitoOnPrimary,
    primaryContainer = IncognitoPrimaryContainer,
    onPrimaryContainer = IncognitoOnPrimaryContainer,
    secondary = VelaTealDark,
    onSecondary = VelaOnPrimaryDark,
    secondaryContainer = IncognitoSurfaceVar,
    onSecondaryContainer = IncognitoOnBg,
    tertiary = VelaEmeraldDark,
    onTertiary = VelaOnPrimaryDark,
    tertiaryContainer = VelaTertiaryContainerDark,
    onTertiaryContainer = VelaOnTertiaryContainerDark,
    background = IncognitoBg,
    onBackground = IncognitoOnBg,
    surface = IncognitoSurface,
    onSurface = IncognitoOnBg,
    surfaceVariant = IncognitoSurfaceVar,
    onSurfaceVariant = IncognitoOnSurfaceVar,
    outline = IncognitoOutline,
    error = VelaErrorRed,
    errorContainer = VelaErrorContainerDark
)

val VelaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun VelaBrowserTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    incognitoMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        incognitoMode -> VelaIncognitoColorScheme
        darkTheme -> VelaDarkColorScheme
        else -> VelaLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VelaTypography,
        shapes = VelaShapes,
        content = content
    )
}
