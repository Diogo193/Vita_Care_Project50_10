package pt.upca.vita_care_project5010.ui.theme

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

private val AppColors = lightColorScheme(
    primary = Teal, onPrimary = Color.White,
    primaryContainer = Mint, onPrimaryContainer = OnMint,
    secondary = Navy, onSecondary = Color.White,
    secondaryContainer = LightBlue, onSecondaryContainer = OnLightBlue,
    tertiary = Brown, onTertiary = Color.White,
    tertiaryContainer = Peach, onTertiaryContainer = OnPeach,
    error = Red, onError = Color.White,
    errorContainer = Pink, onErrorContainer = OnPink,
    background = Background, onBackground = TextDark,
    surface = Color.White, onSurface = TextDark,
    surfaceVariant = BarMint, onSurfaceVariant = TextGrey,
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color.White,
    surfaceContainer = BarMint, surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color.White
)

@Composable
fun Vita_Care_Project5010Theme(
    fontScale: Float? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val resolvedFontScale = fontScale ?: context
        .getSharedPreferences("vitacare_settings", Context.MODE_PRIVATE)
        .getFloat("fontScale", 1.0f)

    val currentDensity = LocalDensity.current
    val customDensity = Density(
        density = currentDensity.density,
        fontScale = currentDensity.fontScale * resolvedFontScale
    )

    CompositionLocalProvider(LocalDensity provides customDensity) {
        MaterialTheme(colorScheme = AppColors, typography = Typography, content = content)
    }
}
