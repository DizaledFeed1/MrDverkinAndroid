package com.example.mrdverkin.ui.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)


val BrownPrimary = Color(0xFF4E3629)
val BrownPrimaryDark = Color(0xFF3A281E)

val BackgroundLight = Color(0xFFE0E5EC)
val BackgroundDark = Color(0xFF1E1E1E)
val HeaderColor = Color(0xFF8B6649)

private val LightColorScheme = lightColorScheme(
    primary = BrownPrimary,
    background = BackgroundLight,
    surface = Color.White,
    onPrimary = Color.White,
    onBackground = HeaderColor
)

@Immutable
data class CustomColorScheme(
    val header: Color,
    // можно добавить другие кастомные цвета:
    // val cardBackground: Color,
    // val buttonSecondary: Color,
)

val LightCustomColors = CustomColorScheme(
    header = Color(0xFF8B6649)
)

val DarkCustomColors = CustomColorScheme(
    header = Color(0xFFD2B48C) // светло-коричневый для тёмной темы
)
