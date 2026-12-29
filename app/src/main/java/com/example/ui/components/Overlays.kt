package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalRoomPalette
import com.example.ui.theme.paletteForChapter
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun OneLevelAtlasOverlay(
    currentLevel: Int,
    maxUnlockedLevel: Int,
    completedLevels: Set<Int>,
    onSelectLevel: (Int) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalRoomPalette.current

    Surface(
        modifier = modifier.fillMaxSize(),
        color = palette.bgBottom.copy(alpha = 0.97f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.atlas_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.inkPrimary
                    )
                    Text(
                        text = stringResource(R.string.atlas_subtitle, completedLevels.size),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkSecondary
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("atlas_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = palette.inkPrimary
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = paletteForChapter(10).bgTop,
                border = androidx.compose.foundation.BorderStroke(1.dp, paletteForChapter(10).accent.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .testTag("atlas_boss_shortcut")
                    .clickable { onSelectLevel(100) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "100. Вартовий Тиші",
                            style = MaterialTheme.typography.titleLarge,
                            color = paletteForChapter(10).inkPrimary
                        )
                        Text(
                            text = if (100 in completedLevels) "Боса переможено" else "Фінальна 2D битва · 3 печатки",
                            style = MaterialTheme.typography.bodyMedium,
                            color = paletteForChapter(10).accent
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = paletteForChapter(10).accent
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                items(com.example.game.OneLevelCatalog.chapters.filter { it.index < 10 }) { chapter ->
                    val chPalette = paletteForChapter(chapter.index)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = "${chapter.startLevel}–${chapter.endLevel} · ${chapter.name}",
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.inkPrimary
                            )
                            Text(
                                text = chapter.mechanicName,
                                style = MaterialTheme.typography.labelMedium,
                                color = chPalette.accent
                            )
                        }
                        val levels = (chapter.startLevel..chapter.endLevel).toList()
                        val rows = levels.chunked(5)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            rows.forEach { rowLevels ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowLevels.forEach { lvl ->
                                        val unlocked = lvl <= maxUnlockedLevel || lvl in completedLevels
                                        val completed = lvl in completedLevels
                                        val isCurrent = lvl == currentLevel
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(50.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(
                                                    when {
                                                        isCurrent -> chPalette.accent
                                                        completed -> chPalette.accentSoft
                                                        unlocked -> palette.surface
                                                        else -> palette.surfaceElevated.copy(alpha = 0.45f)
                                                    }
                                                )
                                                .border(
                                                    width = if (isCurrent) 2.dp else 1.dp,
                                                    color = when {
                                                        isCurrent -> chPalette.glow
                                                        completed -> chPalette.accent.copy(alpha = 0.6f)
                                                        else -> palette.wallLine.copy(alpha = 0.5f)
                                                    },
                                                    shape = RoundedCornerShape(12.dp)
                                                )
                                                .testTag("atlas_level_$lvl")
                                                .clickable { onSelectLevel(lvl) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (completed && !isCurrent) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Text(
                                                        text = lvl.toString(),
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = chPalette.accent
                                                    )
                                                    Icon(
                                                        Icons.Rounded.Check,
                                                        contentDescription = null,
                                                        tint = chPalette.accent,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                }
                                            } else {
                                                Text(
                                                    text = lvl.toString(),
                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                                                    ),
                                                    color = when {
                                                        isCurrent -> chPalette.surface
                                                        unlocked -> palette.inkPrimary
                                                        else -> palette.inkSecondary.copy(alpha = 0.7f)
                                                    }
                                                )
                                            }
                                            if (!unlocked && !completed && !isCurrent) {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(4.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.Lock,
                                                        contentDescription = null,
                                                        tint = palette.inkSecondary.copy(alpha = 0.35f),
                                                        modifier = Modifier.size(10.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    repeat(5 - rowLevels.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OneLevelChapterIntroCard(
    chapter: com.example.game.RoomChapter,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalRoomPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.bgBottom.copy(alpha = 0.72f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .widthIn(max = 340.dp)
                .fillMaxWidth()
                .padding(24.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            border = androidx.compose.foundation.BorderStroke(1.2.dp, palette.accent.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (chapter.index == 10) "Рівень 100" else "Нова механіка · ${chapter.startLevel}–${chapter.endLevel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.accent
                )
                Text(
                    text = chapter.name,
                    style = MaterialTheme.typography.displayMedium,
                    color = palette.inkPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = chapter.mechanicName,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.inkSecondary
                )
                Text(
                    text = chapter.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.inkSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = onDismiss,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = palette.surface
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("chapter_intro_dismiss")
                ) {
                    Text(
                        text = stringResource(R.string.chapter_intro_btn),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
fun VictoryScreen(
    completedCount: Int,
    totalMoves: Int,
    onReplayBoss: () -> Unit,
    onOpenAtlas: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val inf = rememberInfiniteTransition(label = "victory_petals")
    val t by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
        label = "t"
    )
    val seeds = remember { List(28) { i -> Triple(((i * 43) % 100) / 100f, ((i * 71) % 100) / 100f, 3f + (i % 5) * 2f) } }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFAF6EE), Color(0xFFF0E4CA))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            for ((idx, s) in seeds.withIndex()) {
                val x = size.width * (s.first + sin(t * 2f * PI.toFloat() + idx) * 0.04f)
                val y = size.height * ((s.second + t * (0.4f + (idx % 3) * 0.15f)).mod(1f))
                drawCircle(
                    color = Color(0xFFD6A44B).copy(alpha = 0.25f + (idx % 4) * 0.1f),
                    radius = s.third * density,
                    center = Offset(x, y)
                )
            }
        }

        Column(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .padding(32.dp)
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = Color(0xFFC4954D),
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = stringResource(R.string.boss_defeated_title),
                style = MaterialTheme.typography.displayMedium,
                color = Color(0xFF232528),
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.boss_defeated_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF665D4E),
                textAlign = TextAlign.Center
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$completedCount / 100",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFFC4954D)
                    )
                    Text(
                        text = stringResource(R.string.victory_stat_rooms),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF665D4E)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = totalMoves.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFF232528)
                    )
                    Text(
                        text = stringResource(R.string.victory_stat_moves),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF665D4E)
                    )
                }
            }
            Button(
                onClick = onOpenAtlas,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF232528),
                    contentColor = Color(0xFFFAF6EE)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("victory_atlas_button")
            ) {
                Text(stringResource(R.string.victory_to_atlas), style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
                onClick = onReplayBoss,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("victory_replay_boss")
            ) {
                Text(
                    stringResource(R.string.victory_replay_boss),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF232528)
                )
            }
        }
    }
}
