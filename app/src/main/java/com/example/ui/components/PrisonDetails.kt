package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import com.example.game.CEIL_Y
import com.example.game.FLOOR_Y
import com.example.game.LEFT_WALL_X
import com.example.game.RIGHT_WALL_X
import com.example.game.WORLD_W
import com.example.ui.theme.RoomPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Generates 100+ authentic deterministic architectural prison details per level
 * (bricks, cracks, rivets, tally marks, water leaks, rust spots, pipes, vents,
 * hanging chains, barred windows, swaying cage lamp, floor pebbles, bolts, cobwebs,
 * electrical conduits, stencil cell number, and drifting cell dust motes).
 */
class PrisonRoomDetails(level: Int) {
    data class CrackSeg(val x1: Float, val y1: Float, val x2: Float, val y2: Float, val width: Float)
    data class Stain(val x: Float, val y: Float, val w: Float, val h: Float, val isRust: Boolean)
    data class Tally(val x: Float, val y: Float, val count: Int)
    data class Bolt(val x: Float, val y: Float, val r: Float)
    data class Pebble(val x: Float, val y: Float, val r: Float, val alpha: Float)
    data class Dust(val x: Float, val y: Float, val r: Float, val speed: Float, val phase: Float)
    data class BarredWindow(val x: Float, val y: Float, val w: Float, val h: Float)
    data class Chain(val x: Float, val length: Float, val phase: Float)
    data class Vent(val x: Float, val y: Float, val w: Float, val h: Float)
    data class PipeRun(val x1: Float, val y1: Float, val x2: Float, val y2: Float, val thickness: Float, val hasValve: Boolean)
    data class WallRing(val x: Float, val y: Float)
    data class BrickChip(val x: Float, val y: Float, val w: Float, val h: Float, val shade: Float)

    val cracks: List<CrackSeg>
    val stains: List<Stain>
    val tallies: List<Tally>
    val bolts: List<Bolt>
    val pebbles: List<Pebble>
    val dust: List<Dust>
    val windows: List<BarredWindow>
    val chains: List<Chain>
    val vents: List<Vent>
    val pipes: List<PipeRun>
    val rings: List<WallRing>
    val brickChips: List<BrickChip>
    val lampX: Float
    val stencilNumber: String
    val hasJunctionBox: Boolean
    val junctionX: Float
    val junctionY: Float

    init {
        val rng = Random(level * 7919 + 131)
        stencilNumber = "№" + level.toString().padStart(2, '0')

        // 1-2 barred iron windows high on the back wall
        windows = if (level % 3 == 0) {
            listOf(
                BarredWindow(220f + rng.nextFloat() * 80f, 108f, 108f, 88f),
                BarredWindow(640f + rng.nextFloat() * 80f, 108f, 108f, 88f),
            )
        } else {
            listOf(
                BarredWindow(330f + rng.nextFloat() * 240f, 106f, 128f, 94f)
            )
        }

        // Swaying prison overhead bare cage lamp
        lampX = 280f + rng.nextFloat() * 440f

        // 18 branching wall cracks (18 details)
        val cList = mutableListOf<CrackSeg>()
        repeat(9) {
            var cx = LEFT_WALL_X + 30f + rng.nextFloat() * (RIGHT_WALL_X - LEFT_WALL_X - 60f)
            var cy = CEIL_Y + 30f + rng.nextFloat() * (FLOOR_Y - CEIL_Y - 80f)
            repeat(2) {
                val nx = cx + (rng.nextFloat() - 0.5f) * 44f
                val ny = cy + 12f + rng.nextFloat() * 34f
                cList.add(CrackSeg(cx, cy, nx, ny, 1.1f + rng.nextFloat() * 1.1f))
                cx = nx
                cy = ny
            }
        }
        cracks = cList

        // 14 vertical water dampness & rust streaks (14 details)
        stains = List(14) { i ->
            Stain(
                x = LEFT_WALL_X + 24f + rng.nextFloat() * (RIGHT_WALL_X - LEFT_WALL_X - 48f),
                y = if (i < 8) CEIL_Y else CEIL_Y + 40f + rng.nextFloat() * 260f,
                w = 4f + rng.nextFloat() * 14f,
                h = 36f + rng.nextFloat() * 120f,
                isRust = rng.nextFloat() < 0.42f
            )
        }

        // 6 prisoner tally-mark clusters (|||) scratched into stone (6 clusters ≈ 24 strokes)
        tallies = List(6) {
            Tally(
                x = LEFT_WALL_X + 46f + rng.nextFloat() * (RIGHT_WALL_X - LEFT_WALL_X - 110f),
                y = CEIL_Y + 130f + rng.nextFloat() * 260f,
                count = 3 + rng.nextInt(3)
            )
        }

        // 28 steel rivets & bolts along perimeter steel framing (28 details)
        val bList = mutableListOf<Bolt>()
        for (i in 0..9) {
            val bx = LEFT_WALL_X + 36f + i * ((RIGHT_WALL_X - LEFT_WALL_X - 72f) / 9f)
            bList.add(Bolt(bx, CEIL_Y - 12f, 3.2f))
            bList.add(Bolt(bx, FLOOR_Y + 14f, 3.5f))
        }
        for (i in 0..3) {
            val by = CEIL_Y + 54f + i * 115f
            bList.add(Bolt(LEFT_WALL_X - 14f, by, 3.4f))
            bList.add(Bolt(RIGHT_WALL_X + 14f, by, 3.4f))
        }
        bolts = bList

        // 16 floor grit, rubble pebbles & concrete chips (16 details)
        pebbles = List(16) {
            Pebble(
                x = LEFT_WALL_X + 20f + rng.nextFloat() * (RIGHT_WALL_X - LEFT_WALL_X - 40f),
                y = FLOOR_Y + 6f + rng.nextFloat() * 52f,
                r = 1.6f + rng.nextFloat() * 3.8f,
                alpha = 0.25f + rng.nextFloat() * 0.45f
            )
        }

        // 14 floating dust motes illuminated by lamp & window rays (14 details)
        dust = List(14) {
            Dust(
                x = LEFT_WALL_X + 30f + rng.nextFloat() * (RIGHT_WALL_X - LEFT_WALL_X - 60f),
                y = CEIL_Y + 30f + rng.nextFloat() * (FLOOR_Y - CEIL_Y - 60f),
                r = 1.2f + rng.nextFloat() * 2.2f,
                speed = 0.5f + rng.nextFloat() * 1.1f,
                phase = rng.nextFloat() * 6.28f
            )
        }

        // 4 hanging rusted chains from ceiling (4 multi-link chains)
        chains = List(4) { i ->
            Chain(
                x = LEFT_WALL_X + 90f + i * 210f + (rng.nextFloat() - 0.5f) * 60f,
                length = 48f + rng.nextFloat() * 88f,
                phase = rng.nextFloat() * 6.28f
            )
        }

        // 3 ventilation grates on cell wall (3 details)
        vents = List(3) { i ->
            Vent(
                x = LEFT_WALL_X + 70f + i * 310f + (rng.nextFloat() - 0.5f) * 40f,
                y = if (i == 1) FLOOR_Y - 56f else CEIL_Y + 36f,
                w = 62f,
                h = 30f
            )
        }

        // 5 exposed industrial plumbing pipes with valves
        pipes = listOf(
            PipeRun(LEFT_WALL_X, CEIL_Y + 26f, RIGHT_WALL_X, CEIL_Y + 26f, 8f, hasValve = rng.nextBoolean()),
            PipeRun(LEFT_WALL_X + 34f, CEIL_Y + 26f, LEFT_WALL_X + 34f, FLOOR_Y, 7f, hasValve = true),
            PipeRun(RIGHT_WALL_X - 38f, CEIL_Y + 26f, RIGHT_WALL_X - 38f, FLOOR_Y, 7f, hasValve = rng.nextBoolean()),
            PipeRun(LEFT_WALL_X, FLOOR_Y - 18f, LEFT_WALL_X + 180f + rng.nextFloat() * 120f, FLOOR_Y - 18f, 6f, hasValve = false),
            PipeRun(RIGHT_WALL_X - 200f - rng.nextFloat() * 80f, CEIL_Y + 72f, RIGHT_WALL_X, CEIL_Y + 72f, 5f, hasValve = false),
        )

        // 4 iron wall shackle rings (4 details)
        rings = List(4) { i ->
            WallRing(
                x = LEFT_WALL_X + 120f + i * 210f + (rng.nextFloat() - 0.5f) * 35f,
                y = FLOOR_Y - 140f - rng.nextFloat() * 80f
            )
        }

        // 18 subtle weathered cinder-block accent tones/chips
        brickChips = List(18) {
            BrickChip(
                x = LEFT_WALL_X + 20f + rng.nextFloat() * (RIGHT_WALL_X - LEFT_WALL_X - 90f),
                y = CEIL_Y + 20f + rng.nextFloat() * (FLOOR_Y - CEIL_Y - 50f),
                w = 42f + rng.nextFloat() * 38f,
                h = 18f + rng.nextFloat() * 12f,
                shade = rng.nextFloat()
            )
        }

        hasJunctionBox = true
        junctionX = LEFT_WALL_X + 58f + rng.nextFloat() * 90f
        junctionY = 230f + rng.nextFloat() * 110f
    }
}

fun DrawScope.drawPrisonRoomDetails(
    details: PrisonRoomDetails,
    roomTime: Float,
    palette: RoomPalette,
) {
    // 1. Subtle weathered cinder-block variation chips
    for (b in details.brickChips) {
        drawRoundRect(
            color = if (b.shade > 0.5f) Color.Black.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.045f),
            topLeft = Offset(b.x, b.y),
            size = Size(b.w, b.h),
            cornerRadius = CornerRadius(2f, 2f)
        )
    }

    // 2. Damp water seepage & rust stain streaks
    for (st in details.stains) {
        val col = if (st.isRust) Color(0xFF7B3E24).copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.22f)
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(col, Color.Transparent),
                startY = st.y,
                endY = st.y + st.h
            ),
            topLeft = Offset(st.x, st.y),
            size = Size(st.w, st.h)
        )
    }

    // 3. Iron-barred cell windows with slanted volumetric light shafts
    for (win in details.windows) {
        // Light beam cast diagonally across the stone cell
        val beamPath = Path().apply {
            moveTo(win.x, win.y)
            lineTo(win.x + win.w, win.y)
            lineTo(win.x + win.w + 150f, FLOOR_Y)
            lineTo(win.x + 20f, FLOOR_Y)
            close()
        }
        drawPath(
            path = beamPath,
            brush = Brush.verticalGradient(
                colors = listOf(palette.glow.copy(alpha = 0.10f), Color.Transparent),
                startY = win.y,
                endY = FLOOR_Y
            )
        )
        // Window recess & exterior cold moonlight sky
        drawRoundRect(
            color = Color(0xFF0F161E),
            topLeft = Offset(win.x - 5f, win.y - 5f),
            size = Size(win.w + 10f, win.h + 10f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(palette.glow.copy(alpha = 0.30f), Color(0xFF283747).copy(alpha = 0.5f)),
                startY = win.y,
                endY = win.y + win.h
            ),
            topLeft = Offset(win.x, win.y),
            size = Size(win.w, win.h)
        )
        // Vertical & horizontal iron bars
        val barCount = 4
        for (i in 1..barCount) {
            val bx = win.x + i * (win.w / (barCount + 1))
            drawLine(Color(0xFF1A1E24), Offset(bx, win.y), Offset(bx, win.y + win.h), 4.2f)
        }
        drawLine(Color(0xFF1A1E24), Offset(win.x, win.y + win.h * 0.5f), Offset(win.x + win.w, win.y + win.h * 0.5f), 4f)
        drawRect(Color(0xFF3E4752), Offset(win.x - 4f, win.y - 4f), Size(win.w + 8f, win.h + 8f), style = Stroke(3f))
    }

    // 4. Stencil prison cell number on back wall
    drawContext.canvas.nativeCanvas.apply {
        val paint = android.graphics.Paint().apply {
            color = android.graphics.Color.argb(46, 240, 236, 224)
            textSize = 44f
            isFakeBoldText = true
            isAntiAlias = true
            letterSpacing = 0.08f
        }
        drawText(details.stencilNumber, LEFT_WALL_X + 64f, 156f, paint)
    }

    // 5. Ventilation grates
    for (v in details.vents) {
        drawRoundRect(
            color = Color(0xFF14181D),
            topLeft = Offset(v.x, v.y),
            size = Size(v.w, v.h),
            cornerRadius = CornerRadius(3f, 3f)
        )
        for (s in 0..3) {
            val sy = v.y + 6f + s * 6f
            drawLine(Color(0xFF47515C), Offset(v.x + 5f, sy), Offset(v.x + v.w - 5f, sy), 2f)
        }
        drawRect(Color(0xFF353E47), Offset(v.x, v.y), Size(v.w, v.h), style = Stroke(2f))
    }

    // 6. Wall cracks
    for (c in details.cracks) {
        drawLine(Color.Black.copy(alpha = 0.42f), Offset(c.x1, c.y1), Offset(c.x2, c.y2), c.width, StrokeCap.Round)
        drawLine(Color.White.copy(alpha = 0.07f), Offset(c.x1 + 1f, c.y1 + 1f), Offset(c.x2 + 1f, c.y2 + 1f), 0.8f)
    }

    // 7. Scratched prisoner tally marks (||||)
    for (t in details.tallies) {
        for (i in 0 until t.count) {
            val tx = t.x + i * 7f
            drawLine(Color(0xFFDCD6C8).copy(alpha = 0.24f), Offset(tx, t.y), Offset(tx + 1f, t.y + 18f), 1.6f, StrokeCap.Round)
        }
        if (t.count >= 4) {
            drawLine(Color(0xFFDCD6C8).copy(alpha = 0.26f), Offset(t.x - 3f, t.y + 14f), Offset(t.x + t.count * 7f, t.y + 4f), 1.8f, StrokeCap.Round)
        }
    }

    // 8. Exposed rusted industrial plumbing pipes & valves
    for (pipe in details.pipes) {
        drawLine(Color(0xFF282E36), Offset(pipe.x1, pipe.y1), Offset(pipe.x2, pipe.y2), pipe.thickness + 3f, StrokeCap.Round)
        drawLine(Color(0xFF4F5964), Offset(pipe.x1, pipe.y1 - 1f), Offset(pipe.x2, pipe.y2 - 1f), pipe.thickness * 0.55f, StrokeCap.Round)
        if (pipe.hasValve) {
            val vx = (pipe.x1 + pipe.x2) * 0.5f
            val vy = (pipe.y1 + pipe.y2) * 0.5f
            drawCircle(Color(0xFF9C4034), radius = 9f, center = Offset(vx, vy), style = Stroke(3f))
            drawLine(Color(0xFF9C4034), Offset(vx - 8f, vy), Offset(vx + 8f, vy), 2f)
            drawLine(Color(0xFF9C4034), Offset(vx, vy - 8f), Offset(vx, vy + 8f), 2f)
        }
    }

    // 9. Electrical junction box + warning wire
    if (details.hasJunctionBox) {
        val jx = details.junctionX
        val jy = details.junctionY
        drawRoundRect(Color(0xFF2C323A), Offset(jx, jy), Size(28f, 34f), CornerRadius(3f, 3f))
        drawRect(Color(0xFF56606C), Offset(jx, jy), Size(28f, 34f), style = Stroke(1.8f))
        val blinkLed = sin(roomTime * 4f) > 0.3f
        drawCircle(if (blinkLed) palette.danger else Color(0xFF3A1F1F), radius = 3.2f, center = Offset(jx + 14f, jy + 10f))
        drawLine(Color(0xFF1A1D22), Offset(jx + 14f, jy), Offset(jx + 14f, CEIL_Y + 26f), 2.5f)
    }

    // 10. Iron wall shackle rings
    for (ring in details.rings) {
        drawCircle(Color(0xFF181C22), radius = 4.5f, center = Offset(ring.x, ring.y))
        drawCircle(Color(0xFF5A636E), radius = 9f, center = Offset(ring.x, ring.y + 8f), style = Stroke(2.6f))
    }

    // 11. Subtle corner cobwebs
    for (i in 0..3) {
        val r = 24f + i * 16f
        drawLine(Color.White.copy(alpha = 0.08f), Offset(LEFT_WALL_X, CEIL_Y + r), Offset(LEFT_WALL_X + r, CEIL_Y), 1f)
        drawLine(Color.White.copy(alpha = 0.08f), Offset(RIGHT_WALL_X, CEIL_Y + r), Offset(RIGHT_WALL_X - r, CEIL_Y), 1f)
    }

    // 12. Hanging swaying chains from ceiling
    for (ch in details.chains) {
        val sway = sin(roomTime * 1.1f + ch.phase) * 5f
        val links = (ch.length / 10f).toInt().coerceAtLeast(3)
        for (k in 0 until links) {
            val frac = k.toFloat() / links
            val cx = ch.x + sway * frac
            val cy = CEIL_Y + k * 10f
            drawOval(
                color = Color(0xFF565E68).copy(alpha = 0.65f),
                topLeft = Offset(cx - (if (k % 2 == 0) 3.5f else 1.8f), cy),
                size = Size(if (k % 2 == 0) 7f else 3.6f, 11f),
                style = Stroke(1.8f)
            )
        }
    }

    // 13. Overhead bare swinging cage-lamp casting warm glow cone
    val lampSway = sin(roomTime * 0.9f) * 6f
    val bulbX = details.lampX + lampSway
    val bulbY = CEIL_Y + 62f
    drawLine(Color(0xFF1A1D22), Offset(details.lampX, CEIL_Y), Offset(bulbX, bulbY - 8f), 2.5f)
    // Lamp cone
    val cone = Path().apply {
        moveTo(bulbX - 10f, bulbY)
        lineTo(bulbX + 10f, bulbY)
        lineTo(bulbX + 170f, FLOOR_Y)
        lineTo(bulbX - 170f, FLOOR_Y)
        close()
    }
    drawPath(
        path = cone,
        brush = Brush.verticalGradient(
            colors = listOf(palette.glow.copy(alpha = 0.14f), Color.Transparent),
            startY = bulbY,
            endY = FLOOR_Y
        )
    )
    drawCircle(palette.glow.copy(alpha = 0.35f), radius = 26f, center = Offset(bulbX, bulbY))
    drawCircle(palette.glow, radius = 6.5f, center = Offset(bulbX, bulbY))
    drawArc(
        color = Color(0xFF282E36),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(bulbX - 14f, bulbY - 12f),
        size = Size(28f, 18f)
    )

    // 14. Perimeter steel frame rivets & bolts
    for (b in details.bolts) {
        drawCircle(Color(0xFF12161B), radius = b.r + 0.8f, center = Offset(b.x + 1f, b.y + 1f))
        drawCircle(Color(0xFF636E7A), radius = b.r, center = Offset(b.x, b.y))
        drawCircle(Color.White.copy(alpha = 0.25f), radius = b.r * 0.4f, center = Offset(b.x - 0.8f, b.y - 0.8f))
    }

    // 15. Floor rubble pebbles & grit
    for (pb in details.pebbles) {
        drawCircle(Color(0xFF8C949E).copy(alpha = pb.alpha), radius = pb.r, center = Offset(pb.x, pb.y))
    }

    // 16. Drifting cell dust motes
    for (d in details.dust) {
        val dx = d.x + sin(roomTime * d.speed + d.phase) * 14f
        val dy = d.y + cos(roomTime * d.speed * 0.7f + d.phase) * 10f
        drawCircle(palette.glow.copy(alpha = 0.24f), radius = d.r, center = Offset(dx, dy))
    }

    // Subtle floor edge highlight seam (where steel floor plate meets wall)
    drawLine(
        color = Color.White.copy(alpha = 0.12f),
        start = Offset(LEFT_WALL_X, FLOOR_Y + 1f),
        end = Offset(RIGHT_WALL_X, FLOOR_Y + 1f),
        strokeWidth = 2f
    )
    // Heavy steel floor slab joint dividers
    for (i in 1..7) {
        val sx = LEFT_WALL_X + i * ((RIGHT_WALL_X - LEFT_WALL_X) / 8f)
        drawLine(Color.Black.copy(alpha = 0.35f), Offset(sx, FLOOR_Y), Offset(sx, FLOOR_Y + 68f), 2f)
    }
    // Outer wall vertical armor seams
    for (i in 1..5) {
        val sy = CEIL_Y + i * 78f
        drawLine(Color.Black.copy(alpha = 0.35f), Offset(0f, sy), Offset(LEFT_WALL_X, sy), 2f)
        drawLine(Color.Black.copy(alpha = 0.35f), Offset(RIGHT_WALL_X, sy), Offset(WORLD_W, sy), 2f)
    }
}
