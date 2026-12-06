package ca.gbc.comp3074.group88.kitchensync.ui.theme

import android.R.id.bold
import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import ca.gbc.comp3074.group88.kitchensync.R

val KitchenSyncFont = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_italic, FontWeight.Normal, FontStyle.Italic)
)

private val DefaultTypography = Typography()

val Typography = Typography(
    headlineMedium = DefaultTypography.headlineMedium.copy(
        fontFamily = KitchenSyncFont,
        fontWeight = FontWeight.Bold
    ),
    titleLarge = DefaultTypography.titleLarge.copy(
        fontFamily = KitchenSyncFont,
        fontWeight = FontWeight.Bold
    ),
    titleMedium = DefaultTypography.titleMedium.copy(
        fontFamily = KitchenSyncFont,
        fontWeight = FontWeight.Bold
    ),
    bodyLarge = DefaultTypography.bodyLarge.copy(
        fontFamily = KitchenSyncFont
    ),
    bodyMedium = DefaultTypography.bodyMedium.copy(
        fontFamily = KitchenSyncFont
    ),
    bodySmall = DefaultTypography.bodySmall.copy(
        fontFamily = KitchenSyncFont
    ),
    labelLarge = DefaultTypography.labelLarge.copy(
        fontFamily = KitchenSyncFont
    ),
    labelMedium = DefaultTypography.labelMedium.copy(
        fontFamily = KitchenSyncFont
    ),
    labelSmall = DefaultTypography.labelSmall.copy(
        fontFamily = KitchenSyncFont
    )
)

/*Set of Material typography styles to start with
val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
    /* Other default text styles to override
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
    */
)

 */