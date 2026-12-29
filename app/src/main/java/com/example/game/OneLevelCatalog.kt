package com.example.game

object OneLevelCatalog {

    val chapters: List<RoomChapter> = listOf(
        RoomChapter(0, 1, 10, "Початок", "Основи й двері", "Пуста кімната поступово оживає: біжи, стрибай через шипи, натискай кнопки та шукай ключ."),
        RoomChapter(1, 11, 20, "Кнопка", "Пастки й таймери", "Тепер кнопки керують дверима на час, кількістю натискань, шипами та пастками."),
        RoomChapter(2, 21, 30, "Ключ", "Секрети ключа", "Ключі ховаються, падають зі стелі й навіть намагаються втекти від тебе."),
        RoomChapter(3, 31, 40, "Гравітація", "Пружини й інверсія", "Додано пружні батути, низьку гравітацію та кнопку перевороту гравітації!"),
        RoomChapter(4, 41, 50, "Тінь", "Ілюзії", "З'являються фантомні шипи, невидимі й миготливі платформи та інверсія керування."),
        RoomChapter(5, 51, 60, "Портал", "Телепорти", "Входь у сяючі портали, щоб миттєво переноситися крізь стіни кімнати."),
        RoomChapter(6, 61, 70, "Темрява", "Ліхтар", "Світло гасне! Лише теплий ореол навколо чоловічка відкриває шипи й шлях."),
        RoomChapter(7, 71, 80, "Механіка", "Ліфти й перемикачі", "Рухомі платформи, ящики для кнопок та фазові блоки, що перемикаються."),
        RoomChapter(8, 81, 90, "Хитрощі", "Трюки «One Level»", "Нестандартні головоломки: торкнись дверей, вимкни звук, завмри або натисни «Скинути»!"),
        RoomChapter(9, 91, 99, "Випробування", "Синтез", "Останні кімнати поєднують портали, пружини, гравітацію, фази й темряву."),
        RoomChapter(10, 100, 100, "Вартовий Тиші", "Фінальний Бос", "Ухиляйся від атак боса й стрибай на золоту кнопку атаки, щоб розбити всі 3 печатки!"),
    )

    fun chapterForLevel(level: Int): RoomChapter {
        val l = level.coerceIn(1, 100)
        return when {
            l == 100 -> chapters[10]
            l >= 91 -> chapters[9]
            else -> chapters[(l - 1) / 10]
        }
    }

    private fun floorBtn(id: String, x: Float, w: Float = 66f, isPhase: Boolean = false, isGrav: Boolean = false, isDecoy: Boolean = false) =
        ButtonPad(id = id, x = x, y = FLOOR_Y, w = w, isPhaseSwitch = isPhase, isGravitySwitch = isGrav, isDecoy = isDecoy)

    private fun floorSpikes(id: String, x: Float, w: Float, active: Boolean = true, toggle: Boolean = false, phantom: Boolean = false, period: Float = 0f, offset: Float = 0f, hidden: Boolean = false) =
        SpikeStrip(id = id, x = x, y = FLOOR_Y - 24f, w = w, h = 24f, dir = SpikeDir.UP, active = active, toggleByBtn = toggle, isPhantom = phantom, periodicPeriod = period, periodicOffset = offset, startsHidden = hidden)

    fun levelDef(level: Int): OneLevelDef {
        val l = level.coerceIn(1, 100)
        return when (l) {
            // === CHAPTER 1 (1-10): ПОЧАТОК ===
            1 -> OneLevelDef(
                level = 1, title = "Початок", clue = "", chapterIndex = 0,
                door = Door(856f, FLOOR_Y, isOpen = true),
                twist = LevelTwist.EMPTY_START,
                hintText = "Іди праворуч у відчинені двері."
            )
            2 -> OneLevelDef(
                level = 2, title = "Перший крок", clue = "Обережно", chapterIndex = 0,
                spikes = listOf(floorSpikes("s1", 430f, 84f)),
                door = Door(856f, FLOOR_Y, isOpen = true),
                hintText = "Перестрибни шипи в центрі кімнати."
            )
            3 -> OneLevelDef(
                level = 3, title = "Кнопка", clue = "Натисни", chapterIndex = 0,
                buttons = listOf(floorBtn("b1", 460f)),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Стань на кнопку на підлозі, щоб відчинити двері."
            )
            4 -> OneLevelDef(
                level = 4, title = "Два стрибки", clue = "Дві пастки", chapterIndex = 0,
                spikes = listOf(floorSpikes("s1", 310f, 76f), floorSpikes("s2", 610f, 76f)),
                buttons = listOf(floorBtn("b1", 475f)),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Перестрибни перші шипи, натисни кнопку й перестрибни другі."
            )
            5 -> OneLevelDef(
                level = 5, title = "Висота", clue = "Візьми ключ", chapterIndex = 0,
                platforms = listOf(
                    Platform("p1", 280f, 444f, 130f, 18f),
                    Platform("p2", 490f, 362f, 130f, 18f),
                ),
                key = KeyItem(555f, 322f),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Піднімися платформами вгору, щоб забрати ключ."
            )
            6 -> OneLevelDef(
                level = 6, title = "Платформа", clue = "Міст", chapterIndex = 0,
                platforms = listOf(Platform("p1", 350f, 438f, 220f, 18f)),
                spikes = listOf(floorSpikes("s1", 360f, 210f)),
                buttons = listOf(floorBtn("b1", 425f).copy(y = 438f)),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Стрибни на платформу над шипами та натисни кнопку."
            )
            7 -> OneLevelDef(
                level = 7, title = "Важкий ящик", clue = "Поклади на кнопку", chapterIndex = 0,
                crates = listOf(Crate("c1", 300f, FLOOR_Y - 44f)),
                buttons = listOf(floorBtn("b1", 560f)),
                door = Door(856f, FLOOR_Y, isOpen = false),
                twist = LevelTwist.HOLD_BUTTON,
                hintText = "Штовхай ящик на кнопку, щоб вона залишилася натиснутою!"
            )
            8 -> OneLevelDef(
                level = 8, title = "Схований ключ", clue = "Нагорі", chapterIndex = 0,
                platforms = listOf(
                    Platform("p1", 230f, 444f, 110f, 18f),
                    Platform("p2", 400f, 362f, 110f, 18f),
                    Platform("p3", 580f, 282f, 120f, 18f),
                ),
                spikes = listOf(floorSpikes("s1", 360f, 190f)),
                key = KeyItem(640f, 240f),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Стрибай сходинками праворуч-угору до ключа."
            )
            9 -> OneLevelDef(
                level = 9, title = "Стрибок віри", clue = "Внизу безпечно", chapterIndex = 0,
                platforms = listOf(
                    Platform("p1", 100f, 340f, 150f, 18f),
                    Platform("p2", 760f, 340f, 170f, 18f),
                ),
                spawnX = 140f, spawnY = 340f - PLAYER_H,
                buttons = listOf(floorBtn("b1", 460f)),
                door = Door(825f, 340f, isOpen = false),
                springs = listOf(SpringPad("sp1", 650f, FLOOR_Y)),
                hintText = "Спустися вниз, натисни кнопку й скористайся пружиною!"
            )
            10 -> OneLevelDef(
                level = 10, title = "Поріг", clue = "Ключ і кнопка", chapterIndex = 0,
                platforms = listOf(
                    Platform("p1", 280f, 444f, 130f, 18f),
                    Platform("p2", 520f, 380f, 140f, 18f),
                ),
                spikes = listOf(floorSpikes("s1", 420f, 88f), floorSpikes("s2", 680f, 88f)),
                key = KeyItem(345f, 404f),
                buttons = listOf(floorBtn("b1", 558f).copy(y = 380f)),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Потрібні і ключ, і кнопка на високій платформі."
            )

            // === CHAPTER 2 (11-20): КНОПКА ===
            11 -> OneLevelDef(
                level = 11, title = "Таймер", clue = "Поспішай!", chapterIndex = 1,
                buttons = listOf(floorBtn("b1", 240f)),
                doorTimerSec = 3.2f,
                twist = LevelTwist.TIMED_DOOR,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Натисни кнопку й миттєво біжи до дверей, поки не закрилися."
            )
            12 -> OneLevelDef(
                level = 12, title = "Тричі", clue = "3 натискання", chapterIndex = 1,
                buttons = listOf(floorBtn("b1", 465f)),
                requiredPresses = 3,
                twist = LevelTwist.PRESS_COUNT,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Стрибай на кнопку 3 рази, щоб відчинити двері."
            )
            13 -> OneLevelDef(
                level = 13, title = "Перемикач шипів", clue = "Натисни, щоб сховати", chapterIndex = 1,
                buttons = listOf(floorBtn("b1", 260f)),
                spikes = listOf(
                    floorSpikes("s1", 470f, 90f, active = true, toggle = true),
                    floorSpikes("s2", 600f, 90f, active = true, toggle = true),
                ),
                twist = LevelTwist.SPIKES_TOGGLE_ON_BTN,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Кнопка одночасно прибирає шипи та відчиняє двері."
            )
            14 -> OneLevelDef(
                level = 14, title = "Утримай", clue = "Поки стоїш", chapterIndex = 1,
                crates = listOf(Crate("c1", 290f, FLOOR_Y - 44f)),
                buttons = listOf(floorBtn("b1", 590f)),
                spikes = listOf(floorSpikes("s1", 440f, 80f)),
                platforms = listOf(Platform("p1", 420f, 444f, 120f, 18f)),
                twist = LevelTwist.HOLD_BUTTON,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Пересунь ящик на кнопку (перекинь повз шипи? Ні — ящик пройде по підлозі!)."
            )
            15 -> OneLevelDef(
                level = 15, title = "Хвилі шипів", clue = "Впіймай ритм", chapterIndex = 1,
                spikes = listOf(
                    floorSpikes("s1", 310f, 86f, period = 2.6f, offset = 0f),
                    floorSpikes("s2", 470f, 86f, period = 2.6f, offset = 0.8f),
                    floorSpikes("s3", 630f, 86f, period = 2.6f, offset = 1.6f),
                ),
                door = Door(856f, FLOOR_Y, isOpen = true),
                hintText = "Дочекайся, поки шипи сховаються в підлогу, і біжи!"
            )
            16 -> OneLevelDef(
                level = 16, title = "Дві кнопки", clue = "Одна — фальшива", chapterIndex = 1,
                buttons = listOf(
                    floorBtn("fake", 320f, isDecoy = true),
                    floorBtn("real", 560f).copy(y = 398f)
                ),
                platforms = listOf(Platform("p1", 500f, 398f, 180f, 18f)),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Ліва кнопка — обманка. Застрибни на платформу!"
            )
            17 -> OneLevelDef(
                level = 17, title = "Стельова кнопка", clue = "Вдар головою", chapterIndex = 1,
                buttons = listOf(ButtonPad("b1", 460f, 330f, isCeiling = true)),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Підстрибни під висячою кнопкою та торкнися її знизу."
            )
            18 -> OneLevelDef(
                level = 18, title = "Швидкий таймер", clue = "Через платформи", chapterIndex = 1,
                platforms = listOf(
                    Platform("p1", 340f, 444f, 120f, 18f),
                    Platform("p2", 560f, 444f, 120f, 18f),
                ),
                spikes = listOf(floorSpikes("s1", 340f, 340f)),
                buttons = listOf(floorBtn("b1", 210f)),
                doorTimerSec = 3.8f,
                twist = LevelTwist.TIMED_DOOR,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Натисни кнопку й перестрибуй через дві платформи до дверей."
            )
            19 -> OneLevelDef(
                level = 19, title = "П'ять разів", clue = "Ще трішки", chapterIndex = 1,
                platforms = listOf(Platform("p1", 400f, 428f, 180f, 18f)),
                buttons = listOf(floorBtn("b1", 456f).copy(y = 428f)),
                spikes = listOf(floorSpikes("s1", 420f, 130f, period = 3.2f)),
                requiredPresses = 5,
                twist = LevelTwist.PRESS_COUNT,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Натисни верхню кнопку 5 разів."
            )
            20 -> OneLevelDef(
                level = 20, title = "Ритм кнопок", clue = "Таймер + шипи", chapterIndex = 1,
                buttons = listOf(floorBtn("b1", 190f)),
                spikes = listOf(
                    floorSpikes("s1", 360f, 80f, period = 2.4f, offset = 0f),
                    floorSpikes("s2", 560f, 80f, period = 2.4f, offset = 1.2f),
                ),
                doorTimerSec = 4.2f,
                twist = LevelTwist.TIMED_DOOR,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Натисни кнопку, стрибай у такт шипам і встигни до дверей."
            )

            // === CHAPTER 3 (21-30): КЛЮЧ ===
            21 -> OneLevelDef(
                level = 21, title = "Небо", clue = "Ключ високо", chapterIndex = 2,
                platforms = listOf(
                    Platform("p1", 260f, 444f, 110f, 18f),
                    Platform("p2", 420f, 360f, 110f, 18f),
                    Platform("p3", 580f, 276f, 110f, 18f),
                    Platform("p4", 410f, 196f, 110f, 18f),
                ),
                key = KeyItem(465f, 152f),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Піднімися зигзагом аж до найвищої полиці."
            )
            22 -> OneLevelDef(
                level = 22, title = "Падаючий ключ", clue = "Кнопка скине його", chapterIndex = 2,
                buttons = listOf(floorBtn("b1", 270f)),
                key = KeyItem(580f, 120f),
                twist = LevelTwist.KEY_DROP_ON_BTN,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Стань на кнопку — ключ впаде зі стелі!"
            )
            23 -> OneLevelDef(
                level = 23, title = "Втікач", clue = "Зажени в кут!", chapterIndex = 2,
                key = KeyItem(520f, FLOOR_Y - 50f),
                twist = LevelTwist.KEY_FLEE,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Ключ тікає! Зажени його у правий чи лівий кут кімнати."
            )
            24 -> OneLevelDef(
                level = 24, title = "Між шипами", clue = "Обережний стрибок", chapterIndex = 2,
                spikes = listOf(floorSpikes("s1", 320f, 90f), floorSpikes("s2", 520f, 90f)),
                key = KeyItem(465f, 440f),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Ключ висить точно між шипами — перестрибни обережно."
            )
            25 -> OneLevelDef(
                level = 25, title = "Стрибок із краю", clue = "Ліворуч!", chapterIndex = 2,
                platforms = listOf(Platform("p1", 110f, 380f, 120f, 18f)),
                key = KeyItem(150f, 220f),
                springs = listOf(SpringPad("sp1", 140f, 380f)),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Стрибни на пружину ліворуч, щоб підлетіти до ключа."
            )
            26 -> OneLevelDef(
                level = 26, title = "Падіння", clue = "Кнопка над головою", chapterIndex = 2,
                platforms = listOf(Platform("p1", 380f, 440f, 160f, 18f)),
                buttons = listOf(ButtonPad("b1", 425f, 326f, isCeiling = true)),
                key = KeyItem(650f, 130f),
                twist = LevelTwist.KEY_DROP_ON_BTN,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Зістрибни з платформи вгору до стельової кнопки."
            )
            27 -> OneLevelDef(
                level = 27, title = "Два стрибки", clue = "Ключ над безоднею", chapterIndex = 2,
                platforms = listOf(
                    Platform("p1", 260f, 444f, 100f, 18f),
                    Platform("p2", 560f, 444f, 100f, 18f),
                ),
                spikes = listOf(floorSpikes("s1", 250f, 440f)),
                key = KeyItem(460f, 355f),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Впіймай ключ у повітрі під час стрибка між платформами!"
            )
            28 -> OneLevelDef(
                level = 28, title = "Переслідування", clue = "З шипами", chapterIndex = 2,
                spikes = listOf(floorSpikes("s1", 450f, 80f)),
                key = KeyItem(640f, FLOOR_Y - 52f),
                twist = LevelTwist.KEY_FLEE,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Жени ключ до правої стіни, перестрибуючи шипи."
            )
            29 -> OneLevelDef(
                level = 29, title = "Сходи", clue = "Ключ під стелею", chapterIndex = 2,
                platforms = listOf(
                    Platform("p1", 190f, 450f, 90f, 18f),
                    Platform("p2", 340f, 370f, 90f, 18f),
                    Platform("p3", 490f, 290f, 90f, 18f),
                    Platform("p4", 650f, 220f, 110f, 18f),
                ),
                spikes = listOf(floorSpikes("s1", 340f, 280f, period = 2.8f)),
                key = KeyItem(705f, 178f),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Виберися сходами вгору, забравши ключ на самому верху."
            )
            30 -> OneLevelDef(
                level = 30, title = "Золотий трофей", clue = "Все разом", chapterIndex = 2,
                platforms = listOf(
                    Platform("p1", 300f, 434f, 140f, 18f),
                    Platform("p2", 540f, 360f, 140f, 18f),
                ),
                spikes = listOf(floorSpikes("s1", 460f, 96f)),
                buttons = listOf(floorBtn("b1", 340f).copy(y = 434f)),
                key = KeyItem(610f, 130f),
                twist = LevelTwist.KEY_DROP_ON_BTN,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Натисни кнопку на лівій платформі, щоб ключ впав на праву!"
            )

            // === CHAPTER 4 (31-40): ГРАВІТАЦІЯ ===
            31 -> OneLevelDef(
                level = 31, title = "Пружина", clue = "Високий стрибок", chapterIndex = 3,
                springs = listOf(SpringPad("sp1", 320f, FLOOR_Y, power = 920f)),
                platforms = listOf(Platform("p1", 560f, 280f, 240f, 18f)),
                door = Door(680f, 280f, isOpen = true),
                hintText = "Наступи на блакитну пружину, щоб злетіти до дверей!"
            )
            32 -> OneLevelDef(
                level = 32, title = "Місяць", clue = "Низька гравітація", chapterIndex = 3,
                gravityScale = 0.48f,
                spikes = listOf(floorSpikes("s1", 300f, 170f), floorSpikes("s2", 550f, 170f)),
                key = KeyItem(490f, 240f),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "У кімнаті низька гравітація — ти можеш довго парити!"
            )
            33 -> OneLevelDef(
                level = 33, title = "Переворот", clue = "Зміни верх і низ", chapterIndex = 3,
                buttons = listOf(floorBtn("g1", 360f, isGrav = true)),
                door = Door(820f, CEIL_Y + 88f, isOpen = true, isCeiling = true),
                twist = LevelTwist.GRAVITY_FLIP_ON_BTN,
                hintText = "Натисни кнопку, щоб перевернути гравітацію і дістатися стелі!"
            )
            34 -> OneLevelDef(
                level = 34, title = "Дві пружини", clue = "Вище й вище", chapterIndex = 3,
                springs = listOf(
                    SpringPad("sp1", 260f, FLOOR_Y, power = 860f),
                    SpringPad("sp2", 510f, 340f, power = 820f),
                ),
                platforms = listOf(
                    Platform("p1", 470f, 340f, 140f, 18f),
                    Platform("p2", 720f, 220f, 200f, 18f),
                ),
                door = Door(820f, 220f, isOpen = true),
                hintText = "Пружина → платформа з пружиною → верхні двері!"
            )
            35 -> OneLevelDef(
                level = 35, title = "Стеля з шипами", clue = "Не падай вгору", chapterIndex = 3,
                buttons = listOf(floorBtn("g1", 280f, isGrav = true)),
                spikes = listOf(
                    SpikeStrip("c1", 420f, CEIL_Y, 130f, 24f, dir = SpikeDir.DOWN),
                    floorSpikes("f1", 560f, 120f)
                ),
                door = Door(820f, CEIL_Y + 88f, isOpen = true, isCeiling = true),
                twist = LevelTwist.GRAVITY_FLIP_ON_BTN,
                hintText = "Переверни гравітацію там, де на стелі немає шипів."
            )
            36 -> OneLevelDef(
                level = 36, title = "Батут", clue = "До ключа", chapterIndex = 3,
                springs = listOf(SpringPad("sp1", 460f, FLOOR_Y, power = 980f)),
                key = KeyItem(488f, 150f),
                spikes = listOf(floorSpikes("s1", 310f, 110f), floorSpikes("s2", 560f, 110f)),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Відштовхнися від пружини в центрі точно під ключем."
            )
            37 -> OneLevelDef(
                level = 37, title = "Плавання", clue = "Невагомість", chapterIndex = 3,
                gravityScale = 0.36f,
                platforms = listOf(Platform("p1", 720f, 260f, 190f, 18f)),
                spikes = listOf(floorSpikes("s1", 260f, 440f)),
                key = KeyItem(480f, 200f),
                door = Door(810f, 260f, isOpen = false),
                hintText = "Плавно перелети всю залу, забравши ключ у повітрі."
            )
            38 -> OneLevelDef(
                level = 38, title = "Туди й назад", clue = "Дві гравітації", chapterIndex = 3,
                buttons = listOf(
                    floorBtn("g1", 240f, isGrav = true),
                    ButtonPad("g2", 560f, CEIL_Y + 14f, isCeiling = true, isGravitySwitch = true),
                ),
                key = KeyItem(480f, CEIL_Y + 62f),
                door = Door(856f, FLOOR_Y, isOpen = false),
                twist = LevelTwist.GRAVITY_FLIP_ON_BTN,
                hintText = "Злітай на стелю за ключем, потім повернися вниз."
            )
            39 -> OneLevelDef(
                level = 39, title = "Трамплін", clue = "Над стіною", chapterIndex = 3,
                platforms = listOf(
                    Platform("wall", 500f, 260f, 26f, FLOOR_Y - 260f),
                    Platform("top", 700f, 340f, 180f, 18f)
                ),
                springs = listOf(SpringPad("sp1", 340f, FLOOR_Y, power = 960f)),
                key = KeyItem(600f, 210f),
                door = Door(785f, 340f, isOpen = false),
                hintText = "Перестрибни високу стіну за допомогою пружини."
            )
            40 -> OneLevelDef(
                level = 40, title = "Апогей", clue = "Пружина + гравітація", chapterIndex = 3,
                gravityScale = 0.65f,
                springs = listOf(SpringPad("sp1", 250f, FLOOR_Y, power = 800f)),
                buttons = listOf(ButtonPad("g1", 490f, 280f, isGravitySwitch = true)),
                platforms = listOf(Platform("p1", 430f, 280f, 180f, 18f)),
                key = KeyItem(660f, CEIL_Y + 66f),
                door = Door(820f, CEIL_Y + 88f, isOpen = false, isCeiling = true),
                twist = LevelTwist.GRAVITY_FLIP_ON_BTN,
                hintText = "Пружина підніме до платформи з кнопкою гравітації."
            )

            // === CHAPTER 5 (41-50): ТІНЬ ===
            41 -> OneLevelDef(
                level = 41, title = "Ілюзія", clue = "Не бійся", chapterIndex = 4,
                spikes = listOf(floorSpikes("ph1", 340f, 320f, phantom = true)),
                twist = LevelTwist.SPIKES_PHANTOM,
                door = Door(856f, FLOOR_Y, isOpen = true),
                hintText = "Ці шипи несправжні — просто пройди крізь них!"
            )
            42 -> OneLevelDef(
                level = 42, title = "Навпаки", clue = "Інверсія кнопок", chapterIndex = 4,
                spikes = listOf(floorSpikes("s1", 450f, 90f)),
                buttons = listOf(floorBtn("b1", 280f)),
                twist = LevelTwist.REVERSE_CONTROLS,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Стрілки Ліво/Право помінялися місцями!"
            )
            43 -> OneLevelDef(
                level = 43, title = "Мерехтіння", clue = "Зникаючий міст", chapterIndex = 4,
                platforms = listOf(
                    Platform("p1", 260f, 430f, 130f, 18f, isBlinking = true, blinkOffset = 0f, blinkPeriod = 2.8f),
                    Platform("p2", 450f, 390f, 130f, 18f, isBlinking = true, blinkOffset = 0.7f, blinkPeriod = 2.8f),
                    Platform("p3", 640f, 430f, 130f, 18f, isBlinking = true, blinkOffset = 1.4f, blinkPeriod = 2.8f),
                ),
                spikes = listOf(floorSpikes("s1", 260f, 510f)),
                door = Door(856f, FLOOR_Y, isOpen = true),
                hintText = "Перебігай по платформах, поки вони видимі."
            )
            44 -> OneLevelDef(
                level = 44, title = "Невидимі сходи", clue = "Йди обережно", chapterIndex = 4,
                platforms = listOf(
                    Platform("p1", 280f, 444f, 120f, 18f, isInvisible = true),
                    Platform("p2", 440f, 368f, 120f, 18f, isInvisible = true),
                    Platform("p3", 610f, 292f, 180f, 18f, isInvisible = true),
                ),
                key = KeyItem(700f, 250f),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Невидимі платформи проявляються, коли підходиш ближче!"
            )
            45 -> OneLevelDef(
                level = 45, title = "Правда й міф", clue = "Одні справжні", chapterIndex = 4,
                spikes = listOf(
                    floorSpikes("s1", 260f, 100f, phantom = true),
                    floorSpikes("s2", 450f, 90f, phantom = false),
                    floorSpikes("s3", 630f, 100f, phantom = true),
                ),
                door = Door(856f, FLOOR_Y, isOpen = true),
                hintText = "Тільки середні шипи гострі — перестрибни їх."
            )
            46 -> OneLevelDef(
                level = 46, title = "Дзеркало руху", clue = "Ще раз навпаки", chapterIndex = 4,
                platforms = listOf(Platform("p1", 390f, 434f, 170f, 18f)),
                spikes = listOf(floorSpikes("s1", 340f, 70f), floorSpikes("s2", 590f, 70f)),
                key = KeyItem(475f, 385f),
                twist = LevelTwist.REVERSE_CONTROLS,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Інверсія керування! Візьми ключ на платформі."
            )
            47 -> OneLevelDef(
                level = 47, title = "Пам'ять шипів", clue = "Вони зникають", chapterIndex = 4,
                spikes = listOf(
                    floorSpikes("s1", 300f, 82f, hidden = true).copy(fadeWhenIdle = true),
                    floorSpikes("s2", 530f, 82f, hidden = true).copy(fadeWhenIdle = true),
                ),
                twist = LevelTwist.SPIKES_INVISIBLE,
                door = Door(856f, FLOOR_Y, isOpen = true),
                hintText = "Шипи з'являються, лише коли ти наближаєшся."
            )
            48 -> OneLevelDef(
                level = 48, title = "Швидкий міст", clue = "Встигни пробігти", chapterIndex = 4,
                platforms = listOf(
                    Platform("p1", 260f, 444f, 110f, 18f, crumbleAfter = 0.55f),
                    Platform("p2", 430f, 444f, 110f, 18f, crumbleAfter = 0.55f),
                    Platform("p3", 600f, 444f, 110f, 18f, crumbleAfter = 0.55f),
                ),
                spikes = listOf(floorSpikes("s1", 250f, 480f)),
                door = Door(856f, FLOOR_Y, isOpen = true),
                hintText = "Плитки кришаться через пів секунди — не зупиняйся!"
            )
            49 -> OneLevelDef(
                level = 49, title = "Примарний ключ", clue = "Схований шлях", chapterIndex = 4,
                platforms = listOf(
                    Platform("p1", 280f, 434f, 110f, 18f, isInvisible = true),
                    Platform("p2", 510f, 360f, 110f, 18f, isBlinking = true, blinkPeriod = 3.0f),
                ),
                spikes = listOf(floorSpikes("s1", 360f, 240f, phantom = true)),
                key = KeyItem(565f, 315f),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Шипи на підлозі безпечні, а сходинка ліворуч — невидима."
            )
            50 -> OneLevelDef(
                level = 50, title = "Полудень тіні", clue = "Перевірка розуму", chapterIndex = 4,
                platforms = listOf(
                    Platform("p1", 300f, 440f, 120f, 18f, isInvisible = true),
                    Platform("p2", 540f, 360f, 140f, 18f, crumbleAfter = 0.7f),
                ),
                buttons = listOf(floorBtn("b1", 600f).copy(y = 360f)),
                twist = LevelTwist.REVERSE_CONTROLS,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Інверсія + невидима перша платформа + крихка друга!"
            )

            // === CHAPTER 6 (51-60): ПОРТАЛ ===
            51 -> OneLevelDef(
                level = 51, title = "Перший портал", clue = "Увійди в коло", chapterIndex = 5,
                platforms = listOf(Platform("wall", 500f, CEIL_Y, 28f, FLOOR_Y - CEIL_Y)),
                portals = listOf(
                    Portal(1, 310f, FLOOR_Y - 46f, targetId = 2, colorIndex = 0),
                    Portal(2, 680f, FLOOR_Y - 46f, targetId = 1, colorIndex = 0),
                ),
                door = Door(856f, FLOOR_Y, isOpen = true),
                hintText = "Зайди в лівий портал, щоб опинитися за стіною."
            )
            52 -> OneLevelDef(
                level = 52, title = "Петля стін", clue = "Іди ліворуч!", chapterIndex = 5,
                platforms = listOf(Platform("wall", 480f, CEIL_Y, 28f, FLOOR_Y - CEIL_Y)),
                twist = LevelTwist.WRAP_AROUND_X,
                door = Door(856f, FLOOR_Y, isOpen = true),
                hintText = "Іди крізь ЛІВУ стіну — вийдеш праворуч біля дверей!"
            )
            53 -> OneLevelDef(
                level = 53, title = "Ключ за склом", clue = "Дві пари", chapterIndex = 5,
                platforms = listOf(
                    Platform("wall", 480f, CEIL_Y, 26f, 360f),
                    Platform("shelf", 610f, 310f, 180f, 18f),
                ),
                portals = listOf(
                    Portal(1, 240f, FLOOR_Y - 46f, targetId = 2, colorIndex = 0),
                    Portal(2, 700f, 260f, targetId = 1, colorIndex = 0),
                ),
                key = KeyItem(635f, 268f),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Телепортуйся на верхню полицю за ключем."
            )
            54 -> OneLevelDef(
                level = 54, title = "Подвійний стрибок", clue = "Імпульс", chapterIndex = 5,
                portals = listOf(
                    Portal(1, 300f, FLOOR_Y - 46f, targetId = 2, colorIndex = 0),
                    Portal(2, 300f, 220f, targetId = 1, colorIndex = 0),
                    Portal(3, 620f, 220f, targetId = 4, colorIndex = 1),
                    Portal(4, 720f, FLOOR_Y - 46f, targetId = 3, colorIndex = 1),
                ),
                platforms = listOf(Platform("p1", 260f, 320f, 410f, 18f)),
                spikes = listOf(floorSpikes("s1", 400f, 240f)),
                door = Door(856f, FLOOR_Y, isOpen = true),
                hintText = "Увійди в перший портал, пробіжи верхнім поверхом у другий."
            )
            55 -> OneLevelDef(
                level = 55, title = "Навколо світу", clue = "Без меж", chapterIndex = 5,
                platforms = listOf(Platform("w1", 260f, 310f, 28f, FLOOR_Y - 310f)),
                spikes = listOf(floorSpikes("s1", 460f, 140f)),
                key = KeyItem(760f, FLOOR_Y - 50f),
                twist = LevelTwist.WRAP_AROUND_X,
                door = Door(140f, FLOOR_Y, isOpen = false),
                hintText = "Права стіна перенесе тебе просто до дверей зліва."
            )
            56 -> OneLevelDef(
                level = 56, title = "Телепорт кнопки", clue = "Натисни і лети", chapterIndex = 5,
                platforms = listOf(Platform("wall", 540f, 240f, 26f, FLOOR_Y - 240f)),
                buttons = listOf(floorBtn("b1", 280f)),
                portals = listOf(
                    Portal(1, 440f, FLOOR_Y - 46f, targetId = 2, colorIndex = 0),
                    Portal(2, 680f, FLOOR_Y - 46f, targetId = 1, colorIndex = 0),
                ),
                doorTimerSec = 3.6f,
                twist = LevelTwist.TIMED_DOOR,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Натисни кнопку й миттєво пірнай у портал!"
            )
            57 -> OneLevelDef(
                level = 57, title = "Небесний портал", clue = "Стрибай у синій", chapterIndex = 5,
                springs = listOf(SpringPad("sp1", 240f, FLOOR_Y, power = 920f)),
                portals = listOf(
                    Portal(1, 268f, 210f, targetId = 2, colorIndex = 0),
                    Portal(2, 740f, 290f, targetId = 1, colorIndex = 0),
                ),
                platforms = listOf(
                    Platform("wall", 500f, CEIL_Y, 26f, FLOOR_Y - CEIL_Y),
                    Platform("p1", 650f, 360f, 260f, 18f)
                ),
                door = Door(825f, 360f, isOpen = true),
                hintText = "Підстрибни на пружині прямо у верхній портал."
            )
            58 -> OneLevelDef(
                level = 58, title = "Лабіринт дзеркал", clue = "A → B → C", chapterIndex = 5,
                platforms = listOf(
                    Platform("w1", 340f, CEIL_Y, 22f, FLOOR_Y - CEIL_Y),
                    Platform("w2", 640f, CEIL_Y, 22f, FLOOR_Y - CEIL_Y),
                ),
                portals = listOf(
                    Portal(1, 250f, FLOOR_Y - 46f, targetId = 2, colorIndex = 0),
                    Portal(2, 490f, 280f, targetId = 1, colorIndex = 0),
                    Portal(3, 490f, FLOOR_Y - 46f, targetId = 4, colorIndex = 1),
                    Portal(4, 720f, FLOOR_Y - 46f, targetId = 3, colorIndex = 1),
                ),
                key = KeyItem(490f, 380f),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Телепортуйся в центр, впади на ключ і йди у другий портал."
            )
            59 -> OneLevelDef(
                level = 59, title = "Зниклі кордони", clue = "Петля + ключ", chapterIndex = 5,
                platforms = listOf(Platform("p1", 360f, 360f, 280f, 18f)),
                spikes = listOf(floorSpikes("s1", 360f, 280f)),
                key = KeyItem(500f, 315f),
                twist = LevelTwist.WRAP_AROUND_X,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Перейди платформу над шипами або обійди через стіну!"
            )
            60 -> OneLevelDef(
                level = 60, title = "Горизонт", clue = "Фінал порталів", chapterIndex = 5,
                platforms = listOf(
                    Platform("wall", 500f, 200f, 26f, FLOOR_Y - 200f),
                    Platform("p1", 210f, 390f, 130f, 18f),
                ),
                buttons = listOf(floorBtn("b1", 240f).copy(y = 390f)),
                portals = listOf(
                    Portal(1, 390f, FLOOR_Y - 46f, targetId = 2, colorIndex = 0),
                    Portal(2, 660f, 240f, targetId = 1, colorIndex = 0),
                ),
                spikes = listOf(floorSpikes("s1", 610f, 120f)),
                key = KeyItem(730f, FLOOR_Y - 52f),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Натисни кнопку на платформі, забери ключ через портал і біжи!"
            )

            // === CHAPTER 7 (61-70): ТЕМРЯВА ===
            61 -> OneLevelDef(
                level = 61, title = "У темряві", clue = "Йди на світло", chapterIndex = 6,
                spikes = listOf(floorSpikes("s1", 460f, 80f)),
                twist = LevelTwist.DARKNESS_LANTERN,
                door = Door(856f, FLOOR_Y, isOpen = true),
                hintText = "Твій ліхтар освітить шипи, коли підійдеш ближче."
            )
            62 -> OneLevelDef(
                level = 62, title = "Кнопка ночі", clue = "Знайди її", chapterIndex = 6,
                buttons = listOf(floorBtn("b1", 470f)),
                spikes = listOf(floorSpikes("s1", 310f, 80f), floorSpikes("s2", 620f, 80f)),
                twist = LevelTwist.DARKNESS_LANTERN,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Кнопка світиться посеред кімнати між двома шипами."
            )
            63 -> OneLevelDef(
                level = 63, title = "Ліхтар у небі", clue = "Платформи", chapterIndex = 6,
                platforms = listOf(
                    Platform("p1", 270f, 444f, 130f, 18f),
                    Platform("p2", 470f, 368f, 130f, 18f),
                ),
                key = KeyItem(535f, 322f),
                twist = LevelTwist.DARKNESS_LANTERN,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Піднімися платформами в темряві за золотим ключем."
            )
            64 -> OneLevelDef(
                level = 64, title = "Тінь пружини", clue = "Вгору", chapterIndex = 6,
                springs = listOf(SpringPad("sp1", 380f, FLOOR_Y, power = 900f)),
                platforms = listOf(Platform("p1", 590f, 290f, 240f, 18f)),
                door = Door(730f, 290f, isOpen = true),
                twist = LevelTwist.DARKNESS_LANTERN,
                hintText = "Посередині кімнати схована пружина!"
            )
            65 -> OneLevelDef(
                level = 65, title = "Нічні хвилі", clue = "Ритм", chapterIndex = 6,
                spikes = listOf(
                    floorSpikes("s1", 320f, 84f, period = 2.6f, offset = 0f),
                    floorSpikes("s2", 520f, 84f, period = 2.6f, offset = 1.3f),
                ),
                twist = LevelTwist.DARKNESS_LANTERN,
                door = Door(856f, FLOOR_Y, isOpen = true),
                hintText = "Стій і спостерігай у світлі ліхтаря, коли шипи опускаються."
            )
            66 -> OneLevelDef(
                level = 66, title = "Сліпий ключ", clue = "У тіні", chapterIndex = 6,
                spikes = listOf(floorSpikes("s1", 400f, 120f)),
                key = KeyItem(680f, FLOOR_Y - 52f),
                twist = LevelTwist.DARKNESS_LANTERN,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Обережно перестрибни шипи в центрі, ключ — праворуч."
            )
            67 -> OneLevelDef(
                level = 67, title = "Світанок близько", clue = "Портал у темряві", chapterIndex = 6,
                platforms = listOf(Platform("w1", 500f, CEIL_Y, 26f, FLOOR_Y - CEIL_Y)),
                portals = listOf(
                    Portal(1, 300f, FLOOR_Y - 46f, targetId = 2, colorIndex = 0),
                    Portal(2, 680f, FLOOR_Y - 46f, targetId = 1, colorIndex = 0),
                ),
                twist = LevelTwist.DARKNESS_LANTERN,
                door = Door(856f, FLOOR_Y, isOpen = true),
                hintText = "Стіна в центрі непрохідна — шукай сяючий портал зліва."
            )
            68 -> OneLevelDef(
                level = 68, title = "Ящик у мороці", clue = "Штовхай", chapterIndex = 6,
                crates = listOf(Crate("c1", 290f, FLOOR_Y - 44f)),
                buttons = listOf(floorBtn("b1", 580f)),
                twist = LevelTwist.DARKNESS_LANTERN,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Штовхай ящик праворуч на кнопку."
            )
            69 -> OneLevelDef(
                level = 69, title = "Середньоніч", clue = "Фантоми чи ні?", chapterIndex = 6,
                spikes = listOf(
                    floorSpikes("s1", 320f, 90f, phantom = true),
                    floorSpikes("s2", 560f, 90f, phantom = false),
                ),
                twist = LevelTwist.DARKNESS_LANTERN,
                door = Door(856f, FLOOR_Y, isOpen = true),
                hintText = "Перші шипи — тінь, другі — справжні."
            )
            70 -> OneLevelDef(
                level = 70, title = "Світло в кінці", clue = "Кнопка + ключ", chapterIndex = 6,
                platforms = listOf(Platform("p1", 380f, 410f, 180f, 18f)),
                buttons = listOf(floorBtn("b1", 435f).copy(y = 410f)),
                key = KeyItem(260f, 340f),
                spikes = listOf(floorSpikes("s1", 620f, 84f)),
                twist = LevelTwist.DARKNESS_LANTERN,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Забери ключ зліва, натисни кнопку на платформі, стрибай до дверей."
            )

            // === CHAPTER 8 (71-80): МЕХАНІКА ===
            71 -> OneLevelDef(
                level = 71, title = "Ліфт", clue = "Рухома платформа", chapterIndex = 7,
                platforms = listOf(Platform("m1", 280f, 420f, 130f, 18f, moveDx = 300f, moveSpeed = 1.2f)),
                spikes = listOf(floorSpikes("s1", 240f, 480f)),
                door = Door(856f, FLOOR_Y, isOpen = true),
                hintText = "Застрибни на рухомий ліфт і переїдь через шипи."
            )
            72 -> OneLevelDef(
                level = 72, title = "Фаза", clue = "Перемикач блоків", chapterIndex = 7,
                buttons = listOf(floorBtn("ph", 240f, isPhase = true)),
                platforms = listOf(
                    Platform("p1", 420f, 434f, 150f, 18f, phaseGroup = 1),
                    Platform("p2", 620f, 360f, 150f, 18f, phaseGroup = 2),
                ),
                key = KeyItem(695f, 315f),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Кнопка перемикає тверді та прозорі блоки!"
            )
            73 -> OneLevelDef(
                level = 73, title = "Вертикаль", clue = "Угору на ліфті", chapterIndex = 7,
                platforms = listOf(
                    Platform("m1", 340f, 460f, 130f, 18f, moveDy = -200f, moveSpeed = 1.1f),
                    Platform("p2", 620f, 260f, 280f, 18f),
                ),
                door = Door(780f, 260f, isOpen = true),
                hintText = "Піднімися вертикальним ліфтом до верхньої полиці."
            )
            74 -> OneLevelDef(
                level = 74, title = "Міст із ящика", clue = "Стрибай на нього", chapterIndex = 7,
                crates = listOf(Crate("c1", 260f, FLOOR_Y - 44f)),
                platforms = listOf(Platform("p1", 560f, 380f, 260f, 18f)),
                door = Door(720f, 380f, isOpen = true),
                hintText = "Підсунь ящик ближче до платформи і застрибни з нього!"
            )
            75 -> OneLevelDef(
                level = 75, title = "Подвійний ліфт", clue = "Злови момент", chapterIndex = 7,
                platforms = listOf(
                    Platform("m1", 240f, 440f, 110f, 18f, moveDx = 140f, moveSpeed = 1.4f),
                    Platform("m2", 520f, 380f, 110f, 18f, moveDx = 140f, moveSpeed = 1.4f),
                ),
                spikes = listOf(floorSpikes("s1", 220f, 520f)),
                door = Door(856f, FLOOR_Y, isOpen = true),
                hintText = "Перестрибуй з першої рухомої платформи на другу."
            )
            76 -> OneLevelDef(
                level = 76, title = "Ящик і кнопка", clue = "Допомога", chapterIndex = 7,
                crates = listOf(Crate("c1", 320f, FLOOR_Y - 44f)),
                buttons = listOf(floorBtn("b1", 540f)),
                spikes = listOf(floorSpikes("s1", 400f, 100f, toggle = true)),
                twist = LevelTwist.HOLD_BUTTON,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Кнопка тримає двері відкритими — постав на неї ящик."
            )
            77 -> OneLevelDef(
                level = 77, title = "Фазовий стрибок", clue = "Дві фази", chapterIndex = 7,
                buttons = listOf(floorBtn("ph", 220f, isPhase = true)),
                platforms = listOf(
                    Platform("p1", 340f, 434f, 130f, 18f, phaseGroup = 2),
                    Platform("p2", 540f, 360f, 130f, 18f, phaseGroup = 2),
                ),
                spikes = listOf(floorSpikes("s1", 340f, 340f)),
                key = KeyItem(605f, 315f),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Натисни фазову кнопку, щоб проявити міст над шипами."
            )
            78 -> OneLevelDef(
                level = 78, title = "Маятник", clue = "Вгору-вниз", chapterIndex = 7,
                platforms = listOf(
                    Platform("m1", 300f, 440f, 110f, 18f, moveDy = -160f, moveSpeed = 1.3f),
                    Platform("m2", 520f, 280f, 110f, 18f, moveDy = 160f, moveSpeed = 1.3f),
                ),
                spikes = listOf(floorSpikes("s1", 280f, 400f)),
                door = Door(856f, FLOOR_Y, isOpen = true),
                hintText = "Дочекайся, коли ліфти зрівняються, і перестрибни."
            )
            79 -> OneLevelDef(
                level = 79, title = "Механічний замок", clue = "Ящик + кнопка", chapterIndex = 7,
                crates = listOf(Crate("c1", 240f, FLOOR_Y - 44f)),
                buttons = listOf(floorBtn("b1", 440f)),
                platforms = listOf(Platform("p1", 620f, 410f, 170f, 18f)),
                key = KeyItem(705f, 368f),
                twist = LevelTwist.HOLD_BUTTON,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Постав ящик на кнопку та застрибни за ключем!"
            )
            80 -> OneLevelDef(
                level = 80, title = "Годинник", clue = "Ліфт і ключ", chapterIndex = 7,
                platforms = listOf(
                    Platform("m1", 260f, 430f, 120f, 18f, moveDx = 240f, moveSpeed = 1.3f),
                    Platform("m2", 620f, 330f, 130f, 18f, moveDy = 120f, moveSpeed = 1.2f),
                ),
                spikes = listOf(floorSpikes("s1", 250f, 460f)),
                key = KeyItem(420f, 310f),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Підстрибни з першого ліфта, щоб впіймати ключ у центрі."
            )

            // === CHAPTER 9 (81-90): ХИТРОЩІ «ONE LEVEL» ===
            81 -> OneLevelDef(
                level = 81, title = "Доторкнись", clue = "Не до кнопки", chapterIndex = 8,
                door = Door(856f, FLOOR_Y, isOpen = false),
                twist = LevelTwist.DOOR_TAP_TO_OPEN,
                hintText = "Просто торкнися ЗАМКНЕНИХ ДВЕРЕЙ пальцем на екрані!"
            )
            82 -> OneLevelDef(
                level = 82, title = "Швидкі двері", clue = "Не втікай!", chapterIndex = 8,
                door = Door(820f, FLOOR_Y, isOpen = true),
                twist = LevelTwist.DOOR_RUNAWAY,
                hintText = "Двері перестрибнуть один раз ліворуч — наздожени їх!"
            )
            83 -> OneLevelDef(
                level = 83, title = "Тиша", clue = "Зроби тихіше", chapterIndex = 8,
                door = Door(856f, FLOOR_Y, isOpen = false),
                twist = LevelTwist.MUTE_TO_OPEN,
                hintText = "Натисни іконку звуку зверху праворуч, щоб настала тиша!"
            )
            84 -> OneLevelDef(
                level = 84, title = "Терпіння", clue = "Не рухайся", chapterIndex = 8,
                door = Door(856f, FLOOR_Y, isOpen = false),
                twist = LevelTwist.WAIT_STILL_TO_OPEN,
                hintText = "Просто постривай спокійно 2.5 секунди, і двері відчиняться."
            )
            85 -> OneLevelDef(
                level = 85, title = "Ціна свободи", clue = "Іноді треба впасти", chapterIndex = 8,
                spikes = listOf(floorSpikes("s1", 460f, 80f)),
                door = Door(856f, FLOOR_Y, isOpen = false),
                twist = LevelTwist.DIE_ONCE_TO_OPEN,
                hintText = "Торкнися шипів один раз — після відродження двері відкриються!"
            )
            86 -> OneLevelDef(
                level = 86, title = "Новий початок", clue = "Почни спочатку", chapterIndex = 8,
                door = Door(856f, FLOOR_Y, isOpen = false),
                twist = LevelTwist.RESET_TO_OPEN,
                hintText = "Натисни кнопку «Скинути» (кругова стрілка) у верхньому барі!"
            )
            87 -> OneLevelDef(
                level = 87, title = "Форсаж", clue = "Турбо-швидкість", chapterIndex = 8,
                speedScale = 1.65f,
                spikes = listOf(
                    floorSpikes("s1", 310f, 110f),
                    floorSpikes("s2", 580f, 110f),
                ),
                door = Door(856f, FLOOR_Y, isOpen = true),
                hintText = "Ти біжиш у півтора раза швидше — контролюй стрибки!"
            )
            88 -> OneLevelDef(
                level = 88, title = "Крихкий шлях", clue = "Не стій довго", chapterIndex = 8,
                platforms = listOf(
                    Platform("p1", 230f, 444f, 120f, 18f, crumbleAfter = 0.48f),
                    Platform("p2", 410f, 444f, 120f, 18f, crumbleAfter = 0.48f),
                    Platform("p3", 590f, 444f, 120f, 18f, crumbleAfter = 0.48f),
                ),
                spikes = listOf(floorSpikes("s1", 220f, 520f)),
                key = KeyItem(470f, 390f),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Біжи безупинно по крихких плитах і забери ключ посередині."
            )
            89 -> OneLevelDef(
                level = 89, title = "Суперстрибок", clue = "Небесний стрибок", chapterIndex = 8,
                jumpScale = 1.38f,
                platforms = listOf(Platform("wall", 500f, 280f, 30f, FLOOR_Y - 280f)),
                door = Door(856f, FLOOR_Y, isOpen = true),
                hintText = "Твій стрибок посилений — просто перелети високу стіну!"
            )
            90 -> OneLevelDef(
                level = 90, title = "Майстер трюків", clue = "Доторк + ключ", chapterIndex = 8,
                spikes = listOf(floorSpikes("s1", 440f, 90f, phantom = true)),
                door = Door(856f, FLOOR_Y, isOpen = false),
                twist = LevelTwist.DOOR_TAP_TO_OPEN,
                hintText = "Шипи фантомні, а двері відчиняться від дотику пальцем!"
            )

            // === CHAPTER 10 (91-99): ВИПРОБУВАННЯ (СИНТЕЗ) ===
            91 -> OneLevelDef(
                level = 91, title = "Злиття", clue = "Пружина + ключ", chapterIndex = 9,
                springs = listOf(SpringPad("sp1", 260f, FLOOR_Y, power = 920f)),
                platforms = listOf(
                    Platform("p1", 480f, 300f, 150f, 18f, moveDx = 120f, moveSpeed = 1.2f)
                ),
                spikes = listOf(floorSpikes("s1", 390f, 260f)),
                key = KeyItem(555f, 240f),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Залети з пружини на ліфт і забери ключ."
            )
            92 -> OneLevelDef(
                level = 92, title = "Тінь і портал", clue = "У темряві", chapterIndex = 9,
                platforms = listOf(Platform("w1", 500f, CEIL_Y, 26f, FLOOR_Y - CEIL_Y)),
                portals = listOf(
                    Portal(1, 290f, FLOOR_Y - 46f, targetId = 2, colorIndex = 0),
                    Portal(2, 700f, 320f, targetId = 1, colorIndex = 0),
                ),
                key = KeyItem(650f, 320f),
                twist = LevelTwist.DARKNESS_LANTERN,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "У темряві пройди порталом праворуч за ключем."
            )
            93 -> OneLevelDef(
                level = 93, title = "Фаза гравітації", clue = "Верх і низ", chapterIndex = 9,
                buttons = listOf(
                    floorBtn("g1", 250f, isGrav = true),
                    ButtonPad("p1", 550f, CEIL_Y + 14f, isCeiling = true, isPhaseSwitch = true),
                ),
                platforms = listOf(Platform("b1", 680f, 260f, 180f, 18f, phaseGroup = 2)),
                door = Door(820f, CEIL_Y + 88f, isOpen = true, isCeiling = true),
                twist = LevelTwist.GRAVITY_FLIP_ON_BTN,
                hintText = "Переверни гравітацію і пройди по стелі до дверей!"
            )
            94 -> OneLevelDef(
                level = 94, title = "Тікай, двері!", clue = "З шипами", chapterIndex = 9,
                spikes = listOf(floorSpikes("s1", 390f, 110f, period = 2.6f)),
                door = Door(820f, FLOOR_Y, isOpen = true),
                twist = LevelTwist.DOOR_RUNAWAY,
                hintText = "Перестрибни хвилю шипів і злови двері!"
            )
            95 -> OneLevelDef(
                level = 95, title = "Низький політ", clue = "Невагомість + портал", chapterIndex = 9,
                gravityScale = 0.5f,
                platforms = listOf(Platform("wall", 500f, 220f, 26f, FLOOR_Y - 220f)),
                portals = listOf(
                    Portal(1, 310f, 220f, targetId = 2, colorIndex = 0),
                    Portal(2, 740f, 260f, targetId = 1, colorIndex = 0),
                ),
                spikes = listOf(floorSpikes("s1", 580f, 120f)),
                door = Door(856f, FLOOR_Y, isOpen = true),
                hintText = "Плавно долети до верхнього порталу."
            )
            96 -> OneLevelDef(
                level = 96, title = "Зворотна пам'ять", clue = "Інверсія + крихке", chapterIndex = 9,
                platforms = listOf(
                    Platform("p1", 290f, 444f, 140f, 18f, crumbleAfter = 0.7f),
                    Platform("p2", 520f, 444f, 140f, 18f, crumbleAfter = 0.7f),
                ),
                spikes = listOf(floorSpikes("s1", 290f, 380f)),
                twist = LevelTwist.REVERSE_CONTROLS,
                door = Door(856f, FLOOR_Y, isOpen = true),
                hintText = "Інверсія керування! Пробігай крихкими платформами."
            )
            97 -> OneLevelDef(
                level = 97, title = "Ящик крізь час", clue = "Утримай кнопку", chapterIndex = 9,
                crates = listOf(Crate("c1", 240f, FLOOR_Y - 44f)),
                buttons = listOf(floorBtn("b1", 580f)),
                spikes = listOf(floorSpikes("s1", 400f, 90f, period = 2.8f)),
                twist = LevelTwist.HOLD_BUTTON,
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Проштовхни ящик на кнопку між хвилями шипів."
            )
            98 -> OneLevelDef(
                level = 98, title = "Передсвітанок", clue = "Уся спритність", chapterIndex = 9,
                platforms = listOf(
                    Platform("p1", 250f, 434f, 110f, 18f, isBlinking = true, blinkPeriod = 2.6f),
                    Platform("p2", 450f, 354f, 110f, 18f, moveDy = -70f, moveSpeed = 1.2f),
                    Platform("p3", 650f, 354f, 110f, 18f),
                ),
                spikes = listOf(floorSpikes("s1", 250f, 460f)),
                key = KeyItem(705f, 310f),
                door = Door(856f, FLOOR_Y, isOpen = false),
                hintText = "Пройди миготливу платформу й ліфт, щоб забрати останній ключ!"
            )
            99 -> OneLevelDef(
                level = 99, title = "Останні двері", clue = "Попереду Бос", chapterIndex = 9,
                springs = listOf(SpringPad("sp1", 220f, FLOOR_Y, power = 900f)),
                portals = listOf(
                    Portal(1, 250f, 220f, targetId = 2, colorIndex = 0),
                    Portal(2, 680f, 260f, targetId = 1, colorIndex = 0),
                ),
                platforms = listOf(
                    Platform("wall", 500f, CEIL_Y, 26f, FLOOR_Y - CEIL_Y),
                    Platform("p1", 620f, 360f, 290f, 18f)
                ),
                buttons = listOf(floorBtn("b1", 720f).copy(y = 360f)),
                door = Door(840f, 360f, isOpen = false),
                hintText = "Пружина → верхній портал → кнопка → двері до Боса!"
            )

            // === LEVEL 100: FINAL 2D PLATFORMER BOSS ===
            else -> OneLevelDef(
                level = 100, title = "Вартовий Тиші", clue = "Бий по золотій кнопці!", chapterIndex = 10,
                spawnX = 140f, spawnY = FLOOR_Y - PLAYER_H,
                platforms = listOf(
                    Platform("bl", 150f, 384f, 170f, 18f),
                    Platform("br", 680f, 384f, 170f, 18f),
                ),
                buttons = listOf(
                    ButtonPad("atk0", 467f, FLOOR_Y, w = 68f, isBossAttack = true),
                    ButtonPad("atk1", 200f, 384f, w = 68f, isBossAttack = true),
                    ButtonPad("atk2", 730f, 384f, w = 68f, isBossAttack = true),
                ),
                door = Door(860f, FLOOR_Y, isOpen = false),
                twist = LevelTwist.BOSS_FIGHT,
                hintText = "Ухиляйся від атак боса й стрибай на яскраву золоту кнопку, щоб завдати удару!"
            )
        }
    }
}
