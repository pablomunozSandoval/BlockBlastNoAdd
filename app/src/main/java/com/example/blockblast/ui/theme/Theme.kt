package com.example.blockblast.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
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


val CinnamorollSkin = AppSkin(
    background = Color(0xFFF7FBFF),
    surface = Color(0xFFFFFFFF),
    trayBg = Color(0xFFDCEEFF),
    accent = Color(0xFF7CC4FA),
    accentWarm = Color(0xFFF4B886),
    boardBg = Color(0xFF243447),
    cellEmpty = Color(0xFF344A63),
    textPrimary = Color(0xFF2B3A4A),
    textMuted = Color(0xFF647D96)
)

val LocalAppSkin = staticCompositionLocalOf { CinnamorollSkin }
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF7CC4FA),
    secondary = Color(0xFFF4B886),
    tertiary = Color(0xFF9BC5E8),
    background = Color(0xFF121822),
    surface = Color(0xFF1B2432),
    onPrimary = Color(0xFF102436),
    onSecondary = Color(0xFF2E1D10),
    onBackground = Color(0xFFEAF3FC),
    onSurface = Color(0xFFEAF3FC)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF7CC4FA),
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

val ClassicSkin = AppSkin(
    background = Color(0xFFFAF7FF),
    surface = Color(0xFFFFFFFF),
    trayBg = Color(0xFFEBE4F7),
    accent = Color(0xFFFF6FA5),
    accentWarm = Color(0xFFB388EB),
    boardBg = Color(0xFF2A2438),
    cellEmpty = Color(0xFF3E3552),
    textPrimary = Color(0xFF2D2645),
    textMuted = Color(0xFF6B5F8A)
)
val SkinId.isDark: Boolean
    get() = this == SkinId.DARK

enum class SkinId(val label: String, val skin: AppSkin) {
    CINNAMOROLL("Cinnamoroll", CinnamorollSkin),
    CLASSIC("Clásica", ClassicSkin),
    DARK("Dark", DarkSkin)
}


@Composable
fun BlockBlastTheme(
    skinId: SkinId = SkinId.CINNAMOROLL,
    darkTheme: Boolean = skinId == SkinId.DARK || isSystemInDarkTheme(),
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