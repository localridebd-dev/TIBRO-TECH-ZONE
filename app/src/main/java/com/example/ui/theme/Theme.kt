package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val TibroDarkColorScheme = darkColorScheme(
    primary = NeonGreen,
    onPrimary = ForestVoid,
    primaryContainer = ForestSurfaceElevated,
    onPrimaryContainer = NeonGreen,
    secondary = EmeraldAccent,
    onSecondary = ForestVoid,
    secondaryContainer = ForestMuted,
    onSecondaryContainer = SoftWhite,
    tertiary = PureWhite,
    onTertiary = PureBlack,
    background = ForestDeep,
    onBackground = PureWhite,
    surface = ForestSurface,
    onSurface = PureWhite,
    surfaceVariant = ForestSurfaceElevated,
    onSurfaceVariant = MutedSage,
    outline = ForestCardBorder,
    outlineVariant = ForestMuted,
    error = CoralAlert,
    onError = PureWhite
)

val TibroShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TibroTechZoneTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = TibroDarkColorScheme,
        typography = TibroTypography,
        shapes = TibroShapes,
        content = content
    )
}
