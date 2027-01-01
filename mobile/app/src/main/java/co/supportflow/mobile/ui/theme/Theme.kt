package co.supportflow.mobile.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SupportFlowColors = lightColorScheme(
    primary = Brand,
    onPrimary = Color.White,
    primaryContainer = BrandLight,
    onPrimaryContainer = BrandDark,
    background = PageBackground,
    onBackground = TextPrimary,
    surface = Color.White,
    onSurface = TextPrimary,
    onSurfaceVariant = TextMuted,
    outline = FieldBorder,
    error = ErrorRed,
)

/** Usa siempre el tema claro, igual que la aplicación web. */
@Composable
fun SupportFlowTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SupportFlowColors,
        typography = Typography,
        content = content,
    )
}