package com.example.game

const val WORLD_W = 1000f
const val WORLD_H = 600f
const val FLOOR_Y = 528f
const val CEIL_Y = 54f
const val LEFT_WALL_X = 48f
const val RIGHT_WALL_X = 952f

const val PLAYER_W = 28f
const val PLAYER_H = 54f

enum class SpikeDir { UP, DOWN, LEFT, RIGHT }

enum class LevelTwist {
    NONE,
    EMPTY_START,            // Room 1: empty room, open door
    TIMED_DOOR,             // Door stays open only briefly after button press
    HOLD_BUTTON,            // Door stays open only while standing/crate on button
    PRESS_COUNT,            // Button must be pressed N times
    REVERSE_CONTROLS,       // Left <-> Right swapped
    LOW_GRAVITY,            // Floaty moon gravity
    GRAVITY_FLIP_ON_BTN,    // Pressing button toggles gravity direction!
    WRAP_AROUND_X,          // Walk through left/right walls
    DARKNESS_LANTERN,       // Room is dark except soft glow around player
    KEY_FLEE,               // Key gently slides away when player gets close unless cornered
    KEY_DROP_ON_BTN,        // Key drops from ceiling when button pressed
    SPIKES_TOGGLE_ON_BTN,   // Button toggles spikes active/hidden
    SPIKES_PHANTOM,         // Spikes look scary but are harmless!
    SPIKES_INVISIBLE,       // Spikes pulse briefly then fade
    DOOR_RUNAWAY,           // Door shifts left/right once when player approaches
    DOOR_TAP_TO_OPEN,       // Tap the door directly with finger!
    DIE_ONCE_TO_OPEN,       // Touching spike once unlocks the door!
    RESET_TO_OPEN,          // Pressing Reset button unlocks the door!
    MUTE_TO_OPEN,           // Muting sound ("тиша") unlocks the door!
    WAIT_STILL_TO_OPEN,     // Stand still for 2.5 seconds to open door!
    BOSS_FIGHT,             // Level 100: Full 2D platformer boss fight!
}

data class Platform(
    val id: String,
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val phaseGroup: Int = 0,          // 0=always solid, 1=solid when phase==false, 2=solid when phase==true
    val isInvisible: Boolean = false, // revealed gently when nearby
    val isBlinking: Boolean = false,
    val blinkOffset: Float = 0f,
    val blinkPeriod: Float = 3.0f,
    val moveDx: Float = 0f,
    val moveDy: Float = 0f,
    val moveSpeed: Float = 1.0f,
    val crumbleAfter: Float = 0f,     // >0: shakes and falls after standing
    // Runtime state
    val baseX: Float = x,
    val baseY: Float = y,
    val solidNow: Boolean = true,
    val revealAlpha: Float = if (isInvisible) 0f else 1f,
    val crumbleTimer: Float = 0f,
    val crumbled: Boolean = false,
)

data class SpikeStrip(
    val id: String,
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val dir: SpikeDir = SpikeDir.UP,
    val active: Boolean = true,
    val isPhantom: Boolean = false,
    val startsHidden: Boolean = false,
    val toggleByBtn: Boolean = false,
    val periodicPeriod: Float = 0f, // >0: rises and retracts rhythmically
    val periodicOffset: Float = 0f,
    val fadeWhenIdle: Boolean = false,
    val revealAlpha: Float = if (startsHidden) 0.12f else 1f,
    val popProgress: Float = if (active) 1f else 0f,
)

data class ButtonPad(
    val id: String,
    val x: Float,
    val y: Float, // bottom Y sitting on platform/floor
    val w: Float = 66f,
    val h: Float = 14f,
    val isCeiling: Boolean = false,
    val isDecoy: Boolean = false,
    val isPhaseSwitch: Boolean = false,
    val isGravitySwitch: Boolean = false,
    val isBossAttack: Boolean = false,
    val isPressed: Boolean = false,
    val pressCount: Int = 0,
    val wasPressedPrevFrame: Boolean = false,
)

data class KeyItem(
    val x: Float,
    val y: Float,
    val baseX: Float = x,
    val baseY: Float = y,
    val radius: Float = 16f,
    val collected: Boolean = false,
    val visible: Boolean = true,
    val dropping: Boolean = false,
    val vy: Float = 0f,
    val bobPhase: Float = 0f,
)

data class SpringPad(
    val id: String,
    val x: Float,
    val y: Float, // bottom Y sitting on floor/platform
    val w: Float = 56f,
    val h: Float = 16f,
    val power: Float = 860f,
    val bounceAnim: Float = 0f,
)

data class Portal(
    val id: Int,
    val x: Float,
    val y: Float,
    val radius: Float = 26f,
    val targetId: Int,
    val colorIndex: Int = 0,
)

data class Crate(
    val id: String,
    val x: Float,
    val y: Float,
    val w: Float = 44f,
    val h: Float = 44f,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val onGround: Boolean = false,
)

data class Door(
    val x: Float,
    val y: Float, // bottom Y on floor/platform
    val w: Float = 56f,
    val h: Float = 88f,
    val isOpen: Boolean = false,
    val openProgress: Float = 0f, // 0..1 smooth slide open
    val isCeiling: Boolean = false,
    val shiftedOnce: Boolean = false,
)

data class Particle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val life: Float,
    val maxLife: Float,
    val size: Float,
    val colorType: Int = 0, // 0=ink, 1=accent/gold, 2=danger, 3=surface
)

data class BossHazard(
    val id: Int,
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val telegraphTimer: Float = 0f, // >0: warning beam before drop/strike
    val life: Float = 5f,
    val kind: Int = 0, // 0=shockwave orb, 1=falling spike, 2=horizontal beam
)

data class BossRuntime(
    val x: Float = WORLD_W * 0.5f,
    val y: Float = 178f,
    val maxHp: Int = 300,
    val hp: Int = 300,
    val playerHearts: Int = 5,
    val maxHearts: Int = 5,
    val phase: Int = 1, // 1, 2, 3
    val attackTimer: Float = 1.6f,
    val buttonCooldown: Float = 1.2f,
    val activeAttackBtnIdx: Int = 0,
    val invulnTimer: Float = 0f,
    val hitFlash: Float = 0f,
    val beamActiveTimer: Float = 0f,
    val beamFromX: Float = WORLD_W * 0.5f,
    val beamFromY: Float = FLOOR_Y,
    val eyeSpin: Float = 0f,
    val defeated: Boolean = false,
    val failed: Boolean = false,
    val hazards: List<BossHazard> = emptyList(),
)

data class Stickman(
    val x: Float = 130f,
    val y: Float = FLOOR_Y - PLAYER_H,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val facingRight: Boolean = true,
    val onGround: Boolean = true,
    val coyoteTimer: Float = 0f,
    val jumpBufferTimer: Float = 0f,
    val runCycle: Float = 0f,
    val squashX: Float = 1f,
    val squashY: Float = 1f,
    val gravityDir: Float = 1f, // 1 = normal down, -1 = ceiling up
    val portalCooldown: Float = 0f,
    val hasKey: Boolean = false,
    val deadTimer: Float = 0f,
    val idleTimer: Float = 0f,
    val blinkTimer: Float = 2.4f,
)

data class RoomChapter(
    val index: Int,
    val startLevel: Int,
    val endLevel: Int,
    val name: String,
    val mechanicName: String,
    val description: String,
)

data class OneLevelDef(
    val level: Int,
    val title: String,
    val clue: String,
    val chapterIndex: Int,
    val spawnX: Float = 130f,
    val spawnY: Float = FLOOR_Y - PLAYER_H,
    val door: Door = Door(x = 856f, y = FLOOR_Y),
    val platforms: List<Platform> = emptyList(),
    val spikes: List<SpikeStrip> = emptyList(),
    val buttons: List<ButtonPad> = emptyList(),
    val key: KeyItem? = null,
    val springs: List<SpringPad> = emptyList(),
    val portals: List<Portal> = emptyList(),
    val crates: List<Crate> = emptyList(),
    val twist: LevelTwist = LevelTwist.NONE,
    val requiredPresses: Int = 1,
    val doorTimerSec: Float = 0f,
    val hintText: String = "",
    val gravityScale: Float = 1f,
    val speedScale: Float = 1f,
    val jumpScale: Float = 1f,
)

data class OneLevelUiState(
    val currentLevel: Int = 1,
    val maxUnlockedLevel: Int = 1,
    val completedLevels: Set<Int> = emptySet(),
    val deathCount: Int = 0,
    val levelDeaths: Int = 0,
    val isMuted: Boolean = false,
    val showAtlas: Boolean = false,
    val showHint: Boolean = false,
    val showVictory: Boolean = false,
    val chapterIntro: RoomChapter? = null,
    val roomTransitionAlpha: Float = 0f,
    val roomTime: Float = 0f,
    val levelCleared: Boolean = false,
    val doorTimerRemaining: Float = 0f,
    val phaseSwapped: Boolean = false,
    val screenShake: Float = 0f,
    val level: OneLevelDef = OneLevelDef(1, "Початок", "", 0, twist = LevelTwist.EMPTY_START),
    val player: Stickman = Stickman(),
    val platforms: List<Platform> = emptyList(),
    val spikes: List<SpikeStrip> = emptyList(),
    val buttons: List<ButtonPad> = emptyList(),
    val key: KeyItem? = null,
    val springs: List<SpringPad> = emptyList(),
    val portals: List<Portal> = emptyList(),
    val crates: List<Crate> = emptyList(),
    val door: Door = Door(x = 856f, y = FLOOR_Y),
    val particles: List<Particle> = emptyList(),
    val boss: BossRuntime? = null,
    val levelFlashMessage: String? = null,
)
