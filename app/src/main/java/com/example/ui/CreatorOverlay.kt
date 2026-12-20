package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.DeityPatron
import com.example.game.GameCatalog
import com.example.game.GameI18n
import com.example.game.GameLanguage
import com.example.game.GenderBuild
import com.example.game.HeroAppearance
import com.example.game.HeroClass
import com.example.game.PixelArtRenderer.renderHeroSprite
import com.example.ui.theme.BgDeep
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBorderDim
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.PanelBg
import com.example.ui.theme.PanelCard
import com.example.ui.theme.PanelInset
import com.example.ui.theme.TextCream
import com.example.ui.theme.TextMuted

@Composable
fun CreatorOverlay(
    hasSave: Boolean,
    savedName: String,
    savedLevel: Int,
    language: GameLanguage = GameLanguage.ES,
    onChangeLanguage: (GameLanguage) -> Unit = {},
    onStartNew: (String, HeroClass, HeroAppearance) -> Unit,
    onContinue: () -> Unit,
) {
    var heroName by remember { mutableStateOf("Perseo") }
    var selectedClass by remember { mutableStateOf(HeroClass.HOPLITA) }
    var appearance by remember { mutableStateOf(HeroAppearance()) }

    val transition = rememberInfiniteTransition(label = "hero_idle")
    val walkPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "idle_phase",
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_olympus_backdrop),
            contentDescription = GameI18n.t(language, "backdrop_desc"),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0x88090D14), Color(0xBB090D14), Color(0xDD090D14)))),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = GameI18n.t(language, "app_title"),
                        fontFamily = CinzelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp,
                        color = GoldBright,
                        letterSpacing = 1.4.sp,
                    )
                    Text(GameI18n.t(language, "app_subtitle"), fontSize = 11.sp, color = GoldPrimary, fontWeight = FontWeight.SemiBold)
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(PanelBg)
                        .border(1.5.dp, GoldPrimary, RoundedCornerShape(99.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    GameLanguage.entries.forEach { gl ->
                        val sel = gl == language
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(99.dp))
                                .background(if (sel) GoldPrimary else Color.Transparent)
                                .clickable { onChangeLanguage(gl) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("creator_lang_${gl.code}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(gl.code.uppercase(), color = if (sel) BgDeep else TextCream, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(PanelBg)
                    .border(2.dp, GoldBorder, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Hero Preview + Name
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(112.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.radialGradient(listOf(Color(0xFF334962), Color(0xFF111822))))
                            .border(2.dp, GoldPrimary, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            renderHeroSprite(
                                center = Offset(size.width / 2f, size.height * 0.66f),
                                scale = 2.85f,
                                appearance = appearance,
                                heroClass = selectedClass,
                                facingX = 0.25f,
                                facingY = 0.6f,
                                walkPhase = walkPhase,
                                attackSwing = 0f,
                                shieldActive = selectedClass == HeroClass.HOPLITA,
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(GameI18n.t(language, "hero_name_label"), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
                        OutlinedTextField(
                            value = heroName,
                            onValueChange = { if (it.length <= 18) heroName = it },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldBright,
                                unfocusedBorderColor = GoldBorderDim,
                                focusedTextColor = TextCream,
                                unfocusedTextColor = TextCream,
                                focusedContainerColor = PanelInset,
                                unfocusedContainerColor = PanelInset,
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("hero_name_input"),
                        )
                        Text(
                            text = "${GameI18n.heroClassName(language, selectedClass)} · HP ${selectedClass.baseHp + appearance.deity.hpBonus} · MP ${selectedClass.baseMp + appearance.deity.mpBonus} · ${GameI18n.t(language, "abbr_atk")} ${selectedClass.baseAtk + appearance.deity.atkBonus}",
                            fontSize = 10.sp,
                            color = TextMuted,
                        )
                    }
                }

                // Class selector (5 solo classes)
                Text(GameI18n.t(language, "class_section"), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    HeroClass.entries.forEach { cls ->
                        val selected = cls == selectedClass
                        Column(
                            modifier = Modifier
                                .widthIn(min = 112.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) Color(0xFF26334A) else PanelCard)
                                .border(if (selected) 2.dp else 1.dp, if (selected) GoldBright else GoldBorderDim, RoundedCornerShape(10.dp))
                                .clickable { selectedClass = cls }
                                .padding(9.dp)
                                .testTag("class_card_${cls.name.lowercase()}"),
                        ) {
                            Text("${cls.skill1Icon} ${GameI18n.heroClassName(language, cls)}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = GoldBright)
                            Text(GameI18n.heroClassRole(language, cls), fontSize = 9.5.sp, color = Color(0xFF7BE082), fontWeight = FontWeight.Bold)
                            Text(GameI18n.heroClassTitle(language, cls), fontSize = 9.sp, color = TextMuted)
                        }
                    }
                }
                Text(GameI18n.heroClassDesc(language, selectedClass), fontSize = 11.sp, color = TextMuted)

                // Deity Patron
                Text(GameI18n.t(language, "deity_section"), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DeityPatron.entries.forEach { deity ->
                        val sel = appearance.deity == deity
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (sel) Color(0xFF2A364F) else PanelCard)
                                .border(if (sel) 1.5.dp else 1.dp, if (sel) GoldBright else GoldBorderDim, RoundedCornerShape(8.dp))
                                .clickable { appearance = appearance.copy(deity = deity) }
                                .padding(horizontal = 9.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("${deity.icon} ${GameI18n.deityName(language, deity)}", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = GoldBright)
                            Text(deity.bonusLabel, fontSize = 8.5.sp, color = TextMuted)
                        }
                    }
                }

                // Build / Porte
                Text(GameI18n.t(language, "build_section"), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GenderBuild.entries.forEach { b ->
                        val sel = appearance.build == b
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (sel) Color(0xFF2A364F) else PanelCard)
                                .border(1.5.dp, if (sel) GoldBright else GoldBorderDim, RoundedCornerShape(8.dp))
                                .clickable { appearance = appearance.copy(build = b) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(GameI18n.buildLabel(language, b), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextCream)
                        }
                    }
                }

                // Color Swatches
                SwatchRow(GameI18n.t(language, "swatch_skin"), GameCatalog.SKIN_SWATCHES, appearance.skinColorHex) { appearance = appearance.copy(skinColorHex = it) }
                SwatchRow(GameI18n.t(language, "swatch_tunic"), GameCatalog.TUNIC_SWATCHES, appearance.tunicColorHex) { appearance = appearance.copy(tunicColorHex = it) }
                SwatchRow(GameI18n.t(language, "swatch_cape"), GameCatalog.CAPE_SWATCHES, appearance.capeColorHex) { appearance = appearance.copy(capeColorHex = it) }
                SwatchRow(GameI18n.t(language, "swatch_hair"), GameCatalog.HAIR_SWATCHES, appearance.hairColorHex) { appearance = appearance.copy(hairColorHex = it) }
                SwatchRow(GameI18n.t(language, "swatch_eye"), GameCatalog.EYE_SWATCHES, appearance.eyeColorHex) { appearance = appearance.copy(eyeColorHex = it) }

                Spacer(modifier = Modifier.height(2.dp))

                if (hasSave) {
                    Button(
                        onClick = onContinue,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E6F4E), contentColor = TextCream),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).border(1.5.dp, Color(0xFF7BE082), RoundedCornerShape(10.dp)).testTag("continue_game_button"),
                    ) {
                        Text(GameI18n.t(language, "continue_as", savedName, savedLevel), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }

                Button(
                    onClick = { onStartNew(heroName, selectedClass, appearance) },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = BgDeep),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("start_game_button"),
                ) {
                    Text(
                        text = if (hasSave) GameI18n.t(language, "create_new_legend") else GameI18n.t(language, "start_odyssey"),
                        fontFamily = CinzelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun SwatchRow(label: String, swatches: List<Long>, selectedHex: Long, onSelect: (Long) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = GoldPrimary, modifier = Modifier.widthIn(min = 58.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
            swatches.forEach { hex ->
                val selected = hex == selectedHex
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(28.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(Color(hex))
                        .border(if (selected) 2.5.dp else 1.dp, if (selected) Color.White else GoldBorderDim, RoundedCornerShape(7.dp))
                        .clickable { onSelect(hex) },
                )
            }
        }
    }
}
