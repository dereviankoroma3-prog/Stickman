package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.R
import com.example.game.CEIL_Y
import com.example.game.FLOOR_Y
import com.example.game.LEFT_WALL_X
import com.example.game.LevelTwist
import com.example.game.OneLevelUiState
import com.example.game.PLAYER_H
import com.example.game.PLAYER_W
import com.example.game.RIGHT_WALL_X
import com.example.game.SpikeDir
import com.example.game.WORLD_H
import com.example.game.WORLD_W
import com.example.ui.theme.LocalRoomPalette
import com.example.ui.theme.RoomPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Full-bleed horizontal 2D One Level Prison Room Canvas.
 * Combines real weathered stone/brick prison wall texture, 100+ uniquely seeded
 * environmental details per room, riveted iron catwalks, armored steel cell door,
 * forged spikes, swaying cage-lamp, barred window light shafts, and crisp stickman hero.
 */
@Composable
fun OneLevelCanvas(
    state: OneLevelUiState,
    onWorldTap: (Float, Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalRoomPalette.current
    val context = LocalContext.current

    // Load weathered concrete prison wall texture once and cache in memory
    val wallBitmap = remember(context) {
        val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
        BitmapFactory.decodeResource(context.resources, R.drawable.img_prison_wall_tex_1798534128697, opts)?.asImageBitmap()
    }

    // Generate 100+ unique prison micro-details deterministically per level
    val details = remember(state.currentLevel) {
        PrisonRoomDetails(state.currentLevel)
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(state.currentLevel) {
                detectTapGestures { pos ->
                    val scale = min(size.width / WORLD_W, size.height / WORLD_H)
                    val offsetX = (size.width - WORLD_W * scale) / 2f
                    val offsetY = (size.height - WORLD_H * scale) / 2f
                    val wx = (pos.x - offsetX) / scale
                    val wy = (pos.y - offsetY) / scale
                    onWorldTap(wx, wy)
                }
            }
    ) {
        val scale = min(size.width / WORLD_W, size.height / WORLD_H)
        val offsetX = (size.width - WORLD_W * scale) / 2f
        val offsetY = (size.height - WORLD_H * scale) / 2f
        val shakeX = if (state.screenShake > 0.1f) sin(state.roomTime * 68f) * state.screenShake else 0f
        val shakeY = if (state.screenShake > 0.1f) cos(state.roomTime * 54f) * state.screenShake * 0.6f else 0f

        // Fill outer horizontal letterbox with deep industrial steel gradient
        drawRect(
            brush = Brush.verticalGradient(listOf(palette.bgTop, palette.bgBottom))
        )

        withTransform({
            translate(left = offsetX + shakeX * scale, top = offsetY + shakeY * scale)
            scale(scale, scale, pivot = Offset.Zero)
        }) {
            val roomW = RIGHT_WALL_X - LEFT_WALL_X
            val roomH = FLOOR_Y - CEIL_Y

            // Weathered concrete/brick prison wall texture
            if (wallBitmap != null) {
                drawImage(
                    image = wallBitmap,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(wallBitmap.width, wallBitmap.height),
                    dstOffset = IntOffset(LEFT_WALL_X.toInt(), CEIL_Y.toInt()),
                    dstSize = IntSize(roomW.toInt(), roomH.toInt()),
                    alpha = 0.85f
                )
                // Atmospheric per-wing color wash over the bricks
                drawRect(
                    color = palette.bgTop.copy(alpha = 0.44f),
                    topLeft = Offset(LEFT_WALL_X, CEIL_Y),
                    size = Size(roomW, roomH)
                )
            } else {
                drawRect(
                    color = palette.surface,
                    topLeft = Offset(LEFT_WALL_X, CEIL_Y),
                    size = Size(roomW, roomH)
                )
            }

            // Soft vignette inside cell corners for rich depth
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.48f)),
                    center = Offset(WORLD_W * 0.5f, CEIL_Y + roomH * 0.48f),
                    radius = 560f
                ),
                topLeft = Offset(LEFT_WALL_X, CEIL_Y),
                size = Size(roomW, roomH)
            )

            // Heavy riveted concrete/steel floor & surrounding perimeter frame
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF333A42), Color(0xFF1A1F25)),
                    startY = FLOOR_Y,
                    endY = WORLD_H
                ),
                topLeft = Offset(0f, FLOOR_Y),
                size = Size(WORLD_W, WORLD_H - FLOOR_Y)
            )
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF1A1F25), Color(0xFF2B323A)),
                    startX = 0f,
                    endX = LEFT_WALL_X
                ),
                topLeft = Offset(0f, 0f),
                size = Size(LEFT_WALL_X, WORLD_H)
            )
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF2B323A), Color(0xFF1A1F25)),
                    startX = RIGHT_WALL_X,
                    endX = WORLD_W
                ),
                topLeft = Offset(RIGHT_WALL_X, 0f),
                size = Size(WORLD_W - RIGHT_WALL_X, WORLD_H)
            )
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF191E24), Color(0xFF2E353E)),
                    startY = 0f,
                    endY = CEIL_Y
                ),
                topLeft = Offset(0f, 0f),
                size = Size(WORLD_W, CEIL_Y)
            )

            // Draw all 100+ uniquely seeded prison micro-details!
            drawPrisonRoomDetails(details, state.roomTime, palette)

            // Crisp iron cell border frame
            val wallStroke = if (state.level.twist == LevelTwist.WRAP_AROUND_X) 2f else 4f
            drawLine(palette.inkPrimary.copy(alpha = if (state.level.twist == LevelTwist.WRAP_AROUND_X) 0.25f else 0.55f), Offset(LEFT_WALL_X, CEIL_Y), Offset(LEFT_WALL_X, FLOOR_Y), wallStroke)
            drawLine(palette.inkPrimary.copy(alpha = if (state.level.twist == LevelTwist.WRAP_AROUND_X) 0.25f else 0.55f), Offset(RIGHT_WALL_X, CEIL_Y), Offset(RIGHT_WALL_X, FLOOR_Y), wallStroke)
            drawLine(palette.inkPrimary.copy(alpha = 0.5f), Offset(LEFT_WALL_X, CEIL_Y), Offset(RIGHT_WALL_X, CEIL_Y), 3f)
            drawLine(palette.inkPrimary.copy(alpha = 0.72f), Offset(LEFT_WALL_X, FLOOR_Y), Offset(RIGHT_WALL_X, FLOOR_Y), 4f)

            // Portal shimmer on wrap-around walls (Levels 52, 55, 59)
            if (state.level.twist == LevelTwist.WRAP_AROUND_X) {
                val pAlpha = 0.35f + 0.2f * sin(state.roomTime * 4f)
                drawLine(palette.accent.copy(alpha = pAlpha), Offset(LEFT_WALL_X, CEIL_Y), Offset(LEFT_WALL_X, FLOOR_Y), 6f)
                drawLine(palette.accent.copy(alpha = pAlpha), Offset(RIGHT_WALL_X, CEIL_Y), Offset(RIGHT_WALL_X, FLOOR_Y), 6f)
            }

            // Riveted steel platforms / catwalks
            for (p in state.platforms) {
                if (p.crumbled) continue
                val baseCol = when (p.phaseGroup) {
                    1 -> Color(0xFF3E78B0)
                    2 -> Color(0xFFBD5C46)
                    else -> Color(0xFF424B54)
                }
                val edgeCol = when (p.phaseGroup) {
                    1 -> Color(0xFF79B4EB)
                    2 -> Color(0xFFEB907B)
                    else -> Color(0xFF8C98A6)
                }
                val alpha = when {
                    p.isInvisible -> p.revealAlpha
                    !p.solidNow -> 0.22f
                    else -> 0.96f
                }
                val shakeOff = if (p.crumbleTimer > 0f) sin(state.roomTime * 70f) * 3f else 0f
                // Drop shadow beneath catwalk
                if (p.solidNow && !p.isInvisible) {
                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.38f),
                        topLeft = Offset(p.x + shakeOff + 2f, p.y + 5f),
                        size = Size(p.w, p.h),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
                drawRoundRect(
                    color = baseCol.copy(alpha = alpha),
                    topLeft = Offset(p.x + shakeOff, p.y),
                    size = Size(p.w, p.h),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawRoundRect(
                    color = edgeCol.copy(alpha = alpha * 0.7f),
                    topLeft = Offset(p.x + shakeOff, p.y),
                    size = Size(p.w, p.h),
                    cornerRadius = CornerRadius(4f, 4f),
                    style = Stroke(width = 1.6f)
                )
                // Steel rivets along platform edge
                if (p.solidNow && !p.isInvisible && p.w >= 48f && p.h <= 32f) {
                    val rivets = (p.w / 32f).toInt().coerceAtLeast(2)
                    for (ri in 0 until rivets) {
                        val rx = p.x + shakeOff + 10f + ri * ((p.w - 20f) / (rivets - 1).coerceAtLeast(1))
                        drawCircle(Color.Black.copy(alpha = 0.45f), 2.1f, Offset(rx, p.y + p.h * 0.55f))
                        drawCircle(Color.White.copy(alpha = 0.32f), 1.4f, Offset(rx - 0.5f, p.y + p.h * 0.5f))
                    }
                }
            }

            // Armored Prison Cell Door
            drawPrisonCellDoor(state, palette)

            // Swirling energy portals
            for (pt in state.portals) {
                val col = if (pt.colorIndex == 0) palette.accent else Color(0xFF56B4E0)
                val pulse = 1f + sin(state.roomTime * 4.5f) * 0.08f
                drawCircle(col.copy(alpha = 0.18f), radius = pt.radius * 1.45f * pulse, center = Offset(pt.x, pt.y))
                drawCircle(col.copy(alpha = 0.55f), radius = pt.radius * 1.05f, center = Offset(pt.x, pt.y), style = Stroke(3.5f))
                rotate(degrees = state.roomTime * 95f, pivot = Offset(pt.x, pt.y)) {
                    drawCircle(col, radius = pt.radius * 0.65f, center = Offset(pt.x, pt.y), style = Stroke(2.5f))
                    drawCircle(palette.glow, radius = 6f, center = Offset(pt.x + pt.radius * 0.65f, pt.y))
                }
            }

            // Industrial Spring Pads
            for (sp in state.springs) {
                val h = sp.h + sp.bounceAnim * 16f
                val topY = sp.y - h
                drawLine(Color(0xFF8C98A6), Offset(sp.x + 12f, sp.y), Offset(sp.x + sp.w - 12f, topY + 6f), 3f)
                drawLine(Color(0xFF8C98A6), Offset(sp.x + sp.w - 12f, sp.y), Offset(sp.x + 12f, topY + 6f), 3f)
                drawRoundRect(
                    color = Color(0xFF4BA2D4),
                    topLeft = Offset(sp.x, topY),
                    size = Size(sp.w, 8f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
            }

            // Heavy Industrial Floor/Ceiling Switches
            state.buttons.forEachIndexed { idx, btn ->
                val isBossActive = btn.isBossAttack && state.boss != null &&
                    !state.boss.defeated && state.boss.buttonCooldown <= 0f && idx == state.boss.activeAttackBtnIdx
                val btnCol = when {
                    btn.isBossAttack && isBossActive -> palette.glow
                    btn.isBossAttack -> Color(0xFF3E454E)
                    btn.isDecoy -> palette.danger.copy(alpha = 0.85f)
                    btn.isPhaseSwitch -> Color(0xFF5D92C4)
                    btn.isGravitySwitch -> Color(0xFF46A898)
                    else -> palette.accent
                }
                val pressDepth = if (btn.isPressed) btn.h * 0.6f else 0f
                val topY = btn.y - btn.h + pressDepth
                if (isBossActive) {
                    val pulseR = 44f + sin(state.roomTime * 7f) * 10f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(palette.glow.copy(alpha = 0.55f), Color.Transparent),
                            center = Offset(btn.x + btn.w / 2f, btn.y - 10f),
                            radius = pulseR
                        ),
                        radius = pulseR,
                        center = Offset(btn.x + btn.w / 2f, btn.y - 10f)
                    )
                }
                // Steel switch housing
                drawRect(Color(0xFF1F242A), Offset(btn.x - 4f, btn.y - 5f), Size(btn.w + 8f, 6f))
                drawRoundRect(
                    color = btnCol,
                    topLeft = Offset(btn.x, topY),
                    size = Size(btn.w, btn.h - pressDepth * 0.65f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                if (state.level.twist == LevelTwist.PRESS_COUNT && !btn.isDecoy) {
                    drawContext.canvas.nativeCanvas.apply {
                        val paint = android.graphics.Paint().apply {
                            color = android.graphics.Color.argb(240, 244, 239, 224)
                            textSize = 23f
                            textAlign = android.graphics.Paint.Align.CENTER
                            isFakeBoldText = true
                            isAntiAlias = true
                        }
                        drawText("${btn.pressCount}/${state.level.requiredPresses}", btn.x + btn.w / 2f, topY - 12f, paint)
                    }
                }
            }

            // Reinforced Iron-Strapped Crates
            for (c in state.crates) {
                drawRoundRect(Color(0xFF5A493A), Offset(c.x, c.y), Size(c.w, c.h), CornerRadius(4f, 4f))
                drawRoundRect(Color(0xFF282E36), Offset(c.x, c.y), Size(c.w, c.h), CornerRadius(4f, 4f), style = Stroke(3.5f))
                drawLine(Color(0xFF3E3127), Offset(c.x + 5f, c.y + 5f), Offset(c.x + c.w - 5f, c.y + c.h - 5f), 2.5f)
                drawLine(Color(0xFF3E3127), Offset(c.x + c.w - 5f, c.y + 5f), Offset(c.x + 5f, c.y + c.h - 5f), 2.5f)
                drawCircle(Color(0xFF8C98A6), 2f, Offset(c.x + 5f, c.y + 5f))
                drawCircle(Color(0xFF8C98A6), 2f, Offset(c.x + c.w - 5f, c.y + 5f))
                drawCircle(Color(0xFF8C98A6), 2f, Offset(c.x + 5f, c.y + c.h - 5f))
                drawCircle(Color(0xFF8C98A6), 2f, Offset(c.x + c.w - 5f, c.y + c.h - 5f))
            }

            // Forged Iron Spikes
            for (sp in state.spikes) {
                drawForgedSpikeStrip(sp.x, sp.y, sp.w, sp.h, sp.dir, sp.popProgress, sp.isPhantom, sp.revealAlpha, palette)
            }

            // Glowing Golden Prison Key
            state.key?.let { k ->
                if (!k.collected) {
                    val bob = sin(state.roomTime * 4f) * 6f
                    val ky = k.y + bob
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(palette.glow.copy(alpha = 0.5f), Color.Transparent),
                            center = Offset(k.x, ky),
                            radius = 32f
                        ),
                        radius = 32f,
                        center = Offset(k.x, ky)
                    )
                    drawCircle(palette.accent, radius = 9.5f, center = Offset(k.x - 8f, ky), style = Stroke(3.6f))
                    drawLine(palette.accent, Offset(k.x + 1f, ky), Offset(k.x + 19f, ky), 3.6f, StrokeCap.Round)
                    drawLine(palette.accent, Offset(k.x + 13f, ky), Offset(k.x + 13f, ky + 8.5f), 3.2f, StrokeCap.Round)
                    drawLine(palette.accent, Offset(k.x + 19f, ky), Offset(k.x + 19f, ky + 6.5f), 3.2f, StrokeCap.Round)
                }
            }

            // Level 100 Boss: Warden of Silence
            state.boss?.let { b ->
                drawBossEntity(b, state.player.x + PLAYER_W / 2f, state.player.y + PLAYER_H / 2f, palette)
            }

            // Stickman Prisoner Hero (crisp high-contrast ivory silhouette!)
            if (state.player.deadTimer <= 0f) {
                val invulnBlink = state.boss != null && state.boss.invulnTimer > 0f &&
                    ((state.roomTime * 18f).toInt() % 2 == 0)
                if (!invulnBlink) {
                    drawPrisonStickman(state, palette)
                }
            }

            // Particles
            for (p in state.particles) {
                val a = (p.life / p.maxLife).coerceIn(0f, 1f)
                val col = when (p.colorType) {
                    1 -> palette.glow
                    2 -> palette.danger
                    3 -> palette.surface
                    else -> palette.inkPrimary
                }
                drawCircle(col.copy(alpha = a), radius = p.size * a, center = Offset(p.x, p.y))
            }

            // Darkness Lantern overlay (Chapter 7: Levels 61-70)
            if (state.level.twist == LevelTwist.DARKNESS_LANTERN) {
                val px = state.player.x + PLAYER_W / 2f
                val py = state.player.y + PLAYER_H / 2f
                val canvas = drawContext.canvas.nativeCanvas
                val save = canvas.saveLayer(LEFT_WALL_X, CEIL_Y, RIGHT_WALL_X, FLOOR_Y, null)
                drawRect(
                    color = Color(0xFF07090D).copy(alpha = 0.90f),
                    topLeft = Offset(LEFT_WALL_X, CEIL_Y),
                    size = Size(roomW, roomH)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Black, Color.Transparent),
                        center = Offset(px, py),
                        radius = 205f
                    ),
                    radius = 205f,
                    center = Offset(px, py),
                    blendMode = BlendMode.DstOut
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent),
                        center = Offset(state.door.x + state.door.w / 2f, state.door.y - state.door.h / 2f),
                        radius = 78f
                    ),
                    radius = 78f,
                    center = Offset(state.door.x + state.door.w / 2f, state.door.y - state.door.h / 2f),
                    blendMode = BlendMode.DstOut
                )
                canvas.restoreToCount(save)
            }

            // Smooth fade transition between rooms
            if (state.roomTransitionAlpha > 0.01f) {
                drawRect(
                    color = palette.bgBottom.copy(alpha = state.roomTransitionAlpha),
                    topLeft = Offset(0f, 0f),
                    size = Size(WORLD_W, WORLD_H)
                )
            }
        }
    }
}

private fun DrawScope.drawPrisonCellDoor(state: OneLevelUiState, palette: RoomPalette) {
    val d = state.door
    val top = d.y - d.h

    // Exterior corridor bright glow when open
    if (d.openProgress > 0.02f) {
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    palette.glow.copy(alpha = 0.85f * d.openProgress),
                    palette.accent.copy(alpha = 0.45f * d.openProgress)
                ),
                startY = top,
                endY = d.y
            ),
            topLeft = Offset(d.x, top),
            size = Size(d.w, d.h),
            cornerRadius = CornerRadius(6f, 6f)
        )
    }

    // Heavy armored steel sliding cell door slab
    val panelH = d.h * (1f - d.openProgress * 0.92f)
    if (panelH > 3f) {
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF3A424C), Color(0xFF282E36)),
                startX = d.x,
                endX = d.x + d.w
            ),
            topLeft = Offset(d.x + 2f, top + 2f),
            size = Size(d.w - 4f, panelH - 2f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        // Barred peephole window inside door
        if (panelH > 36f) {
            val peepY = top + 18f
            drawRect(Color(0xFF101419), Offset(d.x + 13f, peepY), Size(d.w - 26f, 18f))
            drawLine(Color(0xFF5A636E), Offset(d.x + d.w * 0.4f, peepY), Offset(d.x + d.w * 0.4f, peepY + 18f), 2f)
            drawLine(Color(0xFF5A636E), Offset(d.x + d.w * 0.6f, peepY), Offset(d.x + d.w * 0.6f, peepY + 18f), 2f)
        }
        // Corner rivets + lock dot
        if (panelH > 58f) {
            drawCircle(
                color = if (state.level.key != null && !state.player.hasKey) palette.accent else Color(0xFF8C98A6),
                radius = 4.5f,
                center = Offset(d.x + d.w - 13f, top + d.h * 0.62f)
            )
            drawCircle(Color(0xFF1A1E24), 2.2f, Offset(d.x + 9f, top + 9f))
            drawCircle(Color(0xFF1A1E24), 2.2f, Offset(d.x + d.w - 9f, top + 9f))
        }
    }

    // Thick riveted iron door frame
    drawRoundRect(
        color = if (d.isOpen) palette.accent else Color(0xFF7B8694),
        topLeft = Offset(d.x - 2f, top - 2f),
        size = Size(d.w + 4f, d.h + 2f),
        cornerRadius = CornerRadius(6f, 6f),
        style = Stroke(width = 4.5f)
    )

    // Timed door or Wait-still bar above cell door
    if (state.doorTimerRemaining > 0f && state.level.doorTimerSec > 0f) {
        val frac = (state.doorTimerRemaining / state.level.doorTimerSec).coerceIn(0f, 1f)
        drawRect(palette.accent, Offset(d.x, top - 16f), Size(d.w * frac, 5f))
    }
    if (state.level.twist == LevelTwist.WAIT_STILL_TO_OPEN && !d.isOpen && state.player.idleTimer > 0.1f) {
        val frac = (state.player.idleTimer / 2.5f).coerceIn(0f, 1f)
        drawRect(palette.glow, Offset(d.x, top - 16f), Size(d.w * frac, 5f))
    }
}

private fun DrawScope.drawForgedSpikeStrip(
    x: Float, y: Float, w: Float, h: Float,
    dir: SpikeDir, pop: Float, isPhantom: Boolean, revealAlpha: Float,
    palette: RoomPalette
) {
    val count = (w / 20f).toInt().coerceAtLeast(1)
    val sw = w / count
    val effectiveH = h * pop
    val bodyCol = (if (isPhantom) Color(0xFF6B7785) else palette.danger).copy(
        alpha = (if (isPhantom) 0.4f else 0.96f) * revealAlpha
    )
    val highlightCol = Color.White.copy(alpha = (if (isPhantom) 0.1f else 0.35f) * revealAlpha)

    for (i in 0 until count) {
        val sx = x + i * sw
        val path = Path().apply {
            if (dir == SpikeDir.UP) {
                val baseY = y + h
                moveTo(sx + 1f, baseY)
                lineTo(sx + sw / 2f, baseY - effectiveH)
                lineTo(sx + sw - 1f, baseY)
            } else {
                moveTo(sx + 1f, y)
                lineTo(sx + sw / 2f, y + effectiveH)
                lineTo(sx + sw - 1f, y)
            }
            close()
        }
        drawPath(path, bodyCol)
        if (dir == SpikeDir.UP && effectiveH > 6f) {
            drawLine(highlightCol, Offset(sx + 2f, y + h), Offset(sx + sw / 2f, y + h - effectiveH), 1.4f)
        }
    }
}

private fun DrawScope.drawPrisonStickman(state: OneLevelUiState, palette: RoomPalette) {
    val p = state.player
    val cx = p.x + PLAYER_W / 2f
    val footY = if (p.gravityDir > 0f) p.y + PLAYER_H else p.y
    val bodyCol = Color(0xFFF6F2E9) // Crisp bright ivory silhouette pops cleanly over dark prison stone!
    val outlineCol = Color(0xFF14181E)
    val strokeW = 4.6f

    if (p.onGround) {
        drawOval(
            color = Color.Black.copy(alpha = 0.45f),
            topLeft = Offset(cx - 16f, footY - 3.5f),
            size = Size(32f, 7f)
        )
    }

    withTransform({
        translate(cx, footY)
        scale(p.squashX, p.squashY * p.gravityDir, pivot = Offset.Zero)
    }) {
        val lean = (p.vx / 320f) * 0.18f
        rotate(degrees = lean * (180f / PI.toFloat()), pivot = Offset(0f, -20f)) {
            val isRunning = p.onGround && kotlin.math.abs(p.vx) > 25f
            val legSwing = if (isRunning) sin(p.runCycle) * 11f else if (!p.onGround) 8f else 0f
            val armSwing = if (isRunning) -sin(p.runCycle) * 10f else if (!p.onGround) -12f else sin(state.roomTime * 2.5f) * 1.5f
            val hipY = -20f
            val shoulderY = -36f
            val headCenterY = -46f

            // Subtle dark outline halo for razor-sharp readability against textured bricks
            drawLine(outlineCol, Offset(0f, hipY), Offset(-4f - legSwing, 0f), strokeW + 2.6f, StrokeCap.Round)
            drawLine(outlineCol, Offset(0f, hipY), Offset(4f + legSwing, 0f), strokeW + 2.6f, StrokeCap.Round)
            drawLine(outlineCol, Offset(0f, hipY), Offset(0f, shoulderY), strokeW + 3.2f, StrokeCap.Round)
            drawLine(outlineCol, Offset(0f, shoulderY), Offset(-8f + armSwing, shoulderY + 13f), strokeW + 2f, StrokeCap.Round)
            drawLine(outlineCol, Offset(0f, shoulderY), Offset(8f - armSwing, shoulderY + 13f), strokeW + 2f, StrokeCap.Round)
            drawCircle(outlineCol, radius = 11f, center = Offset(0f, headCenterY))

            // Crisp ivory stickman hero
            drawLine(bodyCol, Offset(0f, hipY), Offset(-4f - legSwing, 0f), strokeW, StrokeCap.Round)
            drawLine(bodyCol, Offset(0f, hipY), Offset(4f + legSwing, 0f), strokeW, StrokeCap.Round)
            drawLine(bodyCol, Offset(0f, hipY), Offset(0f, shoulderY), strokeW + 0.6f, StrokeCap.Round)
            drawLine(bodyCol, Offset(0f, shoulderY), Offset(-8f + armSwing, shoulderY + 13f), strokeW - 0.5f, StrokeCap.Round)
            drawLine(bodyCol, Offset(0f, shoulderY), Offset(8f - armSwing, shoulderY + 13f), strokeW - 0.5f, StrokeCap.Round)
            drawCircle(bodyCol, radius = 9.5f, center = Offset(0f, headCenterY))
            if (p.blinkTimer > 0f) {
                val eyeX = if (p.facingRight) 3.8f else -3.8f
                drawCircle(outlineCol, radius = 2.1f, center = Offset(eyeX, headCenterY - 1f))
            }
        }
    }

    if (p.hasKey) {
        val kx = cx + (if (p.facingRight) -24f else 24f)
        val ky = p.y + 10f + sin(state.roomTime * 5f) * 3f
        drawCircle(palette.accent, radius = 5f, center = Offset(kx - 4f, ky), style = Stroke(2.2f))
        drawLine(palette.accent, Offset(kx + 1f, ky), Offset(kx + 10f, ky), 2.2f, StrokeCap.Round)
    }
}

private fun DrawScope.drawBossEntity(
    boss: com.example.game.BossRuntime,
    playerX: Float,
    playerY: Float,
    palette: RoomPalette
) {
    if (boss.beamActiveTimer > 0f) {
        val a = (boss.beamActiveTimer / 0.45f).coerceIn(0f, 1f)
        drawLine(palette.glow.copy(alpha = a), Offset(boss.beamFromX, boss.beamFromY), Offset(boss.x, boss.y), 24f * a, StrokeCap.Round)
        drawLine(Color.White.copy(alpha = a), Offset(boss.beamFromX, boss.beamFromY), Offset(boss.x, boss.y), 8f * a, StrokeCap.Round)
    }

    for (h in boss.hazards) {
        if (h.telegraphTimer > 0f) {
            drawLine(palette.danger.copy(alpha = 0.5f), Offset(h.x + h.w / 2f, CEIL_Y), Offset(h.x + h.w / 2f, FLOOR_Y), 2.8f)
            drawCircle(palette.danger.copy(alpha = 0.78f), radius = 10f, center = Offset(h.x + h.w / 2f, CEIL_Y + 18f))
        } else if (h.kind == 1) {
            val path = Path().apply {
                moveTo(h.x, h.y)
                lineTo(h.x + h.w, h.y)
                lineTo(h.x + h.w / 2f, h.y + h.h)
                close()
            }
            drawPath(path, palette.danger)
        } else {
            val c = Offset(h.x + h.w / 2f, h.y + h.h / 2f)
            drawCircle(palette.danger.copy(alpha = 0.34f), radius = h.w * 0.8f, center = c)
            drawCircle(palette.danger, radius = h.w * 0.48f, center = c)
            drawCircle(Color.White.copy(alpha = 0.85f), radius = h.w * 0.18f, center = c)
        }
    }

    if (boss.defeated) return

    val c = Offset(boss.x, boss.y)
    val mainCol = if (boss.hitFlash > 0.2f) Color.White else if (boss.phase == 3) palette.glow else palette.danger

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(mainCol.copy(alpha = 0.32f + boss.hitFlash * 0.35f), Color.Transparent),
            center = c,
            radius = 98f
        ),
        radius = 98f,
        center = c
    )
    rotate(degrees = boss.eyeSpin * 57f, pivot = c) {
        drawRect(mainCol.copy(alpha = 0.78f), Offset(c.x - 42f, c.y - 42f), Size(84f, 84f), style = Stroke(3.2f))
    }
    rotate(degrees = -boss.eyeSpin * 42f + 45f, pivot = c) {
        drawRect(palette.glow.copy(alpha = 0.7f), Offset(c.x - 36f, c.y - 36f), Size(72f, 72f), style = Stroke(2.5f))
    }

    val dx = playerX - boss.x
    val dy = playerY - boss.y
    val len = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
    val lookX = (dx / len) * 10f
    val lookY = (dy / len) * 6f

    val eyePath = Path().apply {
        moveTo(c.x - 34f, c.y)
        quadraticTo(c.x, c.y - 26f, c.x + 34f, c.y)
        quadraticTo(c.x, c.y + 26f, c.x - 34f, c.y)
        close()
    }
    drawPath(eyePath, Color(0xFF0E0B14))
    drawPath(eyePath, mainCol, style = Stroke(3f, join = StrokeJoin.Round))
    drawCircle(mainCol, radius = 10f, center = Offset(c.x + lookX, c.y + lookY))
    drawCircle(Color.White, radius = 4f, center = Offset(c.x + lookX, c.y + lookY))
}
