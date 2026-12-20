package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.BossTrophy
import com.example.game.EnemyKind
import com.example.game.EnemySpriteRenderer
import com.example.game.EquipSlot
import com.example.game.FactionId
import com.example.game.FrameRateCap
import com.example.game.GameCatalog
import com.example.game.GameEngine
import com.example.game.GameI18n
import com.example.game.GameLanguage
import com.example.game.HudState
import com.example.game.ItemDef
import com.example.game.ModalType
import com.example.game.MountType
import com.example.game.OrientationMode
import com.example.game.PixelIcon
import com.example.game.PixelIconId
import com.example.game.PixelIconRenderer
import com.example.game.ProfessionType
import com.example.game.QuestCatalog
import com.example.game.QuestKind
import com.example.game.RegionId
import com.example.game.TextScaleMode
import com.example.game.ToolUnlock
import com.example.ui.theme.BgDeep
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBorderDim
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HpRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PanelBg
import com.example.ui.theme.PanelCard
import com.example.ui.theme.PanelInset
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextCream
import com.example.ui.theme.TextMuted

@Composable
fun ModalsOverlay(hud: HudState, engine: GameEngine, isLandscape: Boolean = false) {
    if (hud.activeModal == ModalType.NONE) return
    BackHandler(onBack = engine::closeModal)

    val l = hud.language
    val (headerIcon, title) = when (hud.activeModal) {
        ModalType.CHARACTER -> PixelIconId.UI_CHAR to GameI18n.t(l, "modal_char")
        ModalType.INVENTORY -> PixelIconId.UI_BAG to GameI18n.t(l, "modal_inv")
        ModalType.SKILLS -> PixelIconId.UI_SKILLS to GameI18n.t(l, "modal_skills")
        ModalType.CRAFTING -> PixelIconId.UI_CRAFT to GameI18n.t(l, "modal_craft")
        ModalType.QUESTS -> PixelIconId.UI_MAP to GameI18n.t(l, "modal_quests")
        ModalType.REGIONS -> PixelIconId.UI_MAP to GameI18n.t(l, "modal_regions")
        ModalType.BESTIARY -> PixelIconId.UI_TARGET to GameI18n.t(l, "modal_bestiary")
        ModalType.LORE -> PixelIconId.UI_TEMPLE to GameI18n.t(l, "modal_lore")
        ModalType.ACHIEVEMENTS -> PixelIconId.UI_EMBLEM to GameI18n.t(l, "modal_ach")
        ModalType.SETTINGS -> PixelIconId.UI_CRAFT to GameI18n.t(l, "modal_settings")
        ModalType.TARTARUS_BOONS -> PixelIconId.UI_FURY to GameI18n.t(l, "modal_boons")
        ModalType.DIVINE_FAVOR -> PixelIconId.UI_SHIELD to GameI18n.t(l, "modal_favor")
        ModalType.SANCTUARY -> PixelIconId.UI_TEMPLE to GameI18n.t(l, "modal_sanctuary")
        ModalType.NONE -> PixelIconId.UI_TEMPLE to ""
    }
    val modalScroll = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isLandscape) Color(0x8A070A10) else Color(0xC0070A10))
            .clickable(onClick = engine::closeModal)
            .safeDrawingPadding()
            .padding(if (isLandscape) 8.dp else 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = if (isLandscape) 780.dp else 680.dp)
                .fillMaxWidth(if (isLandscape) 0.90f else 1f)
                .heightIn(max = if (isLandscape) 396.dp else 688.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isLandscape) PanelBg.copy(alpha = 0.95f) else PanelBg)
                .border(2.dp, GoldBorder, RoundedCornerShape(12.dp))
                .clickable(enabled = false) {}
                .padding(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PixelIcon(headerIcon, sizeDp = 22.dp)
                    Text(title, fontFamily = CinzelFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = GoldBright)
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF2E2219))
                        .border(1.5.dp, GoldBorder, RoundedCornerShape(8.dp))
                        .clickable(onClick = engine::closeModal)
                        .testTag("close_modal_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("✕", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
            HorizontalDivider(color = GoldBorderDim, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))

            Box(modifier = Modifier.fillMaxWidth().weight(1f, fill = false)) {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(modalScroll),
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    when (hud.activeModal) {
                        ModalType.CHARACTER -> CharacterBody(hud, engine)
                        ModalType.INVENTORY -> InventoryBody(hud, engine, isLandscape)
                        ModalType.SKILLS -> SkillsBody(hud, engine)
                        ModalType.CRAFTING -> CraftingBody(hud, engine)
                        ModalType.QUESTS -> QuestsBody(hud, engine)
                        ModalType.REGIONS -> RegionsBody(hud, engine)
                        ModalType.BESTIARY -> BestiaryBody(hud)
                        ModalType.LORE -> LoreBody(hud)
                        ModalType.ACHIEVEMENTS -> AchievementsBody(hud)
                        ModalType.SETTINGS -> SettingsBody(hud, engine)
                        ModalType.TARTARUS_BOONS -> TartarusBoonsBody(hud, engine)
                        ModalType.DIVINE_FAVOR -> DivineFavorBody(hud, engine)
                        ModalType.SANCTUARY -> SanctuaryBody(hud, engine)
                        ModalType.NONE -> Unit
                    }
                }
                // Subtle bottom fade gradient indicating scrollable content below
                if (modalScroll.canScrollForward) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(26.dp)
                            .background(Brush.verticalGradient(listOf(Color.Transparent, PanelBg))),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Text(
                            "▾ ${GameI18n.t(l, "scroll_more_hint")}",
                            color = GoldBright.copy(alpha = 0.85f),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CharacterBody(hud: HudState, engine: GameEngine) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(PanelCard)
            .border(1.5.dp, GoldBorderDim, RoundedCornerShape(10.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(104.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.radialGradient(listOf(Color(0xFF334962), Color(0xFF111822))))
                .border(2.dp, GoldPrimary, RoundedCornerShape(10.dp)),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val mounted = hud.activeMount != MountType.NONE
                val sc = size.minDimension * (if (mounted) 0.0172f else 0.0225f)
                val cy = size.height * 0.50f + (if (mounted) 5.5f else 7.0f) * sc
                with(com.example.game.PixelArtRenderer) {
                    renderHeroSprite(
                        center = Offset(size.width / 2f, cy),
                        scale = sc,
                        appearance = hud.appearance,
                        heroClass = hud.heroClass,
                        facingX = 0.22f,
                        facingY = 0.65f,
                        walkPhase = 0f,
                        attackSwing = 0f,
                        shieldActive = hud.shieldActive,
                        mount = hud.activeMount,
                        equippedDefs = engine.equippedDefMap(),
                    )
                }
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            val l = hud.language
            Text("${hud.heroName} · ${GameI18n.t(l, "lv_short", hud.level)}", fontFamily = CinzelFontFamily, color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text("${GameI18n.heroClassName(l, hud.heroClass)} (${GameI18n.heroClassRole(l, hud.heroClass)}) · ${hud.appearance.deity.icon} ${GameI18n.deityName(l, hud.appearance.deity)}", color = GoldPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(GameI18n.t(l, "avg_ilvl", hud.avgItemLevel, hud.atk, hud.def), color = TextCream, fontSize = 11.sp, fontFamily = JetBrainsMonoFontFamily)
            Text(GameI18n.t(l, "stats_line", hud.critPct, hud.speed, hud.maxHp, hud.maxMp), color = TextMuted, fontSize = 10.5.sp)
            if (hud.activeSetBonuses.isNotEmpty()) {
                hud.activeSetBonuses.forEach { Text("✦ Set: $it", color = SuccessGreen, fontSize = 10.5.sp, fontWeight = FontWeight.Bold) }
            }
        }
    }

    val l = hud.language
    // Stat Allocation — clean 2x2 grid so attribute labels NEVER split mid-word in Portrait or Landscape
    if (hud.statPoints > 0) {
        Text(GameI18n.t(l, "assign_stats", hud.statPoints), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
        val statRows = listOf(
            listOf("STR" to "${GameI18n.t(l, "stat_str_short")} · ${GameI18n.t(l, "stat_str")}", "VIT" to "${GameI18n.t(l, "stat_vit_short")} · ${GameI18n.t(l, "stat_vit")}"),
            listOf("AGI" to "${GameI18n.t(l, "stat_agi_short")} · ${GameI18n.t(l, "stat_agi")}", "WIS" to "${GameI18n.t(l, "stat_wis_short")} · ${GameI18n.t(l, "stat_wis")}"),
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            statRows.forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    pair.forEach { (k, lbl) ->
                        Button(
                            onClick = { engine.spendStatPoint(k) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF283A52), contentColor = GoldBright),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("spend_stat_${k.lowercase()}"),
                        ) {
                            Text("+$lbl", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }

    // Metroidvania Tools & Shortcut Relics (pure pixel-art icons)
    Text(GameI18n.t(l, "tools_section"), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
    ToolUnlock.entries.forEach { tool ->
        val has = tool in hud.unlockedTools
        val nm = if (tool == ToolUnlock.HERMES_BOOTS) GameI18n.t(l, "tool_boots") else GameI18n.t(l, "tool_mace")
        val desc = if (tool == ToolUnlock.HERMES_BOOTS) GameI18n.t(l, "tool_boots_desc") else GameI18n.t(l, "tool_mace_desc")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (has) 1f else 0.6f)
                .clip(RoundedCornerShape(8.dp))
                .background(if (has) Color(0xFF1A2D24) else PanelCard)
                .border(1.dp, if (has) SuccessGreen else GoldBorderDim, RoundedCornerShape(8.dp))
                .padding(9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PixelIcon(if (tool == ToolUnlock.HERMES_BOOTS) PixelIconId.TOOL_BOOTS else PixelIconId.TOOL_MACE, sizeDp = 26.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(nm, color = GoldBright, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(desc, color = TextMuted, fontSize = 10.sp)
            }
            Text(if (has) GameI18n.t(l, "tool_unlocked") else GameI18n.t(l, "tool_locked"), color = if (has) SuccessGreen else TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }

    // Mounts (pure pixel-art icons)
    Text(GameI18n.t(l, "mounts_section", hud.obols), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
    MountType.entries.filter { it != MountType.NONE }.forEach { m ->
        val unlocked = m in hud.unlockedMounts
        val active = hud.activeMount == m
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(9.dp))
                .background(if (active) Color(0xFF1A2D24) else PanelCard)
                .border(1.5.dp, if (active) SuccessGreen else GoldBorderDim, RoundedCornerShape(9.dp))
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PixelIcon(PixelIconRenderer.iconForMount(m), sizeDp = 28.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(GameI18n.mountName(l, m), color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                Text(GameI18n.mountDesc(l, m), color = TextMuted, fontSize = 10.5.sp)
                if (!unlocked) Text(GameI18n.t(l, "cost_obols_relics", m.costObols, m.requiredRelics), color = GoldPrimary, fontSize = 10.sp)
            }
            Button(
                onClick = { engine.unlockMount(m) },
                colors = ButtonDefaults.buttonColors(containerColor = if (unlocked) Color(0xFF2E6F4E) else GoldPrimary, contentColor = if (unlocked) TextCream else BgDeep),
                modifier = Modifier.height(48.dp),
            ) { Text(if (active) GameI18n.t(l, "mount_mounted") else if (unlocked) GameI18n.t(l, "mount_ride") else GameI18n.t(l, "mount_get"), fontSize = 11.sp, fontWeight = FontWeight.Bold) }
        }
    }

    // Factions / Reputation
    Text(GameI18n.t(l, "factions_section"), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
    FactionId.entries.forEach { f ->
        val rep = hud.factionRep[f] ?: 0
        val tier = GameI18n.repTier(l, rep)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(PanelInset)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("${f.icon} ${GameI18n.factionName(l, f)}", color = TextCream, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("$tier ($rep/100)", color = GoldBright, fontSize = 11.5.sp, fontFamily = JetBrainsMonoFontFamily)
        }
    }
}

@Composable
private fun InventoryBody(hud: HudState, engine: GameEngine, isLandscape: Boolean) {
    val l = hud.language
    val atkLbl = GameI18n.t(l, "abbr_atk")
    val defLbl = GameI18n.t(l, "abbr_def")
    val critLbl = GameI18n.t(l, "abbr_crit")
    val eqDefs = remember(hud.equipped, hud.ownedItems) { engine.equippedDefMap() }

    val previewCard: @Composable (Modifier) -> Unit = { mod ->
        Column(
            modifier = mod
                .clip(RoundedCornerShape(10.dp))
                .background(PanelCard)
                .border(1.5.dp, GoldPrimary, RoundedCornerShape(10.dp))
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(if (isLandscape) 108.dp else 92.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(Brush.radialGradient(listOf(Color(0xFF334962), Color(0xFF121822))))
                    .border(1.8.dp, GoldBorder, RoundedCornerShape(9.dp)),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val sc = size.minDimension * 0.0225f
                    with(com.example.game.PixelArtRenderer) {
                        renderHeroSprite(
                            center = Offset(size.width / 2f, size.height * 0.50f + 7.0f * sc),
                            scale = sc,
                            appearance = hud.appearance,
                            heroClass = hud.heroClass,
                            facingX = 0.25f,
                            facingY = 0.65f,
                            walkPhase = 0f,
                            attackSwing = 0f,
                            shieldActive = hud.shieldActive,
                            equippedDefs = eqDefs,
                        )
                    }
                }
            }
            Text(GameI18n.t(l, "preview_live_lbl"), color = GoldBright, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text("iLvl ${hud.avgItemLevel} · $atkLbl ${hud.atk} · $defLbl ${hud.def}", color = TextCream, fontSize = 9.5.sp, fontFamily = JetBrainsMonoFontFamily)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                PixelIcon(PixelIconId.UI_COIN, 13.dp); Text("${hud.drachmas}", color = GoldBright, fontSize = 10.sp, fontFamily = JetBrainsMonoFontFamily)
                PixelIcon(PixelIconId.UI_OBOL, 13.dp); Text("${hud.obols}", color = GoldBright, fontSize = 10.sp, fontFamily = JetBrainsMonoFontFamily)
                PixelIcon(PixelIconId.UI_EMBLEM, 13.dp); Text("${hud.emblems}", color = GoldBright, fontSize = 10.sp, fontFamily = JetBrainsMonoFontFamily)
            }
            Button(
                onClick = engine::repairAll,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E3B52), contentColor = GoldBright),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("repair_all_button"),
            ) { Text(GameI18n.t(l, "repair_all"), fontSize = 10.5.sp, fontWeight = FontWeight.Bold) }
        }
    }

    val gearListContent: @Composable (Modifier) -> Unit = { mod ->
        Column(modifier = mod, verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(GameI18n.t(l, "equipped_section"), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
            EquipSlot.entries.forEach { slot ->
                val inst = hud.ownedItems.find { it.instanceId == hud.equipped[slot] }
                val def = inst?.let { GameCatalog.ITEM_MAP[it.defId] }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(PanelCard)
                        .border(1.dp, def?.rarity?.color?.copy(alpha = 0.72f) ?: GoldBorderDim, RoundedCornerShape(8.dp))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PixelIcon(
                        id = if (def != null) PixelIconRenderer.iconForItem(def) else PixelIconRenderer.iconForSlot(slot),
                        sizeDp = 24.dp,
                        tintHex = def?.visualColorHex,
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (def != null && inst != null) "${if (hud.colorblindMode) "${GameI18n.rarityShape(def.rarity)} " else ""}${GameI18n.itemName(l, def)}${if (inst.affixName.isNotEmpty()) " ${inst.affixName}" else ""} (iLvl ${inst.iLvl})" else GameI18n.t(l, "slot_empty", GameI18n.slotLabel(l, slot)),
                            color = def?.rarity?.color ?: TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                        )
                        if (def != null && inst != null) {
                            val enc = if (inst.enchantName.isNotEmpty()) " · ${inst.enchantName}" else ""
                            Text("${formatStats(l, def, inst.affixAtk, inst.affixHp, inst.affixCrit, inst.enchantAtk, inst.enchantDef)}$enc", color = TextMuted, fontSize = 10.sp)
                            val durRatio = (inst.durability.toFloat() / inst.maxDurability.coerceAtLeast(1)).coerceIn(0f, 1f)
                            Box(modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)).background(Color(0xFF141820))) {
                                Box(modifier = Modifier.fillMaxWidth(durRatio).height(5.dp).background(if (durRatio > 0.5f) SuccessGreen else if (durRatio > 0.25f) GoldPrimary else HpRed))
                            }
                        }
                    }
                }
            }
        }
    }

    if (isLandscape) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
            previewCard(Modifier.weight(0.36f))
            gearListContent(Modifier.weight(0.64f))
        }
    } else {
        previewCard(Modifier.fillMaxWidth())
        gearListContent(Modifier.fillMaxWidth())
    }

    Text(GameI18n.t(l, "bag_section", hud.ownedItems.size), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
    hud.ownedItems.forEach { inst ->
        val def = GameCatalog.ITEM_MAP[inst.defId] ?: return@forEach
        val isEq = hud.equipped[def.slot] == inst.instanceId
        val curEqInst = hud.ownedItems.find { it.instanceId == hud.equipped[def.slot] }
        val curEq: ItemDef? = eqDefs[def.slot]
        val dAtk = (def.atkBonus + inst.affixAtk + inst.enchantAtk) - ((curEq?.atkBonus ?: 0) + (curEqInst?.affixAtk ?: 0) + (curEqInst?.enchantAtk ?: 0))
        val dDef = (def.defBonus + inst.enchantDef) - ((curEq?.defBonus ?: 0) + (curEqInst?.enchantDef ?: 0))
        val dHp = (def.hpBonus + inst.affixHp) - ((curEq?.hpBonus ?: 0) + (curEqInst?.affixHp ?: 0))
        val dMp = def.mpBonus - (curEq?.mpBonus ?: 0)
        val dCrit = (def.critBonus + inst.affixCrit) - ((curEq?.critBonus ?: 0) + (curEqInst?.affixCrit ?: 0))
        val durRatio = (inst.durability.toFloat() / inst.maxDurability.coerceAtLeast(1)).coerceIn(0f, 1f)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(if (isEq) Color(0xFF1A2D24) else PanelCard)
                .border(1.5.dp, if (isEq) SuccessGreen else def.rarity.color.copy(alpha = 0.52f), RoundedCornerShape(8.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PixelIcon(PixelIconRenderer.iconForItem(def), sizeDp = 24.dp, tintHex = def.visualColorHex)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("${GameI18n.itemName(l, def)}${if (inst.affixName.isNotEmpty()) " ${inst.affixName}" else ""} · iLvl ${inst.iLvl}", color = def.rarity.color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("${GameI18n.rarityLabel(l, def.rarity, hud.colorblindMode)} · ${GameI18n.slotLabel(l, def.slot)}${if (inst.soulbound) " · ${GameI18n.t(l, "soulbound")}" else ""}", color = TextMuted, fontSize = 10.sp)
                    Text(formatStats(l, def, inst.affixAtk, inst.affixHp, inst.affixCrit, inst.enchantAtk, inst.enchantDef), color = TextCream, fontSize = 10.sp, fontFamily = JetBrainsMonoFontFamily)
                    if (!isEq) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            DeltaPill(atkLbl, dAtk)
                            DeltaPill(defLbl, dDef)
                            DeltaPill("HP", dHp)
                            DeltaPill("MP", dMp)
                            DeltaPill(critLbl, dCrit, "%")
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${GameI18n.t(l, "durability_lbl")}: ${inst.durability}/${inst.maxDurability}", color = TextMuted, fontSize = 8.8.sp, fontFamily = JetBrainsMonoFontFamily)
                        Box(modifier = Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(3.dp)).background(Color(0xFF141820))) {
                            Box(modifier = Modifier.fillMaxWidth(durRatio).height(5.dp).background(if (durRatio > 0.5f) SuccessGreen else if (durRatio > 0.25f) GoldPrimary else HpRed))
                        }
                    }
                }
            }
            if (isEq) {
                Text(GameI18n.t(l, "equipped_check"), color = SuccessGreen, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(onClick = { engine.equipItem(inst.instanceId) }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = BgDeep), modifier = Modifier.weight(1f).height(48.dp)) {
                        Text(GameI18n.t(l, "btn_equip"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = { engine.sellItem(inst.instanceId) }, modifier = Modifier.height(48.dp)) {
                        Text(GameI18n.t(l, "btn_sell", def.sellDrachmas), color = GoldBright, fontSize = 10.sp)
                    }
                    OutlinedButton(onClick = { engine.disenchantItem(inst.instanceId) }, modifier = Modifier.height(48.dp)) {
                        PixelIcon(PixelIconId.UI_DISENCHANT, sizeDp = 18.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun DeltaPill(label: String, delta: Int, suffix: String = "") {
    if (delta == 0) return
    val up = delta > 0
    val col = if (up) SuccessGreen else HpRed
    Text(
        text = "${if (up) "▲ +" else "▼ "}$delta$suffix $label",
        color = col,
        fontSize = 9.2.sp,
        fontWeight = FontWeight.ExtraBold,
        fontFamily = JetBrainsMonoFontFamily,
    )
}

private fun formatStats(lang: GameLanguage, def: ItemDef, aa: Int, ah: Int, ac: Int, ea: Int, ed: Int): String {
    val atkLbl = GameI18n.t(lang, "abbr_atk")
    val defLbl = GameI18n.t(lang, "abbr_def")
    val critLbl = GameI18n.t(lang, "abbr_crit")
    return listOfNotNull(
        (def.atkBonus + aa + ea).takeIf { it > 0 }?.let { "+$it $atkLbl" },
        (def.defBonus + ed).takeIf { it > 0 }?.let { "+$it $defLbl" },
        (def.hpBonus + ah).takeIf { it > 0 }?.let { "+$it HP" },
        def.mpBonus.takeIf { it > 0 }?.let { "+$it MP" },
        (def.critBonus + ac).takeIf { it > 0 }?.let { "+$it% $critLbl" },
    ).joinToString(" · ").ifEmpty { GameI18n.t(lang, "basic_gear") }
}

@Composable
private fun SkillsBody(hud: HudState, engine: GameEngine) {
    val l = hud.language
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(PanelInset).padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(GameI18n.t(l, "skill_points_lbl", hud.skillPoints), color = if (hud.skillPoints > 0) SuccessGreen else GoldBright, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        OutlinedButton(onClick = engine::respecTalents, modifier = Modifier.height(48.dp)) {
            Text(GameI18n.t(l, "btn_respec"), color = GoldBright, fontSize = 10.5.sp)
        }
    }
    GameCatalog.SKILL_TREE.groupBy { it.branch }.forEach { (branch, nodes) ->
        val bCol = Color(nodes.first().branchColorHex)
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFF131A26)).border(1.dp, bCol.copy(alpha = 0.6f), RoundedCornerShape(10.dp)).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Text(GameI18n.skillNodeBranch(l, branch), color = bCol, fontFamily = CinzelFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
            nodes.sortedBy { it.tier }.forEach { node ->
                val rank = hud.skillRanks[node.id] ?: 0
                val reqMet = node.requiresId == null || (hud.skillRanks[node.requiresId] ?: 0) > 0
                val canUp = hud.skillPoints > 0 && reqMet && rank < node.maxRank
                Row(
                    modifier = Modifier.fillMaxWidth().alpha(if (reqMet) 1f else 0.55f).clip(RoundedCornerShape(8.dp)).background(if (rank >= node.maxRank) Color(0xFF1C3329) else PanelCard).border(1.5.dp, if (rank >= node.maxRank) SuccessGreen else GoldBorderDim, RoundedCornerShape(8.dp)).padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(node.icon, fontSize = 20.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${GameI18n.skillNodeName(l, node)} ($rank/${node.maxRank})", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                        Text(GameI18n.skillNodeDesc(l, node), color = TextMuted, fontSize = 10.5.sp)
                    }
                    Button(onClick = { engine.upgradeSkill(node.id) }, enabled = canUp, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = BgDeep), modifier = Modifier.height(48.dp)) {
                        Text(if (rank >= node.maxRank) GameI18n.t(l, "btn_max") else GameI18n.t(l, "btn_upgrade"), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun CraftingBody(hud: HudState, engine: GameEngine) {
    val l = hud.language
    // Professions level strip
    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        ProfessionType.entries.forEach { p ->
            Text(
                text = "${p.icon} ${GameI18n.professionName(l, p)} ${GameI18n.t(l, "lv_short", hud.professionLevels[p] ?: 1)}",
                color = GoldBright, fontSize = 10.sp,
                modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(PanelInset).border(1.dp, GoldBorderDim, RoundedCornerShape(6.dp)).padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
    // Materials strip
    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).clip(RoundedCornerShape(8.dp)).background(PanelInset).padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("🪙 ${hud.drachmas} Dr.", color = GoldBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        GameCatalog.MATERIALS.forEach { m -> Text("${m.icon}${hud.materials[m.id] ?: 0}", color = TextCream, fontSize = 11.sp) }
    }
    GameCatalog.RECIPES.forEach { r ->
        val repOk = r.factionReq == null || (hud.factionRep[r.factionReq] ?: 0) >= r.repReq
        val hasCoins = hud.drachmas >= r.drachmaCost
        val hasMats = r.ingredients.all { (id, cnt) -> (hud.materials[id] ?: 0) >= cnt }
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(9.dp)).background(PanelCard).border(1.5.dp, if (repOk && hasCoins && hasMats) GoldPrimary else GoldBorderDim, RoundedCornerShape(9.dp)).padding(9.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(r.icon, fontSize = 21.sp)
                Column(modifier = Modifier.weight(1f)) {
                    Text("${GameI18n.recipeName(l, r)} · ${r.profession.icon}", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    Text(GameI18n.recipeDesc(l, r), color = TextMuted, fontSize = 10.5.sp)
                    if (!repOk && r.factionReq != null) Text(GameI18n.t(l, "requires_rep", r.repReq, GameI18n.factionName(l, r.factionReq)), color = HpRed, fontSize = 10.sp)
                }
                Button(onClick = { engine.craftRecipe(r.id) }, enabled = repOk && hasCoins && hasMats, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = BgDeep), modifier = Modifier.height(48.dp)) {
                    Text(GameI18n.t(l, "btn_forge"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🪙${r.drachmaCost}", color = if (hasCoins) SuccessGreen else HpRed, fontSize = 10.sp)
                r.ingredients.forEach { (id, n) ->
                    val have = hud.materials[id] ?: 0
                    val m = GameCatalog.MATERIAL_MAP[id]
                    Text("${m?.icon ?: ""}${GameI18n.materialName(l, id)} $have/$n", color = if (have >= n) SuccessGreen else HpRed, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun RegionsBody(hud: HudState, engine: GameEngine) {
    val l = hud.language
    // Tartarus Descent portal shortcut + NG+ Ascension Banner
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF211432))
            .border(1.5.dp, Color(0xFFC27EFF), RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Button(
            onClick = { if (hud.tartarusActive) engine.exitTartarusDescent() else engine.startTartarusDescent() },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6B3FA0), contentColor = TextCream),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("tartarus_btn"),
        ) {
            Text(
                if (hud.tartarusActive) GameI18n.t(l, "tartarus_exit_btn")
                else GameI18n.t(l, "tartarus_enter_btn", hud.tartarusBestChamber),
                fontSize = 11.5.sp, fontWeight = FontWeight.Bold,
            )
        }
        Text(
            text = if (hud.canStartNgPlus) GameI18n.t(l, "ng_plus_banner", hud.ngPlusLevel + 1)
            else GameI18n.t(l, "ng_plus_locked"),
            color = if (hud.canStartNgPlus) GoldBright else TextMuted,
            fontSize = 10.5.sp, fontWeight = FontWeight.Bold,
        )
        if (hud.canStartNgPlus) {
            Text(GameI18n.t(l, "ng_plus_desc"), color = TextCream, fontSize = 10.sp)
            OutlinedButton(onClick = engine::startNewGamePlus, modifier = Modifier.fillMaxWidth().height(48.dp).testTag("ng_plus_btn")) {
                Text(GameI18n.t(l, "ng_plus_btn", hud.ngPlusLevel + 1), color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }
    }

    RegionId.entries.forEach { r ->
        val isCur = r == hud.currentRegion && !hud.tartarusActive
        val relic = r in hud.relicsFound
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(if (isCur) Color(0xFF192D24) else PanelCard).border(2.dp, if (isCur) SuccessGreen else if (r.isInstance) Color(0xFFC27EFF) else GoldBorderDim, RoundedCornerShape(10.dp)).padding(11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("${r.chapter} · ${GameI18n.regionTitle(l, r)}${if (r.isInstance) " ${GameI18n.t(l, "instance_tag")}" else ""}", fontFamily = CinzelFontFamily, color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                Text(GameI18n.regionSubtitle(l, r), color = TextMuted, fontSize = 11.sp)
                Text("${GameI18n.t(l, "lv_short", r.recommendedLv)} · ${r.faction.icon} ${GameI18n.factionName(l, r.faction)}${if (r != RegionId.ARENA) " · ${GameI18n.t(l, "relic_status", if (relic) "✨" else GameI18n.t(l, "relic_pending"))}" else ""}", color = if (relic) SuccessGreen else GoldPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Button(onClick = { engine.requestTravel(r) }, enabled = !isCur, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = BgDeep), modifier = Modifier.height(48.dp)) {
                Text(if (isCur) GameI18n.t(l, "btn_here") else GameI18n.t(l, "btn_travel"), fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
            }
        }
    }
}

@Composable
private fun QuestsBody(hud: HudState, engine: GameEngine) {
    val l = hud.language
    val activeMain = QuestCatalog.ALL.filter { it.kind == QuestKind.MAIN }
    val activeSide = QuestCatalog.ALL.filter { it.kind == QuestKind.SIDE }

    Text(GameI18n.t(l, "main_quests"), fontFamily = CinzelFontFamily, color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
    activeMain.forEach { q ->
        val p = hud.questProgress[q.id]
        val isCurrentRegion = q.region == hud.currentRegion
        val turnedIn = p?.turnedIn == true
        val done = p?.completed == true
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (turnedIn) 0.55f else 1f)
                .clip(RoundedCornerShape(9.dp))
                .background(if (done && !turnedIn) Color(0xFF1F2B1D) else if (isCurrentRegion) Color(0xFF1C2333) else PanelCard)
                .border(1.5.dp, if (done && !turnedIn) SuccessGreen else if (isCurrentRegion) GoldPrimary else GoldBorderDim, RoundedCornerShape(9.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("★ ${GameI18n.questTitle(l, q)} · ${GameI18n.regionTitle(l, q.region)}", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                Text(
                    text = if (turnedIn) GameI18n.t(l, "q_done") else if (done) GameI18n.t(l, "q_ready") else "${p?.progress ?: 0}/${q.targetCount}",
                    color = if (turnedIn || done) SuccessGreen else TextMuted,
                    fontSize = 10.sp, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold,
                )
            }
            Text(GameI18n.questDesc(l, q), color = TextCream, fontSize = 10.5.sp)
            Text("${GameI18n.t(l, "q_reward", q.rewardXp, q.rewardDrachmas, q.rewardObols)}${q.rewardItemId?.let { GameI18n.t(l, "q_reward_item") } ?: ""}", color = GoldPrimary, fontSize = 9.5.sp)
            if (done && !turnedIn) {
                Button(onClick = { engine.turnInQuest(q.id) }, colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = BgDeep), modifier = Modifier.height(48.dp)) {
                    Text(GameI18n.t(l, "q_turn_in"), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            } else if (p == null && !turnedIn) {
                OutlinedButton(onClick = { engine.acceptQuest(q.id) }, modifier = Modifier.height(48.dp)) {
                    Text(GameI18n.t(l, "q_follow"), color = GoldBright, fontSize = 11.sp)
                }
            }
        }
    }

    Text(GameI18n.t(l, "side_quests"), fontFamily = CinzelFontFamily, color = Color(0xFF8CD9FF), fontWeight = FontWeight.Bold, fontSize = 13.5.sp, modifier = Modifier.padding(top = 6.dp))
    activeSide.forEach { q ->
        val p = hud.questProgress[q.id]
        val isCurrentRegion = q.region == hud.currentRegion
        val turnedIn = p?.turnedIn == true
        val done = p?.completed == true
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (turnedIn) 0.50f else 1f)
                .clip(RoundedCornerShape(9.dp))
                .background(if (done && !turnedIn) Color(0xFF1F2B1D) else if (isCurrentRegion) Color(0xFF172230) else PanelCard)
                .border(1.dp, if (done && !turnedIn) SuccessGreen else if (isCurrentRegion) Color(0xFF5DA9FF) else GoldBorderDim, RoundedCornerShape(9.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("! ${GameI18n.questTitle(l, q)} · ${GameI18n.regionTitle(l, q.region)}", color = Color(0xFF9CD1FF), fontWeight = FontWeight.Bold, fontSize = 11.5.sp, modifier = Modifier.weight(1f))
                Text(
                    text = if (turnedIn) GameI18n.t(l, "q_done") else if (done) GameI18n.t(l, "q_ready") else "${p?.progress ?: 0}/${q.targetCount}",
                    color = if (turnedIn || done) SuccessGreen else TextMuted,
                    fontSize = 10.sp, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold,
                )
            }
            Text(GameI18n.questDesc(l, q), color = TextCream, fontSize = 10.5.sp)
            Text("${GameI18n.t(l, "q_reward", q.rewardXp, q.rewardDrachmas, q.rewardObols)} · +${q.rewardRep} Rep.", color = TextMuted, fontSize = 9.5.sp)
            if (done && !turnedIn) {
                Button(onClick = { engine.turnInQuest(q.id) }, colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = BgDeep), modifier = Modifier.height(48.dp)) {
                    Text(GameI18n.t(l, "q_collect"), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            } else if (p == null) {
                OutlinedButton(onClick = { engine.acceptQuest(q.id) }, modifier = Modifier.height(48.dp)) {
                    Text(GameI18n.t(l, "q_accept_side"), color = Color(0xFF9CD1FF), fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun BestiaryBody(hud: HudState) {
    val l = hud.language
    EnemyKind.entries.forEach { k ->
        val kills = hud.bestiaryKills[k] ?: 0
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(9.dp)).background(if (k.isRaidBoss) Color(0xFF2E1624) else PanelCard).border(1.dp, if (k.isRaidBoss) GoldPrimary else if (k.isBoss) HpRed else GoldBorderDim, RoundedCornerShape(9.dp)).padding(9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF0E141E))
                    .border(1.dp, if (k.isBoss) GoldPrimary else GoldBorderDim, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    with(EnemySpriteRenderer) {
                        drawEnemySprite(
                            kind = k,
                            center = Offset(size.width / 2f, size.height / 2f),
                            sizePx = size.minDimension * 0.78f,
                            timeSec = 0f,
                            animPhase = 0f,
                            flipLeft = false,
                            hitFlash = false,
                            drawShadow = true,
                            isBossAura = false,
                        )
                    }
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("${GameI18n.enemyName(l, k)} (${GameI18n.t(l, "lv_short", k.level)})${if (k.isRaidBoss) " ${GameI18n.t(l, "raid_tag")}" else if (k.isBoss) " ${GameI18n.t(l, "boss_tag")}" else ""}", color = if (k.isRaidBoss) GoldBright else if (k.isBoss) Color(0xFFFFA3A3) else TextCream, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                Text(if (kills > 0) GameI18n.enemyLore(l, k) else GameI18n.t(l, "bestiary_unknown"), color = TextMuted, fontSize = 10.5.sp)
                if (kills > 0) Text(GameI18n.t(l, "bestiary_weakness", GameI18n.enemyWeakness(l, k)), color = SuccessGreen, fontSize = 10.sp)
            }
            Text("×$kills", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, color = GoldBright, fontSize = 12.sp)
        }
    }
}

@Composable
private fun LoreBody(hud: HudState) {
    val l = hud.language
    val count = hud.relicsFound.size
    GameCatalog.LORE_CHAPTERS.forEach { ch ->
        val unlocked = count >= ch.requiredRelicCount
        Column(modifier = Modifier.fillMaxWidth().alpha(if (unlocked) 1f else 0.55f).clip(RoundedCornerShape(9.dp)).background(Color(0xFF151D2B)).border(1.5.dp, if (unlocked) GoldPrimary else GoldBorderDim, RoundedCornerShape(9.dp)).padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(GameI18n.loreTitle(l, ch), fontFamily = CinzelFontFamily, color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
            Text(ch.subtitle, color = GoldPrimary, fontSize = 10.sp)
            Text(if (unlocked) GameI18n.loreBody(l, ch) else GameI18n.t(l, "lore_requires", ch.requiredRelicCount), color = TextCream, fontSize = 11.5.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun AchievementsBody(hud: HudState) {
    val l = hud.language
    Text(GameI18n.t(l, "ach_summary", hud.arenaWave, hud.emblems, hud.loreSteleRead.size, hud.ngPlusLevel), color = GoldBright, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
    GameCatalog.ACHIEVEMENTS.forEach { a ->
        val done = a.id in hud.achievements
        Row(
            modifier = Modifier.fillMaxWidth().alpha(if (done) 1f else 0.6f).clip(RoundedCornerShape(9.dp)).background(if (done) Color(0xFF1A2D24) else PanelCard).border(1.dp, if (done) SuccessGreen else GoldBorderDim, RoundedCornerShape(9.dp)).padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Text(a.icon, fontSize = 22.sp)
            Column(modifier = Modifier.weight(1f)) {
                Text(GameI18n.achievementTitle(l, a), color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                Text(GameI18n.achievementDesc(l, a), color = TextMuted, fontSize = 10.5.sp)
            }
            Text(if (done) "✓ +${a.emblemReward}🏅" else "+${a.emblemReward}🏅", color = if (done) SuccessGreen else TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TartarusBoonsBody(hud: HudState, engine: GameEngine) {
    val l = hud.language
    Text(GameI18n.t(l, "tartarus_choose_boon"), color = GoldBright, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
    hud.tartarusBoonChoices.forEach { boon ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF211636))
                .border(1.5.dp, Color(0xFFC27EFF), RoundedCornerShape(10.dp))
                .clickable { engine.pickTartarusBoon(boon) }
                .padding(12.dp)
                .testTag("boon_${boon.name.lowercase()}"),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text("✦ ${GameI18n.boonName(l, boon)}", color = GoldBright, fontFamily = CinzelFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(GameI18n.boonDesc(l, boon), color = TextCream, fontSize = 11.5.sp)
        }
    }
}

@Composable
private fun DivineFavorBody(hud: HudState, engine: GameEngine) {
    val l = hud.language
    Text(GameI18n.t(l, "favor_intro"), color = TextCream, fontSize = 11.5.sp)

    // Athena vs Ares
    val aa = hud.divineAthenaAres
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(PanelCard).border(1.5.dp, GoldPrimary, RoundedCornerShape(10.dp)).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(GameI18n.t(l, "favor_athena_ares"), color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Text(
            text = when {
                aa >= 25 -> GameI18n.t(l, "favor_passive_athena")
                aa <= -25 -> GameI18n.t(l, "favor_passive_ares")
                else -> GameI18n.t(l, "favor_passive_none")
            },
            color = if (kotlin.math.abs(aa) >= 25) SuccessGreen else TextMuted, fontSize = 10.5.sp,
        )
        Text("Score: $aa / ±100", color = GoldPrimary, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.5.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { engine.offerDivineFavor("ATHENA") }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF284870), contentColor = TextCream), modifier = Modifier.weight(1f).height(48.dp)) {
                Text(GameI18n.t(l, "favor_offer_athena"), fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            }
            Button(onClick = { engine.offerDivineFavor("ARES") }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8C2828), contentColor = TextCream), modifier = Modifier.weight(1f).height(48.dp)) {
                Text(GameI18n.t(l, "favor_offer_ares"), fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    // Zeus vs Poseidon
    val zp = hud.divineZeusPoseidon
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(PanelCard).border(1.5.dp, Color(0xFF5DA9FF), RoundedCornerShape(10.dp)).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(GameI18n.t(l, "favor_zeus_poseidon"), color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Text(
            text = when {
                zp >= 25 -> GameI18n.t(l, "favor_passive_zeus")
                zp <= -25 -> GameI18n.t(l, "favor_passive_poseidon")
                else -> GameI18n.t(l, "favor_passive_none")
            },
            color = if (kotlin.math.abs(zp) >= 25) SuccessGreen else TextMuted, fontSize = 10.5.sp,
        )
        Text("Score: $zp / ±100", color = Color(0xFF8CD9FF), fontFamily = JetBrainsMonoFontFamily, fontSize = 10.5.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { engine.offerDivineFavor("ZEUS") }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A4290), contentColor = TextCream), modifier = Modifier.weight(1f).height(48.dp)) {
                Text(GameI18n.t(l, "favor_offer_zeus"), fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            }
            Button(onClick = { engine.offerDivineFavor("POSEIDON") }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F6A78), contentColor = TextCream), modifier = Modifier.weight(1f).height(48.dp)) {
                Text(GameI18n.t(l, "favor_offer_poseidon"), fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SanctuaryBody(hud: HudState, engine: GameEngine) {
    val l = hud.language
    val atkPct = (hud.sanctuaryAnvilLevel - 1) * 10 + if (hud.sanctuaryLevel >= 2) 5 else 0
    Text(GameI18n.t(l, "sanctuary_desc", atkPct), color = TextMuted, fontSize = 11.sp, lineHeight = 15.sp)

    // Patron Statue Card
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(PanelCard)
            .border(1.5.dp, GoldPrimary, RoundedCornerShape(10.dp))
            .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            GameI18n.t(l, "sanctuary_patron", "${hud.appearance.deity.icon} ${GameI18n.deityName(l, hud.appearance.deity)}"),
            fontFamily = CinzelFontFamily,
            color = GoldBright,
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp,
        )
        Text("🪙 ${hud.drachmas}", color = GoldBright, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
    }

    SanctuaryUpgradeRow(
        icon = PixelIconId.UI_TEMPLE,
        title = GameI18n.t(l, "sanctuary_lv", hud.sanctuaryLevel),
        level = hud.sanctuaryLevel,
        maxLevel = 3,
        cost = if (hud.sanctuaryLevel == 1) 120 else 260,
        lang = l,
        testTag = "upgrade_sanctuary_house",
        onUpgrade = { engine.upgradeSanctuary("HOUSE") },
    )
    SanctuaryUpgradeRow(
        icon = PixelIconId.UI_BRAZIER,
        title = GameI18n.t(l, "sanctuary_garden_lv", hud.sanctuaryGardenLevel),
        level = hud.sanctuaryGardenLevel,
        maxLevel = 3,
        cost = if (hud.sanctuaryGardenLevel == 1) 90 else 190,
        lang = l,
        testTag = "upgrade_sanctuary_garden",
        onUpgrade = { engine.upgradeSanctuary("GARDEN") },
    )
    SanctuaryUpgradeRow(
        icon = PixelIconId.UI_CRAFT,
        title = GameI18n.t(l, "sanctuary_anvil_lv", hud.sanctuaryAnvilLevel),
        level = hud.sanctuaryAnvilLevel,
        maxLevel = 2,
        cost = 180,
        lang = l,
        testTag = "upgrade_sanctuary_anvil",
        onUpgrade = { engine.upgradeSanctuary("ANVIL") },
    )

    HorizontalDivider(color = GoldBorderDim, thickness = 1.dp, modifier = Modifier.padding(vertical = 4.dp))
    Text(
        GameI18n.t(l, "sanctuary_trophies", hud.trophiesUnlocked.size, BossTrophy.entries.size),
        fontFamily = CinzelFontFamily,
        color = GoldBright,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
    )
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        BossTrophy.entries.chunked(2).forEach { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { trophy ->
                    val unlocked = trophy in hud.trophiesUnlocked
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .alpha(if (unlocked) 1f else 0.45f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (unlocked) Color(0xFF1E2D24) else PanelInset)
                            .border(1.2.dp, if (unlocked) GoldPrimary else GoldBorderDim, RoundedCornerShape(8.dp))
                            .padding(9.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(if (unlocked) "🏆" else "🔒", fontSize = 14.sp)
                        Text(
                            GameI18n.trophyName(l, trophy),
                            color = if (unlocked) GoldBright else TextMuted,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SanctuaryUpgradeRow(
    icon: PixelIconId,
    title: String,
    level: Int,
    maxLevel: Int,
    cost: Int,
    lang: GameLanguage,
    testTag: String,
    onUpgrade: () -> Unit,
) {
    val maxed = level >= maxLevel
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(PanelCard)
            .border(1.2.dp, if (maxed) SuccessGreen else GoldBorderDim, RoundedCornerShape(10.dp))
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PixelIcon(icon, sizeDp = 22.dp)
        Text(title, color = TextCream, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        if (maxed) {
            Text(GameI18n.t(lang, "sanctuary_max"), color = SuccessGreen, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold)
        } else {
            Button(
                onClick = onUpgrade,
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = BgDeep),
                modifier = Modifier.height(48.dp).testTag(testTag),
            ) {
                Text(GameI18n.t(lang, "sanctuary_upgrade", cost), fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SettingsBody(hud: HudState, engine: GameEngine) {
    val l = hud.language
    var importText by remember { mutableStateOf("") }
    Text(GameI18n.t(l, "settings_mode"), color = Color(0xFF7BE082), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)

    // Language Switcher (ES / EN live, persisted!)
    Text(GameI18n.t(l, "settings_lang"), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GameLanguage.entries.forEach { gl ->
            val sel = hud.language == gl
            Button(
                onClick = { engine.setLanguage(gl) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (sel) GoldPrimary else Color(0xFF1E293B),
                    contentColor = if (sel) BgDeep else TextCream,
                ),
                modifier = Modifier.weight(1f).height(48.dp).testTag("lang_${gl.code}_btn"),
            ) {
                Text(gl.label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    Button(onClick = { engine.saveGame(showToast = true) }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = BgDeep), modifier = Modifier.fillMaxWidth().height(48.dp)) {
        Text(GameI18n.t(l, "settings_save"), fontWeight = FontWeight.Bold)
    }

    // Orientation selector (Landscape recommended)
    Text(GameI18n.t(l, "settings_orient"), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        OrientationMode.entries.forEach { mode ->
            val selected = hud.orientationMode == mode
            val lbl = when (mode) {
                OrientationMode.AUTO -> GameI18n.t(l, "orient_auto")
                OrientationMode.LANDSCAPE -> GameI18n.t(l, "orient_land")
                OrientationMode.PORTRAIT -> GameI18n.t(l, "orient_port")
            }
            Button(
                onClick = { engine.setOrientationMode(mode) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selected) GoldPrimary else Color(0xFF1E293B),
                    contentColor = if (selected) BgDeep else TextCream,
                ),
                modifier = Modifier.weight(1f).height(48.dp).testTag("orientation_${mode.name.lowercase()}_btn"),
            ) {
                Text(lbl, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
    }

    // Fullscreen & Auto-pickup toggles
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = { engine.setFullscreenEnabled(!hud.fullscreenEnabled) },
            modifier = Modifier.weight(1f).height(48.dp).testTag("fullscreen_toggle_btn"),
        ) {
            Text(
                GameI18n.t(l, if (hud.fullscreenEnabled) "fullscreen_on" else "fullscreen_off"),
                color = if (hud.fullscreenEnabled) SuccessGreen else TextCream,
                fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1,
            )
        }
        OutlinedButton(
            onClick = { engine.setAutoPickup(!hud.autoPickup) },
            modifier = Modifier.weight(1f).height(48.dp).testTag("autopickup_toggle_btn"),
        ) {
            Text(
                GameI18n.t(l, if (hud.autoPickup) "autopickup_on" else "autopickup_off"),
                color = if (hud.autoPickup) SuccessGreen else TextCream,
                fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1,
            )
        }
    }

    // Accessibility & Performance section
    Text(GameI18n.t(l, "settings_access"), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FrameRateCap.entries.forEach { cap ->
            val sel = hud.fpsCap == cap
            Button(
                onClick = { engine.setFpsCap(cap) },
                colors = ButtonDefaults.buttonColors(containerColor = if (sel) GoldPrimary else Color(0xFF1E293B), contentColor = if (sel) BgDeep else TextCream),
                modifier = Modifier.weight(1f).height(48.dp).testTag("fps_${cap.fps}_btn"),
            ) {
                Text(GameI18n.t(l, if (cap == FrameRateCap.FPS_60) "fps_60" else "fps_30"), fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TextScaleMode.entries.forEach { mode ->
            val sel = hud.textScale == mode
            Button(
                onClick = { engine.setTextScale(mode) },
                colors = ButtonDefaults.buttonColors(containerColor = if (sel) GoldPrimary else Color(0xFF1E293B), contentColor = if (sel) BgDeep else TextCream),
                modifier = Modifier.weight(1f).height(48.dp).testTag("text_${mode.name.lowercase()}_btn"),
            ) {
                Text(GameI18n.t(l, if (mode == TextScaleMode.NORMAL) "text_normal" else "text_large"), fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(0f to "0%", 0.5f to "50%", 1f to "100%").forEach { (v, lbl) ->
            val sel = kotlin.math.abs(hud.shakeIntensity - v) < 0.1f
            OutlinedButton(
                onClick = { engine.setShakeIntensity(v) },
                modifier = Modifier.weight(1f).height(48.dp),
            ) {
                Text("${GameI18n.t(l, "shake_label", (v * 100).toInt()).substringBefore(":")}: $lbl", color = if (sel) GoldBright else TextMuted, fontSize = 9.5.sp, maxLines = 1)
            }
        }
    }
    OutlinedButton(
        onClick = { engine.setColorblindMode(!hud.colorblindMode) },
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("colorblind_toggle_btn"),
    ) {
        Text(
            GameI18n.t(l, if (hud.colorblindMode) "cb_on" else "cb_off"),
            color = if (hud.colorblindMode) SuccessGreen else TextCream,
            fontSize = 11.sp, fontWeight = FontWeight.Bold,
        )
    }
    Text(
        text = GameI18n.t(l, if (hud.gamepadConnected) "gamepad_connected" else "gamepad_none"),
        color = if (hud.gamepadConnected) SuccessGreen else TextMuted,
        fontSize = 10.5.sp, fontWeight = FontWeight.Bold,
    )

    // Separate Music & SFX volume sliders + quick mute
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(9.dp))
            .background(PanelCard)
            .border(1.dp, GoldBorderDim, RoundedCornerShape(9.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(GameI18n.t(l, "music_vol", (hud.musicVolume * 100).toInt()), color = GoldBright, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            OutlinedButton(onClick = engine::toggleMute, modifier = Modifier.height(48.dp)) {
                Text(GameI18n.t(l, if (hud.muted) "audio_off" else "audio_on"), color = TextCream, fontSize = 10.sp)
            }
        }
        Slider(
            value = hud.musicVolume,
            onValueChange = { engine.setMusicVolume(it) },
            onValueChangeFinished = { engine.saveGame() },
            colors = SliderDefaults.colors(thumbColor = GoldBright, activeTrackColor = GoldPrimary),
        )
        Text(GameI18n.t(l, "sfx_vol", (hud.sfxVolume * 100).toInt()), color = GoldBright, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
        Slider(
            value = hud.sfxVolume,
            onValueChange = { engine.setSfxVolume(it) },
            onValueChangeFinished = { engine.saveGame() },
            colors = SliderDefaults.colors(thumbColor = GoldBright, activeTrackColor = GoldPrimary),
        )
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = engine::toggleHaptics, modifier = Modifier.weight(1f).height(48.dp)) {
            Text(GameI18n.t(l, if (hud.hapticsEnabled) "haptics_on" else "haptics_off"), color = TextCream, fontSize = 11.sp)
        }
    }
    OutlinedButton(onClick = { engine.exportSaveJson() }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
        Text(GameI18n.t(l, "export_json"), color = GoldBright, fontSize = 11.5.sp)
    }
    if (hud.exportedJson.isNotEmpty()) {
        OutlinedTextField(
            value = hud.exportedJson,
            onValueChange = {},
            readOnly = true,
            maxLines = 4,
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextCream, unfocusedTextColor = TextCream, focusedBorderColor = GoldPrimary, unfocusedBorderColor = GoldBorderDim),
            modifier = Modifier.fillMaxWidth(),
        )
    }
    OutlinedTextField(
        value = importText,
        onValueChange = { importText = it },
        label = { Text(GameI18n.t(l, "import_hint"), color = TextMuted) },
        maxLines = 3,
        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextCream, unfocusedTextColor = TextCream, focusedBorderColor = GoldPrimary, unfocusedBorderColor = GoldBorderDim),
        modifier = Modifier.fillMaxWidth(),
    )
    Button(onClick = { engine.importSaveJson(importText) }, enabled = importText.isNotBlank(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E6F4E), contentColor = TextCream), modifier = Modifier.fillMaxWidth().height(48.dp)) {
        Text(GameI18n.t(l, "import_json"), fontWeight = FontWeight.Bold)
    }
    OutlinedButton(onClick = engine::reopenCreator, modifier = Modifier.fillMaxWidth().height(48.dp)) {
        Text(GameI18n.t(l, "reopen_creator"), color = GoldBright)
    }
    OutlinedButton(onClick = engine::resetAndDeleteSave, modifier = Modifier.fillMaxWidth().height(48.dp)) {
        Text(GameI18n.t(l, "delete_save"), color = HpRed)
    }
}
