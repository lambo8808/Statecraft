package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class StatecraftExtendedColors(
    val parchment: Color = ArchivalParchment,
    val warmPaper: Color = WarmPaper,
    val paperShadow: Color = PaperShadow,
    val inkCharcoal: Color = InkCharcoal,
    val inkMuted: Color = InkMuted,
    val brassBright: Color = BrightBrass,
    val brassDark: Color = BurnishedGold,
    val goldWash: Color = GoldWash,
    val emerald: Color = TreasuryEmerald,
    val emeraldStamp: Color = EmeraldStamp,
    val amber: Color = AlertAmber,
    val hotlineRed: Color = HotlineRed,
    val hotlineRedDark: Color = HotlineRedDark,
    val mahoganyDark: Color = MahoganyDark,
    val mahoganyRich: Color = MahoganyRich,
    val leatherBlotter: Color = LeatherBlotter,
    val leatherEdge: Color = LeatherBlotterEdge,
    val incumbentBlue: Color = IncumbentBlue,
    val hairline: Color = HairlineNavy,
    val onNavyMuted: Color = OnNavyMuted
)

val LocalStatecraftColors = staticCompositionLocalOf { StatecraftExtendedColors() }

private val WarRoomColorScheme = darkColorScheme(
    primary = AntiqueGold,
    onPrimary = SovereignNavy,
    primaryContainer = BurnishedGold,
    onPrimaryContainer = ArchivalParchment,
    secondary = ArchivalParchment,
    onSecondary = InkCharcoal,
    secondaryContainer = SlateWarRoom,
    onSecondaryContainer = OnNavyPrimary,
    tertiary = DiplomaticBlue,
    onTertiary = SovereignNavy,
    tertiaryContainer = ElevatedDeskSlate,
    onTertiaryContainer = OnNavyPrimary,
    background = SovereignNavy,
    onBackground = OnNavyPrimary,
    surface = DeepCabinetNavy,
    onSurface = OnNavyPrimary,
    surfaceVariant = SlateWarRoom,
    onSurfaceVariant = OnNavySecondary,
    outline = HairlineNavy,
    outlineVariant = ElevatedDeskSlate,
    error = OppositionCrimson,
    onError = ArchivalParchment
)

private val StatecraftShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

object StatecraftThemeTokens {
    val extended: StatecraftExtendedColors
        @Composable get() = LocalStatecraftColors.current
}

@Composable
fun StatecraftTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalStatecraftColors provides StatecraftExtendedColors()) {
        MaterialTheme(
            colorScheme = WarRoomColorScheme,
            typography = StatecraftTypography,
            shapes = StatecraftShapes,
            content = content
        )
    }
}
