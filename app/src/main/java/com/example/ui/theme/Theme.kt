package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme =
  darkColorScheme(
    primary = NightPrimary,
    onPrimary = NightOnPrimary,
    primaryContainer = NightPrimaryContainer,
    onPrimaryContainer = NightOnPrimaryContainer,
    secondary = NightSecondary,
    onSecondary = NightOnSecondary,
    secondaryContainer = NightSecondaryContainer,
    onSecondaryContainer = NightOnSecondaryContainer,
    tertiary = NightTertiary,
    onTertiary = NightOnTertiary,
    tertiaryContainer = NightTertiaryContainer,
    onTertiaryContainer = NightOnTertiaryContainer,
    background = NightWaterBg,
    onBackground = NightInk,
    surface = NightSurface,
    onSurface = NightInk,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightMuted,
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightSurfaceVariant,
    surfaceContainerHigh = NightSurfaceHigh,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant,
    error = NightError,
    errorContainer = NightErrorContainer,
    onErrorContainer = NightOnErrorContainer,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = PoolDeepTeal,
    onPrimary = OnPoolDeepTeal,
    primaryContainer = AquaMist,
    onPrimaryContainer = OnAquaMist,
    secondary = LagoonCyan,
    onSecondary = OnLagoonCyan,
    secondaryContainer = FoamContainer,
    onSecondaryContainer = OnFoamContainer,
    tertiary = SunlitAmber,
    onTertiary = OnSunlitAmber,
    tertiaryContainer = WarmSand,
    onTertiaryContainer = OnWarmSand,
    background = AlabasterBackground,
    onBackground = SlateInk,
    surface = PureSurface,
    onSurface = SlateInk,
    surfaceVariant = SoftAquaSurface,
    onSurfaceVariant = SlateMuted,
    surfaceContainerLow = PureSurface,
    surfaceContainer = SoftAquaSurface,
    surfaceContainerHigh = SurfaceContainerHighLight,
    outline = SeafoamOutline,
    outlineVariant = SeafoamOutlineVariant,
    error = CoralAlert,
    errorContainer = CoralAlertContainer,
    onErrorContainer = OnCoralAlertContainer,
  )

val PoolShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun MiPiscinaTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = PoolShapes,
    content = content,
  )
}
