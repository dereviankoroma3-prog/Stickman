package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val LocalRoomPalette = staticCompositionLocalOf { paletteForChapter(0) }

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun HundredRoomsTheme(
    chapterIndex: Int = 0,
    content: @Composable () -> Unit,
) {
    val target = paletteForChapter(chapterIndex)
    val animSpec = tween<androidx.compose.ui.graphics.Color>(durationMillis = 700)

    val bgTop by animateColorAsState(target.bgTop, animSpec, label = "bgTop")
    val bgBottom by animateColorAsState(target.bgBottom, animSpec, label = "bgBottom")
    val floorTint by animateColorAsState(target.floorTint, animSpec, label = "floorTint")
    val wallLine by animateColorAsState(target.wallLine, animSpec, label = "wallLine")
    val inkPrimary by animateColorAsState(target.inkPrimary, animSpec, label = "inkPrimary")
    val inkSecondary by animateColorAsState(target.inkSecondary, animSpec, label = "inkSecondary")
    val surface by animateColorAsState(target.surface, animSpec, label = "surface")
    val surfaceElevated by animateColorAsState(target.surfaceElevated, animSpec, label = "surfaceElevated")
    val accent by animateColorAsState(target.accent, animSpec, label = "accent")
    val accentSoft by animateColorAsState(target.accentSoft, animSpec, label = "accentSoft")
    val glow by animateColorAsState(target.glow, animSpec, label = "glow")
    val danger by animateColorAsState(target.danger, animSpec, label = "danger")

    val animatedPalette = target.copy(
        bgTop = bgTop,
        bgBottom = bgBottom,
        floorTint = floorTint,
        wallLine = wallLine,
        inkPrimary = inkPrimary,
        inkSecondary = inkSecondary,
        surface = surface,
        surfaceElevated = surfaceElevated,
        accent = accent,
        accentSoft = accentSoft,
        glow = glow,
        danger = danger,
    )

    val colorScheme = if (target.isDark) {
        darkColorScheme(
            primary = accent,
            onPrimary = bgBottom,
            primaryContainer = accentSoft,
            onPrimaryContainer = inkPrimary,
            secondary = glow,
            onSecondary = bgBottom,
            background = bgBottom,
            onBackground = inkPrimary,
            surface = surface,
            onSurface = inkPrimary,
            surfaceVariant = surfaceElevated,
            onSurfaceVariant = inkSecondary,
            outline = wallLine,
            error = danger,
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = surface,
            primaryContainer = accentSoft,
            onPrimaryContainer = inkPrimary,
            secondary = inkSecondary,
            onSecondary = surface,
            background = bgTop,
            onBackground = inkPrimary,
            surface = surface,
            onSurface = inkPrimary,
            surfaceVariant = surfaceElevated,
            onSurfaceVariant = inkSecondary,
            outline = wallLine,
            error = danger,
        )
    }

    CompositionLocalProvider(LocalRoomPalette provides animatedPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
