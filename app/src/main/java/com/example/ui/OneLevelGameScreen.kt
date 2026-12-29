package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.game.LevelTwist
import com.example.game.OneLevelViewModel
import com.example.ui.components.OneLevelAtlasOverlay
import com.example.ui.components.OneLevelCanvas
import com.example.ui.components.OneLevelChapterIntroCard
import com.example.ui.components.VictoryScreen
import com.example.ui.theme.HundredRoomsTheme
import com.example.ui.theme.LocalRoomPalette

@Composable
fun OneLevelGameScreen(viewModel: OneLevelViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    if (state.showAtlas) {
        BackHandler { viewModel.closeAtlas() }
    } else if (state.chapterIntro != null) {
        BackHandler { viewModel.dismissChapterIntro() }
    }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = (now - lastNanos) / 1_000_000_000f
                    viewModel.step(dt)
                }
                lastNanos = now
            }
        }
    }

    HundredRoomsTheme(chapterIndex = state.level.chapterIndex) {
        val palette = LocalRoomPalette.current

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.bgBottom)
                .focusable()
                .onPreviewKeyEvent { ev ->
                    val down = ev.type == KeyEventType.KeyDown
                    val up = ev.type == KeyEventType.KeyUp
                    when (ev.key) {
                        Key.DirectionLeft, Key.A -> {
                            if (down) viewModel.inputLeft = true
                            if (up) viewModel.inputLeft = false
                            true
                        }
                        Key.DirectionRight, Key.D -> {
                            if (down) viewModel.inputRight = true
                            if (up) viewModel.inputRight = false
                            true
                        }
                        Key.Spacebar, Key.DirectionUp, Key.W -> {
                            if (down) viewModel.pressJump()
                            true
                        }
                        Key.R -> {
                            if (down) viewModel.resetRoomByButton()
                            true
                        }
                        else -> false
                    }
                }
        ) {
            // Full-bleed horizontal prison room Canvas fills 100% of screen!
            OneLevelCanvas(
                state = state,
                onWorldTap = { wx, wy -> viewModel.tapWorldPoint(wx, wy) },
                modifier = Modifier.fillMaxSize()
            )

            // Slim floating top HUD overlay respecting landscape notches/cutouts
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.openAtlas() },
                        modifier = Modifier.testTag("open_atlas_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GridView,
                            contentDescription = stringResource(R.string.cd_open_atlas),
                            tint = palette.inkPrimary.copy(alpha = 0.85f),
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(
                        onClick = { viewModel.toggleHint() },
                        modifier = Modifier.testTag("hint_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = stringResource(R.string.cd_hint),
                            tint = if (state.showHint) palette.accent else palette.inkPrimary.copy(alpha = 0.72f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimatedContent(
                            targetState = "${state.level.level}. ${state.level.title}",
                            transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(160)) },
                            label = "title"
                        ) { titleText ->
                            Text(
                                text = titleText,
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.inkPrimary,
                                maxLines = 1
                            )
                        }
                        val sub = state.levelFlashMessage ?: state.level.clue
                        if (sub.isNotEmpty()) {
                            Text(
                                text = "  ·  $sub",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.accent,
                                maxLines = 1
                            )
                        }
                    }

                    if (state.level.twist == LevelTwist.REVERSE_CONTROLS) {
                        Text(
                            text = "⇄",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.accent,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                    }

                    IconButton(
                        onClick = { viewModel.resetRoomByButton() },
                        modifier = Modifier.testTag("reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.cd_reset),
                            tint = palette.inkPrimary.copy(alpha = 0.80f),
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(
                        onClick = { viewModel.toggleMute() },
                        modifier = Modifier.testTag("toggle_audio_button")
                    ) {
                        Icon(
                            imageVector = if (state.isMuted) Icons.AutoMirrored.Rounded.VolumeOff
                            else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = stringResource(R.string.cd_toggle_audio),
                            tint = if (state.isMuted) palette.inkSecondary.copy(alpha = 0.55f)
                            else palette.inkPrimary.copy(alpha = 0.85f),
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                // Compact Boss HP + Hearts bar on Level 100
                state.boss?.let { boss ->
                    Row(
                        modifier = Modifier
                            .widthIn(max = 460.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.Black.copy(alpha = 0.5f))
                                .border(0.8.dp, palette.wallLine, RoundedCornerShape(4.dp))
                        ) {
                            val frac = (boss.hp.toFloat() / boss.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(frac)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (boss.phase == 3) palette.glow else palette.danger)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            repeat(boss.maxHearts) { i ->
                                Icon(
                                    imageVector = if (i < boss.playerHearts) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = null,
                                    tint = if (i < boss.playerHearts) palette.danger else palette.inkSecondary.copy(alpha = 0.4f),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }

                // Floating hint chip
                AnimatedVisibility(visible = state.showHint && state.level.hintText.isNotEmpty()) {
                    Surface(
                        color = Color(0xFF14181E).copy(alpha = 0.88f),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, palette.accent.copy(alpha = 0.5f)),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text(
                            text = state.level.hintText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.inkPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Boss Defeat / Retry Dialog
            if (state.boss?.failed == true) {
                Surface(
                    color = Color(0xFF14111A).copy(alpha = 0.92f),
                    shape = RoundedCornerShape(22.dp),
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, palette.danger.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .widthIn(max = 320.dp)
                        .padding(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.boss_retry_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.danger,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = stringResource(R.string.boss_retry_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.inkSecondary,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = { viewModel.retryBoss() },
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.bgBottom),
                            shape = CircleShape,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("boss_retry_button")
                        ) {
                            Text(stringResource(R.string.boss_retry_btn), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            // Translucent Horizontal Multi-Touch Controls pinned cleanly to bottom corners
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    PrisonThumbPad(
                        icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Ліворуч",
                        testTag = "btn_move_left",
                        onPressChange = { pressed -> viewModel.inputLeft = pressed }
                    )
                    PrisonThumbPad(
                        icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Праворуч",
                        testTag = "btn_move_right",
                        onPressChange = { pressed -> viewModel.inputRight = pressed }
                    )
                }

                PrisonThumbPad(
                    icon = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = "Стрибок",
                    testTag = "btn_jump",
                    isAccent = true,
                    onPressChange = { pressed ->
                        if (pressed) viewModel.pressJump()
                    }
                )
            }

            // Chapter Intro Card every 10 levels
            AnimatedVisibility(
                visible = state.chapterIntro != null,
                enter = fadeIn(tween(340)),
                exit = fadeOut(tween(220))
            ) {
                state.chapterIntro?.let { ch ->
                    OneLevelChapterIntroCard(
                        chapter = ch,
                        onDismiss = { viewModel.dismissChapterIntro() }
                    )
                }
            }

            // 100-Room Atlas overlay
            AnimatedVisibility(
                visible = state.showAtlas,
                enter = fadeIn(tween(260)),
                exit = fadeOut(tween(200))
            ) {
                OneLevelAtlasOverlay(
                    currentLevel = state.currentLevel,
                    maxUnlockedLevel = state.maxUnlockedLevel,
                    completedLevels = state.completedLevels,
                    onSelectLevel = { viewModel.jumpToLevel(it) },
                    onClose = { viewModel.closeAtlas() }
                )
            }

            // Grand Victory Finale after defeating Level 100 Boss
            AnimatedVisibility(
                visible = state.showVictory,
                enter = fadeIn(tween(700)),
                exit = fadeOut(tween(300))
            ) {
                VictoryScreen(
                    completedCount = state.completedLevels.size,
                    totalMoves = state.deathCount,
                    onReplayBoss = { viewModel.retryBoss() },
                    onOpenAtlas = { viewModel.openAtlas() }
                )
            }
        }
    }
}

@Composable
private fun PrisonThumbPad(
    icon: ImageVector,
    contentDescription: String,
    testTag: String,
    isAccent: Boolean = false,
    onPressChange: (Boolean) -> Unit,
) {
    val palette = LocalRoomPalette.current
    var pressed by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(64.dp)
            .scale(if (pressed) 0.90f else 1f)
            .clip(CircleShape)
            .background(
                when {
                    isAccent && pressed -> palette.accent.copy(alpha = 0.85f)
                    isAccent -> palette.accent.copy(alpha = 0.28f)
                    pressed -> Color.White.copy(alpha = 0.28f)
                    else -> Color(0xFF14181E).copy(alpha = 0.48f)
                }
            )
            .border(
                width = if (isAccent) 1.8.dp else 1.2.dp,
                color = if (isAccent) palette.accent.copy(alpha = 0.82f) else palette.inkPrimary.copy(alpha = 0.35f),
                shape = CircleShape
            )
            .testTag(testTag)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onPressChange(true)
                    waitForUpOrCancellation()
                    pressed = false
                    onPressChange(false)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = when {
                isAccent && pressed -> Color(0xFF14181E)
                isAccent -> palette.glow
                else -> palette.inkPrimary.copy(alpha = 0.9f)
            },
            modifier = Modifier.size(34.dp)
        )
    }
}
