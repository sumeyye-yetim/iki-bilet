package com.sumeyyeyetim.ikibilet.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Material 3'ün renk rolleri: her ekran renkleri buradan okur
private val IkiBiletColors = lightColorScheme(
    primary = Cherry,
    onPrimary = Color.White,
    secondary = SeaFoam,
    onSecondary = SeaFoamInk,
    tertiary = Almond,
    onTertiary = AlmondInk,
    background = Cream,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    onSurfaceVariant = InkMuted,
    outline = Line
)

@Composable
fun IkiBiletTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = IkiBiletColors,
        typography = Typography,
        content = content
    )
}