package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = PomegranatePrimaryLight,
    onPrimary = OnPomegranateLight,
    primaryContainer = PomegranateContainerLight,
    onPrimaryContainer = OnPomegranateContainerLight,
    secondary = ApricotSecondaryLight,
    onSecondary = OnApricotLight,
    secondaryContainer = ApricotContainerLight,
    onSecondaryContainer = OnApricotContainerLight,
    tertiary = SevanTealTertiaryLight,
    onTertiary = OnSevanTealLight,
    tertiaryContainer = SevanContainerLight,
    onTertiaryContainer = OnSevanContainerLight,
    background = TuffBackgroundLight,
    onBackground = OnTuffBackgroundLight,
    surface = TuffSurfaceLight,
    onSurface = OnTuffSurfaceLight,
    surfaceVariant = TuffSurfaceVariantLight,
    onSurfaceVariant = OnTuffSurfaceVariantLight,
    outline = TuffOutlineLight,
    outlineVariant = TuffOutlineVariantLight,
    error = ErrorCrimsonLight,
    errorContainer = ErrorContainerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = PomegranatePrimaryDark,
    onPrimary = OnPomegranateDark,
    primaryContainer = PomegranateContainerDark,
    onPrimaryContainer = OnPomegranateContainerDark,
    secondary = ApricotSecondaryDark,
    onSecondary = OnApricotDark,
    secondaryContainer = ApricotContainerDark,
    onSecondaryContainer = OnApricotContainerDark,
    tertiary = SevanTealTertiaryDark,
    onTertiary = OnSevanTealDark,
    tertiaryContainer = SevanContainerDark,
    onTertiaryContainer = OnSevanContainerDark,
    background = TuffBackgroundDark,
    onBackground = OnTuffBackgroundDark,
    surface = TuffSurfaceDark,
    onSurface = OnTuffSurfaceDark,
    surfaceVariant = TuffSurfaceVariantDark,
    onSurfaceVariant = OnTuffSurfaceVariantDark,
    outline = TuffOutlineDark,
    outlineVariant = TuffOutlineVariantDark
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ArmenianYarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
