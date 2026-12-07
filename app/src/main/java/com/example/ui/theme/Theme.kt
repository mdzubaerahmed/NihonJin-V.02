package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class NihonJinExtendedColors(
    val glassSurface: Color,
    val tileTop: Color,
    val tileMid: Color,
    val tileBottom: Color,
    val tileShadow: Color,
    val tileBorder: Color,
    val mutedText: Color,
    val sakuraAccent: Color,
    val sakuraSoft: Color,
    val correct: Color,
    val correctContainer: Color,
    val wrong: Color,
    val wrongContainer: Color,
    val isDark: Boolean
)

val LocalNihonJinColors = staticCompositionLocalOf {
    NihonJinExtendedColors(
        glassSurface = SumiCardDark,
        tileTop = Color(0xFF2C2C33),
        tileMid = Color(0xFF0B0B0D),
        tileBottom = Color(0xFF1C1C21),
        tileShadow = Color(0xFF050506),
        tileBorder = Color(0xFF3A3A42),
        mutedText = AshMuted,
        sakuraAccent = SakuraPetal,
        sakuraSoft = SakuraLight,
        correct = CorrectGreen,
        correctContainer = CorrectGreenDark,
        wrong = WrongRed,
        wrongContainer = WrongRedDark,
        isDark = true
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = Alabaster,
    onPrimary = InkBlack,
    primaryContainer = Color(0xFF2B2B33),
    onPrimaryContainer = Alabaster,
    secondary = SakuraPetal,
    onSecondary = InkBlack,
    secondaryContainer = Color(0xFF3D222D),
    onSecondaryContainer = SakuraLight,
    tertiary = SakuraLight,
    onTertiary = InkBlack,
    background = SumiBlack,
    onBackground = Alabaster,
    surface = SumiCharcoal,
    onSurface = Alabaster,
    surfaceVariant = Color(0xFF22222A),
    onSurfaceVariant = AshMuted,
    outline = SumiBorderDark,
    error = WrongRed,
    onError = WashiWhite
)

private val LightColorScheme = lightColorScheme(
    primary = InkBlack,
    onPrimary = WashiWhite,
    primaryContainer = Color(0xFFE5E5EC),
    onPrimaryContainer = InkBlack,
    secondary = SakuraDeep,
    onSecondary = WashiWhite,
    secondaryContainer = Color(0xFFFFE4EC),
    onSecondaryContainer = Color(0xFF4A1025),
    tertiary = SakuraPetal,
    onTertiary = InkBlack,
    background = WashiWhite,
    onBackground = InkBlack,
    surface = WashiMist,
    onSurface = InkBlack,
    surfaceVariant = Color(0xFFE6E6ED),
    onSurfaceVariant = SlateMuted,
    outline = WashiBorderLight,
    error = WrongRed,
    onError = WashiWhite
)

val NihonJinShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NihonJinTheme(
    darkTheme: Boolean = true,
    isBangla: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) {
        NihonJinExtendedColors(
            glassSurface = SumiCardDark,
            tileTop = Color(0xFF2C2C33),
            tileMid = Color(0xFF0B0B0D),
            tileBottom = Color(0xFF1C1C21),
            tileShadow = Color(0xFF050506),
            tileBorder = Color(0xFF3A3A42),
            mutedText = AshMuted,
            sakuraAccent = SakuraPetal,
            sakuraSoft = SakuraLight,
            correct = CorrectGreen,
            correctContainer = CorrectGreenDark,
            wrong = WrongRed,
            wrongContainer = WrongRedDark,
            isDark = true
        )
    } else {
        NihonJinExtendedColors(
            glassSurface = WashiCardLight,
            tileTop = Color(0xFFFFFFFF),
            tileMid = Color(0xFFDCDCE2),
            tileBottom = Color(0xFFF6F6F9),
            tileShadow = Color(0xFFB5B5BE),
            tileBorder = Color(0xFFC7C7CF),
            mutedText = SlateMuted,
            sakuraAccent = SakuraDeep,
            sakuraSoft = SakuraLight,
            correct = CorrectGreen,
            correctContainer = CorrectGreenDark,
            wrong = WrongRed,
            wrongContainer = WrongRedDark,
            isDark = false
        )
    }

    CompositionLocalProvider(LocalNihonJinColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = nihonJinTypography(isBangla),
            shapes = NihonJinShapes,
            content = content
        )
    }
}
