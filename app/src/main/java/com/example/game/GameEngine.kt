package com.example.game

import androidx.compose.runtime.mutableLongStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SaveRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

class GameEngine(
    private val saveRepository: SaveRepository,
    val sound: SoundEngine,
    val haptics: HapticManager,
) : ViewModel() {

    private val _hudState = MutableStateFlow(HudState())
    val hudState: StateFlow<HudState> = _hudState.asStateFlow()

    // Decoupled 60fps canvas invalidation tick so HUD StateFlow stays lightweight (~12fps)
    val renderTick = mutableLongStateOf(0L)

    var currentMap: RegionBuilder.RegionMapData = RegionBuilder.build(RegionId.ARCADIA)
        private set
    val enemies = mutableListOf<EnemyEntity>()
    val projectiles = mutableListOf<Projectile>()
    val slashes = mutableListOf<SlashArc>()
    val particles = mutableListOf<Particle>()
    val floatingTexts = mutableListOf<FloatingText>()
    val pickups = mutableListOf<PickupEntity>()
    val crops = mutableListOf<CropPlot>()
    val chests = mutableListOf<TreasureChest>()
    val nodes = mutableListOf<HarvestNode>()
    val critters = mutableListOf<AmbientCritter>()
    val placedTorches = mutableListOf<PlacedTorch>()
    val acidPuddles = mutableListOf<AcidPuddle>()
    val groundCracks = mutableListOf<GroundCrack>()
    val brokenAmphoras = mutableSetOf<String>()
    val puzzles = mutableListOf<PuzzleElement>()
    val crackedWalls = mutableListOf<CrackedWall>()
    val deployedGadgets = mutableListOf<DeployedGadget>()

    private val maxParticles = 140
    private val maxProjectiles = 48
    private val maxCracks = 12

    var playerX = currentMap.spawnX
        private set
    var playerY = currentMap.spawnY
        private set
    var camX = playerX
        private set
    var camY = playerY
        private set
    var facingX = 0f
        private set
    var facingY = 1f
        private set
    var walkPhase = 0f
        private set
    var attackSwing = 0f
        private set
    var playerHitFlash = 0f
        private set
    var timeSec = 0f
        private set
    var shakeX = 0f
        private set
    var shakeY = 0f
        private set
    var lightningAlpha = 0f
        private set
    var selectedTargetId: String? = null
        private set
    var activeMount: MountType = MountType.NONE
        private set

    // Input & Fixed timestep accumulator
    private var joyX = 0f
    private var joyY = 0f
    private var accumulator = 0f
    private val fixedDt = 1f / 60f

    // Hero State
    private var heroName = "Perseo"
    private var heroClass = HeroClass.HOPLITA
    private var appearance = HeroAppearance()
    private var level = 1
    private var xp = 0
    private var xpToNext = 80
    private var hp = 165
    private var mp = 60
    private var statPoints = 0
    private var skillPoints = 1
    private var strBonus = 0
    private var vitBonus = 0
    private var agiBonus = 0
    private var wisBonus = 0
    private var drachmas = 45
    private var obols = 15
    private var emblems = 0
    private var potions = 3
    private var torches = 5
    private var hearthRegion = RegionId.ARCADIA
    private var hearthCd = 0f
    private var ownedItems = mutableListOf<OwnedItem>()
    private var equipped = mutableMapOf<EquipSlot, String>()
    private var materials = mutableMapOf<String, Int>()
    private var skillRanks = mutableMapOf<String, Int>()
    private var professionLevels = mutableMapOf<ProfessionType, Int>()
    private var factionRep = mutableMapOf<FactionId, Int>()
    private var relicsFound = mutableSetOf<RegionId>()
    private var unlockedMounts = mutableSetOf<MountType>()
    private var achievements = mutableSetOf<String>()
    private var loreSteleRead = mutableSetOf<String>()
    private var openedChests = mutableSetOf<String>()
    private var bestiaryKills = mutableMapOf<EnemyKind, Int>()
    private var exploredChunks = mutableMapOf<RegionId, MutableSet<Int>>()
    private var questProgress = mutableMapOf<String, QuestProgress>()
    private var isTouchMode = true
    private var questStep = 0
    private var arenaWave = 0
    private var playerStatuses = mutableListOf<ActiveStatus>()

    private var timeOfDay = TimeOfDay.NOON
    private var weather = WeatherType.CLEAR
    private var dayCycleTimer = 0f
    private var weatherTimer = 0f
    private var ambientSoundTimer = 4f
    private var activeModal = ModalType.NONE
    private var dialogue: DialogueState? = null
    private var transition: RegionTransition? = null
    private var transitionPhase = 0f
    private var pendingRegion: RegionId? = null
    private var pendingSpawn: Pair<Float, Float>? = null
    private var toasts = mutableListOf<ToastMessage>()
    private var toastSeq = 1L
    private val toastTimers = mutableMapOf<Long, Float>()
    private var exportedJson = ""

    // Combat timers
    private var gcd = 0f
    private var attackCd = 0f
    private var comboStep = 0
    private var comboResetTimer = 0f
    private var skill1Cd = 0f
    private var skill2Cd = 0f
    private var skill3Cd = 0f
    private var skill4Cd = 0f
    private var dashCd = 0f
    private var dashTimer = 0f
    private var dashDirX = 0f
    private var dashDirY = 0f
    private var invulnTimer = 0f
    private var hitstopTimer = 0f
    private var slowMoTimer = 0f
    private var shakeTimer = 0f
    private var autosaveTimer = 0f
    private var hudEmitTimer = 0f
    private var showCreator = true
    private var hasSave = false

    // Responsive, localization & accessibility preferences (persisted in v6 save)
    private var orientationMode = OrientationMode.AUTO
    private var fullscreenEnabled = false
    private var autoPickup = true
    private var language = GameLanguage.detectSystem()
    private var languageSetExplicitly = false
    private var fpsCap = FrameRateCap.FPS_60
    private var textScale = TextScaleMode.NORMAL
    private var shakeIntensity = 1.0f
    private var colorblindMode = false
    private var frameThrottleAccum = 0f

    // Game feel: 120ms input buffer, Parry, guaranteed crit after Perfect Dodge/Parry, footsteps
    private var bufferedAction: String? = null
    private var bufferTimer = 0f
    private var guaranteedCrit = false
    private var footstepTimer = 0f
    private var parryCd = 0f
    private var parryTimer = 0f
    private var gamepadConnected = false

    // Phase 3 & 4: Metroidvania tools, puzzles, dynamic events, divine favor, Tartarus roguelike & NG+
    private var unlockedTools = mutableSetOf<ToolUnlock>()
    private var solvedPuzzles = mutableSetOf<String>()
    private var brokenWalls = mutableSetOf<String>()
    private var divineAthenaAres = 0
    private var divineZeusPoseidon = 0
    private var ngPlusLevel = 0
    private var tartarusActive = false
    private var tartarusChamber = 0
    private var tartarusBestChamber = 0
    private var tartarusBoonChoices = mutableListOf<TartarusBoonId>()
    private var tartarusActiveBoons = mutableSetOf<TartarusBoonId>()
    private var dynamicEvent: DynamicEventState? = null
    private var dynamicEventTimer = 42f

    // v7: Olympus Fury, deployables, meal buff, Sanctuary upgrades, trophies, cinematic banners & fishing minigame
    private var fury = 0f
    private var braziers = 2
    private var traps = 2
    private var mealBuffSec = 0f
    private var sanctuaryLevel = 1
    private var sanctuaryGardenLevel = 1
    private var sanctuaryAnvilLevel = 1
    private var trophiesUnlocked = mutableSetOf<BossTrophy>()
    private var visitedRegions = mutableSetOf<RegionId>()
    private var awakenedBosses = mutableSetOf<EnemyKind>()
    private var cinematicBanner: CinematicBanner? = null
    private var bannerTimer = 0f
    private var fishing: FishingMinigameState? = null
    private var lastEmittedHud: HudState? = null

    private fun t(key: String, vararg args: Any): String = GameI18n.t(language, key, *args)

    init {
        initAllRegionProps()
        viewModelScope.launch {
            val saved = saveRepository.loadSnapshot()
            if (saved != null) {
                hasSave = true
                if (saved.languageSetExplicitly) language = saved.language
                _hudState.value = _hudState.value.copy(
                    hasSave = true,
                    heroName = saved.heroName,
                    heroClass = saved.heroClass,
                    appearance = saved.appearance,
                    level = saved.level,
                    language = language,
                )
            } else {
                _hudState.value = _hudState.value.copy(language = language)
            }
        }
    }

    private fun initAllRegionProps() {
        crops.clear()
        chests.clear()
        nodes.clear()
        puzzles.clear()
        crackedWalls.clear()
        RegionId.entries.forEach { rid ->
            val data = RegionBuilder.build(rid)
            crops.addAll(data.crops)
            chests.addAll(data.chests)
            nodes.addAll(data.nodes)
            puzzles.addAll(data.puzzles.map { it.copy(solved = it.id in solvedPuzzles, active = it.id in solvedPuzzles) })
            crackedWalls.addAll(data.crackedWalls.map { it.copy(broken = it.id in brokenWalls) })
        }
        val ts = GameCatalog.TILE_SIZE
        if (sanctuaryGardenLevel >= 2) {
            crops.add(CropPlot("c_sanct_1", RegionId.ARCADIA, 5.5f * ts, 8.5f * ts, 2, 0.6f))
            crops.add(CropPlot("c_sanct_2", RegionId.ARCADIA, 8.5f * ts, 9.5f * ts, 3, 1f))
        }
        if (sanctuaryGardenLevel >= 3) {
            crops.add(CropPlot("c_sanct_3", RegionId.ARCADIA, 5.5f * ts, 9.5f * ts, 3, 1f))
            crops.add(CropPlot("c_sanct_4", RegionId.ARCADIA, 9.5f * ts, 8.5f * ts, 2, 0.7f))
        }
    }

    fun setJoystick(x: Float, y: Float) {
        val len = hypot(x, y)
        if (len > 0.05f) isTouchMode = true
        if (len > 1f) {
            joyX = x / len
            joyY = y / len
        } else {
            joyX = x
            joyY = y
        }
    }

    fun setInputModeTouch(touch: Boolean) {
        if (isTouchMode != touch) {
            isTouchMode = touch
            emitHud()
        }
    }

    fun startNewHero(name: String, chosenClass: HeroClass, chosenAppearance: HeroAppearance) {
        heroName = name.trim().ifBlank { "Perseo" }.take(18)
        heroClass = chosenClass
        appearance = chosenAppearance
        level = 1; xp = 0; xpToNext = 80
        statPoints = 0; skillPoints = 1
        strBonus = 0; vitBonus = 0; agiBonus = 0; wisBonus = 0
        drachmas = 50; obols = 20; emblems = 0; potions = 3; torches = 5
        hearthRegion = RegionId.ARCADIA; hearthCd = 0f
        skillRanks.clear(); relicsFound.clear(); unlockedMounts.clear(); achievements.clear()
        loreSteleRead.clear(); openedChests.clear(); bestiaryKills.clear(); placedTorches.clear()
        exploredChunks.clear(); playerStatuses.clear(); brokenAmphoras.clear(); questProgress.clear()
        unlockedTools.clear(); solvedPuzzles.clear(); brokenWalls.clear()
        divineAthenaAres = 0; divineZeusPoseidon = 0; ngPlusLevel = 0
        tartarusActive = false; tartarusChamber = 0; tartarusActiveBoons.clear(); tartarusBoonChoices.clear()
        dynamicEvent = null; dynamicEventTimer = 42f
        fury = 0f; braziers = 2; traps = 2; mealBuffSec = 0f; deployedGadgets.clear()
        sanctuaryLevel = 1; sanctuaryGardenLevel = 1; sanctuaryAnvilLevel = 1
        trophiesUnlocked.clear(); visitedRegions.clear(); awakenedBosses.clear()
        cinematicBanner = null; bannerTimer = 0f; fishing = null; lastEmittedHud = null
        factionRep.clear(); FactionId.entries.forEach { factionRep[it] = 0 }
        professionLevels.clear(); ProfessionType.entries.forEach { professionLevels[it] = 1 }
        questStep = 0; arenaWave = 0; activeMount = MountType.NONE
        questProgress["m_helos_talk"] = QuestProgress("m_helos_talk", 0, false, false)
        materials = mutableMapOf("bronce" to 3, "olivo" to 3, "cuero" to 2, "hierba" to 2, "polvo" to 1)
        ownedItems.clear(); equipped.clear()

        val startWeapon = when (chosenClass) {
            HeroClass.HOPLITA, HeroClass.HIJO_ARES -> "w_xifos"
            HeroClass.ORACULO, HeroClass.ELEMENTALISTA -> "w_baculo"
            HeroClass.CAZADOR -> "w_arco"
        }
        grantAndEquip(startWeapon)
        grantAndEquip("s_escudo_madera")
        grantAndEquip("a_quiton_blanco")
        grantAndEquip("h_casco_cuero")
        grantAndEquip("c_capa_lino")
        grantAndEquip("m_ojo_helos")

        hp = maxHp(); mp = maxMp()
        initAllRegionProps()
        loadRegion(RegionId.ARCADIA, null, playFade = true)
        showCreator = false; hasSave = true; activeModal = ModalType.NONE; dialogue = null
        pushToast(t("toast_welcome_new", heroName))
        saveGame()
        emitHud()
    }

    fun continueSavedGame() {
        viewModelScope.launch {
            val saved = saveRepository.loadSnapshot() ?: return@launch
            applySnapshot(saved)
            showCreator = false; activeModal = ModalType.NONE; dialogue = null
            pushToast(t("toast_welcome_back", heroName))
            emitHud()
        }
    }

    private fun applySnapshot(s: SaveSnapshot) {
        heroName = s.heroName; heroClass = s.heroClass; appearance = s.appearance
        level = s.level; xp = s.xp; xpToNext = s.xpToNext
        statPoints = s.statPoints; skillPoints = s.skillPoints
        strBonus = s.strBonus; vitBonus = s.vitBonus; agiBonus = s.agiBonus; wisBonus = s.wisBonus
        drachmas = s.drachmas; obols = s.obols; emblems = s.emblems; potions = s.potions; torches = s.torches
        hearthRegion = s.hearthRegion; questStep = s.questStep; arenaWave = s.arenaWave
        sound.muted = s.muted
        sound.musicVolume = s.musicVolume.coerceIn(0f, 1f)
        sound.sfxVolume = s.sfxVolume.coerceIn(0f, 1f)
        haptics.enabled = s.hapticsEnabled
        orientationMode = s.orientationMode
        fullscreenEnabled = s.fullscreenEnabled
        autoPickup = s.autoPickup
        if (s.languageSetExplicitly) {
            language = s.language
            languageSetExplicitly = true
        }
        fpsCap = s.fpsCap
        textScale = s.textScale
        shakeIntensity = s.shakeIntensity.coerceIn(0f, 1f)
        colorblindMode = s.colorblindMode
        unlockedTools = s.unlockedTools.mapNotNull { runCatching { ToolUnlock.valueOf(it) }.getOrNull() }.toMutableSet()
        solvedPuzzles = s.solvedPuzzles.toMutableSet()
        brokenWalls = s.brokenWalls.toMutableSet()
        divineAthenaAres = s.divineAthenaAres.coerceIn(-100, 100)
        divineZeusPoseidon = s.divineZeusPoseidon.coerceIn(-100, 100)
        ngPlusLevel = s.ngPlusLevel.coerceAtLeast(0)
        tartarusBestChamber = s.tartarusBestChamber.coerceAtLeast(0)
        tartarusActive = false; tartarusActiveBoons.clear(); tartarusBoonChoices.clear()
        braziers = s.braziers.coerceAtLeast(0)
        traps = s.traps.coerceAtLeast(0)
        sanctuaryLevel = s.sanctuaryLevel.coerceIn(1, 3)
        sanctuaryGardenLevel = s.sanctuaryGardenLevel.coerceIn(1, 3)
        sanctuaryAnvilLevel = s.sanctuaryAnvilLevel.coerceIn(1, 2)
        trophiesUnlocked = s.trophiesUnlocked.mapNotNull { runCatching { BossTrophy.valueOf(it) }.getOrNull() }.toMutableSet()
        visitedRegions = s.visitedRegions.mapNotNull { runCatching { RegionId.valueOf(it) }.getOrNull() }.toMutableSet()
        awakenedBosses = s.awakenedBosses.mapNotNull { runCatching { EnemyKind.valueOf(it) }.getOrNull() }.toMutableSet()
        fury = 0f; mealBuffSec = 0f; fishing = null; cinematicBanner = null; bannerTimer = 0f; deployedGadgets.clear(); lastEmittedHud = null
        ownedItems = s.ownedItems.toMutableList()
        equipped = s.equipped.mapNotNull { (k, v) -> runCatching { EquipSlot.valueOf(k) to v }.getOrNull() }.toMap().toMutableMap()
        materials = s.materials.toMutableMap()
        skillRanks = s.skillRanks.toMutableMap()
        professionLevels = s.professionLevels.mapNotNull { (k, v) -> runCatching { ProfessionType.valueOf(k) to v }.getOrNull() }.toMap().toMutableMap()
        factionRep = s.factionRep.mapNotNull { (k, v) -> runCatching { FactionId.valueOf(k) to v }.getOrNull() }.toMap().toMutableMap()
        relicsFound = s.relicsFound.mapNotNull { runCatching { RegionId.valueOf(it) }.getOrNull() }.toMutableSet()
        unlockedMounts = s.unlockedMounts.mapNotNull { runCatching { MountType.valueOf(it) }.getOrNull() }.toMutableSet()
        activeMount = if (s.activeMount in unlockedMounts) s.activeMount else MountType.NONE
        achievements = s.achievements.toMutableSet()
        loreSteleRead = s.loreSteleRead.toMutableSet()
        openedChests = s.openedChests.toMutableSet()
        brokenAmphoras.clear(); brokenAmphoras.addAll(s.brokenAmphoras)
        questProgress = s.questProgress.toMutableMap()
        if (questProgress.isEmpty()) {
            // Migrate legacy questStep / relicsFound into dynamic QuestCatalog entries
            if (questStep > 0 || relicsFound.isNotEmpty() || s.currentRegion != RegionId.ARCADIA) {
                questProgress["m_helos_talk"] = QuestProgress("m_helos_talk", 1, true, true)
                questProgress["m_helos_relic"] = QuestProgress("m_helos_relic", if (RegionId.ARCADIA in relicsFound) 1 else 0, RegionId.ARCADIA in relicsFound, RegionId.ARCADIA in relicsFound)
            } else {
                questProgress["m_helos_talk"] = QuestProgress("m_helos_talk", 0, false, false)
            }
            ensureRegionMainQuest(s.currentRegion)
        }
        bestiaryKills = s.bestiaryKills.mapNotNull { (k, v) -> runCatching { EnemyKind.valueOf(k) to v }.getOrNull() }.toMap().toMutableMap()
        exploredChunks = s.exploredChunks.mapNotNull { (k, v) -> runCatching { RegionId.valueOf(k) to v.toMutableSet() }.getOrNull() }.toMap().toMutableMap()

        initAllRegionProps()
        chests.forEachIndexed { i, ch -> if (ch.id in openedChests) chests[i] = ch.copy(opened = true) }
        s.crops.forEach { sc ->
            val i = crops.indexOfFirst { it.id == sc.id }
            if (i >= 0) crops[i] = crops[i].copy(stage = sc.stage, progress = sc.progress)
        }
        placedTorches.clear()
        placedTorches.addAll(s.placedTorches.map { PlacedTorch(it.id, it.region, it.x, it.y) })
        hp = s.hp.coerceIn(1, maxHp()); mp = s.mp.coerceIn(0, maxMp())
        loadRegion(s.currentRegion, s.playerX to s.playerY, playFade = true)
    }

    private fun buildSnapshot(): SaveSnapshot = SaveSnapshot(
        saveVersion = 7,
        heroName = heroName,
        heroClass = heroClass,
        appearance = appearance,
        level = level, xp = xp, xpToNext = xpToNext, hp = hp, mp = mp,
        statPoints = statPoints, skillPoints = skillPoints,
        strBonus = strBonus, vitBonus = vitBonus, agiBonus = agiBonus, wisBonus = wisBonus,
        drachmas = drachmas, obols = obols, emblems = emblems, potions = potions, torches = torches,
        currentRegion = currentMap.id, hearthRegion = hearthRegion, playerX = playerX, playerY = playerY,
        ownedItems = ownedItems.toList(),
        equipped = equipped.mapKeys { it.key.name },
        materials = materials.toMap(),
        skillRanks = skillRanks.toMap(),
        professionLevels = professionLevels.mapKeys { it.key.name },
        factionRep = factionRep.mapKeys { it.key.name },
        relicsFound = relicsFound.map { it.name }.toSet(),
        unlockedMounts = unlockedMounts.map { it.name }.toSet(),
        activeMount = activeMount,
        achievements = achievements.toSet(),
        loreSteleRead = loreSteleRead.toSet(),
        openedChests = openedChests.toSet(),
        brokenAmphoras = brokenAmphoras.toSet(),
        questProgress = questProgress.toMap(),
        bestiaryKills = bestiaryKills.mapKeys { it.key.name },
        exploredChunks = exploredChunks.mapKeys { it.key.name }.mapValues { it.value.toSet() },
        questStep = questStep, arenaWave = arenaWave,
        crops = crops.map { SavedCrop(it.id, it.region, it.stage, it.progress) },
        placedTorches = placedTorches.map { SavedTorch(it.id, it.region, it.x, it.y) },
        muted = sound.muted, hapticsEnabled = haptics.enabled,
        orientationMode = orientationMode, fullscreenEnabled = fullscreenEnabled,
        autoPickup = autoPickup, musicVolume = sound.musicVolume, sfxVolume = sound.sfxVolume,
        language = language, languageSetExplicitly = languageSetExplicitly,
        fpsCap = fpsCap, textScale = textScale, shakeIntensity = shakeIntensity,
        colorblindMode = colorblindMode,
        unlockedTools = unlockedTools.map { it.name }.toSet(),
        solvedPuzzles = solvedPuzzles.toSet(),
        brokenWalls = brokenWalls.toSet(),
        divineAthenaAres = divineAthenaAres,
        divineZeusPoseidon = divineZeusPoseidon,
        ngPlusLevel = ngPlusLevel,
        tartarusBestChamber = tartarusBestChamber,
        braziers = braziers,
        traps = traps,
        sanctuaryLevel = sanctuaryLevel,
        sanctuaryGardenLevel = sanctuaryGardenLevel,
        sanctuaryAnvilLevel = sanctuaryAnvilLevel,
        trophiesUnlocked = trophiesUnlocked.map { it.name }.toSet(),
        visitedRegions = visitedRegions.map { it.name }.toSet(),
        awakenedBosses = awakenedBosses.map { it.name }.toSet(),
    )

    fun saveGame(showToast: Boolean = false) {
        if (showCreator) return
        val snap = buildSnapshot()
        viewModelScope.launch {
            saveRepository.saveSnapshot(snap)
            hasSave = true
        }
        if (showToast) {
            pushToast(t("toast_saved"))
            sound.play(Sfx.COIN)
            emitHud()
        }
    }

    fun exportSaveJson(): String {
        exportedJson = saveRepository.exportToJson(buildSnapshot())
        pushToast(t("toast_json_exported"))
        emitHud()
        return exportedJson
    }

    fun importSaveJson(raw: String) {
        val snap = saveRepository.importFromJson(raw)
        if (snap == null) {
            pushToast(t("toast_json_invalid"))
            emitHud()
            return
        }
        applySnapshot(snap)
        showCreator = false; activeModal = ModalType.NONE
        pushToast(t("toast_imported", heroName, level))
        saveGame()
        emitHud()
    }

    fun reopenCreator() { showCreator = true; activeModal = ModalType.NONE; emitHud() }
    fun resetAndDeleteSave() {
        viewModelScope.launch {
            saveRepository.clearSave()
            hasSave = false; showCreator = true; activeModal = ModalType.NONE
            emitHud()
        }
    }

    private fun grantAndEquip(defId: String) {
        val def = GameCatalog.ITEM_MAP[defId] ?: return
        val inst = GameCatalog.rollOwnedItem(defId, allowAffix = false)
        ownedItems.add(inst)
        equipped[def.slot] = inst.instanceId
    }

    private fun grantRolledItem(defId: String): Pair<ItemDef, OwnedItem>? {
        val def = GameCatalog.ITEM_MAP[defId] ?: return null
        val inst = GameCatalog.rollOwnedItem(defId, allowAffix = true)
        ownedItems.add(inst)
        return def to inst
    }

    fun equippedDefMap(): Map<EquipSlot, ItemDef> = equipped.mapNotNull { (slot, id) ->
        ownedItems.find { it.instanceId == id }?.let { GameCatalog.ITEM_MAP[it.defId] }?.let { slot to it }
    }.toMap()

    private fun equippedPairs(): List<Pair<OwnedItem, ItemDef>> = equipped.values.mapNotNull { id ->
        val inst = ownedItems.find { it.instanceId == id } ?: return@mapNotNull null
        val def = GameCatalog.ITEM_MAP[inst.defId] ?: return@mapNotNull null
        inst to def
    }

    private fun activeSetBonusesList(): List<SetBonusDef> {
        val counts = equippedPairs().mapNotNull { it.second.setTag }.groupingBy { it }.eachCount()
        return GameCatalog.SET_BONUSES.filter { (counts[it.tag] ?: 0) >= it.reqPieces }
    }

    private fun skillRank(id: String): Int = skillRanks[id] ?: 0

    fun maxHp(): Int = heroClass.baseHp + appearance.deity.hpBonus + (level - 1) * 20 + vitBonus * 14 +
        skillRank("atenea_1") * 26 + equippedPairs().sumOf { it.second.hpBonus + it.first.affixHp } +
        activeSetBonusesList().sumOf { it.hpBonus }

    fun maxMp(): Int = heroClass.baseMp + appearance.deity.mpBonus + (level - 1) * 10 + wisBonus * 10 +
        skillRank("zeus_1") * 20 + (if (divineZeusPoseidon >= 25) 15 else 0) +
        (if (TartarusBoonId.POSEIDON_SURGE in tartarusActiveBoons) 25 else 0) +
        equippedPairs().sumOf { it.second.mpBonus }

    fun totalAtk(): Int {
        val raw = heroClass.baseAtk + appearance.deity.atkBonus + (level - 1) * 3 + strBonus * 3 +
            skillRank("ares_1") * 4 + equippedPairs().sumOf { it.second.atkBonus + it.first.affixAtk + it.first.enchantAtk } +
            activeSetBonusesList().sumOf { it.atkBonus }
        val favorMult = if (divineAthenaAres <= -25) 1.12f else 1f
        val boonMult = if (TartarusBoonId.ARES_FURY in tartarusActiveBoons) 1.22f else 1f
        val anvilMult = when {
            sanctuaryAnvilLevel >= 2 -> 1.10f
            sanctuaryLevel >= 2 -> 1.05f
            else -> 1f
        }
        val mealMult = if (mealBuffSec > 0f) 1.12f else 1f
        return (raw * favorMult * boonMult * anvilMult * mealMult).toInt()
    }

    fun totalDef(): Int {
        val raw = heroClass.baseDef + appearance.deity.defBonus + (level - 1) + vitBonus +
            skillRank("atenea_2") * 4 + equippedPairs().sumOf { it.second.defBonus + it.first.enchantDef } +
            activeSetBonusesList().sumOf { it.defBonus }
        val favorMult = if (divineAthenaAres >= 25) 1.10f else 1f
        val boonMult = if (TartarusBoonId.ATHENA_AEGIS in tartarusActiveBoons) 1.25f else 1f
        return (raw * favorMult * boonMult).toInt()
    }

    fun totalCritPct(): Int = (10 + appearance.deity.critBonus + agiBonus * 2 + skillRank("ares_2") * 4 +
        (if (weather == WeatherType.STORM) 6 else 0) +
        (if (TartarusBoonId.ARTEMIS_CRIT in tartarusActiveBoons) 15 else 0) +
        equippedPairs().sumOf { it.second.critBonus + it.first.affixCrit } +
        activeSetBonusesList().sumOf { it.critBonus }).coerceIn(5, 85)

    fun moveSpeed(): Float {
        val base = heroClass.baseSpd + appearance.deity.speedBonus + agiBonus * 5f + skillRank("zeus_2") * 9f
        val hasteMult = if (hasStatus(playerStatuses, StatusEffectType.HASTE)) 1.25f else 1f
        val slowMult = if (hasStatus(playerStatuses, StatusEffectType.SLOW)) 0.7f else 1f
        val bootsMult = if (ToolUnlock.HERMES_BOOTS in unlockedTools) 1.14f else 1f
        val boonMult = if (TartarusBoonId.HERMES_SWIFT in tartarusActiveBoons) 1.20f else 1f
        return base * activeMount.speedMult * hasteMult * slowMult * bootsMult * boonMult
    }

    private fun avgItemLevel(): Int {
        val list = equippedPairs().map { it.first.iLvl }
        return if (list.isEmpty()) 10 else list.sum() / list.size
    }

    private fun cdMult(): Float = (1f - skillRank("zeus_3") * 0.12f).coerceAtLeast(0.55f)
    private fun skillDmgMult(): Float = 1f + skillRank("ares_3") * 0.15f

    private fun hasStatus(list: List<ActiveStatus>, t: StatusEffectType) = list.any { it.type == t }

    private fun applyStatus(list: MutableList<ActiveStatus>, type: StatusEffectType, duration: Float, power: Int = 0) {
        val idx = list.indexOfFirst { it.type == type }
        if (idx >= 0) {
            list[idx] = list[idx].copy(remaining = duration.coerceAtLeast(list[idx].remaining), power = power.coerceAtLeast(list[idx].power))
        } else {
            list.add(ActiveStatus(type, duration, power))
        }
    }

    private fun loadRegion(regionId: RegionId, customSpawn: Pair<Float, Float>?, playFade: Boolean) {
        currentMap = RegionBuilder.build(regionId)
        enemies.clear()
        val ngMult = 1f + ngPlusLevel * 0.38f
        enemies.addAll(
            currentMap.initialEnemies()
                .filter { !(it.kind.isBoss && !it.kind.name.contains("CHAMPION") && regionId in relicsFound) }
                .mapIndexed { idx, e ->
                    val elite = !e.kind.isBoss && (ngPlusLevel > 0 || idx == 1)
                    val sHp = (e.maxHp * ngMult * (if (elite) 1.32f else 1f)).toInt()
                    e.copy(hp = sHp, maxHp = sHp, isElite = elite, maxStagger = if (e.kind.isBoss) 120f else if (elite) 85f else 65f)
                },
        )
        critters.clear()
        critters.addAll(currentMap.critters.map { it.copy() })
        projectiles.clear(); slashes.clear(); particles.clear(); floatingTexts.clear(); pickups.clear(); acidPuddles.clear(); groundCracks.clear()
        dynamicEvent = null
        selectedTargetId = null
        val spawn = customSpawn ?: (currentMap.spawnX to currentMap.spawnY)
        playerX = spawn.first; playerY = spawn.second; camX = playerX; camY = playerY
        weather = when (regionId) {
            RegionId.TARTARUS -> WeatherType.ASH
            RegionId.OLYMPUS -> WeatherType.STORM
            RegionId.LERNA -> WeatherType.MIST
            RegionId.SIRENS -> WeatherType.RAIN
            else -> WeatherType.CLEAR
        }
        // Auto-advance region main quest when the hero travels beyond Helos!
        if (regionId != RegionId.ARCADIA && regionId != RegionId.ARENA) {
            if (questStep == 0) {
                questStep = 1
                questProgress["m_helos_talk"] = QuestProgress("m_helos_talk", 1, true, true)
            }
            ensureRegionMainQuest(regionId)
        }
        markExplored()
        if (playFade) {
            transition = RegionTransition(GameI18n.regionTitle(language, regionId), GameI18n.regionSubtitle(language, regionId), 1f)
            transitionPhase = 1.4f
        }
        if (!showCreator && visitedRegions.add(regionId)) {
            triggerBanner(GameI18n.regionTitle(language, regionId), GameI18n.regionSubtitle(language, regionId), isBoss = false)
        }
    }

    private fun triggerBanner(title: String, subtitle: String, isBoss: Boolean) {
        cinematicBanner = CinematicBanner(title, subtitle, isBoss, 0f)
        bannerTimer = 3.2f
        sound.play(Sfx.BANNER_EPIC)
    }

    private fun ensureRegionMainQuest(regionId: RegionId) {
        val main = QuestCatalog.ALL.firstOrNull {
            it.kind == QuestKind.MAIN && it.region == regionId && it.goalType == QuestGoalType.CLAIM_RELIC
        } ?: return
        if (main.id !in questProgress && regionId !in relicsFound) {
            questProgress[main.id] = QuestProgress(main.id, 0, false, false)
        }
    }

    fun acceptQuest(questId: String) {
        val def = QuestCatalog.MAP[questId] ?: return
        if (questId in questProgress) return
        questProgress[questId] = QuestProgress(questId, 0, false, false)
        pushToast(t("toast_quest_accepted", GameI18n.questTitle(language, def)))
        sound.play(Sfx.COIN)
        saveGame(); emitHud()
    }

    fun turnInQuest(questId: String) {
        val def = QuestCatalog.MAP[questId] ?: return
        val p = questProgress[questId] ?: return
        if (!p.completed || p.turnedIn) return
        questProgress[questId] = p.copy(turnedIn = true)
        gainXp(def.rewardXp)
        drachmas += def.rewardDrachmas
        obols += def.rewardObols
        addRep(def.region.faction, def.rewardRep)
        val itemTxt = def.rewardItemId?.let { grantRolledItem(it)?.first?.name }
        if (def.id == "m_helos_talk") {
            questStep = questStep.coerceAtLeast(1)
            questProgress["m_helos_relic"] = questProgress["m_helos_relic"] ?: QuestProgress("m_helos_relic", if (RegionId.ARCADIA in relicsFound) 1 else 0, RegionId.ARCADIA in relicsFound, false)
        }
        val extra = itemTxt?.let { " · $it" } ?: ""
        pushToast(t("quest_reward_toast", GameI18n.questTitle(language, def), def.rewardXp, def.rewardDrachmas, def.rewardObols) + extra)
        sound.play(Sfx.ACHIEVEMENT)
        haptics.trigger(HapticStyle.SUCCESS)
        saveGame(); emitHud()
    }

    private fun advanceQuestGoal(type: QuestGoalType, enemyKind: EnemyKind? = null, region: RegionId = currentMap.id) {
        var changed = false
        QuestCatalog.ALL.forEach { q ->
            if (q.goalType != type) return@forEach
            if (q.region != region && type != QuestGoalType.TALK_NPC) return@forEach
            if (type == QuestGoalType.KILL_KIND && q.targetEnemyKind != enemyKind) return@forEach
            val existing = questProgress[q.id]
            if (existing == null) {
                if (q.kind == QuestKind.SIDE && q.region == region) {
                    val np = 1.coerceAtMost(q.targetCount)
                    val done = np >= q.targetCount
                    questProgress[q.id] = QuestProgress(q.id, np, done, false)
                    if (done) pushToast(t("toast_quest_ready", GameI18n.questTitle(language, q)))
                    changed = true
                }
                return@forEach
            }
            if (existing.turnedIn || existing.completed) return@forEach
            val np = (existing.progress + 1).coerceAtMost(q.targetCount)
            val done = np >= q.targetCount
            questProgress[q.id] = existing.copy(progress = np, completed = done)
            if (done) {
                pushToast(t("toast_quest_ready", GameI18n.questTitle(language, q)))
                sound.play(Sfx.ACHIEVEMENT)
            }
            changed = true
        }
        if (changed) saveGame()
    }

    fun amphoraKey(x: Float, y: Float): String = "${currentMap.id.name}_amp_${x.toInt()}_${y.toInt()}"

    fun isAmphoraBroken(p: WorldProp): Boolean = amphoraKey(p.x, p.y) in brokenAmphoras

    private fun tryBreakAmphoras(cx: Float, cy: Float, radius: Float) {
        var brokeAny = false
        currentMap.props.forEach { p ->
            if (p.type != PropType.AMPHORA) return@forEach
            val key = amphoraKey(p.x, p.y)
            if (key in brokenAmphoras) return@forEach
            if (hypot(p.x - cx, p.y - cy) <= radius + 16f) {
                brokenAmphoras.add(key)
                brokeAny = true
                spawnBurst(p.x, p.y, 0xFFB86B3B, 14)
                spawnBurst(p.x, p.y, 0xFFD99A66, 8)
                spawnFloatingText(p.x, p.y - 16f, t("crack_fx"), 0xFFFFE699, 0.9f)
                sound.play(Sfx.HIT)
                if (Random.nextBoolean()) {
                    pickups.add(PickupEntity(UUID.randomUUID().toString(), p.x - 4f, p.y, "🪙", t("pickup_drachmas", 12), drachmas = 12, obols = 2, kind = PickupKind.COINS))
                } else {
                    pickups.add(PickupEntity(UUID.randomUUID().toString(), p.x + 4f, p.y, "🌿", t("pickup_mat", 1, GameI18n.materialName(language, "hierba")), matId = "hierba", matCount = 1, kind = PickupKind.MATERIAL))
                }
                advanceQuestGoal(QuestGoalType.BREAK_AMPHORAS)
            }
        }
        if (brokeAny) {
            haptics.trigger(HapticStyle.LIGHT)
            saveGame()
        }
    }

    fun activeObjectiveWorldPos(): Triple<Float, Float, String>? {
        val boss = enemies.firstOrNull { !it.dead && it.kind.isBoss && it.kind != EnemyKind.CHAMPION_AI }
        if (currentMap.id !in relicsFound && boss != null) {
            return Triple(boss.x, boss.y, GameI18n.enemyName(language, boss.kind))
        }
        if (currentMap.id !in relicsFound && currentMap.relicX > 0f) {
            return Triple(currentMap.relicX, currentMap.relicY, t("compass_relic"))
        }
        val ready = QuestCatalog.ALL.firstOrNull { q ->
            q.region == currentMap.id && questProgress[q.id]?.let { it.completed && !it.turnedIn } == true
        }
        if (ready != null) {
            val npc = currentMap.npcs.firstOrNull { it.id == ready.giverNpcId }
            if (npc != null) return Triple(npc.x, npc.y, npc.name)
        }
        if (currentMap.id == RegionId.ARCADIA && questStep == 0) {
            currentMap.npcs.firstOrNull { it.id == "casandra" }?.let { return Triple(it.x, it.y, "Casandra") }
        }
        val nextUnclaimed = listOf(
            RegionId.ARCADIA, RegionId.SIRENS, RegionId.LERNA,
            RegionId.CRETE, RegionId.OLYMPUS, RegionId.TARTARUS,
        ).firstOrNull { it !in relicsFound }
        if (nextUnclaimed != null && nextUnclaimed != currentMap.id) {
            val portal = currentMap.portals.firstOrNull { it.targetRegion == nextUnclaimed }
                ?: currentMap.portals.firstOrNull()
            if (portal != null) return Triple(portal.x, portal.y, GameI18n.regionTitle(language, portal.targetRegion))
        }
        return null
    }

    fun npcMarkerType(npcId: String): String? {
        // Turn-in ready ('?'), main quest ('!'), or side quest ('blue!')
        val turnIn = QuestCatalog.ALL.any { q ->
            q.giverNpcId == npcId && questProgress[q.id]?.let { it.completed && !it.turnedIn } == true
        }
        if (turnIn) return "TURN_IN"
        val mainAvailable = QuestCatalog.ALL.any { q ->
            q.giverNpcId == npcId && q.kind == QuestKind.MAIN && q.region == currentMap.id &&
                q.region !in relicsFound && (questProgress[q.id]?.turnedIn != true)
        }
        if (mainAvailable) return "MAIN"
        val sideAvailable = QuestCatalog.ALL.any { q ->
            q.giverNpcId == npcId && q.kind == QuestKind.SIDE && q.region == currentMap.id &&
                questProgress[q.id] == null
        }
        if (sideAvailable) return "SIDE"
        return null
    }

    private fun markExplored() {
        val set = exploredChunks.getOrPut(currentMap.id) { mutableSetOf() }
        val pc = (playerX / GameCatalog.TILE_SIZE).toInt()
        val pr = (playerY / GameCatalog.TILE_SIZE).toInt()
        for (dr in -4..4) for (dc in -4..4) {
            val r = (pr + dr).coerceIn(0, GameCatalog.MAP_ROWS - 1)
            val c = (pc + dc).coerceIn(0, GameCatalog.MAP_COLS - 1)
            set.add(r * 100 + c)
        }
    }

    fun requestTravel(regionId: RegionId, customSpawn: Pair<Float, Float>? = null) {
        activeModal = ModalType.NONE; dialogue = null
        if (regionId == currentMap.id) return
        pendingRegion = regionId; pendingSpawn = customSpawn
        transition = RegionTransition(GameI18n.regionTitle(language, regionId), GameI18n.regionSubtitle(language, regionId), 0.05f)
        transitionPhase = 1.7f
        emitHud()
    }

    fun useHearthstone() {
        if (hearthCd > 0f) {
            pushToast(t("toast_hearth_cd", String.format("%.0f", hearthCd)))
            return
        }
        hearthCd = 30f
        requestTravel(hearthRegion)
        pushToast(t("toast_returning", GameI18n.regionTitle(language, hearthRegion)))
        sound.play(Sfx.RELIC)
    }

    fun toggleMount() {
        if (activeMount != MountType.NONE) {
            activeMount = MountType.NONE
            pushToast(t("toast_dismount"))
        } else {
            val best = unlockedMounts.maxByOrNull { it.speedMult }
            if (best == null || best == MountType.NONE) {
                pushToast(t("toast_unlock_mount_hint"))
                return
            }
            activeMount = best
            sound.play(Sfx.MOUNT)
            pushToast(t("toast_mount_on", GameI18n.mountName(language, best)))
        }
        emitHud()
    }

    fun unlockMount(mount: MountType) {
        if (mount in unlockedMounts || mount == MountType.NONE) {
            activeMount = mount; emitHud(); return
        }
        if (relicsFound.size < mount.requiredRelics) {
            pushToast(t("toast_need_relics", mount.requiredRelics))
            return
        }
        if (obols < mount.costObols) {
            pushToast(t("toast_need_obols", mount.costObols))
            return
        }
        obols -= mount.costObols
        unlockedMounts.add(mount)
        activeMount = mount
        unlockAchievement("ach_mount")
        sound.play(Sfx.MOUNT_UNLOCK)
        pushToast(t("toast_mount_unlocked", GameI18n.mountName(language, mount)))
        saveGame(); emitHud()
    }

    fun cycleTarget() {
        val living = enemies.filter { !it.dead && hypot(it.x - playerX, it.y - playerY) < 420f }
            .sortedBy { hypot(it.x - playerX, it.y - playerY) }
        if (living.isEmpty()) {
            selectedTargetId = null
            emitHud()
            return
        }
        val curIdx = living.indexOfFirst { it.id == selectedTargetId }
        val next = living[(curIdx + 1) % living.size]
        selectedTargetId = next.id
        haptics.trigger(HapticStyle.LIGHT)
        emitHud()
    }

    fun openModal(modal: ModalType) {
        val next = if (activeModal == modal) ModalType.NONE else modal
        if (next != activeModal) {
            sound.play(if (next == ModalType.NONE) Sfx.UI_CLOSE else Sfx.UI_OPEN)
        }
        activeModal = next
        if (activeModal != ModalType.NONE) dialogue = null
        emitHud()
    }

    fun closeModal() {
        if (activeModal != ModalType.NONE) sound.play(Sfx.UI_CLOSE)
        activeModal = ModalType.NONE
        emitHud()
    }
    fun closeDialogue() { dialogue = null; emitHud() }
    fun toggleMute() { sound.muted = !sound.muted; saveGame(); emitHud() }
    fun toggleHaptics() { haptics.enabled = !haptics.enabled; saveGame(); emitHud() }
    fun setOrientationMode(mode: OrientationMode) {
        if (orientationMode != mode) {
            orientationMode = mode
            saveGame()
            emitHud()
        }
    }
    fun setFullscreenEnabled(enabled: Boolean) {
        if (fullscreenEnabled != enabled) {
            fullscreenEnabled = enabled
            saveGame()
            emitHud()
        }
    }
    fun setAutoPickup(enabled: Boolean) {
        autoPickup = enabled
        saveGame()
        emitHud()
    }
    fun setMusicVolume(vol: Float) {
        sound.musicVolume = vol.coerceIn(0f, 1f)
        emitHud()
    }
    fun setSfxVolume(vol: Float) {
        sound.sfxVolume = vol.coerceIn(0f, 1f)
        emitHud()
    }
    fun setLanguage(lang: GameLanguage) {
        if (language != lang || !languageSetExplicitly) {
            language = lang
            languageSetExplicitly = true
            pushToast(t("toast_lang_changed"))
            saveGame()
            emitHud()
        }
    }
    fun setFpsCap(cap: FrameRateCap) {
        fpsCap = cap
        saveGame()
        emitHud()
    }
    fun setTextScale(mode: TextScaleMode) {
        textScale = mode
        saveGame()
        emitHud()
    }
    fun setShakeIntensity(value: Float) {
        shakeIntensity = value.coerceIn(0f, 1f)
        saveGame()
        emitHud()
    }
    fun setColorblindMode(enabled: Boolean) {
        colorblindMode = enabled
        saveGame()
        emitHud()
    }
    fun setGamepadConnected(connected: Boolean) {
        if (gamepadConnected != connected) {
            gamepadConnected = connected
            if (connected) isTouchMode = false
            emitHud()
        }
    }
    fun offerDivineFavor(god: String) {
        val cost = 30
        if (drachmas < cost) {
            pushToast(t("toast_no_drachmas", cost))
            return
        }
        drachmas -= cost
        when (god) {
            "ATHENA" -> divineAthenaAres = (divineAthenaAres + 20).coerceAtMost(100)
            "ARES" -> divineAthenaAres = (divineAthenaAres - 20).coerceAtLeast(-100)
            "ZEUS" -> divineZeusPoseidon = (divineZeusPoseidon + 20).coerceAtMost(100)
            "POSEIDON" -> divineZeusPoseidon = (divineZeusPoseidon - 20).coerceAtLeast(-100)
        }
        val label = when (god) {
            "ATHENA" -> GameI18n.deityName(language, DeityPatron.ATENEA)
            "ARES" -> GameI18n.deityName(language, DeityPatron.ARES)
            "ZEUS" -> GameI18n.deityName(language, DeityPatron.ZEUS)
            else -> if (language == GameLanguage.EN) "Poseidon" else "Poseidón"
        }
        pushToast(t("toast_favor_up", label))
        sound.play(Sfx.SHRINE_BLESS)
        haptics.trigger(HapticStyle.SUCCESS)
        saveGame()
        emitHud()
    }
    fun startTartarusDescent() {
        tartarusActive = true
        tartarusChamber = 0
        tartarusActiveBoons.clear()
        tartarusBoonChoices.clear()
        activeModal = ModalType.NONE
        dialogue = null
        loadRegion(RegionId.ARENA, 18 * GameCatalog.TILE_SIZE to 19 * GameCatalog.TILE_SIZE, playFade = true)
        spawnNextTartarusChamber()
        sound.play(Sfx.PORTAL_TARTARUS)
        emitHud()
    }
    fun exitTartarusDescent() {
        tartarusActive = false
        tartarusBoonChoices.clear()
        activeModal = ModalType.NONE
        requestTravel(RegionId.ARCADIA)
        saveGame()
        emitHud()
    }
    private fun spawnNextTartarusChamber() {
        tartarusChamber++
        if (tartarusChamber > tartarusBestChamber) tartarusBestChamber = tartarusChamber
        enemies.clear()
        val scale = 1f + ngPlusLevel * 0.38f + (tartarusChamber - 1) * 0.22f
        val pool = listOf(EnemyKind.CERBERUS, EnemyKind.SHADE, EnemyKind.DARK_HOPLITE, EnemyKind.CYCLOPS, EnemyKind.MEDUSA)
        val count = (2 + tartarusChamber / 2).coerceAtMost(5)
        for (i in 0 until count) {
            val k = if (tartarusChamber % 3 == 0 && i == 0) EnemyKind.BOSS_CHRONOS else pool.random()
            val ex = (13 + (i * 3) % 10) * GameCatalog.TILE_SIZE
            val ey = (10 + (i / 3) * 3) * GameCatalog.TILE_SIZE
            val mHp = (k.maxHp * scale * (if (k.isBoss) 0.55f else 0.85f)).toInt()
            enemies.add(EnemyEntity("tart_${tartarusChamber}_$i", k, ex, ey, ex, ey, mHp, mHp, isElite = !k.isBoss && i == 0, maxStagger = if (k.isBoss) 115f else 75f))
        }
        pushToast(t("toast_tartarus_start", tartarusChamber))
    }
    fun pickTartarusBoon(boon: TartarusBoonId) {
        tartarusActiveBoons.add(boon)
        tartarusBoonChoices.clear()
        activeModal = ModalType.NONE
        if (boon == TartarusBoonId.POSEIDON_SURGE) hp = (hp + 40).coerceAtMost(maxHp())
        pushToast(t("toast_boon_pick", GameI18n.boonName(language, boon)))
        sound.play(Sfx.RELIC)
        spawnNextTartarusChamber()
        saveGame()
        emitHud()
    }
    fun startNewGamePlus() {
        val canStart = relicsFound.size >= 6 || (bestiaryKills[EnemyKind.BOSS_CHRONOS] ?: 0) > 0
        if (!canStart) return
        ngPlusLevel++
        relicsFound.clear()
        openedChests.clear()
        solvedPuzzles.clear()
        questProgress.clear()
        questStep = 0
        questProgress["m_helos_talk"] = QuestProgress("m_helos_talk", 0, false, false)
        initAllRegionProps()
        hp = maxHp(); mp = maxMp()
        tartarusActive = false
        activeModal = ModalType.NONE
        loadRegion(RegionId.ARCADIA, null, playFade = true)
        pushToast(t("toast_ng_plus", ngPlusLevel))
        sound.play(Sfx.LEVEL_UP)
        haptics.trigger(HapticStyle.SUCCESS)
        saveGame()
        emitHud()
    }
    fun unlockTool(tool: ToolUnlock) {
        if (unlockedTools.add(tool)) {
            val nm = if (tool == ToolUnlock.HERMES_BOOTS) t("tool_boots") else t("tool_mace")
            pushToast(t("toast_tool_unlocked", nm))
            sound.play(Sfx.ACHIEVEMENT)
            haptics.trigger(HapticStyle.SUCCESS)
            saveGame()
        }
    }

    fun equipItem(instanceId: String) {
        val owned = ownedItems.find { it.instanceId == instanceId } ?: return
        val def = GameCatalog.ITEM_MAP[owned.defId] ?: return
        equipped[def.slot] = instanceId
        hp = hp.coerceAtMost(maxHp()); mp = mp.coerceAtMost(maxMp())
        pushToast(t("toast_equipped", GameI18n.itemName(language, def)))
        sound.play(Sfx.EQUIP); haptics.trigger(HapticStyle.LIGHT)
        saveGame(); emitHud()
    }

    fun sellItem(instanceId: String) {
        if (instanceId in equipped.values) {
            pushToast(t("toast_unequip_first"))
            return
        }
        val idx = ownedItems.indexOfFirst { it.instanceId == instanceId }
        if (idx < 0) return
        val def = GameCatalog.ITEM_MAP[ownedItems[idx].defId] ?: return
        ownedItems.removeAt(idx)
        drachmas += def.sellDrachmas
        sound.play(Sfx.COIN)
        pushToast(t("toast_sold", def.sellDrachmas))
        saveGame(); emitHud()
    }

    fun disenchantItem(instanceId: String) {
        if (instanceId in equipped.values) {
            pushToast(t("toast_unequip_first"))
            return
        }
        val idx = ownedItems.indexOfFirst { it.instanceId == instanceId }
        if (idx < 0) return
        val def = GameCatalog.ITEM_MAP[ownedItems[idx].defId] ?: return
        ownedItems.removeAt(idx)
        addMat("polvo", def.disenchantDust)
        levelProfession(ProfessionType.ENCHANTING)
        sound.play(Sfx.SKILL)
        pushToast(t("toast_disenchanted", def.disenchantDust))
        saveGame(); emitHud()
    }

    fun repairAll() {
        val cost = 15
        if (drachmas < cost) {
            pushToast(t("toast_no_drachmas", cost))
            return
        }
        drachmas -= cost
        ownedItems.forEachIndexed { i, it -> ownedItems[i] = it.copy(durability = it.maxDurability) }
        sound.play(Sfx.REPAIR)
        pushToast(t("toast_repaired"))
        saveGame(); emitHud()
    }

    fun respecTalents() {
        val spent = skillRanks.values.sum()
        if (spent == 0) return
        if (drachmas < 40) {
            pushToast(t("toast_respec_cost"))
            return
        }
        drachmas -= 40
        skillPoints += spent
        skillRanks.clear()
        hp = hp.coerceAtMost(maxHp()); mp = mp.coerceAtMost(maxMp())
        pushToast(t("toast_respec_done", spent))
        sound.play(Sfx.SKILL)
        saveGame(); emitHud()
    }

    fun spendStatPoint(stat: String) {
        if (statPoints <= 0) return
        statPoints--
        when (stat) {
            "STR" -> strBonus++
            "VIT" -> { vitBonus++; hp = (hp + 14).coerceAtMost(maxHp()) }
            "AGI" -> agiBonus++
            "WIS" -> { wisBonus++; mp = (mp + 10).coerceAtMost(maxMp()) }
        }
        sound.play(Sfx.COIN); haptics.trigger(HapticStyle.LIGHT)
        saveGame(); emitHud()
    }

    fun upgradeSkill(nodeId: String) {
        val node = GameCatalog.SKILL_TREE.find { it.id == nodeId } ?: return
        val cur = skillRank(nodeId)
        if (skillPoints <= 0 || cur >= node.maxRank) return
        if (node.requiresId != null && skillRank(node.requiresId) <= 0) return
        skillPoints--
        skillRanks[nodeId] = cur + 1
        hp = hp.coerceAtMost(maxHp()); mp = mp.coerceAtMost(maxMp())
        pushToast(t("rank_up_toast", node.name, cur + 1))
        sound.play(Sfx.LEVEL_UP); haptics.trigger(HapticStyle.SUCCESS)
        saveGame(); emitHud()
    }

    fun craftRecipe(recipeId: String) {
        val r = GameCatalog.RECIPES.find { it.id == recipeId } ?: return
        if (r.factionReq != null && (factionRep[r.factionReq] ?: 0) < r.repReq) {
            pushToast(t("toast_need_rep", r.repReq, GameI18n.factionName(language, r.factionReq)))
            return
        }
        if (drachmas < r.drachmaCost || r.ingredients.any { (id, cnt) -> (materials[id] ?: 0) < cnt }) {
            pushToast(t("toast_missing_mats"))
            return
        }
        drachmas -= r.drachmaCost
        r.ingredients.forEach { (id, cnt) -> materials[id] = ((materials[id] ?: 0) - cnt).coerceAtLeast(0) }
        if (r.outputPotions > 0) potions += r.outputPotions
        if (r.outputTorches > 0) torches += r.outputTorches
        if (r.outputBraziers > 0) braziers += r.outputBraziers
        if (r.outputTraps > 0) traps += r.outputTraps
        if (r.outputBuffDurationSec > 0f) {
            mealBuffSec = maxOf(mealBuffSec, r.outputBuffDurationSec)
            applyStatus(playerStatuses, StatusEffectType.REGEN, r.outputBuffDurationSec, 6)
            pushToast(t("toast_meal_buff", r.outputBuffDurationSec.toInt()))
        }
        if (r.outputEnchant) {
            val wId = equipped[EquipSlot.WEAPON]
            val idx = ownedItems.indexOfFirst { it.instanceId == wId }
            if (idx >= 0) ownedItems[idx] = ownedItems[idx].copy(enchantName = if (language == GameLanguage.EN) "Rune of Ares" else "Runa de Ares", enchantAtk = 5, enchantDef = 3)
        }
        r.outputItemId?.let { grantRolledItem(it) }
        levelProfession(r.profession)
        unlockAchievement("ach_crafter")
        sound.play(Sfx.CRAFT); haptics.trigger(HapticStyle.MEDIUM)
        pushToast(t("toast_crafted", GameI18n.recipeName(language, r)))
        saveGame(); emitHud()
    }

    private fun levelProfession(p: ProfessionType) {
        val cur = professionLevels[p] ?: 1
        if (Random.nextInt(100) < 40) {
            professionLevels[p] = cur + 1
            spawnFloatingText(playerX, playerY - 30f, t("prof_up_toast", GameI18n.professionName(language, p), cur + 1), 0xFF7BE082, 0.95f)
        }
    }

    fun usePotion() {
        if (potions <= 0 || (hp >= maxHp() && mp >= maxMp())) return
        potions--
        val healHp = (maxHp() * 0.55f).toInt()
        val healMp = (maxMp() * 0.35f).toInt()
        hp = (hp + healHp).coerceAtMost(maxHp()); mp = (mp + healMp).coerceAtMost(maxMp())
        applyStatus(playerStatuses, StatusEffectType.REGEN, 5f, 8)
        spawnFloatingText(playerX, playerY - 24f, "+$healHp HP", 0xFF7BE082, 1.15f)
        spawnBurst(playerX, playerY, 0xFF7BE082, 14)
        sound.play(Sfx.POTION); haptics.trigger(HapticStyle.LIGHT)
        saveGame(); emitHud()
    }

    fun placeTorch() {
        if (torches <= 0) { pushToast(t("toast_no_torches")); return }
        torches--
        placedTorches.add(PlacedTorch(UUID.randomUUID().toString(), currentMap.id, playerX + facingX * 16f, playerY + facingY * 16f))
        spawnBurst(playerX + facingX * 16f, playerY + facingY * 16f, 0xFFFFAE42, 10)
        sound.play(Sfx.TORCH)
        saveGame(); emitHud()
    }

    fun placeHealingBrazier() {
        if (braziers <= 0) { pushToast(t("toast_no_braziers")); return }
        braziers--
        val gx = playerX + facingX * 22f
        val gy = playerY + facingY * 22f
        deployedGadgets.add(DeployedGadget(UUID.randomUUID().toString(), DeployableKind.HEALING_BRAZIER, currentMap.id, gx, gy, 18f, 18f, radius = 84f))
        spawnBurst(gx, gy, 0xFF63D471, 14)
        pushToast(t("toast_brazier_placed"))
        sound.play(Sfx.BRAZIER_HEAL)
        saveGame(); emitHud()
    }

    fun placeSpikeTrap() {
        if (traps <= 0) { pushToast(t("toast_no_traps")); return }
        traps--
        val gx = playerX + facingX * 22f
        val gy = playerY + facingY * 22f
        deployedGadgets.add(DeployedGadget(UUID.randomUUID().toString(), DeployableKind.SPIKE_TRAP, currentMap.id, gx, gy, 24f, 24f, radius = 34f))
        spawnBurst(gx, gy, 0xFFDCE4F0, 10)
        pushToast(t("toast_trap_placed"))
        sound.play(Sfx.TRAP_SNAP)
        saveGame(); emitHud()
    }

    fun upgradeSanctuary(kind: String) {
        when (kind) {
            "HOUSE" -> {
                if (sanctuaryLevel >= 3) return
                val cost = if (sanctuaryLevel == 1) 120 else 260
                if (drachmas < cost) { pushToast(t("toast_no_drachmas", cost)); return }
                drachmas -= cost
                sanctuaryLevel++
            }
            "GARDEN" -> {
                if (sanctuaryGardenLevel >= 3) return
                val cost = if (sanctuaryGardenLevel == 1) 90 else 190
                if (drachmas < cost) { pushToast(t("toast_no_drachmas", cost)); return }
                drachmas -= cost
                sanctuaryGardenLevel++
                initAllRegionProps()
            }
            "ANVIL" -> {
                if (sanctuaryAnvilLevel >= 2) return
                val cost = 180
                if (drachmas < cost) { pushToast(t("toast_no_drachmas", cost)); return }
                drachmas -= cost
                sanctuaryAnvilLevel++
            }
        }
        sound.play(Sfx.SANCTUARY_UPGRADE); haptics.trigger(HapticStyle.SUCCESS)
        pushToast(t("toast_sanctuary_up"))
        saveGame(); emitHud()
    }

    fun selectDialogueChoice(choiceId: String) {
        val dlg = dialogue ?: return
        when (choiceId) {
            "lore" -> {
                addRep(dlg.faction, 10)
                pushToast(t("toast_choice_rep"))
                sound.play(Sfx.SHRINE_BLESS)
            }
            "tactic" -> {
                pushToast(t("toast_choice_hint", GameI18n.regionTitle(language, currentMap.id)))
                sound.play(Sfx.COIN)
            }
            "supply" -> {
                if (drachmas < 15) { pushToast(t("toast_no_drachmas", 15)); return }
                drachmas -= 15
                potions++
                applyStatus(playerStatuses, StatusEffectType.HASTE, 8f)
                pushToast(t("toast_bought_potion"))
                sound.play(Sfx.POTION)
            }
        }
        dialogue = null
        saveGame(); emitHud()
    }

    fun startFishing() {
        if (fishing != null || !isNearWater(playerX, playerY)) return
        val center = 0.28f + Random.nextFloat() * 0.44f
        val isMythic = Random.nextInt(100) < 22
        fishing = FishingMinigameState(
            active = true,
            cursor = 0.06f,
            cursorDir = 1f,
            zoneCenter = center,
            zoneWidth = if (isMythic) 0.20f else 0.26f,
            progress = 0.35f,
            isMythic = isMythic,
            timeLeft = 10f,
        )
        sound.play(Sfx.FISH_BITE)
        emitHud()
    }

    fun pullFishing() {
        val f = fishing ?: return
        val half = f.zoneWidth / 2f
        val inZone = f.cursor in (f.zoneCenter - half)..(f.zoneCenter + half)
        val perfect = abs(f.cursor - f.zoneCenter) <= 0.05f
        if (inZone) {
            val nextProg = (f.progress + if (perfect) 0.42f else 0.30f).coerceAtMost(1f)
            if (nextProg >= 1f) {
                fishing = null
                val mat = when {
                    (f.isMythic || perfect) && Random.nextInt(100) < 55 -> "carpa_mitica"
                    Random.nextInt(100) < 45 -> "anguila"
                    else -> "pez"
                }
                val bonusDr = if (mat == "carpa_mitica") 42 else if (mat == "anguila") 22 else 14
                addMat(mat, 1); drachmas += bonusDr; gainXp(if (perfect) 34 else 20); levelProfession(ProfessionType.FISHING)
                val mName = GameI18n.materialName(language, mat)
                spawnFloatingText(playerX, playerY - 26f, t("fish_caught_pop", mName, bonusDr), if (mat == "carpa_mitica") 0xFFFFBE3B else 0xFF7FD4FF, 1.1f)
                pushToast(t("toast_fish_ok", mName, bonusDr))
                spawnBurst(playerX + facingX * 26f, playerY + facingY * 26f, 0xFF7FD4FF, 16)
                sound.play(if (mat == "carpa_mitica") Sfx.RELIC else Sfx.FISH)
                haptics.trigger(HapticStyle.SUCCESS)
                saveGame()
            } else {
                val nextCenter = 0.25f + Random.nextFloat() * 0.50f
                fishing = f.copy(progress = nextProg, zoneCenter = nextCenter, timeLeft = (f.timeLeft + 1.2f).coerceAtMost(10f))
                sound.play(Sfx.FISH_BITE)
            }
        } else {
            val nextProg = f.progress - 0.22f
            if (nextProg <= 0f) {
                fishing = null
                pushToast(t("toast_fish_miss"))
                sound.play(Sfx.HIT)
            } else {
                fishing = f.copy(progress = nextProg)
                sound.play(Sfx.HIT)
            }
        }
        emitHud()
    }

    fun cancelFishing() { fishing = null; emitHud() }

    private fun currentWeaponStyle(): WeaponStyle {
        val wDef = equipped[EquipSlot.WEAPON]?.let { id -> ownedItems.find { it.instanceId == id } }?.let { GameCatalog.ITEM_MAP[it.defId] }
        val defId = wDef?.id ?: ""
        return when {
            heroClass == HeroClass.CAZADOR || defId.contains("arco") -> WeaponStyle.BOW
            heroClass == HeroClass.ORACULO || heroClass == HeroClass.ELEMENTALISTA || defId.contains("baculo") -> WeaponStyle.STAFF
            defId.contains("lanza") -> WeaponStyle.SPEAR
            defId.contains("martillo") || defId.contains("hacha") || heroClass == HeroClass.HIJO_ARES -> WeaponStyle.DUAL_AXE
            else -> WeaponStyle.SWORD_SHIELD
        }
    }

    private fun addFury(amount: Float) {
        fury = (fury + amount).coerceIn(0f, 100f)
    }

    fun triggerFuryUltimate() {
        if (showCreator || activeModal != ModalType.NONE || dialogue != null || fury < 100f) return
        fury = 0f
        shakeTimer = 0.35f; lightningAlpha = 0.55f
        sound.play(Sfx.FURY_ULT); haptics.trigger(HapticStyle.HEAVY)
        val ultTitle = GameI18n.deityUltName(language, appearance.deity)
        spawnFloatingText(playerX, playerY - 38f, ultTitle, 0xFFFFE699, 1.35f)
        pushToast(t("toast_fury_ready", ultTitle))
        when (appearance.deity) {
            DeityPatron.ZEUS -> {
                enemies.filter { !it.dead && hypot(it.x - playerX, it.y - playerY) < 240f }.forEach { e ->
                    damageEnemy(e, (totalAtk() * 3.8f).toInt(), true, 120f, StatusEffectType.SHOCK, staggerAmount = 55f)
                    spawnBurst(e.x, e.y, 0xFF7FD4FF, 18)
                }
            }
            DeityPatron.APOLO, DeityPatron.ATENEA -> {
                applyStatus(playerStatuses, StatusEffectType.SHIELD, 6.0f)
                hp = (hp + (maxHp() * 0.45f).toInt()).coerceAtMost(maxHp())
                slashes.add(SlashArc(playerX, playerY, 0f, 150f, 355f, 0xFFFFE699, 0.42f, 0.42f))
                enemies.filter { !it.dead && hypot(it.x - playerX, it.y - playerY) < 165f }.forEach { e ->
                    damageEnemy(e, (totalAtk() * 3.0f).toInt(), true, 180f, StatusEffectType.BURN, staggerAmount = 48f)
                }
            }
            DeityPatron.ARES -> {
                slashes.add(SlashArc(playerX, playerY, 0f, 165f, 355f, 0xFFFF5E5E, 0.45f, 0.45f))
                enemies.filter { !it.dead && hypot(it.x - playerX, it.y - playerY) < 175f }.forEach { e ->
                    damageEnemy(e, (totalAtk() * 4.2f).toInt(), true, 220f, StatusEffectType.BURN, staggerAmount = 65f)
                }
            }
            DeityPatron.ARTEMISA -> {
                for (i in 0 until 12) {
                    val a = i * (2f * PI.toFloat() / 12f)
                    addProjectile(Projectile(playerX, playerY, cos(a) * 440f, sin(a) * 440f, (totalAtk() * 2.6f).toInt(), true, 0xFF98F5EE, 7f, isCrit = true, applyStatus = StatusEffectType.POISON))
                }
            }
            DeityPatron.HADES -> {
                var drained = 0
                enemies.filter { !it.dead && hypot(it.x - playerX, it.y - playerY) < 200f }.forEach { e ->
                    val d = (totalAtk() * 3.2f).toInt()
                    drained += (d * 0.25f).toInt()
                    damageEnemy(e, d, true, 80f, StatusEffectType.SLOW, staggerAmount = 45f)
                    spawnBurst(e.x, e.y, 0xFFC27EFF, 14)
                }
                hp = (hp + drained.coerceAtLeast(30)).coerceAtMost(maxHp())
            }
        }
        emitHud()
    }

    fun dialogueHeal() { hp = maxHp(); mp = maxMp(); spawnBurst(playerX, playerY, 0xFF7BE082, 16); sound.play(Sfx.POTION); dialogue = null; emitHud() }
    fun dialogueBindHearth() { hearthRegion = currentMap.id; pushToast(t("toast_hearth_bound", GameI18n.regionTitle(language, currentMap.id))); sound.play(Sfx.RELIC); dialogue = null; saveGame(); emitHud() }
    fun dialogueBuyPotion() { if (drachmas < 25) { pushToast(t("toast_no_drachmas", 25)); return }; drachmas -= 25; potions++; sound.play(Sfx.COIN); pushToast(t("toast_bought_potion")); saveGame(); emitHud() }
    fun dialogueAdvanceQuest() {
        val talkQ = questProgress["m_helos_talk"]
        if (questStep == 0 || (talkQ != null && !talkQ.turnedIn)) {
            questStep = 1
            questProgress["m_helos_talk"] = QuestProgress("m_helos_talk", 1, true, false)
            turnInQuest("m_helos_talk")
        }
        dialogue = null; emitHud()
    }
    fun dialogueStartArenaWave() {
        dialogue = null
        spawnArenaWave()
        emitHud()
    }

    private fun spawnArenaWave() {
        arenaWave++
        val hpScaled = 190 + arenaWave * 65
        val e = EnemyEntity(
            "e_arena_$arenaWave", EnemyKind.CHAMPION_AI,
            18 * GameCatalog.TILE_SIZE, 10 * GameCatalog.TILE_SIZE,
            18 * GameCatalog.TILE_SIZE, 10 * GameCatalog.TILE_SIZE,
            hpScaled, hpScaled,
        )
        enemies.clear()
        enemies.add(e)
        selectedTargetId = e.id
        pushToast(t("toast_arena_wave", arenaWave))
    }

    val isParryActive: Boolean get() = parryTimer > 0f
    val activeEventPos: Pair<Float, Float>?
        get() = dynamicEvent?.takeIf { it.region == currentMap.id }?.let { it.x to it.y }

    fun triggerParry(fromBuffer: Boolean = false) {
        if (showCreator || activeModal != ModalType.NONE || dialogue != null) return
        if (parryCd > 0f) {
            if (!fromBuffer) { bufferedAction = "PARRY"; bufferTimer = 0.12f }
            return
        }
        val athenaBonus = if (divineAthenaAres >= 25) 0.08f else 0f
        parryTimer = 0.28f + athenaBonus
        parryCd = 1.35f * cdMult()
        invulnTimer = maxOf(invulnTimer, 0.22f)
        spawnBurst(playerX, playerY, 0xFFFFE699, 10)
        sound.play(Sfx.PARRY_CLANG)
        haptics.trigger(HapticStyle.MEDIUM)
        emitHud()
    }

    fun triggerAttack(fromBuffer: Boolean = false) {
        if (showCreator || activeModal != ModalType.NONE || dialogue != null || fishing != null) return
        if (attackCd > 0f) {
            if (!fromBuffer) { bufferedAction = "ATTACK"; bufferTimer = 0.12f }
            return
        }
        activeMount = MountType.NONE
        val style = currentWeaponStyle()
        aimAtTargetOrNearest(if (style == WeaponStyle.BOW || style == WeaponStyle.STAFF) 220f else 180f)
        val angle = atan2(facingY, facingX)
        comboStep = (comboStep % 3) + 1
        comboResetTimer = 1.0f
        attackCd = when (style) {
            WeaponStyle.BOW -> 0.21f
            WeaponStyle.SPEAR -> if (comboStep == 3) 0.34f else 0.24f
            WeaponStyle.DUAL_AXE -> if (comboStep == 3) 0.38f else 0.27f
            WeaponStyle.STAFF -> 0.27f
            WeaponStyle.SWORD_SHIELD -> if (comboStep == 3) 0.34f else 0.24f
        }
        attackSwing = if (comboStep % 2 == 0) -1f else 1f
        val isCrit = guaranteedCrit || Random.nextInt(100) < totalCritPct()
        val wasForcedCrit = guaranteedCrit
        guaranteedCrit = false
        val dmgMult = when (style) {
            WeaponStyle.DUAL_AXE -> if (comboStep == 3) 1.65f else 1.12f
            WeaponStyle.SPEAR -> if (comboStep == 3) 1.50f else 1.05f
            else -> if (comboStep == 3) 1.45f else 1f
        }
        val dmg = (totalAtk() * dmgMult * (if (isCrit) 1.65f else 1f)).toInt()
        val staggerDmg = when (style) {
            WeaponStyle.DUAL_AXE -> if (comboStep == 3) 34f else 18f
            WeaponStyle.SPEAR -> if (comboStep == 3) 26f else 14f
            else -> if (comboStep == 3) 24f else 12f
        }
        addFury(6f)
        if (wasForcedCrit) {
            spawnFloatingText(playerX, playerY - 30f, t("critical_hit"), 0xFFFFE699, 1.1f)
        }

        when (style) {
            WeaponStyle.SWORD_SHIELD -> {
                val range = if (comboStep == 3) 72f else 58f
                slashes.add(SlashArc(playerX, playerY, angle, range, if (comboStep == 3) 160f else 115f, if (comboStep == 3) 0xFFFFD863 else 0xFFF5EEDC))
                sound.play(if (isCrit) Sfx.CRIT else Sfx.SLASH)
                hitEnemiesInArc(range + 12f, angle, if (comboStep == 3) 1.5f else 1.05f, dmg, isCrit, 120f, null, staggerDmg)
                tryBreakAmphoras(playerX + facingX * 26f, playerY + facingY * 26f, range * 0.85f)
            }
            WeaponStyle.SPEAR -> {
                // Narrow long-range thrust
                val range = if (comboStep == 3) 96f else 84f
                slashes.add(SlashArc(playerX, playerY, angle, range, 55f, if (comboStep == 3) 0xFF7FD4FF else 0xFFEAF0F7))
                sound.play(if (isCrit) Sfx.CRIT else Sfx.SLASH)
                hitEnemiesInArc(range + 12f, angle, 0.72f, dmg, isCrit, 150f, if (comboStep == 3) StatusEffectType.SLOW else null, staggerDmg)
                tryBreakAmphoras(playerX + facingX * 40f, playerY + facingY * 40f, 44f)
            }
            WeaponStyle.DUAL_AXE -> {
                // Wide heavy crimson cleaves
                val range = if (comboStep == 3) 82f else 66f
                slashes.add(SlashArc(playerX, playerY, angle, range, if (comboStep == 3) 340f else 185f, if (comboStep == 3) 0xFFFF7A1A else 0xFFFFB266))
                sound.play(if (isCrit) Sfx.CRIT else Sfx.SLASH)
                hitEnemiesInArc(range + 10f, angle, if (comboStep == 3) 3.14f else 1.75f, dmg, isCrit, 165f, if (comboStep == 3) StatusEffectType.BURN else null, staggerDmg)
                tryBreakAmphoras(playerX + facingX * 28f, playerY + facingY * 28f, range * 0.9f)
            }
            WeaponStyle.STAFF -> {
                val col = if (heroClass == HeroClass.ELEMENTALISTA) 0xFF7FD4FF else 0xFFFFE699
                val st = if (heroClass == HeroClass.ELEMENTALISTA) StatusEffectType.SHOCK else null
                addProjectile(Projectile(playerX + facingX * 16f, playerY + facingY * 16f, cos(angle) * 355f, sin(angle) * 355f, dmg, true, col, 7f, isCrit = isCrit, applyStatus = st))
                sound.play(Sfx.SKILL)
            }
            WeaponStyle.BOW -> {
                val shots = if (comboStep == 3) 3 else 1
                for (i in 0 until shots) {
                    val a = angle + (if (shots == 1) 0f else (i - 1) * 0.16f)
                    addProjectile(Projectile(playerX + cos(a) * 14f, playerY + sin(a) * 14f, cos(a) * 430f, sin(a) * 430f, dmg, true, 0xFFFFE699, 5.5f, isCrit = isCrit, applyStatus = if (i == 0 && comboStep == 3) StatusEffectType.POISON else null))
                }
                sound.play(Sfx.SLASH)
            }
        }
    }

    fun triggerSkill(slot: Int, fromBuffer: Boolean = false) {
        if (showCreator || activeModal != ModalType.NONE || dialogue != null) return
        if (gcd > 0f) {
            if (!fromBuffer) { bufferedAction = "SKILL_$slot"; bufferTimer = 0.12f }
            return
        }
        activeMount = MountType.NONE
        val mult = cdMult()
        val sDmg = skillDmgMult() * (if (weather == WeatherType.RAIN || weather == WeatherType.STORM) 1.25f else 1f)
        when (slot) {
            1 -> {
                if (skill1Cd > 0f || mp < 14) return
                mp -= 14; gcd = 0.50f * mult; skill1Cd = 3.4f * mult
                aimAtTargetOrNearest(220f)
                val angle = atan2(facingY, facingX)
                sound.play(Sfx.SKILL); haptics.trigger(HapticStyle.MEDIUM)
                val st = when (heroClass) {
                    HeroClass.HIJO_ARES, HeroClass.HOPLITA -> StatusEffectType.BURN
                    HeroClass.CAZADOR -> StatusEffectType.POISON
                    else -> StatusEffectType.SHOCK
                }
                val bonusFire = if (weather == WeatherType.ASH && st == StatusEffectType.BURN) 1.25f else 1f
                if (heroClass == HeroClass.HOPLITA || heroClass == HeroClass.HIJO_ARES) {
                    slashes.add(SlashArc(playerX, playerY, angle, 96f, 180f, 0xFFFF7A1A, 0.28f, 0.28f))
                    spawnBurst(playerX + facingX * 32f, playerY + facingY * 32f, 0xFFFF8833, 18)
                    hitEnemiesInArc(110f, angle, 1.8f, (totalAtk() * 2.25f * sDmg * bonusFire).toInt(), true, 180f, st, 32f)
                    if (st == StatusEffectType.BURN) triggerAcidIgnitionNear(playerX + facingX * 42f, playerY + facingY * 42f, 64f)
                } else {
                    for (i in -1..1) {
                        val a = angle + i * 0.2f
                        projectiles.add(Projectile(playerX, playerY, cos(a) * 360f, sin(a) * 360f, (totalAtk() * 1.9f * sDmg).toInt(), true, 0xFFFFE699, 8.5f, isCrit = true, applyStatus = st))
                    }
                }
            }
            2 -> {
                if (skill2Cd > 0f || mp < 18) return
                mp -= 18; gcd = 0.45f * mult; skill2Cd = 7.2f * mult
                applyStatus(playerStatuses, StatusEffectType.SHIELD, 4.5f)
                val heal = (maxHp() * if (heroClass == HeroClass.ORACULO) 0.34f else 0.18f).toInt()
                hp = (hp + heal).coerceAtMost(maxHp())
                spawnFloatingText(playerX, playerY - 26f, t("aegis_heal_pop", heal), 0xFFFFE699, 1.15f)
                spawnBurst(playerX, playerY, 0xFFFFE699, 20)
                sound.play(Sfx.POTION); haptics.trigger(HapticStyle.MEDIUM)
            }
            3 -> {
                if (skill3Cd > 0f || mp < 26) return
                mp -= 26; gcd = 0.55f * mult; skill3Cd = 9.0f * mult
                sound.play(Sfx.THUNDER); haptics.trigger(HapticStyle.HEAVY)
                shakeTimer = 0.25f; lightningAlpha = 0.45f
                slashes.add(SlashArc(playerX, playerY, 0f, 132f, 355f, 0xFF7FD4FF, 0.35f, 0.35f))
                spawnBurst(playerX, playerY, 0xFFFFE699, 28)
                val dmg = (totalAtk() * 2.9f * sDmg).toInt()
                enemies.filter { !it.dead && hypot(it.x - playerX, it.y - playerY) <= 140f }.forEach { e ->
                    damageEnemy(e, dmg, true, 160f, StatusEffectType.SHOCK, staggerAmount = 34f)
                }
                tryBreakAmphoras(playerX, playerY, 120f)
            }
            4 -> {
                // Dedicated Interrupt / Crowd Control!
                if (skill4Cd > 0f || mp < 10) return
                mp -= 10; gcd = 0.40f * mult; skill4Cd = 5.5f * mult
                val target = enemies.filter { !it.dead && hypot(it.x - playerX, it.y - playerY) < 160f }
                    .minByOrNull { hypot(it.x - playerX, it.y - playerY) }
                if (target != null && target.telegraphTimer > 0f && target.interruptible) {
                    target.telegraphTimer = 0f; target.castLabel = ""
                    applyStatus(target.statuses, StatusEffectType.STUN, 2.0f)
                    addStagger(target, 42f)
                    spawnFloatingText(target.x, target.y - 34f, t("interrupted"), 0xFFFFD863, 1.25f)
                    sound.play(Sfx.INTERRUPT); haptics.trigger(HapticStyle.SUCCESS)
                    unlockAchievement("ach_interrupt")
                } else if (target != null) {
                    damageEnemy(target, (totalAtk() * 1.15f).toInt(), false, 80f, StatusEffectType.SLOW, staggerAmount = 22f)
                    sound.play(Sfx.SLASH)
                }
            }
        }
        emitHud()
    }

    fun triggerDash(fromBuffer: Boolean = false) {
        if (showCreator || activeModal != ModalType.NONE || dialogue != null) return
        if (dashCd > 0f) {
            if (!fromBuffer) { bufferedAction = "DASH"; bufferTimer = 0.12f }
            return
        }
        // Dash animation cancel: immediately cancels active weapon swing & attack lockout
        attackSwing = 0f
        attackCd = 0f
        dashCd = 1.1f * cdMult(); dashTimer = 0.18f; invulnTimer = 0.30f
        dashDirX = if (hypot(joyX, joyY) > 0.15f) joyX else facingX
        dashDirY = if (hypot(joyX, joyY) > 0.15f) joyY else facingY
        val len = hypot(dashDirX, dashDirY).coerceAtLeast(0.01f)
        dashDirX /= len; dashDirY /= len
        spawnBurst(playerX, playerY, 0xFF9BD4FF, 10)
        val danger = enemies.any { !it.dead && it.telegraphTimer > 0f && hypot(it.x - playerX, it.y - playerY) < (if (weather == WeatherType.MIST) 140f else 118f) }
        if (danger) {
            applyStatus(playerStatuses, StatusEffectType.HASTE, 3.0f)
            mp = (mp + 15).coerceAtMost(maxMp())
            val heal = skillRank("atenea_3") * 16
            if (heal > 0) hp = (hp + heal).coerceAtMost(maxHp())
            guaranteedCrit = true
            addFury(18f)
            slowMoTimer = 0.28f
            spawnFloatingText(playerX, playerY - 30f, t("perfect_dodge"), 0xFFFFE699, 1.25f)
            sound.play(Sfx.PERFECT_DODGE); haptics.trigger(HapticStyle.SUCCESS)
        } else {
            sound.play(Sfx.DASH); haptics.trigger(HapticStyle.LIGHT)
        }
    }

    fun triggerInteract() {
        if (showCreator || activeModal != ModalType.NONE) return
        if (dialogue != null) { dialogue = null; emitHud(); return }

        if (currentMap.id !in relicsFound && currentMap.relicX > 0f && hypot(playerX - currentMap.relicX, playerY - currentMap.relicY) < 58f) {
            claimRelic(currentMap.id); return
        }
        currentMap.npcs.firstOrNull { hypot(playerX - it.x, playerY - it.y) < 62f }?.let { npc ->
            // Auto-turn in any completed quest from this NPC!
            val readyQuest = QuestCatalog.ALL.firstOrNull { q ->
                q.giverNpcId == npc.id && questProgress[q.id]?.let { it.completed && !it.turnedIn } == true
            }
            if (readyQuest != null) {
                turnInQuest(readyQuest.id)
                return
            }
            // Auto-offer side quests in this biome when speaking
            QuestCatalog.ALL.filter { q ->
                q.giverNpcId == npc.id && q.kind == QuestKind.SIDE && q.region == currentMap.id && questProgress[q.id] == null
            }.forEach { q ->
                questProgress[q.id] = QuestProgress(q.id, 0, false, false)
                pushToast(t("toast_new_quest", GameI18n.questTitle(language, q)))
            }
            if (npc.id == "casandra" && questStep == 0) {
                advanceQuestGoal(QuestGoalType.TALK_NPC)
            }
            val choices = listOf(
                DialogueChoice("lore", t("dlg_choice_lore"), "⚔️"),
                DialogueChoice("tactic", t("dlg_choice_tactic"), "🧭"),
                DialogueChoice("supply", t("dlg_choice_supply"), "🧪"),
            )
            dialogue = DialogueState(
                speaker = npc.name,
                role = GameI18n.npcRole(language, npc),
                faction = npc.faction,
                text = GameI18n.npcGreeting(language, npc),
                canBindHearth = true,
                canAdvanceQuest = (npc.id == "casandra" && (questStep == 0 || questProgress["m_helos_talk"]?.turnedIn != true)),
                canEnterArena = (npc.id == "heraldo"),
                npcId = npc.id,
                tunicHex = npc.tunicHex,
                hairHex = npc.hairHex,
                choices = choices,
            )
            emitHud(); return
        }
        // Tartarus optional roguelike portal
        val tartPortal = currentMap.props.firstOrNull { it.type == PropType.TARTARUS_PORTAL && hypot(playerX - it.x, playerY - it.y) < 58f }
        if (tartPortal != null) {
            startTartarusDescent(); return
        }
        // Cracked wall (Hephaestus Mace Metroidvania shortcut)
        val wallIdx = crackedWalls.indexOfFirst { it.region == currentMap.id && !it.broken && hypot(playerX - it.x, playerY - it.y) < 62f }
        if (wallIdx >= 0) {
            if (ToolUnlock.HEPHAESTUS_MACE in unlockedTools) {
                val w = crackedWalls[wallIdx]
                crackedWalls[wallIdx] = w.copy(broken = true)
                brokenWalls.add(w.id)
                spawnBurst(w.x, w.y, 0xFFD9C8A6, 22)
                spawnGroundCrack(w.x, w.y, 44f)
                shakeTimer = 0.25f
                drachmas += 65; obols += 14; addMat("bronce", 3)
                sound.play(Sfx.WALL_SMASH); haptics.trigger(HapticStyle.HEAVY)
                pushToast(t("toast_wall_broken"))
                saveGame(); emitHud()
            } else {
                pushToast(t("toast_missing_mace"))
                sound.play(Sfx.HIT)
            }
            return
        }
        // Ordered braziers puzzle
        val brazIdx = puzzles.indexOfFirst { it.region == currentMap.id && it.kind == PuzzleKind.BRAZIER_ORDER && !it.solved && hypot(playerX - it.x, playerY - it.y) < 54f }
        if (brazIdx >= 0) {
            val bz = puzzles[brazIdx]
            val regionBraziers = puzzles.filter { it.region == currentMap.id && it.kind == PuzzleKind.BRAZIER_ORDER }
            val nextExpected = (regionBraziers.filter { it.active }.maxOfOrNull { it.orderIndex } ?: 0) + 1
            if (bz.orderIndex == nextExpected) {
                puzzles[brazIdx] = bz.copy(active = true)
                spawnBurst(bz.x, bz.y - 8f, 0xFFFFAE42, 14)
                sound.play(Sfx.PUZZLE_STEP)
                pushToast(t("puzzle_brazier_lit", bz.orderIndex))
                val updated = puzzles.filter { it.region == currentMap.id && it.kind == PuzzleKind.BRAZIER_ORDER }
                if (updated.all { it.active }) {
                    solveRegionPuzzle(currentMap.id, PuzzleKind.BRAZIER_ORDER, bz.x, bz.y)
                }
            } else {
                puzzles.indices.filter { puzzles[it].region == currentMap.id && puzzles[it].kind == PuzzleKind.BRAZIER_ORDER }.forEach {
                    puzzles[it] = puzzles[it].copy(active = false)
                }
                pushToast(t("puzzle_wrong_order"))
                sound.play(Sfx.PLAYER_HURT)
            }
            emitHud(); return
        }
        // Apollo rotating solar mirrors puzzle
        val mirIdx = puzzles.indexOfFirst { it.region == currentMap.id && it.kind == PuzzleKind.SOLAR_MIRROR && !it.solved && hypot(playerX - it.x, playerY - it.y) < 54f }
        if (mirIdx >= 0) {
            val m = puzzles[mirIdx]
            val nextAngle = (m.angleStep + 1) % 4
            puzzles[mirIdx] = m.copy(angleStep = nextAngle, active = (nextAngle == m.targetAngle))
            spawnBurst(m.x, m.y - 10f, 0xFFFFE699, 10)
            sound.play(Sfx.PUZZLE_STEP)
            pushToast(t("puzzle_mirror_turn", nextAngle + 1))
            if (puzzles.filter { it.region == currentMap.id && it.kind == PuzzleKind.SOLAR_MIRROR }.all { it.active }) {
                solveRegionPuzzle(currentMap.id, PuzzleKind.SOLAR_MIRROR, m.x, m.y)
            }
            emitHud(); return
        }
        currentMap.portals.firstOrNull { hypot(playerX - it.x, playerY - it.y) < 54f }?.let { portal ->
            requestTravel(portal.targetRegion, portal.targetSpawnX to portal.targetSpawnY); return
        }
        val shrine = currentMap.props.firstOrNull { it.type == PropType.HERMES_SHRINE && hypot(playerX - it.x, playerY - it.y) < 58f }
        if (shrine != null) {
            hearthRegion = currentMap.id
            hp = maxHp(); mp = maxMp()
            applyStatus(playerStatuses, StatusEffectType.HASTE, 10f)
            applyStatus(playerStatuses, StatusEffectType.REGEN, 8f, 10)
            spawnBurst(shrine.x, shrine.y - 10f, 0xFF7FD4FF, 18)
            pushToast(t("toast_shrine_bound"))
            sound.play(Sfx.SHRINE_BLESS); haptics.trigger(HapticStyle.SUCCESS)
            saveGame(); emitHud(); return
        }
        val stele = currentMap.props.firstOrNull { it.type == PropType.LORE_STELE && hypot(playerX - it.x, playerY - it.y) < 54f }
        if (stele != null) {
            val key = "${currentMap.id}_stele"
            if (loreSteleRead.add(key)) { gainXp(35); addRep(currentMap.id.faction, 15); advanceQuestGoal(QuestGoalType.READ_STELE); pushToast(t("toast_stele_found")); sound.play(Sfx.ACHIEVEMENT) }
            else openModal(ModalType.LORE)
            saveGame(); emitHud(); return
        }
        val nodeIdx = nodes.indexOfFirst { it.region == currentMap.id && it.respawnTimer <= 0f && hypot(playerX - it.x, playerY - it.y) < 50f }
        if (nodeIdx >= 0) {
            val n = nodes[nodeIdx]
            nodes[nodeIdx] = n.copy(respawnTimer = 28f)
            addMat(n.kind.matId, 2)
            gainXp(20); levelProfession(n.kind.profession)
            advanceQuestGoal(QuestGoalType.HARVEST_NODE)
            spawnFloatingText(n.x, n.y - 18f, t("harvest_pop", 2, GameI18n.materialName(language, n.kind.matId)), 0xFFFFE699)
            spawnBurst(n.x, n.y, 0xFFFFD863, 12)
            sound.play(if (n.kind.profession == ProfessionType.MINING) Sfx.MINE else Sfx.HARVEST)
            haptics.trigger(HapticStyle.MEDIUM); saveGame(); emitHud(); return
        }
        val chestIdx = chests.indexOfFirst { it.region == currentMap.id && !it.opened && hypot(playerX - it.x, playerY - it.y) < 52f }
        if (chestIdx >= 0) {
            val ch = chests[chestIdx]
            chests[chestIdx] = ch.copy(opened = true)
            openedChests.add(ch.id)
            drachmas += ch.drachmas; obols += ch.obols
            ch.matId?.let { addMat(it, ch.matCount) }
            val got = ch.itemId?.let { grantRolledItem(it)?.first?.name }
            advanceQuestGoal(QuestGoalType.OPEN_CHEST)
            if (openedChests.size >= 3) unlockAchievement("ach_explorer")
            val extra = got?.let { " · $it" } ?: ""
            pushToast(t("chest_loot", ch.drachmas, ch.obols) + extra)
            spawnBurst(ch.x, ch.y, 0xFFFFE699, 18); sound.play(Sfx.RELIC)
            saveGame(); emitHud(); return
        }
        val cropIdx = crops.indexOfFirst { it.region == currentMap.id && hypot(playerX - it.x, playerY - it.y) < 48f }
        if (cropIdx >= 0) {
            val c = crops[cropIdx]
            when {
                c.stage == 0 -> { crops[cropIdx] = c.copy(stage = 1, progress = 0.05f); spawnFloatingText(c.x, c.y - 16f, t("crop_planted"), 0xFF7BE082); sound.play(Sfx.HARVEST) }
                c.stage >= 3 -> { crops[cropIdx] = c.copy(stage = 0, progress = 0f); addMat("hierba", 2); drachmas += 12; gainXp(18); levelProfession(ProfessionType.HERBALISM); spawnFloatingText(c.x, c.y - 18f, t("crop_harvest_pop", 2, GameI18n.materialName(language, "hierba"), 12), 0xFF7BE082); sound.play(Sfx.HARVEST); saveGame() }
                else -> pushToast(t("crop_growing", (c.progress * 100).toInt()))
            }
            emitHud(); return
        }
        if (currentMap.props.any { it.type == PropType.SANCTUARY_HOUSE && hypot(playerX - it.x, playerY - it.y) < 70f }) {
            openModal(ModalType.SANCTUARY); return
        }
        if (currentMap.props.any { it.type == PropType.ANVIL && hypot(playerX - it.x, playerY - it.y) < 58f }) {
            openModal(ModalType.CRAFTING); return
        }
        if (isNearWater(playerX, playerY)) {
            startFishing()
        }
    }

    private fun claimRelic(regionId: RegionId) {
        relicsFound.add(regionId)
        addMat("icor", 1); drachmas += 120; obols += 30; emblems += 2
        addRep(regionId.faction, 35)
        gainXp(140)
        ensureRegionMainQuest(regionId)
        advanceQuestGoal(QuestGoalType.CLAIM_RELIC, region = regionId)
        unlockAchievement("ach_first_relic")
        if (relicsFound.size >= 2) unlockTool(ToolUnlock.HERMES_BOOTS)
        if (relicsFound.size >= 6) unlockAchievement("ach_legend")
        spawnBurst(currentMap.relicX, currentMap.relicY, 0xFFFFE699, 36)
        sound.play(Sfx.RELIC); haptics.trigger(HapticStyle.SUCCESS)
        pushToast(t("toast_relic_claimed", GameI18n.regionTitle(language, regionId)))
        saveGame(); emitHud()
    }

    private fun solveRegionPuzzle(region: RegionId, kind: PuzzleKind, fxX: Float, fxY: Float) {
        puzzles.indices.filter { puzzles[it].region == region && puzzles[it].kind == kind }.forEach {
            val p = puzzles[it]
            puzzles[it] = p.copy(solved = true, active = true)
            solvedPuzzles.add(p.id)
        }
        val epicId = listOf("a_coraza_olimpica", "h_laurel_apolo", "w_egida_atenea", "w_espada_aquiles").random()
        grantRolledItem(epicId)
        drachmas += 95; obols += 22; emblems += 1
        spawnBurst(fxX, fxY, 0xFFFFE699, 28)
        sound.play(Sfx.PUZZLE_SOLVED); haptics.trigger(HapticStyle.SUCCESS)
        pushToast(t("puzzle_solved"))
        saveGame()
    }

    private fun addMat(id: String, count: Int) { materials[id] = (materials[id] ?: 0) + count }
    private fun addRep(f: FactionId, amount: Int) { factionRep[f] = (factionRep[f] ?: 0) + amount }

    private fun unlockAchievement(id: String) {
        if (!achievements.add(id)) return
        val def = GameCatalog.ACHIEVEMENTS.find { it.id == id } ?: return
        emblems += def.emblemReward
        pushToast(t("toast_achievement", def.title, def.emblemReward))
        sound.play(Sfx.ACHIEVEMENT)
    }

    private fun gainXp(amount: Int) {
        val eclipseMult = if (timeOfDay == TimeOfDay.ECLIPSE) 1.35f else 1f
        xp += (amount * eclipseMult).toInt()
        while (xp >= xpToNext) {
            xp -= xpToNext; level++; xpToNext = (xpToNext * 1.30f).toInt()
            statPoints += 2; skillPoints += 1
            hp = maxHp(); mp = maxMp()
            spawnFloatingText(playerX, playerY - 34f, t("level_up_pop", level), 0xFFFFE699, 1.35f)
            spawnBurst(playerX, playerY, 0xFFFFD863, 28)
            sound.play(Sfx.LEVEL_UP); haptics.trigger(HapticStyle.SUCCESS)
            pushToast(t("toast_level_up", level))
            saveGame()
        }
    }

    fun step(rawDt: Float) {
        val clampedDt = rawDt.coerceIn(0f, 0.05f)
        accumulator += clampedDt
        while (accumulator >= fixedDt) {
            fixedUpdate(fixedDt)
            accumulator -= fixedDt
        }
        if (fpsCap == FrameRateCap.FPS_30) {
            frameThrottleAccum += clampedDt
            if (frameThrottleAccum >= 1f / 30f) {
                frameThrottleAccum = 0f
                renderTick.longValue++
            }
        } else {
            renderTick.longValue++
        }
    }

    private fun fixedUpdate(dt: Float) {
        timeSec += dt

        if (transition != null) {
            transitionPhase -= dt
            if (transitionPhase in 0.7f..0.9f && pendingRegion != null) {
                loadRegion(pendingRegion!!, pendingSpawn, playFade = false)
                pendingRegion = null; pendingSpawn = null; saveGame()
            }
            val a = when {
                transitionPhase > 0.9f -> ((1.7f - transitionPhase) / 0.8f).coerceIn(0f, 1f)
                transitionPhase > 0.65f -> 1f
                transitionPhase > 0f -> (transitionPhase / 0.65f).coerceIn(0f, 1f)
                else -> 0f
            }
            transition = if (transitionPhase <= 0f) null else transition?.copy(alpha = a)
        }

        val expired = toastTimers.entries.filter { it.value - dt <= 0f }.map { it.key }
        toastTimers.keys.forEach { toastTimers[it] = (toastTimers[it] ?: 0f) - dt }
        if (expired.isNotEmpty()) { expired.forEach { toastTimers.remove(it) }; toasts.removeAll { it.id in expired } }

        // Cinematic banner fade timer (runs even while walking, non-blocking)
        if (cinematicBanner != null) {
            bannerTimer -= dt
            if (bannerTimer <= 0f) {
                cinematicBanner = null
            } else {
                val a = when {
                    bannerTimer > 2.6f -> ((3.2f - bannerTimer) / 0.6f).coerceIn(0f, 1f)
                    bannerTimer < 0.7f -> (bannerTimer / 0.7f).coerceIn(0f, 1f)
                    else -> 1f
                }
                cinematicBanner = cinematicBanner?.copy(alpha = a)
            }
        }

        // Interactive fishing cursor tick
        fishing?.let { f ->
            val speed = if (f.isMythic) 1.48f else 1.18f
            var np = f.cursor + f.cursorDir * speed * dt
            var nd = f.cursorDir
            if (np >= 1f) { np = 1f; nd = -1f }
            if (np <= 0f) { np = 0f; nd = 1f }
            val tLeft = f.timeLeft - dt
            if (tLeft <= 0f) {
                fishing = null
                pushToast(t("toast_fish_miss"))
            } else {
                fishing = f.copy(cursor = np, cursorDir = nd, timeLeft = tLeft)
            }
        }

        if (showCreator || activeModal != ModalType.NONE || dialogue != null) {
            hudEmitTimer += dt
            if (hudEmitTimer >= 0.12f) { hudEmitTimer = 0f; emitHud() }
            return
        }

        // Ambient adaptive music & biome soundscape
        ambientSoundTimer -= dt
        if (ambientSoundTimer <= 0f) {
            ambientSoundTimer = 6.5f
            sound.play(Sfx.AMBIENT_NOTE, currentMap.id)
            sound.play(Sfx.AMBIENT_BIOME, currentMap.id)
        }

        if (hitstopTimer > 0f) { hitstopTimer -= dt; return }
        val simDt = if (slowMoTimer > 0f) {
            slowMoTimer = (slowMoTimer - dt).coerceAtLeast(0f)
            dt * 0.4f
        } else {
            dt
        }
        if (shakeTimer > 0f) {
            shakeTimer -= dt
            val amp = 5.5f * shakeIntensity
            shakeX = (Random.nextFloat() * 2f - 1f) * amp
            shakeY = (Random.nextFloat() * 2f - 1f) * amp
        } else {
            shakeX = 0f; shakeY = 0f
        }
        if (lightningAlpha > 0f) lightningAlpha = (lightningAlpha - dt * 2.2f).coerceAtLeast(0f)
        else if (weather == WeatherType.STORM && Random.nextFloat() < dt * 0.12f) { lightningAlpha = 0.35f; sound.play(Sfx.THUNDER) }

        dayCycleTimer += dt
        if (dayCycleTimer >= 60f) { dayCycleTimer = 0f; timeOfDay = TimeOfDay.entries[(timeOfDay.ordinal + 1) % TimeOfDay.entries.size] }
        weatherTimer += dt
        if (weatherTimer >= 75f) {
            weatherTimer = 0f
            weather = when (currentMap.id) {
                RegionId.TARTARUS -> WeatherType.ASH
                RegionId.OLYMPUS -> if (Random.nextBoolean()) WeatherType.STORM else WeatherType.MIST
                RegionId.SIRENS -> if (Random.nextBoolean()) WeatherType.RAIN else WeatherType.CLEAR
                else -> listOf(WeatherType.CLEAR, WeatherType.RAIN, WeatherType.MIST).random()
            }
        }

        // Rain speeds up crop growth x2!
        val cropGrowthRate = if (weather == WeatherType.RAIN || weather == WeatherType.STORM) 0.064f else 0.032f
        for (i in crops.indices) {
            val c = crops[i]
            if (c.stage in 1..2) {
                val np = (c.progress + dt * cropGrowthRate).coerceAtMost(1f)
                crops[i] = c.copy(stage = if (np >= 1f) 3 else if (np >= 0.45f) 2 else 1, progress = np)
            }
        }
        for (i in nodes.indices) {
            if (nodes[i].respawnTimer > 0f) nodes[i] = nodes[i].copy(respawnTimer = (nodes[i].respawnTimer - dt).coerceAtLeast(0f))
        }

        // Critters drift around
        critters.forEach { cr ->
            cr.angle += dt * 0.7f
            cr.x = cr.homeX + cos(cr.angle) * 34f
            cr.y = cr.homeY + sin(cr.angle * 1.4f) * 20f
        }

        // Cooldowns & regen
        gcd = (gcd - dt).coerceAtLeast(0f)
        attackCd = (attackCd - dt).coerceAtLeast(0f)
        skill1Cd = (skill1Cd - dt).coerceAtLeast(0f)
        skill2Cd = (skill2Cd - dt).coerceAtLeast(0f)
        skill3Cd = (skill3Cd - dt).coerceAtLeast(0f)
        skill4Cd = (skill4Cd - dt).coerceAtLeast(0f)
        dashCd = (dashCd - dt).coerceAtLeast(0f)
        parryCd = (parryCd - dt).coerceAtLeast(0f)
        parryTimer = (parryTimer - dt).coerceAtLeast(0f)
        hearthCd = (hearthCd - dt).coerceAtLeast(0f)
        mealBuffSec = (mealBuffSec - dt).coerceAtLeast(0f)
        invulnTimer = (invulnTimer - dt).coerceAtLeast(0f)
        playerHitFlash = (playerHitFlash - dt).coerceAtLeast(0f)
        attackSwing *= (1f - dt * 12f).coerceIn(0f, 1f)
        if (comboResetTimer > 0f) { comboResetTimer -= dt; if (comboResetTimer <= 0f) comboStep = 0 }
        // Consume 120ms input buffer when ready
        if (bufferTimer > 0f) {
            bufferTimer = (bufferTimer - dt).coerceAtLeast(0f)
            val act = bufferedAction
            if (act != null) {
                when {
                    act == "DASH" && dashCd <= 0f -> { bufferedAction = null; bufferTimer = 0f; triggerDash(fromBuffer = true) }
                    act == "PARRY" && parryCd <= 0f -> { bufferedAction = null; bufferTimer = 0f; triggerParry(fromBuffer = true) }
                    act == "ATTACK" && attackCd <= 0f -> { bufferedAction = null; bufferTimer = 0f; triggerAttack(fromBuffer = true) }
                    act.startsWith("SKILL_") && gcd <= 0f -> {
                        val slot = act.removePrefix("SKILL_").toIntOrNull() ?: 1
                        bufferedAction = null; bufferTimer = 0f; triggerSkill(slot, fromBuffer = true)
                    }
                }
            }
            if (bufferTimer <= 0f) bufferedAction = null
        }
        if (Random.nextFloat() < dt * 0.9f) mp = (mp + 1).coerceAtMost(maxMp())
        if (TartarusBoonId.APOLLO_REGEN in tartarusActiveBoons && Random.nextFloat() < dt * 1.4f) {
            hp = (hp + 2).coerceAtMost(maxHp())
        }
        // Pressure plate puzzle detection
        puzzles.forEachIndexed { idx, p ->
            if (p.region == currentMap.id && p.kind == PuzzleKind.PRESSURE_PLATE && !p.solved && !p.active) {
                if (hypot(playerX - p.x, playerY - p.y) < 26f) {
                    puzzles[idx] = p.copy(active = true)
                    sound.play(Sfx.PUZZLE_STEP)
                    pushToast(t("puzzle_plate_on"))
                    spawnBurst(p.x, p.y, 0xFFFFE699, 10)
                    if (puzzles.filter { it.region == currentMap.id && it.kind == PuzzleKind.PRESSURE_PLATE }.all { it.active }) {
                        solveRegionPuzzle(currentMap.id, PuzzleKind.PRESSURE_PLATE, p.x, p.y)
                    }
                }
            }
        }
        // Dynamic solo world events (Bronze Horn)
        if (!tartarusActive && currentMap.id != RegionId.ARENA) {
            val ev = dynamicEvent
            if (ev != null) {
                val left = ev.remainingSec - dt
                dynamicEvent = if (left <= 0f) null else ev.copy(remainingSec = left)
            } else {
                dynamicEventTimer -= dt
                if (dynamicEventTimer <= 0f) {
                    dynamicEventTimer = 78f + Random.nextFloat() * 35f
                    spawnDynamicEvent()
                }
            }
        }

        // Player status ticks
        tickStatuses(playerStatuses, dt) { st ->
            when (st.type) {
                StatusEffectType.REGEN -> hp = (hp + st.power).coerceAtMost(maxHp())
                StatusEffectType.POISON, StatusEffectType.BURN -> damagePlayer(st.power.coerceAtLeast(3), ignoreShield = true)
                else -> Unit
            }
        }

        // Toxic swamp water tick
        val pr = (playerY / GameCatalog.TILE_SIZE).toInt().coerceIn(0, GameCatalog.MAP_ROWS - 1)
        val pc = (playerX / GameCatalog.TILE_SIZE).toInt().coerceIn(0, GameCatalog.MAP_COLS - 1)
        if (currentMap.tiles[pr][pc].toxic && !hasStatus(playerStatuses, StatusEffectType.POISON)) {
            applyStatus(playerStatuses, StatusEffectType.POISON, 3f, 4)
        }

        // Movement
        if (dashTimer > 0f) {
            dashTimer -= dt
            moveWithCollision(dashDirX * 425f * dt, dashDirY * 425f * dt)
            particles.add(Particle(playerX, playerY, 0f, 0f, 0xFF9BD4FF, 5f, 0.18f, 0.18f))
        } else {
            val mag = hypot(joyX, joyY)
            if (mag > 0.08f) {
                val spd = moveSpeed()
                facingX = joyX / mag; facingY = joyY / mag
                walkPhase += dt * (if (activeMount != MountType.NONE) 14f else 11f)
                moveWithCollision(joyX * spd * dt, joyY * spd * dt)
                if (Random.nextFloat() < dt * 10f) {
                    addParticle(Particle(playerX - facingX * 6f, playerY + 12f, -facingX * 14f, -6f, 0xFFD9C8A6, 2.5f, 0.30f, 0.30f))
                }
                footstepTimer -= dt
                if (footstepTimer <= 0f) {
                    footstepTimer = if (activeMount != MountType.NONE) 0.24f else 0.34f
                    val stepSfx = when (currentMap.tiles[pr][pc]) {
                        TileType.SAND -> Sfx.STEP_SAND
                        TileType.MARBLE, TileType.STONE_FLOOR -> Sfx.STEP_STONE
                        TileType.SWAMP_WATER -> Sfx.STEP_WATER
                        else -> Sfx.STEP_GRASS
                    }
                    sound.play(stepSfx, currentMap.id)
                }
                markExplored()
            } else {
                footstepTimer = 0.08f
            }
        }

        // Update acid puddles hazard (Hydra / Lerna)
        acidPuddles.forEach { ap ->
            ap.life -= simDt
            ap.tickTimer -= simDt
            if (ap.tickTimer <= 0f) {
                ap.tickTimer = 0.65f
                if (hypot(playerX - ap.x, playerY - ap.y) < ap.radius) {
                    damagePlayer(7, ignoreShield = true)
                    applyStatus(playerStatuses, StatusEffectType.POISON, 2.5f, 4)
                }
            }
        }
        acidPuddles.removeAll { it.life <= 0f }

        // Tick deployed tactical gadgets (Healing Brazier & Spike Trap)
        deployedGadgets.forEach { gd ->
            if (gd.region != currentMap.id) return@forEach
            gd.life -= simDt
            gd.cooldown = (gd.cooldown - simDt).coerceAtLeast(0f)
            when (gd.kind) {
                DeployableKind.HEALING_BRAZIER -> {
                    if (gd.cooldown <= 0f && hypot(playerX - gd.x, playerY - gd.y) <= gd.radius) {
                        gd.cooldown = 1.4f
                        val heal = (maxHp() * 0.09f).toInt().coerceAtLeast(8)
                        hp = (hp + heal).coerceAtMost(maxHp())
                        spawnFloatingText(playerX, playerY - 24f, "+$heal HP", 0xFF63D471, 0.9f)
                        spawnBurst(gd.x, gd.y - 8f, 0xFF8EF086, 5)
                        sound.play(Sfx.BRAZIER_HEAL)
                    }
                }
                DeployableKind.SPIKE_TRAP -> {
                    if (gd.cooldown <= 0f) {
                        val hit = enemies.firstOrNull { !it.dead && hypot(it.x - gd.x, it.y - gd.y) <= gd.radius + it.kind.radius * 0.6f }
                        if (hit != null) {
                            gd.cooldown = 2.6f
                            damageEnemy(hit, (totalAtk() * 1.9f).toInt().coerceAtLeast(18), true, 40f, StatusEffectType.SLOW, staggerAmount = 32f)
                            spawnBurst(gd.x, gd.y, 0xFFDCE4F0, 12)
                            sound.play(Sfx.TRAP_SNAP)
                        }
                    }
                }
            }
        }
        deployedGadgets.removeAll { it.life <= 0f }

        // Ambient forge anvil sparks
        if (Random.nextFloat() < dt * 3.5f) {
            currentMap.props.firstOrNull { it.type == PropType.ANVIL }?.let { anvil ->
                particles.add(Particle(anvil.x + (Random.nextFloat() - 0.5f) * 10f, anvil.y - 6f, (Random.nextFloat() - 0.5f) * 32f, -26f - Random.nextFloat() * 18f, 0xFFFFB84D, 2.2f, 0.38f, 0.38f))
            }
        }

        camX += (playerX - camX) * (dt * 8f).coerceAtMost(1f)
        camY += (playerY - camY) * (dt * 8f).coerceAtMost(1f)

        updateEnemies(simDt)
        updateProjectiles(simDt)

        val picked = mutableListOf<PickupEntity>()
        val collectDist = if (autoPickup) 38f else 22f
        pickups.forEach { p ->
            p.bobPhase += dt * 5f
            val dx = playerX - p.x
            val dy = playerY - p.y
            val dist = hypot(dx, dy)
            if (autoPickup && dist in 34f..108f) {
                val pull = 180f * dt
                p.x += (dx / dist) * pull
                p.y += (dy / dist) * pull
            }
            if (dist < collectDist) {
                drachmas += p.drachmas; obols += p.obols
                p.matId?.let { addMat(it, p.matCount) }
                spawnFloatingText(playerX, playerY - 22f, p.label, p.rarity.colorHex, 0.95f)
                val lootSfx = when (p.rarity) {
                    Rarity.MYTHIC -> Sfx.LOOT_MYTHIC
                    Rarity.EPIC -> Sfx.LOOT_EPIC
                    Rarity.RARE -> Sfx.LOOT_RARE
                    else -> Sfx.COIN
                }
                sound.play(lootSfx)
                picked.add(p)
            }
        }
        pickups.removeAll(picked)

        groundCracks.forEach { it.life -= dt }; groundCracks.removeAll { it.life <= 0f }
        slashes.forEach { it.life -= dt }; slashes.removeAll { it.life <= 0f }
        particles.forEach { it.x += it.vx * dt; it.y += it.vy * dt; it.life -= dt }; particles.removeAll { it.life <= 0f }
        floatingTexts.forEach { it.y -= 28f * dt; it.life -= dt }; floatingTexts.removeAll { it.life <= 0f }

        autosaveTimer += dt
        if (autosaveTimer >= 25f) { autosaveTimer = 0f; saveGame() }
        hudEmitTimer += dt
        if (hudEmitTimer >= 0.085f) { hudEmitTimer = 0f; emitHud() }
    }

    private fun tickStatuses(list: MutableList<ActiveStatus>, dt: Float, onTick: (ActiveStatus) -> Unit) {
        val rem = mutableListOf<ActiveStatus>()
        list.forEach { st ->
            st.remaining -= dt
            st.tickTimer -= dt
            if (st.tickTimer <= 0f) {
                st.tickTimer = 1.0f
                onTick(st)
            }
            if (st.remaining <= 0f) rem.add(st)
        }
        list.removeAll(rem)
    }

    private fun spawnDynamicEvent() {
        val kind = DynamicEventKind.entries.random()
        val ex = (playerX + (if (Random.nextBoolean()) 165f else -165f)).coerceIn(96f, (GameCatalog.MAP_COLS - 3) * GameCatalog.TILE_SIZE)
        val ey = (playerY + (Random.nextFloat() - 0.5f) * 140f).coerceIn(96f, (GameCatalog.MAP_ROWS - 3) * GameCatalog.TILE_SIZE)
        dynamicEvent = DynamicEventState(kind, currentMap.id, ex, ey, 70f)
        sound.play(Sfx.BRONZE_HORN)
        val scale = 1f + ngPlusLevel * 0.35f
        when (kind) {
            DynamicEventKind.AMBUSH, DynamicEventKind.ALTAR_DANGER -> {
                for (i in 0..1) {
                    val k = if (currentMap.id == RegionId.SIRENS) EnemyKind.TRITON else EnemyKind.SATYR
                    val mHp = (k.maxHp * 1.15f * scale).toInt()
                    enemies.add(EnemyEntity("ev_${UUID.randomUUID()}", k, ex + i * 24f, ey, ex, ey, mHp, mHp, isElite = true, maxStagger = 75f))
                }
                pushToast(t(if (kind == DynamicEventKind.AMBUSH) "event_ambush" else "event_altar"))
            }
            DynamicEventKind.WANDERING_BOSS -> {
                val mHp = (EnemyKind.CHIMERA.maxHp * 1.45f * scale).toInt()
                enemies.add(EnemyEntity("ev_lion_${UUID.randomUUID()}", EnemyKind.CHIMERA, ex, ey, ex, ey, mHp, mHp, isElite = true, isWanderingBoss = true, maxStagger = 110f))
                pushToast(t("event_lion"))
            }
        }
    }

    private fun updateEnemies(dt: Float) {
        val isRaining = weather == WeatherType.RAIN || weather == WeatherType.STORM
        enemies.filter { !it.dead }.forEach { e ->
            e.hitFlash = (e.hitFlash - dt).coerceAtLeast(0f)
            e.attackCooldown = (e.attackCooldown - dt).coerceAtLeast(0f)
            if (isRaining || isNearWater(e.x, e.y)) e.wetTimer = 2.0f
            else e.wetTimer = (e.wetTimer - dt).coerceAtLeast(0f)
            if (e.staggeredTimer > 0f) {
                e.staggeredTimer = (e.staggeredTimer - dt).coerceAtLeast(0f)
                if (e.staggeredTimer <= 0f) e.stagger = 0f
                return@forEach
            } else if (e.stagger > 0f && e.hitFlash <= 0f) {
                e.stagger = (e.stagger - dt * 5.5f).coerceAtLeast(0f)
            }
            if (e.kind.isBoss) {
                val newPhase = if (e.hp < e.maxHp / 2) 2 else 1
                if (newPhase == 2 && e.bossPhase == 1) {
                    e.bossPhase = 2
                    spawnFloatingText(e.x, e.y - 36f, t("phase_2"), 0xFFFFAE42, 1.35f)
                    spawnBurst(e.x, e.y, 0xFFFF7A1A, 22)
                    shakeTimer = 0.25f
                }
            }
            tickStatuses(e.statuses, dt) { st ->
                if (st.type == StatusEffectType.BURN || st.type == StatusEffectType.POISON || st.type == StatusEffectType.SHOCK) {
                    damageEnemy(e, st.power.coerceAtLeast(4), false, 0f, null, fromPlayer = false)
                }
            }
            if (hasStatus(e.statuses, StatusEffectType.STUN) || e.dead) return@forEach

            val speedMult = (if (hasStatus(e.statuses, StatusEffectType.SLOW)) 0.55f else 1f) * (if (e.bossPhase == 2) 1.18f else 1f)
            e.x += e.vx * dt; e.y += e.vy * dt
            e.vx *= (1f - dt * 10f).coerceIn(0f, 1f); e.vy *= (1f - dt * 10f).coerceIn(0f, 1f)

            // Active Minotaur / Boar furious charge
            if (e.chargeTimer > 0f) {
                e.chargeTimer -= dt
                val nx = e.x + e.chargeVx * dt
                val ny = e.y + e.chargeVy * dt
                if (isSolidAt(nx, ny, e.kind.radius * 0.65f)) {
                    // Hits wall -> brief stun!
                    e.chargeTimer = 0f
                    applyStatus(e.statuses, StatusEffectType.STUN, 1.6f)
                    spawnFloatingText(e.x, e.y - 30f, t("stunned_pop"), 0xFFFFE699, 1.15f)
                    spawnBurst(e.x, e.y, 0xFFD9C8A6, 16)
                    spawnGroundCrack(e.x, e.y, if (e.kind.isBoss) 52f else 36f)
                    shakeTimer = 0.16f
                    e.attackCooldown = 2.0f
                } else {
                    e.x = nx; e.y = ny
                    if (Random.nextFloat() < dt * 20f) particles.add(Particle(e.x, e.y + 12f, 0f, -12f, 0xFFD9C8A6, 3.5f, 0.25f, 0.25f))
                    if (hypot(playerX - e.x, playerY - e.y) <= e.kind.radius + 18f) {
                        damagePlayer((e.kind.atk * 1.25f).toInt())
                        e.chargeTimer = 0f
                        e.attackCooldown = 1.9f
                    }
                }
                return@forEach
            }

            // Pure solo mode: enemies target the hero directly
            val targetX = playerX
            val targetY = playerY
            val dist = hypot(targetX - e.x, targetY - e.y)
            val aggro = if (e.kind.isBoss) 340f else 235f
            if (e.kind.isBoss && dist < 320f && !e.dead && awakenedBosses.add(e.kind)) {
                triggerBanner(GameI18n.enemyName(language, e.kind), GameI18n.regionTitle(language, currentMap.id), isBoss = true)
            }
            if (abs(targetX - e.x) > 4f) e.facingLeft = targetX < e.x

            if (e.telegraphTimer > 0f) {
                e.telegraphTimer -= dt
                if (e.telegraphTimer <= 0f) {
                    e.castLabel = ""
                    when (e.kind.archetype) {
                        EnemyArchetype.CHARGE_MINOTAUR -> {
                            val a = e.telegraphAngle
                            val spd = if (e.kind.isBoss) 310f else 260f
                            e.chargeVx = cos(a) * spd
                            e.chargeVy = sin(a) * spd
                            e.chargeTimer = 0.52f
                            sound.play(Sfx.DASH)
                        }
                        EnemyArchetype.SONIC_SIREN -> {
                            val r = if (e.kind.isBoss) 118f else 92f
                            spawnBurst(e.x, e.y, 0xFF7FD4FF, 18)
                            if (hypot(playerX - e.x, playerY - e.y) <= r) {
                                damagePlayer(e.kind.atk)
                                applyStatus(playerStatuses, StatusEffectType.SLOW, 3.0f)
                                val d = hypot(playerX - e.x, playerY - e.y).coerceAtLeast(1f)
                                moveWithCollision((playerX - e.x) / d * 28f, (playerY - e.y) / d * 28f)
                                spawnFloatingText(playerX, playerY - 28f, t("slowed_pop"), 0xFF7FD4FF, 1.0f)
                            }
                            e.attackCooldown = if (e.bossPhase == 2) 1.7f else 2.2f
                        }
                        EnemyArchetype.PETRIFY_CONE -> {
                            val d = hypot(playerX - e.x, playerY - e.y)
                            var diff = atan2(playerY - e.y, playerX - e.x) - e.telegraphAngle
                            while (diff > PI) diff -= (2 * PI).toFloat()
                            while (diff < -PI) diff += (2 * PI).toFloat()
                            if (d <= e.telegraphRange && abs(diff) <= 0.48f) {
                                damagePlayer(e.kind.atk)
                                applyStatus(playerStatuses, StatusEffectType.SLOW, 3.2f)
                                spawnFloatingText(playerX, playerY - 28f, t("petrified_pop"), 0xFF8EF086, 1.05f)
                            }
                            spawnBurst(e.x + cos(e.telegraphAngle) * 32f, e.y + sin(e.telegraphAngle) * 32f, 0xFF8EF086, 14)
                            e.attackCooldown = 2.3f
                        }
                        EnemyArchetype.SEISMIC_CYCLOPS -> {
                            val r = if (e.kind.isBoss) 115f else 84f
                            shakeTimer = 0.2f
                            spawnBurst(e.x, e.y, 0xFFFFAE42, 22)
                            spawnGroundCrack(e.x, e.y, if (e.kind.isBoss) 68f else 48f)
                            if (hypot(playerX - e.x, playerY - e.y) <= r) damagePlayer((e.kind.atk * 1.15f).toInt())
                            e.attackCooldown = if (e.bossPhase == 2) 1.75f else 2.3f
                        }
                        EnemyArchetype.HYDRA_POISON -> {
                            val shots = 3
                            val baseA = atan2(targetY - e.y, targetX - e.x)
                            for (i in 0 until shots) {
                                val a = baseA + (i - 1) * 0.28f
                                projectiles.add(Projectile(e.x, e.y, cos(a) * 195f, sin(a) * 195f, e.kind.atk, false, 0xFF63D471, 7.5f, applyStatus = StatusEffectType.POISON))
                            }
                            // Drop acid puddle hazard on target area!
                            if (acidPuddles.size < 6) {
                                acidPuddles.add(AcidPuddle(targetX, targetY, if (e.kind.isBoss) 42f else 32f, 4.8f, 4.8f))
                            }
                            e.attackCooldown = if (e.bossPhase == 2) 1.75f else 2.25f
                        }
                        EnemyArchetype.RANGED_SKIRMISH -> {
                            val a = atan2(targetY - e.y, targetX - e.x)
                            projectiles.add(Projectile(e.x, e.y, cos(a) * 230f, sin(a) * 230f, e.kind.atk, false, 0xFFFFD863, 6f))
                            e.attackCooldown = 1.9f
                        }
                        EnemyArchetype.SWOOP_HARPY -> {
                            val d = hypot(targetX - e.x, targetY - e.y).coerceAtLeast(1f)
                            val nx = e.x + (targetX - e.x) / d * (d - 22f).coerceIn(0f, 110f)
                            val ny = e.y + (targetY - e.y) / d * (d - 22f).coerceIn(0f, 110f)
                            if (!isSolidAt(nx, ny, e.kind.radius * 0.6f)) { e.x = nx; e.y = ny }
                            spawnBurst(e.x, e.y, 0xFFD9C8A6, 12)
                            if (hypot(playerX - e.x, playerY - e.y) <= e.kind.radius + 30f) damagePlayer(e.kind.atk)
                            e.attackCooldown = 2.0f
                        }
                        EnemyArchetype.LEAP_SATYR -> {
                            val a = atan2(targetY - e.y, targetX - e.x)
                            val nx = e.x + cos(a) * 44f
                            val ny = e.y + sin(a) * 44f
                            if (!isSolidAt(nx, ny, e.kind.radius * 0.6f)) { e.x = nx; e.y = ny }
                            spawnBurst(e.x, e.y, 0xFFFF884D, 10)
                            if (hypot(playerX - e.x, playerY - e.y) <= e.kind.radius + 28f) damagePlayer(e.kind.atk)
                            e.attackCooldown = 1.65f
                        }
                        EnemyArchetype.MELEE -> {
                            val hr = e.kind.radius + if (e.kind.isBoss) 40f else 28f
                            spawnBurst(e.x, e.y, 0xFFFF684A, if (e.kind.isBoss) 18 else 10)
                            if (hypot(playerX - e.x, playerY - e.y) <= hr) damagePlayer(e.kind.atk)
                            e.attackCooldown = if (e.kind.isBoss) 1.85f else 1.9f
                        }
                    }
                }
            } else if (dist < aggro) {
                val dx = (targetX - e.x) / dist.coerceAtLeast(1f)
                val dy = (targetY - e.y) / dist.coerceAtLeast(1f)
                val range = when (e.kind.archetype) {
                    EnemyArchetype.RANGED_SKIRMISH, EnemyArchetype.HYDRA_POISON -> 185f
                    EnemyArchetype.SONIC_SIREN, EnemyArchetype.PETRIFY_CONE -> 115f
                    EnemyArchetype.CHARGE_MINOTAUR -> 175f
                    EnemyArchetype.SWOOP_HARPY -> 130f
                    EnemyArchetype.LEAP_SATYR -> 92f
                    EnemyArchetype.SEISMIC_CYCLOPS -> 88f
                    EnemyArchetype.MELEE -> e.kind.radius + 28f
                }
                // Centaur skirmish kites away if player gets too close
                if (e.kind.archetype == EnemyArchetype.RANGED_SKIRMISH && dist < 95f) {
                    val nx = e.x - dx * e.kind.speed * speedMult * 0.9f * dt
                    val ny = e.y - dy * e.kind.speed * speedMult * 0.9f * dt
                    if (!isSolidAt(nx, e.y, e.kind.radius * 0.6f)) e.x = nx
                    if (!isSolidAt(e.x, ny, e.kind.radius * 0.6f)) e.y = ny
                } else if (dist > range * 0.85f) {
                    val nx = e.x + dx * e.kind.speed * speedMult * dt
                    val ny = e.y + dy * e.kind.speed * speedMult * dt
                    if (!isSolidAt(nx, e.y, e.kind.radius * 0.6f)) e.x = nx
                    if (!isSolidAt(e.x, ny, e.kind.radius * 0.6f)) e.y = ny
                }
                if (dist <= range && e.attackCooldown <= 0f) {
                    val ang = atan2(targetY - e.y, targetX - e.x)
                    e.telegraphAngle = ang
                    when (e.kind.archetype) {
                        EnemyArchetype.CHARGE_MINOTAUR -> {
                            e.telegraphShape = "LINE"; e.telegraphRange = 175f
                            e.telegraphDuration = if (e.bossPhase == 2) 0.68f else 0.88f
                            e.castLabel = GameI18n.castLabel(language, if (e.kind == EnemyKind.BOSS_MINOTAUR) "labyrinth_charge" else "charge")
                            e.interruptible = false
                        }
                        EnemyArchetype.PETRIFY_CONE -> {
                            e.telegraphShape = "CONE"; e.telegraphRange = 120f
                            e.telegraphDuration = 0.78f
                            e.castLabel = GameI18n.castLabel(language, "petrify")
                            e.interruptible = true
                        }
                        EnemyArchetype.SONIC_SIREN -> {
                            e.telegraphShape = "RING"; e.telegraphRange = if (e.kind.isBoss) 118f else 92f
                            e.telegraphDuration = 0.80f
                            e.castLabel = GameI18n.castLabel(language, "siren_song")
                            e.interruptible = true
                        }
                        EnemyArchetype.SEISMIC_CYCLOPS -> {
                            e.telegraphShape = "RING"; e.telegraphRange = if (e.kind.isBoss) 115f else 84f
                            e.telegraphDuration = 0.84f
                            e.castLabel = GameI18n.castLabel(language, "seismic")
                            e.interruptible = e.kind.isBoss
                        }
                        EnemyArchetype.HYDRA_POISON -> {
                            e.telegraphShape = "CIRCLE"; e.telegraphRange = 76f
                            e.telegraphDuration = 0.74f
                            e.castLabel = GameI18n.castLabel(language, "toxic_breath")
                            e.interruptible = true
                        }
                        EnemyArchetype.SWOOP_HARPY -> {
                            e.telegraphShape = "CIRCLE"; e.telegraphRange = 54f
                            e.telegraphDuration = 0.62f
                            e.castLabel = GameI18n.castLabel(language, "swoop")
                            e.interruptible = false
                        }
                        else -> {
                            e.telegraphShape = "CIRCLE"; e.telegraphRange = e.kind.radius + 26f
                            e.telegraphDuration = if (e.kind.isBoss) 0.72f else 0.56f
                            e.castLabel = GameI18n.castLabel(language, if (e.kind.isRanged) "shot" else "attack")
                            e.interruptible = e.kind.isCaster
                        }
                    }
                    e.telegraphTimer = e.telegraphDuration
                }
            }
        }
    }

    private fun updateProjectiles(dt: Float) {
        val rem = mutableListOf<Projectile>()
        projectiles.forEach { p ->
            p.x += p.vx * dt; p.y += p.vy * dt; p.life -= dt
            if (p.fromPlayer) {
                // Allow ranged arrows/spells to shatter amphoras too!
                val brokeBefore = brokenAmphoras.size
                tryBreakAmphoras(p.x, p.y, 12f)
                if (brokenAmphoras.size > brokeBefore) { rem.add(p); return@forEach }
            }
            if (p.life <= 0f || isSolidAt(p.x, p.y, 4f, ignoreWater = true)) { rem.add(p); return@forEach }
            if (p.fromPlayer) {
                val hit = enemies.firstOrNull { !it.dead && hypot(it.x - p.x, it.y - p.y) < it.kind.radius + p.radius }
                if (hit != null) { damageEnemy(hit, p.damage, p.isCrit, 80f, p.applyStatus); rem.add(p) }
            } else {
                if (hypot(playerX - p.x, playerY - p.y) < 18f + p.radius) {
                    if (parryTimer > 0f) {
                        // AEGIS PARRY: reflect projectile back at 2.2x damage!
                        p.fromPlayer = true
                        p.reflected = true
                        p.vx = -p.vx * 1.35f
                        p.vy = -p.vy * 1.35f
                        p.damage = (p.damage * 2.2f).toInt().coerceAtLeast(18)
                        p.colorHex = 0xFFFFE699
                        p.isCrit = true
                        p.life = 1.6f
                        hitstopTimer = 0.065f
                        parryCd = 0.35f
                        guaranteedCrit = true
                        spawnFloatingText(playerX, playerY - 30f, t("parry_flash"), 0xFFFFE699, 1.3f)
                        spawnBurst(p.x, p.y, 0xFFFFE699, 16)
                        sound.play(Sfx.PARRY_CLANG)
                        haptics.trigger(HapticStyle.HEAVY)
                    } else {
                        damagePlayer(p.damage)
                        p.applyStatus?.let { applyStatus(playerStatuses, it, 3f, 4) }
                        rem.add(p)
                    }
                }
            }
        }
        projectiles.removeAll(rem)
    }

    private fun hitEnemiesInArc(range: Float, angle: Float, halfArc: Float, damage: Int, isCrit: Boolean, knock: Float, status: StatusEffectType? = null, staggerAmount: Float = 12f) {
        enemies.filter { !it.dead }.forEach { e ->
            val dx = e.x - playerX; val dy = e.y - playerY; val dist = hypot(dx, dy)
            if (dist <= range + e.kind.radius) {
                var diff = atan2(dy, dx) - angle
                while (diff > PI) diff -= (2 * PI).toFloat()
                while (diff < -PI) diff += (2 * PI).toFloat()
                if (abs(diff) <= halfArc) damageEnemy(e, damage, isCrit, knock, status, staggerAmount = staggerAmount)
            }
        }
    }

    private fun addStagger(e: EnemyEntity, amount: Float) {
        if (e.dead || e.staggeredTimer > 0f) return
        val aresBonus = if (divineAthenaAres <= -25) 1.15f else 1f
        e.stagger = (e.stagger + amount * aresBonus).coerceAtMost(e.maxStagger)
        if (e.stagger >= e.maxStagger) {
            e.staggeredTimer = 2.6f
            e.telegraphTimer = 0f
            e.castLabel = ""
            spawnFloatingText(e.x, e.y - e.kind.radius - 20f, t("stagger_break"), 0xFFFFD863, 1.25f)
            spawnBurst(e.x, e.y, 0xFFFFD863, 18)
            sound.play(Sfx.STAGGER_BREAK)
            haptics.trigger(HapticStyle.HEAVY)
        }
    }

    private fun triggerAcidIgnitionNear(cx: Float, cy: Float, radius: Float) {
        val hit = acidPuddles.filter { hypot(it.x - cx, it.y - cy) <= radius + it.radius }
        if (hit.isEmpty()) return
        acidPuddles.removeAll(hit)
        hit.forEach { ap ->
            spawnBurst(ap.x, ap.y, 0xFFFF7A1A, 22)
            spawnGroundCrack(ap.x, ap.y, 52f)
            spawnFloatingText(ap.x, ap.y - 24f, t("combo_ignition"), 0xFFFF9B42, 1.25f)
            sound.play(Sfx.ELEMENTAL_BLAST)
            shakeTimer = 0.22f
            enemies.filter { !it.dead && hypot(it.x - ap.x, it.y - ap.y) <= ap.radius + 72f }.forEach { f ->
                damageEnemy(f, (totalAtk() * 1.9f).toInt(), true, 120f, StatusEffectType.BURN, fromPlayer = false, staggerAmount = 24f)
            }
        }
    }

    private fun triggerChainLightning(origin: EnemyEntity) {
        val bonus = (if (divineZeusPoseidon >= 25) 1.25f else 1f) * (if (TartarusBoonId.ZEUS_CHAIN in tartarusActiveBoons) 1.25f else 1f)
        val targets = enemies.filter { !it.dead && it.id != origin.id && hypot(it.x - origin.x, it.y - origin.y) <= 165f }
            .sortedBy { hypot(it.x - origin.x, it.y - origin.y) }
            .take(3)
        if (targets.isEmpty()) return
        sound.play(Sfx.CHAIN_LIGHTNING)
        spawnFloatingText(origin.x, origin.y - 28f, t("combo_chain"), 0xFF7FD4FF, 1.15f)
        targets.forEach { tEnemy ->
            spawnBurst(tEnemy.x, tEnemy.y, 0xFF7FD4FF, 10)
            damageEnemy(tEnemy, (totalAtk() * 0.85f * bonus).toInt(), false, 0f, null, fromPlayer = false, staggerAmount = 8f)
        }
    }

    private fun damageEnemy(
        e: EnemyEntity,
        amount: Int,
        isCrit: Boolean,
        knock: Float,
        status: StatusEffectType? = null,
        fromPlayer: Boolean = true,
        staggerAmount: Float = 10f,
    ) {
        val finisher = fromPlayer && e.staggeredTimer > 0f
        val finalDmg = if (finisher) (amount * 2.5f).toInt() else amount
        val showCrit = isCrit || finisher
        e.hp -= finalDmg; e.hitFlash = 0.14f
        if (fromPlayer) {
            selectedTargetId = e.id
            addFury(if (showCrit) 7f else 3.5f)
            if (TartarusBoonId.HADES_LEECH in tartarusActiveBoons) hp = (hp + (finalDmg * 0.08f).toInt().coerceAtLeast(1)).coerceAtMost(maxHp())
            if (staggerAmount > 0f && (e.kind.isBoss || e.isElite)) addStagger(e, staggerAmount)
        }
        status?.let { st ->
            applyStatus(e.statuses, st, 4.0f, (totalAtk() * 0.28f).toInt().coerceAtLeast(5))
            if (fromPlayer && st == StatusEffectType.BURN) triggerAcidIgnitionNear(e.x, e.y, 56f)
            if (fromPlayer && st == StatusEffectType.SHOCK && (e.wetTimer > 0f || TartarusBoonId.ZEUS_CHAIN in tartarusActiveBoons)) triggerChainLightning(e)
        }
        if (knock > 0f) {
            val d = hypot(e.x - playerX, e.y - playerY).coerceAtLeast(1f)
            val kb = if (e.kind.isBoss) knock * 0.2f else knock
            e.vx = ((e.x - playerX) / d) * kb; e.vy = ((e.y - playerY) / d) * kb
        }
        spawnFloatingText(e.x, e.y - e.kind.radius - 6f, if (showCrit) "$finalDmg!" else "$finalDmg", if (finisher) 0xFFFFAE42 else if (showCrit) 0xFFFFE699 else 0xFFFFFFFF, if (finisher) 1.4f else if (showCrit) 1.25f else 1f)
        spawnBurst(e.x, e.y, if (showCrit) 0xFFFFD863 else 0xFFFF8866, if (showCrit) 9 else 5)
        if (fromPlayer) { sound.play(if (showCrit) Sfx.CRIT else Sfx.HIT); if (showCrit) { hitstopTimer = 0.025f; haptics.trigger(HapticStyle.MEDIUM) } }

        if (e.hp <= 0 && !e.dead) {
            e.dead = true
            if (selectedTargetId == e.id) selectedTargetId = null
            bestiaryKills[e.kind] = (bestiaryKills[e.kind] ?: 0) + 1
            BossTrophy.entries.firstOrNull { it.enemyKind == e.kind }?.let { trophy ->
                if (trophiesUnlocked.add(trophy)) {
                    pushToast(t("toast_trophy_unlocked", GameI18n.trophyName(language, trophy)))
                }
            }
            advanceQuestGoal(QuestGoalType.KILL_KIND, enemyKind = e.kind)
            advanceQuestGoal(QuestGoalType.KILL_REGION_ANY)
            unlockAchievement("ach_first_blood")
            val ecMult = (if (timeOfDay == TimeOfDay.ECLIPSE) 1.35f else 1f) * (1f + ngPlusLevel * 0.3f)
            gainXp((e.kind.xpReward * ecMult).toInt())
            addRep(currentMap.id.faction, if (e.kind.isBoss) 20 else 3)
            val drDrop = (e.kind.drachmaReward * ecMult).toInt()
            pickups.add(PickupEntity(UUID.randomUUID().toString(), e.x - 6f, e.y, "🪙", t("pickup_drachmas", drDrop), drDrop, e.kind.obolReward, kind = PickupKind.COINS))
            val mat = when (e.kind) {
                EnemyKind.BOAR, EnemyKind.BOSS_BOAR, EnemyKind.SATYR, EnemyKind.CENTAUR -> "cuero"
                EnemyKind.HARPY, EnemyKind.SIREN, EnemyKind.TRITON, EnemyKind.CHIMERA -> "pluma"
                EnemyKind.BOSS_HYDRA, EnemyKind.DRYAD, EnemyKind.MEDUSA, EnemyKind.PYTHON -> "escama"
                EnemyKind.AUTOMATON, EnemyKind.DARK_HOPLITE, EnemyKind.SKELETON_HOPLITE, EnemyKind.BOSS_MINOTAUR -> "bronce"
                EnemyKind.CYCLOPS -> "igneo"
                EnemyKind.SHADE, EnemyKind.CERBERUS, EnemyKind.BOSS_CHRONOS -> "obsidiana"
                EnemyKind.TITAN, EnemyKind.BOSS_TYPHON -> "icor"
                else -> "polvo"
            }
            val dropRarity = when {
                e.kind.isRaidBoss || e.isWanderingBoss -> Rarity.MYTHIC
                e.kind.isBoss || e.isElite -> Rarity.EPIC
                mat == "icor" || mat == "igneo" || mat == "obsidiana" -> Rarity.RARE
                mat == "escama" || mat == "pluma" -> Rarity.UNCOMMON
                else -> Rarity.COMMON
            }
            val pKind = when {
                e.kind.isBoss -> PickupKind.CHEST
                mat == "bronce" -> PickupKind.WEAPON
                mat == "cuero" -> PickupKind.ARMOR
                else -> PickupKind.MATERIAL
            }
            val matCnt = if (e.kind.isBoss) 2 else 1
            pickups.add(PickupEntity(UUID.randomUUID().toString(), e.x + 8f, e.y, "✨", t("pickup_mat", matCnt, GameI18n.materialName(language, mat)), matId = mat, matCount = matCnt, rarity = dropRarity, kind = pKind))
            if (e.isWanderingBoss || e.id.startsWith("ev_")) {
                if (enemies.none { !it.dead && (it.isWanderingBoss || it.id.startsWith("ev_")) }) {
                    dynamicEvent = null
                    drachmas += 75; obols += 18
                    grantRolledItem(listOf("w_hoja_olimpo", "a_coraza_olimpica", "c_piel_nemea").random())
                    pushToast(t("event_cleared"))
                    sound.play(Sfx.RELIC)
                }
            }
            if (e.kind == EnemyKind.BOSS_MINOTAUR) unlockTool(ToolUnlock.HEPHAESTUS_MACE)
            if (tartarusActive) {
                if (enemies.none { !it.dead }) {
                    tartarusBoonChoices.clear()
                    tartarusBoonChoices.addAll(TartarusBoonId.entries.shuffled().take(3))
                    activeModal = ModalType.TARTARUS_BOONS
                    pushToast(t("toast_tartarus_clear", tartarusChamber))
                    sound.play(Sfx.RELIC)
                    saveGame(); emitHud()
                }
            } else if (e.kind == EnemyKind.CHAMPION_AI) {
                emblems += 2
                unlockAchievement("ach_arena")
                pushToast(t("toast_arena_win"))
                saveGame()
            } else if (e.kind.isBoss) {
                shakeTimer = 0.35f
                pushToast(t("toast_boss_win", GameI18n.enemyName(language, e.kind)))
                sound.play(Sfx.RELIC)
                saveGame()
            }
        }
    }

    private fun damagePlayer(rawDmg: Int, ignoreShield: Boolean = false) {
        if (!ignoreShield && parryTimer > 0f) {
            // Parry melee attack -> stagger attackers nearby!
            parryCd = 0.35f
            guaranteedCrit = true
            addFury(20f)
            hitstopTimer = 0.06f
            sound.play(Sfx.PARRY_CLANG)
            haptics.trigger(HapticStyle.HEAVY)
            spawnFloatingText(playerX, playerY - 30f, t("parry_flash"), 0xFFFFE699, 1.3f)
            spawnBurst(playerX, playerY, 0xFFFFE699, 16)
            enemies.filter { !it.dead && hypot(it.x - playerX, it.y - playerY) < 96f }.forEach { e ->
                addStagger(e, 48f)
                applyStatus(e.statuses, StatusEffectType.STUN, 1.2f)
            }
            return
        }
        if (!ignoreShield && invulnTimer > 0f) return
        val scaledRaw = (rawDmg * (1f + ngPlusLevel * 0.25f)).toInt()
        val reduced = (scaledRaw - totalDef() / 2).coerceAtLeast(3)
        val dmg = if (!ignoreShield && hasStatus(playerStatuses, StatusEffectType.SHIELD)) (reduced * 0.45f).toInt().coerceAtLeast(1) else reduced
        hp -= dmg
        addFury(8f)
        if (!ignoreShield) { invulnTimer = 0.50f; playerHitFlash = 0.22f; shakeTimer = 0.14f; sound.play(Sfx.PLAYER_HURT); haptics.trigger(HapticStyle.HEAVY) }
        spawnFloatingText(playerX, playerY - 22f, "-$dmg", 0xFFFF5E5E, 1.15f)
        if (hp <= 0) {
            hp = maxHp(); mp = maxMp(); playerStatuses.clear()
            tartarusActive = false
            drachmas = (drachmas * 0.92f).toInt()
            loadRegion(hearthRegion, null, playFade = true)
            pushToast(t("toast_fall", GameI18n.regionTitle(language, hearthRegion)))
            saveGame()
        }
    }

    private fun aimAtTargetOrNearest(range: Float) {
        val t = enemies.firstOrNull { !it.dead && it.id == selectedTargetId && hypot(it.x - playerX, it.y - playerY) <= range + 40f }
            ?: enemies.filter { !it.dead }.minByOrNull { hypot(it.x - playerX, it.y - playerY) }
            ?: return
        val d = hypot(t.x - playerX, t.y - playerY)
        if (d <= range + 40f && d > 1f) { facingX = (t.x - playerX) / d; facingY = (t.y - playerY) / d }
    }

    private fun moveWithCollision(dx: Float, dy: Float) {
        val nx = playerX + dx; val ny = playerY + dy
        if (!isSolidAt(nx, playerY, 12f)) playerX = nx
        if (!isSolidAt(playerX, ny, 12f)) playerY = ny
    }

    private fun isSolidAt(x: Float, y: Float, r: Float, ignoreWater: Boolean = false): Boolean {
        val ts = GameCatalog.TILE_SIZE
        if (x < r || y < r || x > GameCatalog.MAP_COLS * ts - r || y > GameCatalog.MAP_ROWS * ts - r) return true
        for ((sx, sy) in listOf(x - r to y - r, x + r to y - r, x - r to y + r, x + r to y + r)) {
            val c = (sx / ts).toInt().coerceIn(0, GameCatalog.MAP_COLS - 1)
            val row = (sy / ts).toInt().coerceIn(0, GameCatalog.MAP_ROWS - 1)
            val tile = currentMap.tiles[row][c]
            if (tile.solid && !(ignoreWater && (tile == TileType.WATER || tile == TileType.LAVA))) return true
        }
        if (!ignoreWater) for (p in currentMap.props) {
            if (p.type == PropType.AMPHORA && isAmphoraBroken(p)) continue
            if (hypot(x - p.x, y - p.y) < p.solidRadius + r * 0.6f) return true
        }
        if (!ignoreWater) for (w in crackedWalls) {
            if (w.region == currentMap.id && !w.broken && hypot(x - w.x, y - w.y) < 19f + r * 0.5f) return true
        }
        return false
    }

    private fun isNearWater(x: Float, y: Float): Boolean {
        val ts = GameCatalog.TILE_SIZE; val pc = (x / ts).toInt(); val pr = (y / ts).toInt()
        for (dr in -1..1) for (dc in -1..1) {
            val r = (pr + dr).coerceIn(0, GameCatalog.MAP_ROWS - 1); val c = (pc + dc).coerceIn(0, GameCatalog.MAP_COLS - 1)
            if (currentMap.tiles[r][c].water) return true
        }
        return false
    }

    private fun currentInteractPrompt(): String? {
        if (currentMap.id !in relicsFound && currentMap.relicX > 0f && hypot(playerX - currentMap.relicX, playerY - currentMap.relicY) < 58f) return t("prompt_relic")
        currentMap.npcs.firstOrNull { hypot(playerX - it.x, playerY - it.y) < 62f }?.let { return t("prompt_talk", it.name) }
        if (currentMap.props.any { it.type == PropType.TARTARUS_PORTAL && hypot(playerX - it.x, playerY - it.y) < 58f }) return t("prompt_tartarus")
        crackedWalls.firstOrNull { it.region == currentMap.id && !it.broken && hypot(playerX - it.x, playerY - it.y) < 62f }?.let {
            return if (ToolUnlock.HEPHAESTUS_MACE in unlockedTools) t("prompt_wall_ok") else t("prompt_wall_lock")
        }
        puzzles.firstOrNull { it.region == currentMap.id && it.kind == PuzzleKind.BRAZIER_ORDER && !it.solved && hypot(playerX - it.x, playerY - it.y) < 54f }?.let {
            return t("prompt_brazier", it.orderIndex)
        }
        puzzles.firstOrNull { it.region == currentMap.id && it.kind == PuzzleKind.SOLAR_MIRROR && !it.solved && hypot(playerX - it.x, playerY - it.y) < 54f }?.let {
            return t("prompt_mirror")
        }
        currentMap.portals.firstOrNull { hypot(playerX - it.x, playerY - it.y) < 54f }?.let { return t("prompt_travel", GameI18n.regionTitle(language, it.targetRegion)) }
        if (currentMap.props.any { it.type == PropType.HERMES_SHRINE && hypot(playerX - it.x, playerY - it.y) < 58f }) return t("prompt_shrine")
        if (currentMap.props.any { it.type == PropType.LORE_STELE && hypot(playerX - it.x, playerY - it.y) < 54f }) return t("prompt_stele")
        nodes.firstOrNull { it.region == currentMap.id && it.respawnTimer <= 0f && hypot(playerX - it.x, playerY - it.y) < 50f }?.let { return GameI18n.harvestLabel(language, it.kind) }
        chests.firstOrNull { it.region == currentMap.id && !it.opened && hypot(playerX - it.x, playerY - it.y) < 52f }?.let { return t("prompt_chest") }
        crops.firstOrNull { it.region == currentMap.id && hypot(playerX - it.x, playerY - it.y) < 48f }?.let { return if (it.stage == 0) t("prompt_sow") else if (it.stage >= 3) t("prompt_harvest") else null }
        if (currentMap.props.any { it.type == PropType.SANCTUARY_HOUSE && hypot(playerX - it.x, playerY - it.y) < 70f }) return t("prompt_sanctuary")
        if (currentMap.props.any { it.type == PropType.ANVIL && hypot(playerX - it.x, playerY - it.y) < 58f }) return t("prompt_anvil")
        if (isNearWater(playerX, playerY)) return t("prompt_fish")
        return null
    }

    private fun addParticle(p: Particle) {
        if (particles.size >= maxParticles) particles.removeAt(0)
        particles.add(p)
    }

    private fun addProjectile(p: Projectile) {
        if (projectiles.size >= maxProjectiles) projectiles.removeAt(0)
        projectiles.add(p)
    }

    private fun spawnGroundCrack(x: Float, y: Float, radius: Float) {
        if (groundCracks.size >= maxCracks) groundCracks.removeAt(0)
        groundCracks.add(GroundCrack(x, y, radius, 2.4f, 2.4f, Random.nextInt(1, 999)))
    }

    private fun spawnBurst(x: Float, y: Float, colorHex: Long, count: Int) {
        for (i in 0 until count) {
            val a = Random.nextFloat() * 2f * PI.toFloat(); val spd = 40f + Random.nextFloat() * 90f
            addParticle(Particle(x, y, cos(a) * spd, sin(a) * spd, colorHex, 2.5f + Random.nextFloat() * 2.8f, 0.35f + Random.nextFloat() * 0.2f, 0.55f))
        }
    }

    private fun spawnFloatingText(x: Float, y: Float, text: String, colorHex: Long, scale: Float = 1f) {
        // Vertical de-overlapping so stacked hits remain crisp and readable
        var targetY = y
        var attempts = 0
        while (attempts < 4 && floatingTexts.any { abs(it.x - x) < 42f && abs(it.y - targetY) < 15f }) {
            targetY -= 15f
            attempts++
        }
        val jitterX = (Random.nextFloat() * 2f - 1f) * 6f
        floatingTexts.add(FloatingText(x + jitterX, targetY, text, colorHex, scale = scale))
    }

    private fun pushToast(text: String) {
        val id = toastSeq++
        toasts.add(ToastMessage(id, text))
        if (toasts.size > 3) toasts.removeAt(0)
        toastTimers[id] = 3.0f
    }

    fun exploredForCurrent(): Set<Int> = exploredChunks[currentMap.id] ?: emptySet()

    private fun emitHud() {
        val target = enemies.firstOrNull { !it.dead && it.id == selectedTargetId }?.let { e ->
            TargetHudInfo(
                e.id, GameI18n.enemyName(language, e.kind), e.kind.icon, e.kind.level, e.hp, e.maxHp, e.kind.isBoss,
                e.castLabel, if (e.telegraphTimer > 0f && e.telegraphDuration > 0f) 1f - e.telegraphTimer / e.telegraphDuration else 0f,
                e.interruptible, e.statuses.map { it.type },
                stagger = e.stagger, maxStagger = e.maxStagger, staggered = e.staggeredTimer > 0f,
            )
        }
        val boss = enemies.firstOrNull { !it.dead && it.kind.isBoss && hypot(it.x - playerX, it.y - playerY) < 420f }
        val activeQCount = QuestCatalog.ALL.count { q ->
            val p = questProgress[q.id]
            (p != null && !p.turnedIn) || (q.region == currentMap.id && q.kind == QuestKind.SIDE && p == null)
        }
        val qText = if (tartarusActive) {
            t("tartarus_chamber", tartarusChamber)
        } else {
            QuestCatalog.activeTrackerText(currentMap.id, relicsFound, questProgress, isTouchMode, lang = language)
        }
        val canNgPlus = relicsFound.size >= 6 || (bestiaryKills[EnemyKind.BOSS_CHRONOS] ?: 0) > 0
        val next = HudState(
            hasSave = hasSave, showCreator = showCreator, heroName = heroName, heroClass = heroClass,
            appearance = appearance, level = level, xp = xp, xpToNext = xpToNext,
            hp = hp, maxHp = maxHp(), mp = mp, maxMp = maxMp(),
            atk = totalAtk(), def = totalDef(), critPct = totalCritPct(), speed = moveSpeed().toInt(), avgItemLevel = avgItemLevel(),
            statPoints = statPoints, skillPoints = skillPoints,
            strBonus = strBonus, vitBonus = vitBonus, agiBonus = agiBonus, wisBonus = wisBonus,
            drachmas = drachmas, obols = obols, emblems = emblems, potions = potions, torches = torches,
            currentRegion = currentMap.id, hearthRegion = hearthRegion, hearthCd = hearthCd,
            timeOfDay = timeOfDay, weather = weather,
            questText = qText,
            relicsFound = relicsFound.toSet(), unlockedMounts = unlockedMounts.toSet(), activeMount = activeMount,
            target = target, playerStatuses = playerStatuses.map { it.type },
            gcdRemaining = gcd, skill1Cd = skill1Cd, skill2Cd = skill2Cd, skill3Cd = skill3Cd, skill4Cd = skill4Cd, dashCd = dashCd,
            parryCd = parryCd, parryActive = parryTimer > 0f,
            interactPrompt = currentInteractPrompt(),
            bossName = boss?.let { GameI18n.enemyName(language, it.kind) },
            bossTitle = boss?.kind?.title ?: "",
            bossPhase = boss?.bossPhase ?: 1,
            bossHp = boss?.hp ?: 0,
            bossMaxHp = boss?.maxHp ?: 1,
            bossStagger = boss?.stagger ?: 0f,
            bossMaxStagger = boss?.maxStagger ?: 100f,
            bossStaggered = (boss?.staggeredTimer ?: 0f) > 0f,
            bossCastLabel = boss?.castLabel ?: "",
            bossCastProgress = if (boss != null && boss.telegraphTimer > 0f && boss.telegraphDuration > 0f) 1f - boss.telegraphTimer / boss.telegraphDuration else 0f,
            questProgress = questProgress.toMap(),
            availableQuestsCount = activeQCount,
            isTouchMode = isTouchMode,
            gamepadConnected = gamepadConnected,
            activeModal = activeModal, dialogue = dialogue, transition = transition, toasts = toasts.toList(),
            ownedItems = ownedItems.toList(), equipped = equipped.toMap(),
            activeSetBonuses = activeSetBonusesList().map { "${it.displayName}: ${it.bonusText}" },
            materials = materials.toMap(), skillRanks = skillRanks.toMap(),
            professionLevels = professionLevels.toMap(), factionRep = factionRep.toMap(),
            achievements = achievements.toSet(), loreSteleRead = loreSteleRead.toSet(),
            bestiaryKills = bestiaryKills.toMap(), questStep = questStep, arenaWave = arenaWave,
            muted = sound.muted, hapticsEnabled = haptics.enabled,
            orientationMode = orientationMode, fullscreenEnabled = fullscreenEnabled,
            autoPickup = autoPickup, musicVolume = sound.musicVolume, sfxVolume = sound.sfxVolume,
            language = language, fpsCap = fpsCap, textScale = textScale,
            shakeIntensity = shakeIntensity, colorblindMode = colorblindMode,
            unlockedTools = unlockedTools.toSet(),
            divineAthenaAres = divineAthenaAres, divineZeusPoseidon = divineZeusPoseidon,
            ngPlusLevel = ngPlusLevel, canStartNgPlus = canNgPlus,
            tartarusActive = tartarusActive, tartarusChamber = tartarusChamber, tartarusBestChamber = tartarusBestChamber,
            tartarusBoonChoices = tartarusBoonChoices.toList(), tartarusActiveBoons = tartarusActiveBoons.toSet(),
            dynamicEvent = dynamicEvent,
            guaranteedCrit = guaranteedCrit,
            shieldActive = hasStatus(playerStatuses, StatusEffectType.SHIELD), comboCount = comboStep,
            slowMoActive = slowMoTimer > 0f, exportedJson = exportedJson,
            fury = fury, maxFury = 100f, weaponStyle = currentWeaponStyle(),
            braziers = braziers, traps = traps, mealBuffSec = mealBuffSec,
            sanctuaryLevel = sanctuaryLevel, sanctuaryGardenLevel = sanctuaryGardenLevel, sanctuaryAnvilLevel = sanctuaryAnvilLevel,
            trophiesUnlocked = trophiesUnlocked.toSet(),
            cinematicBanner = cinematicBanner,
            fishing = fishing,
        )
        // Dirty-checking: avoid unnecessary Compose recompositions when HUD state hasn't meaningfully changed
        val prev = lastEmittedHud
        if (prev != null &&
            prev.hp == next.hp && prev.maxHp == next.maxHp &&
            prev.mp == next.mp && prev.maxMp == next.maxMp &&
            prev.xp == next.xp && prev.level == next.level &&
            prev.fury.toInt() == next.fury.toInt() &&
            prev.drachmas == next.drachmas && prev.obols == next.obols &&
            prev.potions == next.potions && prev.torches == next.torches &&
            prev.braziers == next.braziers && prev.traps == next.traps &&
            prev.questText == next.questText &&
            prev.interactPrompt == next.interactPrompt &&
            prev.activeModal == next.activeModal &&
            prev.dialogue == next.dialogue &&
            prev.transition == next.transition &&
            prev.cinematicBanner == next.cinematicBanner &&
            prev.fishing == next.fishing &&
            prev.target == next.target &&
            prev.bossHp == next.bossHp && prev.bossCastLabel == next.bossCastLabel &&
            prev.toasts == next.toasts &&
            prev.language == next.language &&
            prev.currentRegion == next.currentRegion &&
            prev.timeOfDay == next.timeOfDay && prev.weather == next.weather &&
            prev.skill1Cd.toInt() == next.skill1Cd.toInt() &&
            prev.skill2Cd.toInt() == next.skill2Cd.toInt() &&
            prev.skill3Cd.toInt() == next.skill3Cd.toInt() &&
            prev.skill4Cd.toInt() == next.skill4Cd.toInt() &&
            prev.dashCd.toInt() == next.dashCd.toInt() &&
            prev.parryCd.toInt() == next.parryCd.toInt() &&
            prev.hearthCd.toInt() == next.hearthCd.toInt() &&
            prev.mealBuffSec.toInt() == next.mealBuffSec.toInt() &&
            prev.sanctuaryLevel == next.sanctuaryLevel &&
            prev.sanctuaryGardenLevel == next.sanctuaryGardenLevel &&
            prev.sanctuaryAnvilLevel == next.sanctuaryAnvilLevel &&
            prev.trophiesUnlocked == next.trophiesUnlocked &&
            prev.ownedItems.size == next.ownedItems.size &&
            prev.equipped == next.equipped &&
            prev.materials == next.materials &&
            prev.showCreator == next.showCreator &&
            prev.parryActive == next.parryActive &&
            prev.shieldActive == next.shieldActive &&
            prev.guaranteedCrit == next.guaranteedCrit &&
            prev.comboCount == next.comboCount
        ) {
            return
        }
        lastEmittedHud = next
        _hudState.value = next
    }
}
