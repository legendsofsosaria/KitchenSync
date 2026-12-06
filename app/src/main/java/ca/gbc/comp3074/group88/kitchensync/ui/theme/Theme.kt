
package ca.gbc.comp3074.group88.kitchensync.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// ---------- DARK THEME ----------
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFE1A1B4),
    onPrimary = Color(0xFF35202B),

    primaryContainer = Color(0xFF694352),
    onPrimaryContainer = Color(0xFFFFDFE8),

    secondary = Color(0xFFD7B5C0),
    onSecondary = Color(0xFF382630),

    secondaryContainer = Color(0xFF57404A),
    onSecondaryContainer = Color(0xFFF6DFE6),

    tertiary = Color(0xFFB5CDBB),
    onTertiary = Color(0xFF24382B),

    background = Color(0xFF211A20),
    onBackground = Color(0xFFF7EAF0),

    surface = Color(0xFF30252D),
    onSurface = Color(0xFFF7EAF0),

    surfaceVariant = Color(0xFF493943),
    onSurfaceVariant = Color(0xFFE3CCD6),

    outline = Color(0xFFAC929E)
)

// ---------- LIGHT THEME ----------
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFFE98EB2),
    onPrimary = Color.White,

    primaryContainer = Color(0xFFF8DFEA),
    onPrimaryContainer = Color(0xFF383238),

    secondary = Color(0xFF8E858D),
    onSecondary = Color.White,

    secondaryContainer = Color(0xFFF8E8EF),
    onSecondaryContainer = Color(0xFF383238),

    tertiary = Color(0xFFF8EDF2),
    onTertiary = Color(0xFF383238),

    surface = Color.White,
    onSurface = Color(0xFF383238),

    background = Color(0xFFFDF8FA),
    onBackground = Color(0xFF383238),

    surfaceVariant = Color(0xFFFAF2F5),
    onSurfaceVariant = Color(0xFF716A70),

    outline = Color(0xFFE2DDE1)
)

@Composable
fun KitchenSyncTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) {
                dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
