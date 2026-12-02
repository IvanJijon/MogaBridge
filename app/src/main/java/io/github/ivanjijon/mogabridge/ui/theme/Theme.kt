package io.github.ivanjijon.mogabridge.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val MogaDarkScheme = darkColorScheme(
    primary = MogaCyan,
    onPrimary = Color.Black,
    primaryContainer = MogaCyan.copy(alpha = 0.18f),
    onPrimaryContainer = MogaCyan,
    secondary = MogaCyanDim,
    onSecondary = Color.Black,
    tertiary = MogaOk,
    background = MogaBg,
    onBackground = MogaOnDark,
    surface = MogaSurface,
    onSurface = MogaOnDark,
    surfaceVariant = MogaSurfaceBright,
    onSurfaceVariant = MogaMuted,
    outline = MogaCyan.copy(alpha = 0.35f),
    outlineVariant = Color(0xFF2A3544),
)

@Suppress("FunctionName")
@Composable
fun MogaBridgeTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = MogaDarkScheme,
        typography = Typography,
        content = content
    )
}
