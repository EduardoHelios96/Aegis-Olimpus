package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val EgidaDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = BgDeep,
    primaryContainer = BronzeDark,
    onPrimaryContainer = GoldBright,
    secondary = MpBlue,
    onSecondary = BgDeep,
    secondaryContainer = PanelCardElevated,
    onSecondaryContainer = TextCream,
    tertiary = TorchAmber,
    onTertiary = BgDeep,
    background = BgDark,
    onBackground = TextCream,
    surface = PanelBg,
    onSurface = TextCream,
    surfaceVariant = PanelCard,
    onSurfaceVariant = TextMuted,
    outline = GoldBorder,
    outlineVariant = GoldBorderDim,
    error = HpRed,
    onError = TextCream,
)

private val EgidaShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
)

@Composable
fun EgidaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EgidaDarkColorScheme,
        typography = EgidaTypography,
        shapes = EgidaShapes,
        content = content,
    )
}
