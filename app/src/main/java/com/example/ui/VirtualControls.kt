package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameI18n
import com.example.game.HeroClass
import com.example.game.HudState
import com.example.game.MountType
import com.example.game.PixelIcon
import com.example.game.PixelIconId
import com.example.game.PixelIconRenderer
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PanelBg
import com.example.ui.theme.TextCream
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun TouchControlsOverlay(
    hud: HudState,
    isLandscape: Boolean,
    onJoystickChange: (Float, Float) -> Unit,
    onAttack: () -> Unit,
    onSkill: (Int) -> Unit,
    onDash: () -> Unit,
    onParry: () -> Unit,
    onInteract: () -> Unit,
    onTargetCycle: () -> Unit,
    onPotion: () -> Unit,
    onTorch: () -> Unit,
    onBrazier: () -> Unit = {},
    onTrap: () -> Unit = {},
    onFury: () -> Unit = {},
    onMount: () -> Unit,
    onHearthstone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = hud.language
    val ts = hud.textScale.factor
    val pad = hud.gamepadConnected
    Box(
        modifier = modifier
            .fillMaxSize()
            .displayCutoutPadding()
            .navigationBarsPadding()
            .padding(
                horizontal = if (isLandscape) 14.dp else 10.dp,
                vertical = 8.dp,
            ),
    ) {
        // Quick Action Strip: safe left/right margins in both Portrait and Landscape (never touches screen bezel or joystick)
        Row(
            modifier = if (isLandscape) {
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 118.dp, bottom = 4.dp, end = 6.dp)
                    .widthIn(max = 276.dp)
                    .horizontalScroll(rememberScrollState())
            } else {
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 6.dp, bottom = 118.dp, end = 10.dp)
                    .widthIn(max = 248.dp)
                    .horizontalScroll(rememberScrollState())
            },
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            QuickActionPill(PixelIconId.UI_POTION, "${hud.potions}", Color(0xFF61C46D), Color(0xFFE9FFF0), "quick_potion_button", ts, onPotion)
            QuickActionPill(PixelIconId.UI_TORCH, "${hud.torches}", Color(0xFFF59E42), Color(0xFFFFE4B5), "quick_torch_button", ts, onTorch)
            QuickActionPill(PixelIconId.UI_BRAZIER, "${hud.braziers}", Color(0xFF56D4A7), Color(0xFFD8FFF0), "quick_brazier_button", ts, onBrazier)
            QuickActionPill(PixelIconId.UI_TRAP, "${hud.traps}", Color(0xFFE07A5F), Color(0xFFFFE1D6), "quick_trap_button", ts, onTrap)
            QuickActionPill(
                PixelIconRenderer.iconForMount(hud.activeMount), "",
                Color(0xFFD9AC4E), GoldBright, "quick_mount_button", ts, onMount,
            )
            QuickActionPill(
                PixelIconId.UI_HEARTH,
                if (hud.hearthCd > 0f) "${hud.hearthCd.toInt()}s" else "",
                Color(0xFF5DA9FF), Color(0xFFD9ECFF), "quick_hearth_button", ts, onHearthstone,
            )
        }

        // Contextual Interact Prompt Pill (never collides with quick bar or action buttons)
        hud.interactPrompt?.let { prompt ->
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (isLandscape) 66.dp else 174.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(PanelBg)
                    .border(1.5.dp, GoldPrimary, RoundedCornerShape(99.dp))
                    .clickable(onClick = onInteract)
                    .padding(horizontal = 13.dp, vertical = 6.dp)
                    .testTag("interact_prompt_pill"),
            ) {
                val glyph = if (pad) "[Y] " else "✋ "
                Text("$glyph$prompt", color = GoldBright, fontSize = (11f * ts).sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }

        VirtualJoystick(
            sizeDp = if (isLandscape) 108.dp else 110.dp,
            onMove = onJoystickChange,
            modifier = Modifier.align(Alignment.BottomStart).testTag("virtual_joystick"),
        )

        ActionCluster(
            lang = lang,
            heroClass = hud.heroClass,
            isLandscape = isLandscape,
            gamepad = pad,
            textScale = ts,
            gcd = hud.gcdRemaining,
            skill1Cd = hud.skill1Cd,
            skill2Cd = hud.skill2Cd,
            skill3Cd = hud.skill3Cd,
            skill4Cd = hud.skill4Cd,
            dashCd = hud.dashCd,
            parryCd = hud.parryCd,
            parryActive = hud.parryActive,
            interactHighlight = hud.interactPrompt != null,
            guaranteedCrit = hud.guaranteedCrit,
            comboCount = hud.comboCount,
            fury = hud.fury,
            maxFury = hud.maxFury,
            onAttack = onAttack,
            onSkill = onSkill,
            onDash = onDash,
            onParry = onParry,
            onInteract = onInteract,
            onTargetCycle = onTargetCycle,
            onFury = onFury,
            modifier = Modifier.align(Alignment.BottomEnd),
        )
    }
}

@Composable
private fun QuickActionPill(
    icon: PixelIconId,
    label: String,
    borderColor: Color,
    textColor: Color,
    testTag: String,
    textScale: Float,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xDC121A26))
            .border(1.5.dp, borderColor, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        PixelIcon(icon, sizeDp = 18.dp)
        if (label.isNotEmpty()) {
            Text(
                label,
                color = textColor,
                fontSize = (10.5f * textScale).sp,
                fontWeight = FontWeight.Bold,
                fontFamily = JetBrainsMonoFontFamily,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun VirtualJoystick(
    sizeDp: Dp,
    onMove: (Float, Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val maxRadiusPx = with(density) { (sizeDp * 0.30f).toPx() }
    var knobOffset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .size(sizeDp)
            .clip(CircleShape)
            .background(Color(0x6E101620))
            .border(2.dp, GoldBorder.copy(alpha = 0.65f), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = { knobOffset = Offset.Zero; onMove(0f, 0f) },
                    onDragCancel = { knobOffset = Offset.Zero; onMove(0f, 0f) },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val raw = knobOffset + dragAmount
                        val dist = hypot(raw.x, raw.y)
                        val clamped = if (dist > maxRadiusPx) Offset(raw.x / dist * maxRadiusPx, raw.y / dist * maxRadiusPx) else raw
                        knobOffset = clamped
                        onMove(clamped.x / maxRadiusPx, clamped.y / maxRadiusPx)
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(knobOffset.x.roundToInt(), knobOffset.y.roundToInt()) }
                .size(42.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(Color(0xFFF7D682), Color(0xFF9E7325))))
                .border(2.dp, Color(0xFFFFF4CC), CircleShape),
        )
    }
}

@Composable
private fun ActionCluster(
    lang: com.example.game.GameLanguage,
    heroClass: HeroClass,
    isLandscape: Boolean,
    gamepad: Boolean,
    textScale: Float,
    gcd: Float,
    skill1Cd: Float,
    skill2Cd: Float,
    skill3Cd: Float,
    skill4Cd: Float,
    dashCd: Float,
    parryCd: Float,
    parryActive: Boolean,
    interactHighlight: Boolean,
    guaranteedCrit: Boolean,
    comboCount: Int,
    fury: Float,
    maxFury: Float,
    onAttack: () -> Unit,
    onSkill: (Int) -> Unit,
    onDash: () -> Unit,
    onParry: () -> Unit,
    onInteract: () -> Unit,
    onTargetCycle: () -> Unit,
    onFury: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s1Lbl = if (gamepad) "LB" else "1"
    val s2Lbl = if (gamepad) "RB" else "2"
    val s3Lbl = if (gamepad) "LT" else "3"
    val s4Lbl = if (gamepad) "RT" else GameI18n.t(lang, "btn_int")
    val tgtLbl = if (gamepad) "R3" else GameI18n.t(lang, "btn_tgt")
    val useLbl = if (gamepad) "Y" else GameI18n.t(lang, "btn_use")
    val pryLbl = if (gamepad) "X" else GameI18n.t(lang, "btn_par")
    val dgeLbl = if (gamepad) "B" else GameI18n.t(lang, "btn_dge")
    val ultLbl = if (gamepad) "L+R" else GameI18n.t(lang, "btn_ult")
    val furyRatio = (fury / maxFury.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val furyReady = furyRatio >= 0.999f
    val gap = if (isLandscape) 5.dp else 5.dp

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(gap),
        horizontalAlignment = Alignment.End,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FuryButton(
                ratio = furyRatio,
                ready = furyReady,
                label = ultLbl,
                onClick = onFury,
            )
            ClusterButton(heroClass.skill1Icon, s1Lbl, maxOf(skill1Cd, gcd), "skill_1_button") { onSkill(1) }
            ClusterButton(heroClass.skill2Icon, s2Lbl, maxOf(skill2Cd, gcd), "skill_2_button") { onSkill(2) }
            ClusterButton(heroClass.skill3Icon, s3Lbl, maxOf(skill3Cd, gcd), "skill_3_button") { onSkill(3) }
            ClusterButton(heroClass.skill4Icon, s4Lbl, maxOf(skill4Cd, gcd), "skill_4_button", Color(0xFFFFD863)) { onSkill(4) }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ClusterPixelButton(PixelIconId.UI_TARGET, tgtLbl, 0f, "target_cycle_button", Color(0xFF5DA9FF), onTargetCycle)
            ClusterPixelButton(PixelIconId.UI_HAND, useLbl, 0f, "interact_button", if (interactHighlight) Color(0xFF7BE082) else GoldBorder, onInteract)
            ClusterPixelButton(PixelIconId.UI_SHIELD, pryLbl, parryCd, "parry_button", if (parryActive) Color.White else Color(0xFFFFE699), onParry)
            ClusterPixelButton(PixelIconId.UI_DASH, dgeLbl, dashCd, "dash_button", GoldBorder, onDash)
            PrimaryAttackButton(
                comboCount = comboCount,
                guaranteedCrit = guaranteedCrit,
                critLabel = GameI18n.t(lang, "crit_ready"),
                gamepad = gamepad,
                sizeDp = if (isLandscape) 58.dp else 54.dp,
                textScale = textScale,
                onAttack = onAttack,
            )
        }
    }
}

@Composable
private fun PrimaryAttackButton(
    comboCount: Int,
    guaranteedCrit: Boolean,
    critLabel: String,
    gamepad: Boolean,
    sizeDp: Dp,
    textScale: Float,
    onAttack: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(sizeDp)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    if (guaranteedCrit) listOf(Color(0xFFFFC145), Color(0xFFB35314))
                    else listOf(Color(0xFFE0614A), Color(0xFF7D251B)),
                ),
            )
            .border(if (guaranteedCrit) 3.dp else 2.5.dp, if (guaranteedCrit) Color.White else GoldBright, CircleShape)
            .clickable(onClick = onAttack)
            .testTag("attack_button"),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            PixelIcon(PixelIconId.UI_SWORD, sizeDp = 22.dp)
            when {
                guaranteedCrit -> Text(critLabel, fontSize = (7.2f * textScale).sp, color = Color(0xFF1A1205), fontWeight = FontWeight.Black, fontFamily = JetBrainsMonoFontFamily)
                gamepad -> Text("A", fontSize = 8.sp, color = GoldBright, fontWeight = FontWeight.Black, fontFamily = JetBrainsMonoFontFamily)
                comboCount > 0 -> Text("x$comboCount", fontSize = 8.sp, color = GoldBright, fontWeight = FontWeight.Black, fontFamily = JetBrainsMonoFontFamily)
            }
        }
    }
}

@Composable
private fun ClusterButton(
    icon: String,
    sub: String,
    cooldown: Float,
    testTag: String,
    borderColor: Color = GoldPrimary.copy(alpha = 0.85f),
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color(0xCC121926))
            .border(1.8.dp, borderColor, CircleShape)
            .clickable(enabled = cooldown <= 0.05f, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(icon, fontSize = 16.sp)
            Text(sub, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = GoldBright, fontFamily = JetBrainsMonoFontFamily, lineHeight = 7.5.sp)
        }
        if (cooldown > 0.05f) {
            Box(modifier = Modifier.fillMaxSize().background(Color(0xBB080C12)), contentAlignment = Alignment.Center) {
                Text(String.format("%.1f", cooldown), color = TextCream, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMonoFontFamily, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun ClusterPixelButton(
    icon: PixelIconId,
    sub: String,
    cooldown: Float,
    testTag: String,
    borderColor: Color = GoldPrimary.copy(alpha = 0.85f),
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color(0xCC121926))
            .border(1.8.dp, borderColor, CircleShape)
            .clickable(enabled = cooldown <= 0.05f, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(1.dp)) {
            PixelIcon(icon, sizeDp = 18.dp)
            Text(sub, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = GoldBright, fontFamily = JetBrainsMonoFontFamily, lineHeight = 7.5.sp)
        }
        if (cooldown > 0.05f) {
            Box(modifier = Modifier.fillMaxSize().background(Color(0xBB080C12)), contentAlignment = Alignment.Center) {
                Text(String.format("%.1f", cooldown), color = TextCream, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMonoFontFamily, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun FuryButton(
    ratio: Float,
    ready: Boolean,
    label: String,
    onClick: () -> Unit,
) {
    val bgBrush = if (ready) {
        Brush.radialGradient(listOf(Color(0xFFFFE680), Color(0xFFC97B16)))
    } else {
        Brush.radialGradient(listOf(Color(0xCC241C0E), Color(0xCC12141A)))
    }
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(bgBrush)
            .border(if (ready) 2.6.dp else 1.5.dp, if (ready) Color.White else Color(0xFFA67C2E), CircleShape)
            .clickable(enabled = ready, onClick = onClick)
            .testTag("fury_ult_button"),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(1.dp)) {
            PixelIcon(PixelIconId.UI_FURY, sizeDp = 16.dp)
            Text(
                if (ready) label else "${(ratio * 100).toInt()}%",
                fontSize = 7.2.sp,
                fontWeight = FontWeight.Black,
                color = if (ready) Color(0xFF1A1002) else GoldBright,
                fontFamily = JetBrainsMonoFontFamily,
                lineHeight = 7.5.sp,
            )
        }
    }
}

