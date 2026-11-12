package com.pranoy.weddingcheck.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Cream = Color(0xFFF7F0E8)
val CardWhite = Color(0xFFFFFCFB)
val Ink = Color(0xFF2C2622)
val InkSoft = Color(0xFF5C554E)
val Muted = Color(0xFF9A9188)
val Red = Color(0xFFC93A40)
val Orange = Color(0xFFE8842A)
val Pink = Color(0xFFFDECEA)
val Warning = Color(0xFFA56B68)
val Line = Color(0xFFF0E8E0)
val ChipBorder = Color(0xFFE4DDD4)

private val Colors = lightColorScheme(
    primary = Red,
    onPrimary = Color.White,
    background = Cream,
    surface = CardWhite,
    onBackground = Ink,
    onSurface = Ink,
)

@Composable
fun WeddingCheckTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Colors,
        content = content,
    )
}
