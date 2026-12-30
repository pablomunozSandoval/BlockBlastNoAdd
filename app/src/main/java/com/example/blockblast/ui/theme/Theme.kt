package com.example.blockblast.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

@Immutable
data class AppSkin(
    val background: Color,
    val surface: Color,
    val trayBg: Color,
    val accent: Color,
    val accentWarm: Color,
    val boardBg: Color,
    val cellEmpty: Color,
    val textPrimary: Color,
    val textMuted: Color
)




val LocalAppSkin = staticCompositionLocalOf { CinnamonSkin }
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF44B1FF),
    secondary = Color(0xFFF6A96D),
    tertiary = Color(0xFF76ABE5),
    background = Color(0xFF121822),
    surface = Color(0xFF1B2432),
    onPrimary = Color(0xFF102436),
    onSecondary = Color(0xFF2E1D10),
    onBackground = Color(0xFFEAF3FC),
    onSurface = Color(0xFFEAF3FC)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF4BA8FF),
    onPrimary = Color(0xFF102436),
    secondary = Color(0xFFF4B886),
    onSecondary = Color(0xFF2E1D10),
    tertiary = Color(0xFFBEE3FF),
    background = Color(0xFFF7FBFF),
    onBackground = Color(0xFF2B3A4A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF2B3A4A)
)
val DarkSkin = AppSkin(
    background = Color(0xFF121822),
    surface = Color(0xFF1B2432),
    trayBg = Color(0xFF233044),
    accent = Color(0xFF7CC4FA),
    accentWarm = Color(0xFFF4B886),
    boardBg = Color(0xFF0E141D),
    cellEmpty = Color(0xFF29374B),
    textPrimary = Color(0xFFEAF3FC),
    textMuted = Color(0xFF93AAC2)
)

val BlockBlast = AppSkin(
    background = Color(0xFF1E90FF),   // Azul eléctrico intenso
    surface = Color(0xFFFFFFFF),      // Blanco puro (pestaña seleccionada)
    trayBg = Color(0xFF1565C0),       // Azul cobalto oscuro (barra y pestaña no seleccionada)
    accent = Color(0xFFFFFFFF),       // Blanco puro para iconos/marcador sobre background
    accentWarm = Color(0xFFFFC107),   // Dorado intenso estilo corona
    boardBg = Color(0xFF101D33),      // Azul medianoche para el tablero
    cellEmpty = Color(0xFF1B2F4F),    // Celdas vacías
    textPrimary = Color(0xFF0F1C2E),  // Azul tinta oscuro -> se lee perfecto sobre surface blanco
    textMuted = Color(0xFFE3F2FD)     // Blanco azulado muy claro -> resalta sobre trayBg azul oscuro
)
val CinnamonSkin = AppSkin(
    background = Color(0xFF6CCBFF),   // Celeste cielo principal
    surface = Color(0xFFFFFFFF),      // Blanco puro
    trayBg = Color(0xFFD6EAFF),       // Celeste suave para la barra
    accent = Color(0xFF1D63B8),       // Azul intenso para bordes e iconos
    accentWarm = Color(0xFFFFB7C5),   // Rosa mejillas
    boardBg = Color(0xFF5A9BD5),      // Tablero azul medio
    cellEmpty = Color(0xFF344A63),    // Celda vacía
    textPrimary = Color(0xFF0A1D37),  // Azul marino casi negro (máximo contraste)
    textMuted = Color(0xFF163A63)     // Azul marino oscuro (se lee nítido incluso sobre celeste)
)

val SkinId.isDark: Boolean
    get() = this == SkinId.DARK

enum class SkinId(val label: String, val skin: AppSkin) {
    CINNAMON("Cinnamonroll", CinnamonSkin),
    CLASSIC("Clásica", BlockBlast),
    DARK("Dark", DarkSkin)
}


@Composable
fun BlockBlastTheme(
    skinId: SkinId = SkinId.CINNAMON,
    darkTheme: Boolean = skinId == SkinId.DARK,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val skin = skinId.skin
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    CompositionLocalProvider(LocalAppSkin provides skin) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}