package app.siagabencana.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Ocean,
    onPrimary = Color.White,
    primaryContainer = OceanBorder,
    onPrimaryContainer = OceanDeep,
    secondary = OceanDeep,
    onSecondary = Color.White,
    secondaryContainer = OceanMist,
    onSecondaryContainer = OceanDeep,
    tertiary = SafeGreen,
    onTertiary = Color.White,
    background = OceanBg,
    onBackground = Ink,
    surface = CardWhite,
    onSurface = Ink,
    surfaceVariant = OceanMist,
    onSurfaceVariant = MutedSlate,
    outline = OceanBorder,
    outlineVariant = OceanBorder,
    error = AlertRed,
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8AB4FF),
    onPrimary = Color(0xFF091A3C),
    primaryContainer = NightBorder,
    onPrimaryContainer = NightText,
    secondary = Color(0xFFB4C6FF),
    onSecondary = Color(0xFF0D1B36),
    secondaryContainer = NightCardHigh,
    onSecondaryContainer = NightText,
    tertiary = Color(0xFF4ADE80),
    onTertiary = Color(0xFF052E1B),
    background = NightBg,
    onBackground = NightText,
    surface = NightCard,
    onSurface = NightText,
    surfaceVariant = NightCardHigh,
    onSurfaceVariant = NightMuted,
    outline = NightBorder,
    outlineVariant = NightBorder,
    error = Color(0xFFF87171),
    onError = Color(0xFF2B0A0A),
)

data class ExtraColors(
    val success: Color,
    val successSoft: Color,
    val successDeep: Color,
    val warning: Color,
    val warningSoft: Color,
    val warningDeep: Color,
    val danger: Color,
    val dangerSoft: Color,
    val dangerDeep: Color,
    val infoSoft: Color,
    val clayHighlight: Color,
    val navBar: Color,
)

val LocalExtraColors = staticCompositionLocalOf {
    ExtraColors(
        success = SafeGreen,
        successSoft = SafeSoft,
        successDeep = SafeDeep,
        warning = WarnAmber,
        warningSoft = WarnSoft,
        warningDeep = WarnDeep,
        danger = AlertRed,
        dangerSoft = AlertSoft,
        dangerDeep = AlertDeep,
        infoSoft = OceanMist,
        clayHighlight = Color.White.copy(alpha = 0.5f),
        navBar = CardWhite,
    )
}

@Composable
fun SiagaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors
    val extras = if (darkTheme) {
        ExtraColors(
            success = Color(0xFF34D399),
            successSoft = Color(0xFF0C2E27),
            successDeep = Color(0xFF6EE7B7),
            warning = Color(0xFFFBBF24),
            warningSoft = Color(0xFF38290B),
            warningDeep = Color(0xFFFDE68A),
            danger = Color(0xFFF87171),
            dangerSoft = Color(0xFF3B1419),
            dangerDeep = Color(0xFFFCA5A5),
            infoSoft = Color(0xFF1B2C4F),
            clayHighlight = Color.White.copy(alpha = 0.07f),
            navBar = NightCard,
        )
    } else {
        ExtraColors(
            success = SafeGreen,
            successSoft = SafeSoft,
            successDeep = SafeDeep,
            warning = WarnAmber,
            warningSoft = WarnSoft,
            warningDeep = WarnDeep,
            danger = AlertRed,
            dangerSoft = AlertSoft,
            dangerDeep = AlertDeep,
            infoSoft = OceanMist,
            clayHighlight = Color.White.copy(alpha = 0.5f),
            navBar = CardWhite,
        )
    }
    CompositionLocalProvider(LocalExtraColors provides extras) {
        MaterialTheme(
            colorScheme = colors,
            typography = SiagaTypography,
            content = content,
        )
    }
}
