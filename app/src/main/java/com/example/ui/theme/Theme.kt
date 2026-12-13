package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.models.AppColorPalette
import com.example.data.models.FontScaleOption
import com.example.data.models.ThemeMode

val LocalFontScale = staticCompositionLocalOf { 1.0f }

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun TasbihAdhkarTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    colorPalette: AppColorPalette = AppColorPalette.EMERALD,
    fontScaleOption: FontScaleOption = FontScaleOption.MEDIUM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (isDark) {
        val (primary, primaryContainer, bg, surf, surfVar) = when (colorPalette) {
            AppColorPalette.EMERALD -> listOf(
                EmeraldLightAccent, EmeraldContainerDark, NightBackground, NightSurface, NightSurfaceVariant
            )
            AppColorPalette.ROYAL_SAPPHIRE -> listOf(
                SapphireLightAccent, SapphireContainerDark, Color(0xFF081421), Color(0xFF0F2135), Color(0xFF172D47)
            )
            AppColorPalette.MADINAH_TEAL -> listOf(
                TealLightAccent, TealContainerDark, Color(0xFF061A1A), Color(0xFF0C2828), Color(0xFF133838)
            )
            AppColorPalette.DESERT_BRONZE -> listOf(
                BronzeLightAccent, BronzeContainerDark, Color(0xFF19110C), Color(0xFF261A13), Color(0xFF34241B)
            )
        }
        darkColorScheme(
            primary = primary,
            onPrimary = Color(0xFF062119),
            primaryContainer = primaryContainer,
            onPrimaryContainer = InkLight,
            secondary = SoftGold,
            onSecondary = Color(0xFF2B1F04),
            secondaryContainer = GoldContainerDark,
            onSecondaryContainer = SoftGold,
            tertiary = SoftGold,
            background = bg,
            onBackground = InkLight,
            surface = surf,
            onSurface = InkLight,
            surfaceVariant = surfVar,
            onSurfaceVariant = InkLightMuted,
            outline = Color(0xFF2E4D42),
            error = ErrorRedDark
        )
    } else {
        val (primary, primaryContainer) = when (colorPalette) {
            AppColorPalette.EMERALD -> RichEmerald to EmeraldContainerLight
            AppColorPalette.ROYAL_SAPPHIRE -> SapphirePrimary to SapphireContainerLight
            AppColorPalette.MADINAH_TEAL -> TealPrimary to TealContainerLight
            AppColorPalette.DESERT_BRONZE -> BronzePrimary to BronzeContainerLight
        }
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = primaryContainer,
            onPrimaryContainer = InkDark,
            secondary = LuxuryGold,
            onSecondary = Color.White,
            secondaryContainer = GoldContainerLight,
            onSecondaryContainer = Color(0xFF473306),
            tertiary = LuxuryGold,
            background = IvoryBackground,
            onBackground = InkDark,
            surface = IvorySurface,
            onSurface = InkDark,
            surfaceVariant = WarmSandSurface,
            onSurfaceVariant = InkMuted,
            outline = Color(0xFFD8D0C1),
            error = ErrorRedLight
        )
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalFontScale provides fontScaleOption.scale
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildAppTypography(fontScaleOption.scale),
            shapes = AppShapes,
            content = content
        )
    }
}
