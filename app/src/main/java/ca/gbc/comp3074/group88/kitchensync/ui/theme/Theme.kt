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

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF9ECD),
    secondary = Color(0xFFC2A2BF),
    tertiary = Pink80,
    background = Color(0xFFFCF8FB),
    surface = Color.White,
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFFFF9ECD),
    onPrimary = Color.White,

    primaryContainer = Color(0xFFFFD9E9),
    onPrimaryContainer = Color.Black,

    secondary = Color.Gray,
    secondaryContainer = Color(0xFFFF9ECD),
    onSecondaryContainer = Color.Black,

    tertiary = Color(0xFFF6E5EE),

    surfaceVariant = Color(0xFFFFFFFF),
    onSurfaceVariant = Color.DarkGray,

    background = Color(0xFFFCF8FB),
    surface = Color.White,


    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun KitchenSyncTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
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