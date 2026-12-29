package com.example.ui.theme

import androidx.compose.ui.graphics.Color

data class RoomPalette(
    val chapterIndex: Int,
    val bgTop: Color,
    val bgBottom: Color,
    val floorTint: Color,
    val wallLine: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val accent: Color,
    val accentSoft: Color,
    val glow: Color,
    val danger: Color,
    val isDark: Boolean,
    val toneColors: List<Color>,
)

fun paletteForChapter(chapterIndex: Int): RoomPalette = when (chapterIndex) {
    // 1–10: Початок — Classic Concrete Cell Block
    0 -> RoomPalette(
        chapterIndex = 0,
        bgTop = Color(0xFF282E34),
        bgBottom = Color(0xFF1A1F24),
        floorTint = Color(0xFF20252B),
        wallLine = Color(0xFF47515C),
        inkPrimary = Color(0xFFECE8DF),
        inkSecondary = Color(0xFF9EA8B3),
        surface = Color(0xFF2C333B),
        surfaceElevated = Color(0xFF39424D),
        accent = Color(0xFFE0B056),
        accentSoft = Color(0xFF423726),
        glow = Color(0xFFF6CF7B),
        danger = Color(0xFFD9534F),
        isDark = true,
        toneColors = listOf(Color(0xFFE0B056), Color(0xFF5D92A8), Color(0xFFA87860), Color(0xFF6B9E7B))
    )
    // 11–20: Кнопка — Rusted Iron Wing
    1 -> RoomPalette(
        chapterIndex = 1,
        bgTop = Color(0xFF2E2623),
        bgBottom = Color(0xFF1B1513),
        floorTint = Color(0xFF241D1A),
        wallLine = Color(0xFF59463E),
        inkPrimary = Color(0xFFF2E9E1),
        inkSecondary = Color(0xFFB09A8E),
        surface = Color(0xFF332A26),
        surfaceElevated = Color(0xFF453730),
        accent = Color(0xFFDF8555),
        accentSoft = Color(0xFF4A2E20),
        glow = Color(0xFFF5A77B),
        danger = Color(0xFFE04C4C),
        isDark = true,
        toneColors = listOf(Color(0xFFDF8555), Color(0xFFE0B056), Color(0xFF6E9C84), Color(0xFF6D84A8))
    )
    // 21–30: Ключ — Damp Moss Block
    2 -> RoomPalette(
        chapterIndex = 2,
        bgTop = Color(0xFF232C28),
        bgBottom = Color(0xFF141B18),
        floorTint = Color(0xFF1C2420),
        wallLine = Color(0xFF43544B),
        inkPrimary = Color(0xFFEAF0EB),
        inkSecondary = Color(0xFF93A89B),
        surface = Color(0xFF27322D),
        surfaceElevated = Color(0xFF33423B),
        accent = Color(0xFF68B88E),
        accentSoft = Color(0xFF223D30),
        glow = Color(0xFF94DCBA),
        danger = Color(0xFFDF5C56),
        isDark = true,
        toneColors = listOf(Color(0xFF68B88E), Color(0xFFE0B056), Color(0xFF6A94BD), Color(0xFFAD748A))
    )
    // 31–40: Гравітація — High-Voltage Cyan Block
    3 -> RoomPalette(
        chapterIndex = 3,
        bgTop = Color(0xFF1E2933),
        bgBottom = Color(0xFF11181F),
        floorTint = Color(0xFF18222B),
        wallLine = Color(0xFF3E5263),
        inkPrimary = Color(0xFFEAF2F8),
        inkSecondary = Color(0xFF8FA6BA),
        surface = Color(0xFF22303C),
        surfaceElevated = Color(0xFF2E4050),
        accent = Color(0xFF56B4E0),
        accentSoft = Color(0xFF1D3B4B),
        glow = Color(0xFF88D4F5),
        danger = Color(0xFFE2595C),
        isDark = true,
        toneColors = listOf(Color(0xFF56B4E0), Color(0xFF58BA9B), Color(0xFFE0AA5A), Color(0xFF9278C4))
    )
    // 41–50: Тінь — Solitary Fog Wing
    4 -> RoomPalette(
        chapterIndex = 4,
        bgTop = Color(0xFF2B2A26),
        bgBottom = Color(0xFF191815),
        floorTint = Color(0xFF22211D),
        wallLine = Color(0xFF524F46),
        inkPrimary = Color(0xFFF3EFE3),
        inkSecondary = Color(0xFFA8A394),
        surface = Color(0xFF302E29),
        surfaceElevated = Color(0xFF3F3D36),
        accent = Color(0xFFD9B262),
        accentSoft = Color(0xFF423822),
        glow = Color(0xFFF4D48E),
        danger = Color(0xFFD95854),
        isDark = true,
        toneColors = listOf(Color(0xFFD9B262), Color(0xFF6B9BB0), Color(0xFFAA6862), Color(0xFF7CA378))
    )
    // 51–60: Портал — Ultraviolet Isolation
    5 -> RoomPalette(
        chapterIndex = 5,
        bgTop = Color(0xFF262130),
        bgBottom = Color(0xFF15121C),
        floorTint = Color(0xFF1F1A28),
        wallLine = Color(0xFF4D435F),
        inkPrimary = Color(0xFFF0ECF6),
        inkSecondary = Color(0xFFA398B5),
        surface = Color(0xFF2B2536),
        surfaceElevated = Color(0xFF3B334A),
        accent = Color(0xFFB182DF),
        accentSoft = Color(0xFF3A294D),
        glow = Color(0xFFD2B0F5),
        danger = Color(0xFFE05A72),
        isDark = true,
        toneColors = listOf(Color(0xFFB182DF), Color(0xFFE09F5A), Color(0xFF58B5AE), Color(0xFFD96E82))
    )
    // 61–70: Темрява — Blackout Cell Block
    6 -> RoomPalette(
        chapterIndex = 6,
        bgTop = Color(0xFF1D2129),
        bgBottom = Color(0xFF0E1015),
        floorTint = Color(0xFF161920),
        wallLine = Color(0xFF363D4B),
        inkPrimary = Color(0xFFF0ECE4),
        inkSecondary = Color(0xFF8C94A6),
        surface = Color(0xFF212630),
        surfaceElevated = Color(0xFF2C3340),
        accent = Color(0xFFE6BE6F),
        accentSoft = Color(0xFF3E3422),
        glow = Color(0xFFFFDF9B),
        danger = Color(0xFFDE6262),
        isDark = true,
        toneColors = listOf(Color(0xFFE6BE6F), Color(0xFF8FA7D6), Color(0xFF74B89B), Color(0xFFD68597))
    )
    // 71–80: Механіка — Steel Foundry Wing
    7 -> RoomPalette(
        chapterIndex = 7,
        bgTop = Color(0xFF1F2B2C),
        bgBottom = Color(0xFF111819),
        floorTint = Color(0xFF182223),
        wallLine = Color(0xFF3F5657),
        inkPrimary = Color(0xFFECF4F4),
        inkSecondary = Color(0xFF8CA8A9),
        surface = Color(0xFF243334),
        surfaceElevated = Color(0xFF304446),
        accent = Color(0xFF52B8BC),
        accentSoft = Color(0xFF1D3F40),
        glow = Color(0xFF88DCDF),
        danger = Color(0xFFE06458),
        isDark = true,
        toneColors = listOf(Color(0xFF52B8BC), Color(0xFFE0A45A), Color(0xFF7892CF), Color(0xFFC4789B))
    )
    // 81–90: Хитрощі — Red Alert Block
    8 -> RoomPalette(
        chapterIndex = 8,
        bgTop = Color(0xFF2E2223),
        bgBottom = Color(0xFF191213),
        floorTint = Color(0xFF241A1B),
        wallLine = Color(0xFF594043),
        inkPrimary = Color(0xFFF5ECEC),
        inkSecondary = Color(0xFFB3989A),
        surface = Color(0xFF342728),
        surfaceElevated = Color(0xFF453436),
        accent = Color(0xFFE07276),
        accentSoft = Color(0xFF4A2527),
        glow = Color(0xFFF79C9F),
        danger = Color(0xFFFF525A),
        isDark = true,
        toneColors = listOf(Color(0xFFE07276), Color(0xFFE0A652), Color(0xFF62A8A0), Color(0xFF7B85C4))
    )
    // 91–99: Випробування — Obsidian Death Row
    9 -> RoomPalette(
        chapterIndex = 9,
        bgTop = Color(0xFF1C1D24),
        bgBottom = Color(0xFF0D0E12),
        floorTint = Color(0xFF15161D),
        wallLine = Color(0xFF383C4D),
        inkPrimary = Color(0xFFF4EFE4),
        inkSecondary = Color(0xFF9C9892),
        surface = Color(0xFF232530),
        surfaceElevated = Color(0xFF303342),
        accent = Color(0xFFE5BD6B),
        accentSoft = Color(0xFF40341E),
        glow = Color(0xFFFFDF96),
        danger = Color(0xFFE65C63),
        isDark = true,
        toneColors = listOf(Color(0xFFE5BD6B), Color(0xFF7FA3D4), Color(0xFF6EB59E), Color(0xFFD47B86))
    )
    // 100: Вартовий Тиші — Warden's Sanctuary Boss Room
    else -> RoomPalette(
        chapterIndex = 10,
        bgTop = Color(0xFF1A1622),
        bgBottom = Color(0xFF0A080E),
        floorTint = Color(0xFF14111B),
        wallLine = Color(0xFF403550),
        inkPrimary = Color(0xFFF9F4E9),
        inkSecondary = Color(0xFFACA2B2),
        surface = Color(0xFF231D2E),
        surfaceElevated = Color(0xFF312840),
        accent = Color(0xFFF0C46E),
        accentSoft = Color(0xFF44361F),
        glow = Color(0xFFFFE29A),
        danger = Color(0xFFFF4F64),
        isDark = true,
        toneColors = listOf(Color(0xFFF0C46E), Color(0xFFFF4F64), Color(0xFF7CA7E8), Color(0xFF7CD4B2))
    )
}
