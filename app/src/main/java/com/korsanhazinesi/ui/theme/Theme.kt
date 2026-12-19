package com.korsanhazinesi.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = WarmGoldDark,
    onPrimary = OnWarmGoldDark,
    primaryContainer = DeepGoldContainer,
    onPrimaryContainer = OnDeepGoldContainer,
    secondary = OceanSkyDark,
    onSecondary = OnOceanSkyDark,
    secondaryContainer = DeepNavyContainer,
    onSecondaryContainer = OnDeepNavyContainer,
    tertiary = EmeraldDark,
    onTertiary = OnEmeraldDark,
    tertiaryContainer = DeepEmeraldContainer,
    onTertiaryContainer = OnDeepEmeraldContainer,
    background = DeepSeaBackground,
    onBackground = OnDeepSea,
    surface = DeepSeaSurface,
    onSurface = OnDeepSea,
    surfaceVariant = DeepSeaSurfaceVariant,
    onSurfaceVariant = OnDeepSeaSurfaceVariant,
    outline = DeepSeaOutline,
    outlineVariant = DeepSeaOutlineVariant
)

private val LightColorScheme = lightColorScheme(
    primary = OceanNavy,
    onPrimary = OnOceanNavy,
    primaryContainer = OceanMist,
    onPrimaryContainer = OnOceanMist,
    secondary = AntiqueGold,
    onSecondary = OnAntiqueGold,
    secondaryContainer = SoftGoldContainer,
    onSecondaryContainer = OnSoftGoldContainer,
    tertiary = TreasureEmerald,
    onTertiary = OnTreasureEmerald,
    tertiaryContainer = SoftEmeraldContainer,
    onTertiaryContainer = OnSoftEmeraldContainer,
    background = ParchmentBackground,
    onBackground = OnParchment,
    surface = ParchmentSurface,
    onSurface = OnParchment,
    surfaceVariant = ParchmentSurfaceVariant,
    onSurfaceVariant = OnParchmentSurfaceVariant,
    outline = ParchmentOutline,
    outlineVariant = ParchmentOutlineVariant
)

@Composable
fun KorsanHazinesiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}