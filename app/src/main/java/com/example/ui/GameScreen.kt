package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.CinematicBanner
import com.example.game.DialogueChoice
import com.example.game.FishingMinigameState
import com.example.game.GameEngine
import com.example.game.GameI18n
import com.example.game.HudState
import com.example.game.ModalType
import com.example.game.OrientationMode
import com.example.game.PixelArtRenderer.renderCircularMinimap
import com.example.game.PixelArtRenderer.renderHeroSprite
import com.example.game.PixelArtRenderer.renderWorld
import com.example.game.PixelIcon
import com.example.game.PixelIconId
import com.example.game.PortraitRenderer.drawNpcPortrait
import com.example.game.RegionId
import kotlinx.coroutines.delay
import com.example.ui.theme.BgDark
import com.example.ui.theme.BgDeep
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBorderDim
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HpRed
import com.example.ui.theme.HpRedDark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MpBlue
import com.example.ui.theme.MpBlueDark
import com.example.ui.theme.PanelBg
import com.example.ui.theme.TextCream
import com.example.ui.theme.TextMuted
import com.example.ui.theme.XpGreen
import com.example.ui.theme.XpGreenDark

@Composable
fun GameScreen(
    engine: GameEngine,
    onApplyWindowPrefs: (OrientationMode, Boolean) -> Unit = { _, _ -> },
) {
    val hud by engine.hudState.collectAsStateWithLifecycle()
    val textMeasurer = rememberTextMeasurer()
    val focusRequester = remember { FocusRequester() }
    val heldKeys = remember { mutableStateOf(emptySet<Key>()) }
    val density = LocalDensity.current

    LaunchedEffect(hud.orientationMode, hud.fullscreenEnabled) {
        onApplyWindowPrefs(hud.orientationMode, hud.fullscreenEnabled)
    }

    LaunchedEffect(engine) {
        runCatching { focusRequester.requestFocus() }
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    val dt = (nanos - lastNanos) / 1_000_000_000f
                    engine.step(dt)
                }
                lastNanos = nanos
            }
        }
    }

    fun applyHeldMovement(keys: Set<Key>) {
        var kx = 0f
        var ky = 0f
        if (Key.A in keys || Key.DirectionLeft in keys) kx -= 1f
        if (Key.D in keys || Key.DirectionRight in keys) kx += 1f
        if (Key.W in keys || Key.DirectionUp in keys) ky -= 1f
        if (Key.S in keys || Key.DirectionDown in keys) ky += 1f
        engine.setJoystick(kx, ky)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { ev ->
                if (hud.showCreator) return@onPreviewKeyEvent false
                val isMove = ev.key == Key.W || ev.key == Key.A || ev.key == Key.S || ev.key == Key.D ||
                    ev.key == Key.DirectionUp || ev.key == Key.DirectionDown || ev.key == Key.DirectionLeft || ev.key == Key.DirectionRight
                if (isMove) {
                    engine.setInputModeTouch(false)
                    val next = if (ev.type == KeyEventType.KeyDown) heldKeys.value + ev.key
                    else if (ev.type == KeyEventType.KeyUp) heldKeys.value - ev.key
                    else heldKeys.value
                    heldKeys.value = next
                    applyHeldMovement(next)
                    return@onPreviewKeyEvent true
                }
                if (ev.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                engine.setInputModeTouch(false)
                when (ev.key) {
                    Key.Spacebar -> { engine.triggerAttack(); true }
                    Key.One -> { engine.triggerSkill(1); true }
                    Key.Two -> { engine.triggerSkill(2); true }
                    Key.Three -> { engine.triggerSkill(3); true }
                    Key.Four -> { engine.triggerSkill(4); true }
                    Key.Tab -> { engine.cycleTarget(); true }
                    Key.ShiftLeft, Key.ShiftRight -> { engine.triggerDash(); true }
                    Key.F -> { engine.triggerParry(); true }
                    Key.E -> { engine.triggerInteract(); true }
                    Key.Q -> { engine.usePotion(); true }
                    Key.T -> { engine.placeTorch(); true }
                    Key.U -> { engine.triggerFuryUltimate(); true }
                    Key.H -> { engine.useHearthstone(); true }
                    Key.R -> { engine.toggleMount(); true }
                    Key.C -> { engine.openModal(ModalType.CHARACTER); true }
                    Key.I -> { engine.openModal(ModalType.INVENTORY); true }
                    Key.K -> { engine.openModal(ModalType.SKILLS); true }
                    Key.J -> { engine.openModal(ModalType.QUESTS); true }
                    Key.M -> { engine.openModal(ModalType.REGIONS); true }
                    Key.B -> { engine.openModal(ModalType.BESTIARY); true }
                    Key.L -> { engine.openModal(ModalType.LORE); true }
                    else -> false
                }
            },
    ) {
        val isLandscape = maxWidth > maxHeight
        var seenOrientation by remember { mutableStateOf(isLandscape) }
        LaunchedEffect(isLandscape) {
            if (isLandscape != seenOrientation) {
                seenOrientation = isLandscape
                if (!hud.showCreator) engine.saveGame()
            }
        }

        // Dynamic DPI-aware safe bounds so world labels NEVER overlap HUD bars in Portrait or Landscape!
        val safeTopPx = with(density) {
            when {
                isLandscape && hud.bossName != null -> 112.dp.toPx()
                isLandscape -> 94.dp.toPx()
                hud.bossName != null -> 252.dp.toPx()
                else -> 212.dp.toPx()
            }
        }
        val safeBottomPx = with(density) {
            if (isLandscape) 108.dp.toPx() else 192.dp.toPx()
        }
        val safeLeftPx = with(density) {
            if (isLandscape) 24.dp.toPx() else 14.dp.toPx()
        }
        val safeRightPx = with(density) {
            if (isLandscape) 24.dp.toPx() else 14.dp.toPx()
        }

        // True 60fps World Canvas (reads decoupled renderTick directly!)
        Canvas(modifier = Modifier.fillMaxSize().testTag("game_canvas")) {
            @Suppress("UNUSED_EXPRESSION")
            engine.renderTick.longValue
            val zoom = if (isLandscape) {
                (size.minDimension / 298f).coerceIn(1.06f, 1.62f)
            } else {
                (size.minDimension / 340f).coerceIn(1.12f, 1.78f)
            }
            renderWorld(
                map = engine.currentMap,
                camX = engine.camX,
                camY = engine.camY,
                zoom = zoom,
                shakeX = engine.shakeX,
                shakeY = engine.shakeY,
                timeSec = engine.timeSec,
                timeOfDay = hud.timeOfDay,
                weather = hud.weather,
                lightningAlpha = engine.lightningAlpha,
                playerX = engine.playerX,
                playerY = engine.playerY,
                facingX = engine.facingX,
                facingY = engine.facingY,
                walkPhase = engine.walkPhase,
                attackSwing = engine.attackSwing,
                shieldActive = hud.shieldActive,
                playerHitFlash = engine.playerHitFlash,
                appearance = hud.appearance,
                heroClass = hud.heroClass,
                mount = hud.activeMount,
                equippedDefs = engine.equippedDefMap(),
                selectedTargetId = engine.selectedTargetId,
                enemies = engine.enemies,
                projectiles = engine.projectiles,
                slashes = engine.slashes,
                particles = engine.particles,
                floatingTexts = engine.floatingTexts,
                pickups = engine.pickups,
                crops = engine.crops,
                chests = engine.chests,
                nodes = engine.nodes,
                critters = engine.critters,
                torches = engine.placedTorches,
                relicClaimed = engine.currentMap.id in hud.relicsFound,
                textMeasurer = textMeasurer,
                acidPuddles = engine.acidPuddles,
                brokenAmphoras = engine.brokenAmphoras,
                npcMarkerFn = engine::npcMarkerType,
                objectivePos = engine.activeObjectiveWorldPos(),
                groundCracks = engine.groundCracks,
                safeTopPx = safeTopPx,
                safeBottomPx = safeBottomPx,
                safeLeftPx = safeLeftPx,
                safeRightPx = safeRightPx,
                puzzles = engine.puzzles,
                crackedWalls = engine.crackedWalls,
                parryActive = engine.isParryActive,
                colorblindMode = hud.colorblindMode,
                language = hud.language,
                gadgets = engine.deployedGadgets,
                sanctuaryLevel = hud.sanctuaryLevel,
                sanctuaryAnvilLevel = hud.sanctuaryAnvilLevel,
                trophiesUnlocked = hud.trophiesUnlocked,
                patronGod = hud.appearance.deity,
            )
        }

        if (!hud.showCreator) {
            if (hud.slowMoActive) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(4.dp, GoldBright.copy(alpha = 0.55f)),
                )
            }

            if (isLandscape) {
                LandscapeTopHud(hud, engine)
            } else {
                PortraitTopHud(hud, engine)
            }

            if (hud.activeModal == ModalType.NONE && hud.dialogue == null && hud.fishing == null) {
                TouchControlsOverlay(
                    hud = hud,
                    isLandscape = isLandscape,
                    onJoystickChange = { x, y -> engine.setJoystick(x, y) },
                    onAttack = { engine.setInputModeTouch(true); engine.triggerAttack() },
                    onSkill = { engine.setInputModeTouch(true); engine.triggerSkill(it) },
                    onDash = { engine.setInputModeTouch(true); engine.triggerDash() },
                    onParry = { engine.setInputModeTouch(true); engine.triggerParry() },
                    onInteract = { engine.setInputModeTouch(true); engine.triggerInteract() },
                    onTargetCycle = { engine.setInputModeTouch(true); engine.cycleTarget() },
                    onPotion = { engine.setInputModeTouch(true); engine.usePotion() },
                    onTorch = { engine.setInputModeTouch(true); engine.placeTorch() },
                    onBrazier = { engine.setInputModeTouch(true); engine.placeHealingBrazier() },
                    onTrap = { engine.setInputModeTouch(true); engine.placeSpikeTrap() },
                    onFury = { engine.setInputModeTouch(true); engine.triggerFuryUltimate() },
                    onMount = { engine.setInputModeTouch(true); engine.toggleMount() },
                    onHearthstone = { engine.setInputModeTouch(true); engine.useHearthstone() },
                )
            }

            hud.fishing?.let { fish ->
                if (fish.active) {
                    FishingMinigameOverlay(
                        fish = fish,
                        lang = hud.language,
                        isLandscape = isLandscape,
                        onPull = engine::pullFishing,
                        onCancel = engine::cancelFishing,
                    )
                }
            }

            hud.dialogue?.let { dlg ->
                DialogueBoxOverlay(
                    lang = hud.language,
                    isLandscape = isLandscape,
                    npcId = dlg.npcId,
                    tunicHex = dlg.tunicHex,
                    hairHex = dlg.hairHex,
                    speaker = dlg.speaker,
                    role = dlg.role,
                    text = dlg.text,
                    choices = dlg.choices,
                    canHeal = dlg.canHeal,
                    canBindHearth = dlg.canBindHearth,
                    canBuyPotion = dlg.canBuyPotion,
                    canAdvanceQuest = dlg.canAdvanceQuest,
                    canEnterArena = dlg.canEnterArena,
                    onSelectChoice = engine::selectDialogueChoice,
                    onHeal = engine::dialogueHeal,
                    onBindHearth = engine::dialogueBindHearth,
                    onBuyPotion = engine::dialogueBuyPotion,
                    onAdvanceQuest = engine::dialogueAdvanceQuest,
                    onArenaWave = engine::dialogueStartArenaWave,
                    onClose = engine::closeDialogue,
                )
            }

            hud.cinematicBanner?.let { banner ->
                CinematicBannerOverlay(
                    banner = banner,
                    isLandscape = isLandscape,
                    hasBossBar = hud.bossName != null,
                )
            }

            // Toasts
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = if (isLandscape) 94.dp else 198.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                hud.toasts.forEach { t ->
                    Box(modifier = Modifier.clip(RoundedCornerShape(99.dp)).background(Color(0xEE0F151F)).border(1.dp, GoldPrimary, RoundedCornerShape(99.dp)).padding(horizontal = 13.dp, vertical = 4.dp)) {
                        Text(t.text, color = GoldBright, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            ModalsOverlay(hud, engine, isLandscape = isLandscape)
        }

        AnimatedVisibility(visible = hud.showCreator, enter = fadeIn(), exit = fadeOut()) {
            CreatorOverlay(
                hasSave = hud.hasSave,
                savedName = hud.heroName,
                savedLevel = hud.level,
                language = hud.language,
                onChangeLanguage = engine::setLanguage,
                onStartNew = engine::startNewHero,
                onContinue = engine::continueSavedGame,
            )
        }

        hud.transition?.let { tr ->
            Box(modifier = Modifier.fillMaxSize().alpha(tr.alpha).background(Color(0xFF0A0E16)), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(tr.title, fontFamily = CinzelFontFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = GoldBright)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(tr.subtitle, color = TextMuted, fontSize = 13.sp)
                }
            }
        }
    }
}

/**
 * Priority Console-Handheld Landscape HUD:
 * Single compact top row — Hero frame (left), thin 6-pill menu + quest + ultra-compact Boss bar (center), circular Minimap (right).
 */
@Composable
private fun LandscapeTopHud(hud: HudState, engine: GameEngine) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .displayCutoutPadding()
            .statusBarsPadding()
            .padding(horizontal = 10.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        HeroCompactCard(hud, engine, widthMax = 224.dp, avatarSize = 40.dp)

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TopNavMenuRow(hud, engine, compact = true)

            val dots = RegionId.entries.filter { it != RegionId.ARENA }.joinToString("") { if (it in hud.relicsFound) "◆" else "◇" }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "◆ ${GameI18n.regionTitle(hud.language, hud.currentRegion)} · ${GameI18n.timeOfDayLabel(hud.language, hud.timeOfDay)} ${hud.weather.icon}",
                    color = GoldBright, fontSize = (8.4f * hud.textScale.factor).sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clip(RoundedCornerShape(5.dp)).background(Color(0xD20D121B)).padding(horizontal = 6.dp, vertical = 2.dp),
                )
                Text(
                    text = "📜 ${hud.questText}",
                    color = TextCream, fontSize = (8.4f * hud.textScale.factor).sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color(0xD00D121B))
                        .border(0.7.dp, GoldBorderDim, RoundedCornerShape(5.dp))
                        .clickable { engine.openModal(ModalType.QUESTS) }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .testTag("quest_tracker_pill"),
                )
                Text(
                    text = "🪙${hud.drachmas} 🟡${hud.obols} $dots",
                    color = GoldBright, fontSize = 8.2.sp, fontFamily = JetBrainsMonoFontFamily,
                    maxLines = 1,
                    modifier = Modifier.clip(RoundedCornerShape(5.dp)).background(Color(0xC80D121B)).padding(horizontal = 5.dp, vertical = 2.dp),
                )
            }

            // Ultra-compact top-center Boss or Target bar freeing the entire combat field
            SlimBossOrTargetBar(hud, maxWidthDp = 310.dp)
        }

        // Compact circular minimap top-right
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .clickable { engine.openModal(ModalType.REGIONS) }
                .testTag("minimap_button"),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                @Suppress("UNUSED_EXPRESSION")
                engine.renderTick.longValue
                renderCircularMinimap(
                    map = engine.currentMap,
                    playerX = engine.playerX,
                    playerY = engine.playerY,
                    facingX = engine.facingX,
                    facingY = engine.facingY,
                    enemies = engine.enemies,
                    explored = engine.exploredForCurrent(),
                    relicClaimed = engine.currentMap.id in hud.relicsFound,
                    eventPos = engine.activeEventPos,
                )
            }
        }
    }
}

/**
 * Clean Stacked Portrait HUD with a slim Boss Bar so the center arena stays clear.
 */
@Composable
private fun PortraitTopHud(hud: HudState, engine: GameEngine) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .displayCutoutPadding()
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            HeroCompactCard(hud, engine, widthMax = 268.dp, avatarSize = 46.dp, modifier = Modifier.weight(1f, fill = false))
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .clip(CircleShape)
                    .clickable { engine.openModal(ModalType.REGIONS) }
                    .testTag("minimap_button"),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    @Suppress("UNUSED_EXPRESSION")
                    engine.renderTick.longValue
                    renderCircularMinimap(
                        map = engine.currentMap,
                        playerX = engine.playerX,
                        playerY = engine.playerY,
                        facingX = engine.facingX,
                        facingY = engine.facingY,
                        enemies = engine.enemies,
                        explored = engine.exploredForCurrent(),
                        relicClaimed = engine.currentMap.id in hud.relicsFound,
                        eventPos = engine.activeEventPos,
                    )
                }
            }
        }

        TopNavMenuRow(hud, engine, compact = false)

        Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.fillMaxWidth()) {
            val dots = RegionId.entries.filter { it != RegionId.ARENA }.joinToString("") { if (it in hud.relicsFound) "◆" else "◇" }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "◆ ${GameI18n.regionTitle(hud.language, hud.currentRegion)} · ${GameI18n.timeOfDayLabel(hud.language, hud.timeOfDay)} ${hud.weather.icon}",
                    color = GoldBright, fontSize = (8.8f * hud.textScale.factor).sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xD80D121B))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "🪙${hud.drachmas} 🟡${hud.obols} 🏅${hud.emblems} $dots",
                    color = GoldBright, fontSize = 8.4.sp, fontFamily = JetBrainsMonoFontFamily,
                    maxLines = 1,
                    modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xC80D121B)).padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
            Text(
                text = "📜 ${hud.questText}",
                color = TextCream, fontSize = 8.8.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xD40D121B))
                    .border(0.8.dp, GoldBorderDim, RoundedCornerShape(6.dp))
                    .clickable { engine.openModal(ModalType.QUESTS) }
                    .padding(horizontal = 7.dp, vertical = 3.dp)
                    .testTag("quest_tracker_pill"),
            )
            if (hud.playerStatuses.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    hud.playerStatuses.forEach { s ->
                        Text(s.icon, fontSize = 11.sp, modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xCC121A26)).border(1.dp, Color(s.colorHex), RoundedCornerShape(4.dp)).padding(horizontal = 3.dp, vertical = 1.dp))
                    }
                }
            }
        }

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            SlimBossOrTargetBar(hud, maxWidthDp = 290.dp)
        }
    }
}

@Composable
private fun HeroCompactCard(
    hud: HudState,
    engine: GameEngine,
    widthMax: Dp,
    avatarSize: Dp,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .widthIn(max = widthMax)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xE00E141E))
            .border(1.5.dp, GoldBorder, RoundedCornerShape(10.dp))
            .clickable { engine.openModal(ModalType.CHARACTER) }
            .padding(5.dp)
            .testTag("hero_hud_card"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(avatarSize)
                .clip(RoundedCornerShape(7.dp))
                .background(Brush.radialGradient(listOf(Color(0xFF334962), Color(0xFF141A24))))
                .border(1.5.dp, GoldPrimary, RoundedCornerShape(7.dp)),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Hero unmounted spans ~34 units (-24 crest to +10 feet); center at +7*sc for ~76% vertical fill
                val sc = size.minDimension * 0.0225f
                renderHeroSprite(
                    center = Offset(size.width / 2f, size.height * 0.50f + 7.0f * sc),
                    scale = sc,
                    appearance = hud.appearance,
                    heroClass = hud.heroClass,
                    facingX = 0.2f, facingY = 0.7f,
                    walkPhase = 0f, attackSwing = 0f, shieldActive = hud.shieldActive,
                    equippedDefs = engine.equippedDefMap(),
                )
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.5.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(hud.heroName, color = GoldBright, fontSize = 10.8.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Text(GameI18n.t(hud.language, "lv_short", hud.level), color = GoldBright, fontSize = 9.sp, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold)
            }
            HudBar(hud.hp, hud.maxHp, HpRedDark, HpRed, "${hud.hp}/${hud.maxHp}", 13.5.dp)
            HudBar(hud.mp, hud.maxMp, MpBlueDark, MpBlue, "${hud.mp}/${hud.maxMp}", 12.dp)
            HudBar(hud.fury.toInt(), hud.maxFury.toInt().coerceAtLeast(1), Color(0xFF9C6615), Color(0xFFFFE169), "", 5.dp)
            HudBar(hud.xp, hud.xpToNext, XpGreenDark, XpGreen, "", 4.5.dp)
            if (hud.mealBuffSec > 0f) {
                Text(
                    GameI18n.t(hud.language, "meal_buff_lbl", hud.mealBuffSec.toInt()),
                    color = Color(0xFFFFE29A),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = JetBrainsMonoFontFamily,
                )
            }
        }
    }
}

@Composable
private fun TopNavMenuRow(hud: HudState, engine: GameEngine, compact: Boolean) {
    var moreMenuOpen by remember { mutableStateOf(false) }
    val l = hud.language
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompactHudPixelPill(PixelIconId.UI_CHAR, GameI18n.t(l, "nav_char"), hud.statPoints, "open_char_btn", Modifier.weight(1f), compact) { engine.openModal(ModalType.CHARACTER) }
        CompactHudPixelPill(PixelIconId.UI_BAG, GameI18n.t(l, "nav_inv"), 0, "open_inv_btn", Modifier.weight(1f), compact) { engine.openModal(ModalType.INVENTORY) }
        CompactHudPixelPill(PixelIconId.UI_SKILLS, GameI18n.t(l, "nav_skills"), hud.skillPoints, "open_skills_btn", Modifier.weight(1f), compact) { engine.openModal(ModalType.SKILLS) }
        CompactHudPixelPill(PixelIconId.UI_CRAFT, GameI18n.t(l, "nav_craft"), 0, "open_craft_btn", Modifier.weight(1f), compact) { engine.openModal(ModalType.CRAFTING) }
        CompactHudPixelPill(PixelIconId.UI_MAP, GameI18n.t(l, "nav_map"), 0, "open_regions_btn", Modifier.weight(1f), compact) { engine.openModal(ModalType.REGIONS) }
        Box(modifier = Modifier.weight(0.85f)) {
            CompactHudPill("⋯", GameI18n.t(l, "nav_more"), 0, "open_more_btn", Modifier.fillMaxWidth(), compact) { moreMenuOpen = true }
            DropdownMenu(
                expanded = moreMenuOpen,
                onDismissRequest = { moreMenuOpen = false },
                modifier = Modifier.background(PanelBg).border(1.5.dp, GoldBorder, RoundedCornerShape(8.dp)),
            ) {
                DropdownMenuItem(
                    text = { Text(GameI18n.t(l, "menu_quests", hud.availableQuestsCount), color = GoldBright, fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                    onClick = { moreMenuOpen = false; engine.openModal(ModalType.QUESTS) },
                )
                DropdownMenuItem(
                    text = { Text(GameI18n.t(l, "menu_bestiary"), color = TextCream, fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                    onClick = { moreMenuOpen = false; engine.openModal(ModalType.BESTIARY) },
                )
                DropdownMenuItem(
                    text = { Text(GameI18n.t(l, "menu_lore"), color = TextCream, fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                    onClick = { moreMenuOpen = false; engine.openModal(ModalType.LORE) },
                )
                DropdownMenuItem(
                    text = { Text(GameI18n.t(l, "menu_ach"), color = TextCream, fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                    onClick = { moreMenuOpen = false; engine.openModal(ModalType.ACHIEVEMENTS) },
                )
                DropdownMenuItem(
                    leadingIcon = { PixelIcon(PixelIconId.UI_TEMPLE, sizeDp = 18.dp) },
                    text = { Text(GameI18n.t(l, "menu_sanctuary"), color = GoldBright, fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                    onClick = { moreMenuOpen = false; engine.openModal(ModalType.SANCTUARY) },
                )
                DropdownMenuItem(
                    text = { Text(GameI18n.t(l, "menu_favor"), color = Color(0xFFFFE699), fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                    onClick = { moreMenuOpen = false; engine.openModal(ModalType.DIVINE_FAVOR) },
                )
                DropdownMenuItem(
                    text = { Text(GameI18n.t(l, "menu_tartarus"), color = Color(0xFFC27EFF), fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                    onClick = { moreMenuOpen = false; engine.startTartarusDescent() },
                )
                DropdownMenuItem(
                    text = { Text(GameI18n.t(l, "menu_settings"), color = GoldBright, fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                    onClick = { moreMenuOpen = false; engine.openModal(ModalType.SETTINGS) },
                )
            }
        }
    }
}

@Composable
private fun SlimBossOrTargetBar(hud: HudState, maxWidthDp: Dp) {
    val l = hud.language
    hud.bossName?.let { bName ->
        Column(
            modifier = Modifier
                .widthIn(max = maxWidthDp)
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xE8180D12))
                .border(1.6.dp, if (hud.bossStaggered) Color(0xFFFFE699) else if (hud.bossPhase == 2) Color(0xFFFF7A1A) else GoldPrimary, RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp)
                .testTag("cinematic_boss_bar"),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(bName, fontFamily = CinzelFontFamily, color = GoldBright, fontSize = 9.8.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Text(
                    text = when {
                        hud.bossStaggered -> GameI18n.t(l, "staggered_badge")
                        hud.bossPhase == 2 -> GameI18n.t(l, "phase_2")
                        else -> GameI18n.t(l, "phase_1")
                    },
                    color = if (hud.bossStaggered) Color(0xFFFFE699) else if (hud.bossPhase == 2) Color(0xFFFF9A52) else GoldPrimary,
                    fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, fontFamily = JetBrainsMonoFontFamily,
                )
            }
            HudBar(hud.bossHp, hud.bossMaxHp, Color(0xFF8C1C1C), Color(0xFFE05252), "${hud.bossHp}/${hud.bossMaxHp}", 8.dp)
            Spacer(modifier = Modifier.height(1.dp))
            HudBar(hud.bossStagger.toInt(), hud.bossMaxStagger.toInt().coerceAtLeast(1), Color(0xFFB88424), Color(0xFFFFE699), "", 4.dp)
            if (hud.bossCastLabel.isNotEmpty() && hud.bossCastProgress > 0f) {
                Spacer(modifier = Modifier.height(1.5.dp))
                HudBar((hud.bossCastProgress * 100).toInt(), 100, Color(0xFF426CB5), Color(0xFF8CC5FF), hud.bossCastLabel, 6.dp)
            }
        }
    } ?: hud.target?.let { tg ->
        Column(
            modifier = Modifier
                .widthIn(max = maxWidthDp)
                .fillMaxWidth(0.76f)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xE6181018))
                .border(1.5.dp, if (tg.staggered || tg.interruptible) Color(0xFFFFD863) else Color(0xFFD94646), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${tg.name} (${GameI18n.t(l, "lv_short", tg.level)})", color = GoldBright, fontSize = 9.2.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Text(if (tg.staggered) GameI18n.t(l, "staggered_badge") else "${tg.hp}/${tg.maxHp}", color = if (tg.staggered) Color(0xFFFFE699) else GoldBright, fontSize = 8.4.sp, fontFamily = JetBrainsMonoFontFamily)
            }
            HudBar(tg.hp, tg.maxHp, HpRedDark, HpRed, "", 6.dp)
            if (tg.stagger > 0f || tg.staggered) {
                Spacer(modifier = Modifier.height(1.dp))
                HudBar(tg.stagger.toInt(), tg.maxStagger.toInt().coerceAtLeast(1), Color(0xFFB88424), Color(0xFFFFE699), "", 3.5.dp)
            }
            if (tg.castLabel.isNotEmpty() && tg.castProgress > 0f) {
                Spacer(modifier = Modifier.height(1.5.dp))
                HudBar((tg.castProgress * 100).toInt(), 100, Color(0xFFB88424), if (tg.interruptible) Color(0xFFFFE699) else Color(0xFF5DA9FF), "", 4.5.dp)
            }
        }
    }
}

@Composable
private fun HudBar(value: Int, max: Int, colorStart: Color, colorEnd: Color, label: String, heightDp: Dp) {
    val ratio = (value.toFloat() / max.coerceAtLeast(1)).coerceIn(0f, 1f)
    Box(
        modifier = Modifier.fillMaxWidth().height(heightDp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF0C1016)).border(0.8.dp, Color(0xFF6B5836), RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Box(modifier = Modifier.align(Alignment.CenterStart).fillMaxWidth(ratio).fillMaxHeight().background(Brush.horizontalGradient(listOf(colorStart, colorEnd))))
        if (label.isNotEmpty() && heightDp >= 10.dp) {
            Text(
                text = label,
                color = Color.White,
                maxLines = 1,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontSize = 8.4.sp,
                    lineHeight = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = JetBrainsMonoFontFamily,
                    shadow = Shadow(color = Color.Black.copy(alpha = 0.88f), offset = Offset(1f, 1f), blurRadius = 2f),
                ),
            )
        }
    }
}

@Composable
private fun CompactHudPixelPill(
    icon: PixelIconId,
    label: String,
    badge: Int,
    testTag: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(if (compact) 36.dp else 40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xEB101620))
            .border(1.2.dp, Color(0xFFBA9240), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 3.dp, vertical = 1.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        if (compact) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                PixelIcon(icon, sizeDp = 14.dp)
                Text(label, color = TextCream, fontSize = 8.4.sp, lineHeight = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                PixelIcon(icon, sizeDp = 15.dp)
                if (label.isNotEmpty()) {
                    Text(label, color = TextCream, fontSize = 8.2.sp, lineHeight = 8.8.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        if (badge > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(1.5.dp)
                    .size(13.dp)
                    .clip(CircleShape)
                    .background(HpRed),
                contentAlignment = Alignment.Center,
            ) {
                Text(badge.toString(), color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun CompactHudPill(
    icon: String,
    label: String,
    badge: Int,
    testTag: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(if (compact) 36.dp else 40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xEB101620))
            .border(1.2.dp, Color(0xFFBA9240), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 1.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        if (compact) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(icon, fontSize = 11.sp, lineHeight = 12.sp)
                Text(label, color = TextCream, fontSize = 8.4.sp, lineHeight = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text(icon, fontSize = 11.5.sp, lineHeight = 12.5.sp)
                if (label.isNotEmpty()) {
                    Text(label, color = TextCream, fontSize = 8.2.sp, lineHeight = 8.8.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        if (badge > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(1.5.dp)
                    .size(13.dp)
                    .clip(CircleShape)
                    .background(HpRed),
                contentAlignment = Alignment.Center,
            ) {
                Text(badge.toString(), color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun DialogueBoxOverlay(
    lang: com.example.game.GameLanguage,
    isLandscape: Boolean,
    npcId: String,
    tunicHex: Long,
    hairHex: Long,
    speaker: String,
    role: String,
    text: String,
    choices: List<DialogueChoice>,
    canHeal: Boolean,
    canBindHearth: Boolean,
    canBuyPotion: Boolean,
    canAdvanceQuest: Boolean,
    canEnterArena: Boolean,
    onSelectChoice: (String) -> Unit,
    onHeal: () -> Unit,
    onBindHearth: () -> Unit,
    onBuyPotion: () -> Unit,
    onAdvanceQuest: () -> Unit,
    onArenaWave: () -> Unit,
    onClose: () -> Unit,
) {
    var shownChars by remember(text) { mutableStateOf(0) }
    val isTyping = shownChars < text.length
    LaunchedEffect(text) {
        shownChars = 0
        while (shownChars < text.length) {
            shownChars = (shownChars + 2).coerceAtMost(text.length)
            delay(18L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .displayCutoutPadding()
            .navigationBarsPadding()
            .padding(bottom = if (isLandscape) 12.dp else 132.dp, start = 12.dp, end = 12.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = if (isLandscape) 660.dp else 560.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(PanelBg)
                .border(2.dp, GoldBorder, RoundedCornerShape(12.dp))
                .clickable(enabled = isTyping) { shownChars = text.length }
                .padding(12.dp)
                .testTag("dialogue_box"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brush.radialGradient(listOf(Color(0xFF334962), Color(0xFF141A24))))
                        .border(1.8.dp, GoldPrimary, RoundedCornerShape(8.dp)),
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawNpcPortrait(
                            npcId = npcId,
                            tunicHex = tunicHex,
                            hairHex = hairHex,
                            talking = isTyping && ((shownChars / 4) % 2 == 0),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("$speaker · $role", fontFamily = CinzelFontFamily, color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        if (isTyping) {
                            Text(GameI18n.t(lang, "dlg_skip_hint"), color = TextMuted, fontSize = 8.5.sp)
                        }
                    }
                    Text(text.take(shownChars), color = TextCream, fontSize = 12.sp, lineHeight = 16.5.sp)
                }
            }

            if (choices.isNotEmpty() && !isTyping) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    choices.forEach { ch ->
                        OutlinedButton(
                            onClick = { onSelectChoice(ch.id) },
                            modifier = Modifier.height(48.dp).testTag("dlg_choice_${ch.id}"),
                        ) {
                            Text(ch.label, color = GoldBright, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (canAdvanceQuest) {
                    Button(onClick = onAdvanceQuest, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = BgDeep), modifier = Modifier.height(48.dp)) {
                        Text(GameI18n.t(lang, "dlg_accept_quest"), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
                if (canEnterArena) {
                    Button(onClick = onArenaWave, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB83B32), contentColor = TextCream), modifier = Modifier.height(48.dp)) {
                        Text(GameI18n.t(lang, "dlg_arena_wave"), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
                if (canHeal) {
                    Button(onClick = onHeal, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E6F4E), contentColor = TextCream), modifier = Modifier.height(48.dp)) {
                        Text(GameI18n.t(lang, "dlg_heal"), fontSize = 11.sp)
                    }
                }
                if (canBindHearth) {
                    OutlinedButton(onClick = onBindHearth, modifier = Modifier.height(48.dp)) { Text(GameI18n.t(lang, "dlg_hearth"), color = Color(0xFF7FD4FF), fontSize = 11.sp) }
                }
                if (canBuyPotion) {
                    OutlinedButton(onClick = onBuyPotion, modifier = Modifier.height(48.dp)) { Text(GameI18n.t(lang, "dlg_potion"), color = GoldBright, fontSize = 11.sp) }
                }
                OutlinedButton(onClick = onClose, modifier = Modifier.height(48.dp)) { Text(GameI18n.t(lang, "dlg_close"), color = TextCream, fontSize = 11.sp) }
            }
        }
    }
}

@Composable
private fun CinematicBannerOverlay(banner: CinematicBanner, isLandscape: Boolean, hasBossBar: Boolean) {
    // Strictly positioned BELOW SlimBossOrTargetBar so boss arrival banner NEVER overlaps PHASE I / HP bar
    val topPad = if (isLandscape) {
        if (hasBossBar) 142.dp else 96.dp
    } else {
        if (hasBossBar) 268.dp else 208.dp
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(top = topPad, start = 16.dp, end = 16.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .alpha(banner.alpha.coerceIn(0f, 1f))
                .widthIn(max = 390.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.horizontalGradient(
                        if (banner.isBoss) listOf(Color(0xD82A0C10), Color(0xEC471216), Color(0xD82A0C10))
                        else listOf(Color(0xC8101824), Color(0xE01A2638), Color(0xC8101824)),
                    ),
                )
                .border(1.6.dp, if (banner.isBoss) Color(0xFFFF7043) else GoldPrimary, RoundedCornerShape(10.dp))
                .padding(horizontal = 20.dp, vertical = 7.dp)
                .testTag("cinematic_banner"),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                banner.title,
                fontFamily = CinzelFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (banner.isBoss) 16.sp else 15.sp,
                color = if (banner.isBoss) Color(0xFFFFD08A) else GoldBright,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                banner.subtitle,
                fontSize = 10.sp,
                color = TextCream.copy(alpha = 0.90f),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun FishingMinigameOverlay(
    fish: FishingMinigameState,
    lang: com.example.game.GameLanguage,
    isLandscape: Boolean,
    onPull: () -> Unit,
    onCancel: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(bottom = if (isLandscape) 24.dp else 140.dp, start = 16.dp, end = 16.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(PanelBg)
                .border(2.dp, if (fish.isMythic) Color(0xFFFFD54F) else Color(0xFF5DA9FF), RoundedCornerShape(12.dp))
                .padding(14.dp)
                .testTag("fishing_minigame"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (fish.isMythic) GameI18n.t(lang, "fish_mythic") else GameI18n.t(lang, "fish_title"),
                    fontFamily = CinzelFontFamily,
                    color = GoldBright,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                )
                Text("${fish.timeLeft.toInt()}s", color = TextCream, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
            }
            Text(GameI18n.t(lang, "fish_hint"), color = TextMuted, fontSize = 10.sp)

            // Moving hook bar over golden sweet zone
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF0E1D2E))
                    .border(1.5.dp, GoldBorderDim, RoundedCornerShape(6.dp)),
            ) {
                val trackW = maxWidth
                val zoneStart = (fish.zoneCenter - fish.zoneWidth / 2f).coerceIn(0f, 1f - fish.zoneWidth)
                Box(
                    modifier = Modifier
                        .padding(start = trackW * zoneStart)
                        .width(trackW * fish.zoneWidth)
                        .fillMaxHeight()
                        .background(Color(0xD8F5C962)),
                )
                Box(
                    modifier = Modifier
                        .padding(start = (trackW * fish.cursor.coerceIn(0f, 0.96f)))
                        .width(6.dp)
                        .fillMaxHeight()
                        .background(Color.White),
                )
            }

            HudBar((fish.progress * 100).toInt(), 100, Color(0xFF2878A8), Color(0xFF56E0C1), "${(fish.progress * 100).toInt()}%", 11.dp)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f).height(48.dp).testTag("fishing_cancel_button")) {
                    Text(GameI18n.t(lang, "fish_cancel"), color = TextCream, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onPull,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = BgDeep),
                    modifier = Modifier.weight(1.6f).height(48.dp).testTag("fishing_pull_button"),
                ) {
                    Text(GameI18n.t(lang, "fish_pull"), fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

