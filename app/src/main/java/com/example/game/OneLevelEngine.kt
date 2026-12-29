package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.audio.AmbientAudioEngine
import com.example.data.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

class OneLevelViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = GameRepository(application)
    val audio = AmbientAudioEngine()

    private val _uiState = MutableStateFlow(OneLevelUiState())
    val uiState: StateFlow<OneLevelUiState> = _uiState.asStateFlow()

    @Volatile var inputLeft: Boolean = false
    @Volatile var inputRight: Boolean = false
    @Volatile private var jumpQueued: Boolean = false

    private var hazardIdSeq = 1
    private var rng = Random(42)
    private var roomClearTimer = 0f

    init {
        val saved = repo.getCurrentLevel()
        val muted = repo.isMuted()
        audio.isMuted = muted
        audio.start()

        _uiState.update {
            it.copy(
                currentLevel = saved,
                maxUnlockedLevel = repo.getMaxUnlockedLevel(),
                completedLevels = repo.getCompletedLevels(),
                deathCount = repo.getTotalMoves(),
                isMuted = muted
            )
        }
        loadLevel(saved, showChapterIntro = false)
    }

    fun onAppPause() {
        inputLeft = false
        inputRight = false
        audio.onPause()
    }

    fun onAppResume() {
        audio.onResume()
    }

    fun pressJump() {
        jumpQueued = true
    }

    fun toggleMute() {
        val nextMuted = !_uiState.value.isMuted
        audio.isMuted = nextMuted
        repo.setMuted(nextMuted)
        _uiState.update { state ->
            // Meta twist Level 83: muting sound unlocks the door!
            val shouldOpen = state.level.twist == LevelTwist.MUTE_TO_OPEN && nextMuted
            if (shouldOpen) audio.playDoorOpen()
            state.copy(
                isMuted = nextMuted,
                door = if (shouldOpen) state.door.copy(isOpen = true) else state.door,
                levelFlashMessage = if (shouldOpen) "Настала тиша..." else state.levelFlashMessage
            )
        }
        if (!nextMuted) audio.playButtonClick()
    }

    fun openAtlas() {
        inputLeft = false
        inputRight = false
        _uiState.update { it.copy(showAtlas = true) }
    }

    fun closeAtlas() {
        _uiState.update { it.copy(showAtlas = false) }
    }

    fun toggleHint() {
        audio.playTap(3)
        _uiState.update { it.copy(showHint = !it.showHint) }
    }

    fun dismissChapterIntro() {
        val ch = _uiState.value.chapterIntro ?: return
        repo.markChapterIntroSeen(ch.index)
        _uiState.update { it.copy(chapterIntro = null) }
    }

    fun jumpToLevel(level: Int) {
        _uiState.update { it.copy(showAtlas = false, showVictory = false) }
        loadLevel(level.coerceIn(1, 100), showChapterIntro = true)
    }

    fun resetRoomByButton() {
        val s = _uiState.value
        audio.playButtonClick()
        // Meta twist Level 86: pressing Reset opens the door instead of resetting!
        if (s.level.twist == LevelTwist.RESET_TO_OPEN && !s.door.isOpen) {
            audio.playDoorOpen()
            _uiState.update {
                it.copy(
                    door = it.door.copy(isOpen = true),
                    levelFlashMessage = "Скидання спрацювало!"
                )
            }
            return
        }
        loadLevel(s.currentLevel, showChapterIntro = false, preserveDeaths = true)
    }

    fun tapWorldPoint(worldX: Float, worldY: Float) {
        val s = _uiState.value
        // Meta twist Level 81 & 90: tapping the door opens it!
        if (s.level.twist == LevelTwist.DOOR_TAP_TO_OPEN && !s.door.isOpen) {
            val d = s.door
            val top = if (d.isCeiling) d.y - d.h else d.y - d.h
            if (worldX in (d.x - 24f)..(d.x + d.w + 24f) &&
                worldY in (top - 24f)..(d.y + 24f)
            ) {
                audio.playDoorOpen()
                _uiState.update {
                    it.copy(
                        door = it.door.copy(isOpen = true),
                        particles = it.particles + spawnBurst(d.x + d.w / 2f, d.y - d.h / 2f, 16, 1)
                    )
                }
            }
        }
    }

    fun retryBoss() {
        loadLevel(100, showChapterIntro = false)
    }

    private fun loadLevel(level: Int, showChapterIntro: Boolean, preserveDeaths: Boolean = false) {
        val def = OneLevelCatalog.levelDef(level)
        repo.setCurrentLevel(level)
        audio.setChapter(def.chapterIndex, boss = level == 100, victory = false)
        roomClearTimer = 0f
        jumpQueued = false

        val seen = repo.getSeenChapterIntros()
        val isChapterBoundary = level in listOf(11, 21, 31, 41, 51, 61, 71, 81, 91, 100)
        val intro = if (showChapterIntro && isChapterBoundary && def.chapterIndex !in seen) {
            OneLevelCatalog.chapterForLevel(level)
        } else null

        val dieUnlockAlready = preserveDeaths && def.twist == LevelTwist.DIE_ONCE_TO_OPEN && _uiState.value.levelDeaths > 0
        val startDoor = if (dieUnlockAlready) def.door.copy(isOpen = true) else def.door

        _uiState.update {
            it.copy(
                currentLevel = level,
                maxUnlockedLevel = repo.getMaxUnlockedLevel(),
                completedLevels = repo.getCompletedLevels(),
                levelDeaths = if (preserveDeaths) it.levelDeaths else 0,
                level = def,
                showHint = false,
                showVictory = false,
                chapterIntro = intro,
                roomTime = 0f,
                levelCleared = false,
                doorTimerRemaining = 0f,
                phaseSwapped = false,
                screenShake = 0f,
                roomTransitionAlpha = 0.85f,
                levelFlashMessage = null,
                player = Stickman(x = def.spawnX, y = def.spawnY),
                platforms = def.platforms,
                spikes = def.spikes,
                buttons = def.buttons,
                key = def.key,
                springs = def.springs,
                portals = def.portals,
                crates = def.crates,
                door = startDoor,
                particles = emptyList(),
                boss = if (level == 100) BossRuntime(activeAttackBtnIdx = 0) else null,
            )
        }
    }

    /**
     * Fixed-timestep physics update driven cleanly by Compose withFrameNanos.
     */
    fun step(rawDt: Float) {
        val dt = rawDt.coerceIn(0.001f, 0.033f)
        val s = _uiState.value
        if (s.showAtlas || s.chapterIntro != null || s.showVictory) return

        val roomTime = s.roomTime + dt
        val transAlpha = (s.roomTransitionAlpha - dt * 2.8f).coerceAtLeast(0f)
        val shake = (s.screenShake - dt * 24f).coerceAtLeast(0f)

        // Update particles
        val nextParticles = s.particles.mapNotNull { p ->
            val nl = p.life - dt
            if (nl <= 0f) null
            else p.copy(
                x = p.x + p.vx * dt,
                y = p.y + p.vy * dt,
                vy = p.vy + 420f * dt,
                life = nl
            )
        }

        // Advance room clear transition
        if (s.levelCleared) {
            roomClearTimer += dt
            val dOpen = (s.door.openProgress + dt * 3.5f).coerceIn(0f, 1f)
            _uiState.update {
                it.copy(
                    roomTime = roomTime,
                    roomTransitionAlpha = (roomClearTimer / 0.65f).coerceIn(0f, 1f),
                    door = it.door.copy(openProgress = dOpen),
                    particles = nextParticles
                )
            }
            if (roomClearTimer >= 0.65f) {
                if (s.currentLevel < 100) {
                    loadLevel(s.currentLevel + 1, showChapterIntro = true)
                } else {
                    _uiState.update { it.copy(showVictory = true) }
                }
            }
            return
        }

        var player = s.player
        var door = s.door
        var platforms = s.platforms
        var spikes = s.spikes
        var buttons = s.buttons
        var key = s.key
        var springs = s.springs
        var crates = s.crates
        var doorTimer = s.doorTimerRemaining
        var phaseSwapped = s.phaseSwapped
        var particles = nextParticles
        var boss = s.boss
        var newShake = shake
        var flashMsg = s.levelFlashMessage

        // Respawn countdown after spike death
        if (player.deadTimer > 0f) {
            val nd = player.deadTimer - dt
            if (nd <= 0f) {
                val dieUnlock = s.level.twist == LevelTwist.DIE_ONCE_TO_OPEN
                val resetDoor = if (dieUnlock) s.level.door.copy(isOpen = true) else s.level.door
                if (dieUnlock) {
                    audio.playDoorOpen()
                    flashMsg = "Шлях відкрито!"
                }
                _uiState.update {
                    it.copy(
                        roomTime = roomTime,
                        player = Stickman(x = s.level.spawnX, y = s.level.spawnY),
                        crates = s.level.crates,
                        platforms = s.level.platforms,
                        buttons = s.level.buttons,
                        key = if (dieUnlock) s.level.key else s.level.key,
                        door = resetDoor,
                        particles = particles,
                        screenShake = newShake,
                        levelFlashMessage = flashMsg
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        roomTime = roomTime,
                        player = player.copy(deadTimer = nd),
                        particles = particles,
                        screenShake = newShake
                    )
                }
            }
            return
        }

        // Smooth door opening animation
        val targetOpen = if (door.isOpen) 1f else 0f
        door = door.copy(openProgress = door.openProgress + (targetOpen - door.openProgress) * min(1f, dt * 8f))

        // Update moving, blinking, invisible & crumbling platforms
        platforms = platforms.map { p ->
            var nx = p.x
            var ny = p.y
            if (p.moveDx != 0f || p.moveDy != 0f) {
                val wave = (sin(roomTime * p.moveSpeed) * 0.5f + 0.5f)
                nx = p.baseX + p.moveDx * wave
                ny = p.baseY + p.moveDy * wave
            }
            var solid = when (p.phaseGroup) {
                1 -> !phaseSwapped
                2 -> phaseSwapped
                else -> true
            }
            if (p.isBlinking) {
                val cyc = ((roomTime + p.blinkOffset) % p.blinkPeriod) / p.blinkPeriod
                solid = solid && cyc < 0.62f
            }
            var reveal = if (p.isInvisible) {
                val dist = abs((player.x + PLAYER_W / 2f) - (nx + p.w / 2f)) +
                    abs((player.y + PLAYER_H / 2f) - (ny + p.h / 2f))
                val target = if (dist < 175f) 0.92f else 0.08f
                p.revealAlpha + (target - p.revealAlpha) * min(1f, dt * 5f)
            } else {
                if (solid && !p.crumbled) 1f else 0.2f
            }
            var cTimer = p.crumbleTimer
            var crumbled = p.crumbled
            if (p.crumbleAfter > 0f && !crumbled) {
                val standingOn = player.onGround &&
                    player.x + PLAYER_W > nx + 4f && player.x < nx + p.w - 4f &&
                    abs((player.y + PLAYER_H) - ny) < 6f
                if (standingOn || cTimer > 0f) {
                    cTimer += dt
                    if (cTimer >= p.crumbleAfter) {
                        crumbled = true
                        solid = false
                        particles = particles + spawnBurst(nx + p.w / 2f, ny + p.h / 2f, 10, 0)
                    }
                }
            }
            p.copy(x = nx, y = ny, solidNow = solid && !crumbled, revealAlpha = reveal, crumbleTimer = cTimer, crumbled = crumbled)
        }

        // Periodic & fading spikes
        spikes = spikes.map { sp ->
            var active = sp.active
            if (sp.periodicPeriod > 0f) {
                val cyc = ((roomTime + sp.periodicOffset) % sp.periodicPeriod) / sp.periodicPeriod
                active = cyc < 0.55f
            }
            val popTarget = if (active) 1f else 0.08f
            val pop = sp.popProgress + (popTarget - sp.popProgress) * min(1f, dt * 10f)
            var rev = sp.revealAlpha
            if (sp.fadeWhenIdle) {
                val dist = abs((player.x + PLAYER_W / 2f) - (sp.x + sp.w / 2f))
                val target = if (dist < 140f) 1f else 0.1f
                rev += (target - rev) * min(1f, dt * 6f)
            }
            sp.copy(active = active, popProgress = pop, revealAlpha = rev)
        }

        // Update springs bounce decay
        springs = springs.map { it.copy(bounceAnim = (it.bounceAnim - dt * 5f).coerceAtLeast(0f)) }

        // Player horizontal input (supports Reverse Controls twist)
        val rawDir = (if (inputRight) 1f else 0f) - (if (inputLeft) 1f else 0f)
        val moveDir = if (s.level.twist == LevelTwist.REVERSE_CONTROLS) -rawDir else rawDir
        val maxSpeed = 315f * s.level.speedScale
        val targetVx = moveDir * maxSpeed
        val accel = if (player.onGround) 2400f else 1600f
        var vx = if (abs(targetVx - player.vx) < accel * dt) targetVx
        else player.vx + (if (targetVx > player.vx) accel * dt else -accel * dt)

        val facingRight = when {
            moveDir > 0f -> true
            moveDir < 0f -> false
            else -> player.facingRight
        }

        // Jump buffering & Coyote time
        var jumpBuf = if (jumpQueued) { jumpQueued = false; 0.12f } else (player.jumpBufferTimer - dt).coerceAtLeast(0f)
        var coyote = if (player.onGround) 0.11f else (player.coyoteTimer - dt).coerceAtLeast(0f)

        val gravity = 1850f * s.level.gravityScale * player.gravityDir
        var vy = player.vy
        var squashX = player.squashX + (1f - player.squashX) * min(1f, dt * 11f)
        var squashY = player.squashY + (1f - player.squashY) * min(1f, dt * 11f)

        if (jumpBuf > 0f && coyote > 0f) {
            vy = -660f * s.level.jumpScale * player.gravityDir
            jumpBuf = 0f
            coyote = 0f
            squashX = 0.78f
            squashY = 1.24f
            audio.playJump()
            particles = particles + spawnBurst(player.x + PLAYER_W / 2f, if (player.gravityDir > 0) player.y + PLAYER_H else player.y, 5, 0)
        }

        vy = (vy + gravity * dt).coerceIn(-980f, 980f)

        // Move X & resolve solid X collisions (walls, solid platforms, crates)
        var px = player.x + vx * dt
        val py = player.y
        if (s.level.twist == LevelTwist.WRAP_AROUND_X) {
            if (px + PLAYER_W < LEFT_WALL_X) px = RIGHT_WALL_X - PLAYER_W
            if (px > RIGHT_WALL_X) px = LEFT_WALL_X
        } else {
            if (px < LEFT_WALL_X) { px = LEFT_WALL_X; vx = 0f }
            if (px + PLAYER_W > RIGHT_WALL_X) { px = RIGHT_WALL_X - PLAYER_W; vx = 0f }
        }

        for (p in platforms) {
            if (!p.solidNow) continue
            if (rectsOverlap(px, py + 2f, PLAYER_W, PLAYER_H - 4f, p.x, p.y, p.w, p.h)) {
                if (vx > 0f) px = p.x - PLAYER_W
                else if (vx < 0f) px = p.x + p.w
                vx = 0f
            }
        }

        // Pushable crates physics
        crates = crates.map { c ->
            var cx = c.x
            var cvx = 0f
            var cvy = (c.vy + 1600f * dt).coerceAtMost(800f)
            if (rectsOverlap(px, py + 4f, PLAYER_W, PLAYER_H - 8f, cx, c.y, c.w, c.h)) {
                if (px + PLAYER_W / 2f < cx + c.w / 2f && moveDir > 0f) {
                    cx = px + PLAYER_W
                    cvx = 120f
                } else if (px + PLAYER_W / 2f > cx + c.w / 2f && moveDir < 0f) {
                    cx = px - c.w
                    cvx = -120f
                }
            }
            cx = cx.coerceIn(LEFT_WALL_X, RIGHT_WALL_X - c.w)
            var cy = c.y + cvy * dt
            var onG = false
            if (cy + c.h >= FLOOR_Y) {
                cy = FLOOR_Y - c.h
                cvy = 0f
                onG = true
            }
            for (p in platforms) {
                if (!p.solidNow) continue
                if (rectsOverlap(cx, cy, c.w, c.h, p.x, p.y, p.w, p.h) && cvy >= 0f) {
                    cy = p.y - c.h
                    cvy = 0f
                    onG = true
                }
            }
            c.copy(x = cx, y = cy, vx = cvx, vy = cvy, onGround = onG)
        }

        // Move Y & resolve solid Y collisions
        var nextY = py + vy * dt
        var onGround = false
        val wasOnGround = player.onGround

        if (player.gravityDir > 0f) {
            if (nextY + PLAYER_H >= FLOOR_Y) {
                nextY = FLOOR_Y - PLAYER_H
                vy = 0f
                onGround = true
            }
            if (nextY < CEIL_Y) {
                nextY = CEIL_Y
                vy = 0f
            }
        } else {
            // Inverted ceiling gravity
            if (nextY <= CEIL_Y) {
                nextY = CEIL_Y
                vy = 0f
                onGround = true
            }
            if (nextY + PLAYER_H > FLOOR_Y) {
                nextY = FLOOR_Y - PLAYER_H
                vy = 0f
            }
        }

        for (p in platforms) {
            if (!p.solidNow) continue
            if (rectsOverlap(px + 2f, nextY, PLAYER_W - 4f, PLAYER_H, p.x, p.y, p.w, p.h)) {
                if (player.gravityDir > 0f) {
                    if (vy >= 0f && py + PLAYER_H <= p.y + 18f) {
                        nextY = p.y - PLAYER_H
                        vy = 0f
                        onGround = true
                    } else if (vy < 0f && py >= p.y + p.h - 18f) {
                        nextY = p.y + p.h
                        vy = 0f
                    }
                } else {
                    if (vy <= 0f && py >= p.y + p.h - 18f) {
                        nextY = p.y + p.h
                        vy = 0f
                        onGround = true
                    } else if (vy > 0f && py + PLAYER_H <= p.y + 18f) {
                        nextY = p.y - PLAYER_H
                        vy = 0f
                    }
                }
            }
        }

        // Stand on crates
        for (c in crates) {
            if (rectsOverlap(px + 2f, nextY, PLAYER_W - 4f, PLAYER_H, c.x, c.y, c.w, c.h)) {
                if (vy >= 0f && py + PLAYER_H <= c.y + 18f) {
                    nextY = c.y - PLAYER_H
                    vy = 0f
                    onGround = true
                }
            }
        }

        if (!wasOnGround && onGround) {
            squashX = 1.18f
            squashY = 0.84f
        }

        // Springs bounce
        springs = springs.map { sp ->
            if (rectsOverlap(px, nextY, PLAYER_W, PLAYER_H, sp.x, sp.y - sp.h - 4f, sp.w, sp.h + 4f) &&
                vy >= 0f
            ) {
                vy = -sp.power
                onGround = false
                squashX = 0.72f
                squashY = 1.32f
                audio.playSpring()
                particles = particles + spawnBurst(sp.x + sp.w / 2f, sp.y - sp.h, 9, 1)
                sp.copy(bounceAnim = 1f)
            } else sp
        }

        // Portals teleport
        var portalCd = (player.portalCooldown - dt).coerceAtLeast(0f)
        if (portalCd <= 0f && s.portals.isNotEmpty()) {
            val pcx = px + PLAYER_W / 2f
            val pcy = nextY + PLAYER_H / 2f
            for (pt in s.portals) {
                val dx = pcx - pt.x
                val dy = pcy - pt.y
                if (dx * dx + dy * dy < (pt.radius + 14f) * (pt.radius + 14f)) {
                    val target = s.portals.firstOrNull { it.id == pt.targetId }
                    if (target != null) {
                        px = target.x - PLAYER_W / 2f
                        nextY = target.y - PLAYER_H / 2f
                        portalCd = 0.55f
                        audio.playPortal()
                        particles = particles + spawnBurst(pt.x, pt.y, 12, 1) + spawnBurst(target.x, target.y, 12, 1)
                        break
                    }
                }
            }
        }

        // Wait-still meta twist (Level 84)
        val idleTime = if (abs(vx) < 8f && abs(vy) < 8f) player.idleTimer + dt else 0f
        if (s.level.twist == LevelTwist.WAIT_STILL_TO_OPEN && !door.isOpen && idleTime >= 2.5f) {
            door = door.copy(isOpen = true)
            audio.playDoorOpen()
            flashMsg = "Тиша відчинила двері!"
        }

        // Runaway door twist (Level 82, 94)
        if (s.level.twist == LevelTwist.DOOR_RUNAWAY && !door.shiftedOnce) {
            if (abs((px + PLAYER_W / 2f) - (door.x + door.w / 2f)) < 115f) {
                door = door.copy(x = 220f, shiftedOnce = true)
                audio.playPortal()
                particles = particles + spawnBurst(820f, FLOOR_Y - 40f, 12, 1)
                flashMsg = "Ой, втекли!"
            }
        }

        // Buttons logic
        var gravDir = player.gravityDir
        var holdAnyPressed = false
        val isBossMode = s.level.twist == LevelTwist.BOSS_FIGHT
        buttons = buttons.mapIndexed { idx, btn ->
            val topY = if (btn.isCeiling) btn.y - btn.h else btn.y - btn.h
            val playerHits = rectsOverlap(px, nextY, PLAYER_W, PLAYER_H, btn.x, topY - 4f, btn.w, btn.h + 8f)
            val crateHits = crates.any { rectsOverlap(it.x, it.y, it.w, it.h, btn.x, topY - 2f, btn.w, btn.h + 4f) }
            val pressedNow = playerHits || crateHits
            val justPressed = pressedNow && !btn.wasPressedPrevFrame

            if (pressedNow && !btn.isDecoy && !btn.isBossAttack) {
                holdAnyPressed = true
            }

            var pCount = btn.pressCount
            if (justPressed) {
                if (btn.isBossAttack) {
                    if (boss != null && !boss.defeated && !boss.failed &&
                        boss.buttonCooldown <= 0f && idx == boss.activeAttackBtnIdx
                    ) {
                        val nextHp = (boss.hp - 100).coerceAtLeast(0)
                        val nextPhase = when {
                            nextHp <= 0 -> 3
                            nextHp <= 100 -> 3
                            nextHp <= 200 -> 2
                            else -> 1
                        }
                        audio.playBossBeam()
                        newShake = 14f
                        particles = particles + spawnBurst(boss.x, boss.y, 26, 1)
                        val nextIdx = (idx + 1 + rng.nextInt(2)) % buttons.size
                        boss = boss.copy(
                            hp = nextHp,
                            phase = nextPhase,
                            hitFlash = 1f,
                            beamActiveTimer = 0.45f,
                            beamFromX = btn.x + btn.w / 2f,
                            beamFromY = btn.y - btn.h,
                            buttonCooldown = 3.2f,
                            activeAttackBtnIdx = nextIdx,
                            defeated = nextHp <= 0,
                            hazards = if (nextHp <= 0) emptyList() else boss.hazards
                        )
                        if (nextHp <= 0) {
                            audio.playBossVictory()
                            audio.setChapter(0, boss = false, victory = true)
                            repo.markCompleted(100)
                            repo.setBossDefeated(true)
                            door = door.copy(isOpen = true)
                            flashMsg = "Вартового Тиші переможено!"
                        }
                    }
                } else if (btn.isDecoy) {
                    audio.playError()
                } else if (btn.isPhaseSwitch) {
                    phaseSwapped = !phaseSwapped
                    audio.playButtonClick()
                } else if (btn.isGravitySwitch) {
                    gravDir = -gravDir
                    vy = 140f * gravDir
                    audio.playSpring()
                } else {
                    pCount++
                    audio.playButtonClick()
                    if (s.level.twist == LevelTwist.KEY_DROP_ON_BTN && key != null && !key.collected) {
                        key = key.copy(dropping = true)
                    }
                    if (s.level.twist == LevelTwist.SPIKES_TOGGLE_ON_BTN) {
                        spikes = spikes.map { if (it.toggleByBtn) it.copy(active = !it.active) else it }
                    }
                    if (s.level.twist == LevelTwist.TIMED_DOOR && s.level.doorTimerSec > 0f) {
                        door = door.copy(isOpen = true)
                        doorTimer = s.level.doorTimerSec
                        audio.playDoorOpen()
                    } else if (s.level.twist == LevelTwist.PRESS_COUNT) {
                        if (pCount >= s.level.requiredPresses && !door.isOpen) {
                            door = door.copy(isOpen = true)
                            audio.playDoorOpen()
                        }
                    } else if (s.level.twist != LevelTwist.HOLD_BUTTON) {
                        val needKey = s.level.key != null
                        if ((!needKey || player.hasKey) && !door.isOpen) {
                            door = door.copy(isOpen = true)
                            audio.playDoorOpen()
                        }
                    }
                }
            }
            btn.copy(isPressed = pressedNow, pressCount = pCount, wasPressedPrevFrame = pressedNow)
        }

        if (s.level.twist == LevelTwist.HOLD_BUTTON) {
            if (holdAnyPressed && !door.isOpen) {
                door = door.copy(isOpen = true)
                audio.playDoorOpen()
            } else if (!holdAnyPressed && door.isOpen) {
                door = door.copy(isOpen = false)
            }
        }

        if (doorTimer > 0f) {
            doorTimer = (doorTimer - dt).coerceAtLeast(0f)
            if (doorTimer <= 0f) door = door.copy(isOpen = false)
        }

        // Key physics & collection (including fleeing key twist!)
        var hasKey = player.hasKey
        if (key != null && !key.collected) {
            var kx = key.x
            var ky = key.y + sin(roomTime * 3.5f) * 6f * dt
            var kvy = key.vy
            if (key.dropping) {
                kvy += 900f * dt
                ky = key.y + kvy * dt
                if (ky >= FLOOR_Y - 26f) {
                    ky = FLOOR_Y - 26f
                    kvy = 0f
                }
            }
            if (s.level.twist == LevelTwist.KEY_FLEE) {
                val dist = abs((px + PLAYER_W / 2f) - kx)
                if (dist < 165f && abs((nextY + PLAYER_H / 2f) - ky) < 110f) {
                    val push = if (px + PLAYER_W / 2f < kx) 1f else -1f
                    kx = (kx + push * 265f * dt).coerceIn(LEFT_WALL_X + 26f, RIGHT_WALL_X - 26f)
                }
            }
            val dx = (px + PLAYER_W / 2f) - kx
            val dy = (nextY + PLAYER_H / 2f) - ky
            if (dx * dx + dy * dy < (key.radius + 24f) * (key.radius + 24f)) {
                hasKey = true
                key = key.copy(collected = true)
                audio.playKeyPickup()
                particles = particles + spawnBurst(kx, ky, 14, 1)
                val needsBtn = buttons.any { !it.isDecoy && !it.isPhaseSwitch && !it.isGravitySwitch && !it.isBossAttack }
                val btnDone = !needsBtn || buttons.any { it.pressCount > 0 || it.isPressed }
                if (btnDone && !door.isOpen && s.level.twist != LevelTwist.DOOR_TAP_TO_OPEN && !isBossMode) {
                    door = door.copy(isOpen = true)
                    audio.playDoorOpen()
                }
            } else {
                key = key.copy(x = kx, y = ky, vy = kvy)
            }
        }

        // Check spike collisions (generous 6-unit hitbox forgiveness!)
        var died = false
        for (sp in spikes) {
            if (!sp.active || sp.isPhantom || sp.popProgress < 0.55f) continue
            if (rectsOverlap(px + 6f, nextY + 6f, PLAYER_W - 12f, PLAYER_H - 10f, sp.x + 5f, sp.y + 6f, sp.w - 10f, sp.h - 6f)) {
                died = true
                break
            }
        }

        // Level 100 Boss AI & Attack Patterns
        if (boss != null && !boss.defeated && !boss.failed) {
            val invuln = (boss.invulnTimer - dt).coerceAtLeast(0f)
            val bFlash = (boss.hitFlash - dt * 2.8f).coerceAtLeast(0f)
            val bBeam = (boss.beamActiveTimer - dt).coerceAtLeast(0f)
            val btnCd = (boss.buttonCooldown - dt).coerceAtLeast(0f)
            val bX = WORLD_W * 0.5f + sin(roomTime * (0.8f + boss.phase * 0.25f)) * 180f
            val bY = 178f + cos(roomTime * 1.4f) * 20f

            var nextHazards = boss.hazards.mapNotNull { h ->
                val nl = h.life - dt
                if (nl <= 0f) null
                else if (h.telegraphTimer > 0f) {
                    h.copy(telegraphTimer = h.telegraphTimer - dt, life = nl)
                } else {
                    h.copy(x = h.x + h.vx * dt, y = h.y + h.vy * dt, life = nl)
                }
            }

            var atkT = boss.attackTimer - dt
            if (atkT <= 0f) {
                atkT = when (boss.phase) {
                    1 -> 2.4f
                    2 -> 1.85f
                    else -> 1.45f
                }
                val roll = rng.nextInt(if (boss.phase == 1) 2 else 3)
                if (roll == 0) {
                    // Ground shockwave orbs from left & right of Boss
                    val spd = 210f + boss.phase * 45f
                    nextHazards = nextHazards +
                        BossHazard(hazardIdSeq++, bX - 24f, FLOOR_Y - 26f, 28f, 28f, vx = -spd, life = 4.5f, kind = 0) +
                        BossHazard(hazardIdSeq++, bX + 24f, FLOOR_Y - 26f, 28f, 28f, vx = spd, life = 4.5f, kind = 0)
                } else if (roll == 1) {
                    // Falling spike telegraphs near player
                    val dropCount = boss.phase + 1
                    repeat(dropCount) { i ->
                        val tx = (px + (i - dropCount / 2f) * 115f).coerceIn(LEFT_WALL_X + 30f, RIGHT_WALL_X - 50f)
                        nextHazards = nextHazards + BossHazard(
                            id = hazardIdSeq++,
                            x = tx, y = CEIL_Y + 12f, w = 26f, h = 42f,
                            vy = 470f + boss.phase * 40f,
                            telegraphTimer = 0.78f,
                            life = 2.8f, kind = 1
                        )
                    }
                } else {
                    // Mid-air sweeping orb
                    val fromLeft = rng.nextBoolean()
                    nextHazards = nextHazards + BossHazard(
                        id = hazardIdSeq++,
                        x = if (fromLeft) LEFT_WALL_X + 10f else RIGHT_WALL_X - 40f,
                        y = 338f, w = 34f, h = 34f,
                        vx = (if (fromLeft) 1f else -1f) * (250f + boss.phase * 35f),
                        life = 4.8f, kind = 2
                    )
                }
            }

            // Check player hit by boss hazards
            var hearts = boss.playerHearts
            var newInvuln = invuln
            if (newInvuln <= 0f) {
                for (h in nextHazards) {
                    if (h.telegraphTimer > 0f) continue
                    if (rectsOverlap(px + 6f, nextY + 6f, PLAYER_W - 12f, PLAYER_H - 10f, h.x + 4f, h.y + 4f, h.w - 8f, h.h - 8f)) {
                        hearts--
                        newInvuln = 1.25f
                        newShake = 12f
                        audio.playDeath()
                        particles = particles + spawnBurst(px + PLAYER_W / 2f, nextY + PLAYER_H / 2f, 16, 2)
                        break
                    }
                }
            }

            boss = boss.copy(
                x = bX, y = bY,
                attackTimer = atkT,
                buttonCooldown = btnCd,
                invulnTimer = newInvuln,
                hitFlash = bFlash,
                beamActiveTimer = bBeam,
                eyeSpin = boss.eyeSpin + dt * (1.2f + boss.phase * 0.6f),
                playerHearts = hearts.coerceAtLeast(0),
                failed = hearts <= 0,
                hazards = nextHazards
            )
        }

        if (died) {
            audio.playDeath()
            repo.addMoves(1)
            newShake = 10f
            particles = particles + spawnBurst(px + PLAYER_W / 2f, nextY + PLAYER_H / 2f, 20, 2)
            _uiState.update {
                it.copy(
                    roomTime = roomTime,
                    deathCount = it.deathCount + 1,
                    levelDeaths = it.levelDeaths + 1,
                    player = player.copy(x = px, y = nextY, deadTimer = 0.52f),
                    particles = particles,
                    screenShake = newShake,
                    roomTransitionAlpha = transAlpha
                )
            }
            return
        }

        // Check entering the OPEN door!
        val doorTop = door.y - door.h
        var cleared = false
        if (door.isOpen && rectsOverlap(px + 4f, nextY + 4f, PLAYER_W - 8f, PLAYER_H - 8f, door.x + 8f, doorTop + 8f, door.w - 16f, door.h - 8f)) {
            cleared = true
            repo.markCompleted(s.currentLevel)
            if (s.currentLevel == 100) audio.playBossVictory() else audio.playLevelComplete()
            particles = particles + spawnBurst(door.x + door.w / 2f, door.y - door.h / 2f, 24, 1)
        }

        val runCycle = if (onGround && abs(vx) > 20f) player.runCycle + dt * (abs(vx) / 28f) else 0f
        val blink = (player.blinkTimer - dt).let { if (it <= -0.14f) 2.5f + rng.nextFloat() * 1.8f else it }

        _uiState.update {
            it.copy(
                roomTime = roomTime,
                roomTransitionAlpha = transAlpha,
                levelCleared = cleared,
                completedLevels = if (cleared) repo.getCompletedLevels() else it.completedLevels,
                maxUnlockedLevel = if (cleared) repo.getMaxUnlockedLevel() else it.maxUnlockedLevel,
                doorTimerRemaining = doorTimer,
                phaseSwapped = phaseSwapped,
                screenShake = newShake,
                levelFlashMessage = flashMsg,
                player = player.copy(
                    x = px, y = nextY, vx = vx, vy = vy,
                    facingRight = facingRight, onGround = onGround,
                    coyoteTimer = coyote, jumpBufferTimer = jumpBuf,
                    runCycle = runCycle, squashX = squashX, squashY = squashY,
                    gravityDir = gravDir, portalCooldown = portalCd,
                    hasKey = hasKey, idleTimer = idleTime, blinkTimer = blink
                ),
                platforms = platforms,
                spikes = spikes,
                buttons = buttons,
                key = key,
                springs = springs,
                crates = crates,
                door = door,
                particles = particles,
                boss = boss,
            )
        }
    }

    private fun rectsOverlap(ax: Float, ay: Float, aw: Float, ah: Float, bx: Float, by: Float, bw: Float, bh: Float): Boolean =
        ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by

    private fun spawnBurst(x: Float, y: Float, count: Int, colorType: Int): List<Particle> =
        List(count) { i ->
            val ang = (i.toFloat() / count) * 2f * PI.toFloat() + rng.nextFloat() * 0.4f
            val spd = 80f + rng.nextFloat() * 210f
            val life = 0.35f + rng.nextFloat() * 0.4f
            Particle(
                x = x, y = y,
                vx = cos(ang) * spd,
                vy = sin(ang) * spd - 60f,
                life = life, maxLife = life,
                size = 3.5f + rng.nextFloat() * 4f,
                colorType = colorType
            )
        }

    override fun onCleared() {
        super.onCleared()
        audio.release()
    }
}
