package com.example.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Canvas as ComposeCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

enum class PixelIconId {
    HELM, SHOULDERS, ARMOR_WHITE, CAPE,
    WEAPON_XIPHOS, WEAPON_SPEAR, WEAPON_AXE, WEAPON_BOW, WEAPON_STAFF, WEAPON_MACE,
    SHIELD, RING,
    TOOL_BOOTS, TOOL_MACE,
    MOUNT_HORSE, MOUNT_CHARIOT, MOUNT_PEGASUS,
    UI_TEMPLE, UI_DISENCHANT, UI_BAG, UI_CHAR, UI_SKILLS, UI_CRAFT, UI_MAP,
    UI_POTION, UI_TORCH, UI_BRAZIER, UI_TRAP, UI_HEARTH,
    UI_COIN, UI_OBOL, UI_EMBLEM,
    UI_SWORD, UI_SHIELD, UI_DASH, UI_FURY, UI_TARGET, UI_HAND,
}

/**
 * Offscreen-cached 16x16 Mediterranean Greek pixel-art icon bank rendered with FilterQuality.None.
 * Eliminates modern emojis from gear, hero/mounts, temple props, and HUD action slots.
 */
object PixelIconRenderer {
    private val cache = mutableMapOf<String, ImageBitmap>()

    private val basePalette = mapOf(
        'k' to 0xFF14110DL, // dark ink outline
        'g' to 0xFFF5C962L, // bright gold
        'G' to 0xFFB88424L, // deep bronze-gold
        'b' to 0xFFD2934AL, // bronze
        'B' to 0xFF8C5B29L, // shaded bronze
        'w' to 0xFFF7F3E8L, // white marble / chiton
        'W' to 0xFFD8CFC0L, // shaded white
        's' to 0xFFEAF0F7L, // steel highlight
        'S' to 0xFF8E9BB0L, // steel shade
        'r' to 0xFFD63B3BL, // crimson plume / cape
        'R' to 0xFF8C1E18L, // crimson shade
        'c' to 0xFF7FD4FFL, // celestial cyan
        'C' to 0xFF2878A8L, // deep cerulean
        'm' to 0xFFC27EFFL, // arcane amethyst
        'M' to 0xFF6B3AA6L, // arcane shade
        'o' to 0xFFFF8F24L, // flame orange
        'y' to 0xFFFFEC80L, // flame core yellow
        'e' to 0xFF56D4A7L, // healing emerald
        'E' to 0xFF2A7A5BL, // deep emerald
        't' to 0xFF6E4728L, // leather / wood
        'T' to 0xFF422618L, // dark wood
        'h' to 0xFF5DA9FFL, // sapphire
        'a' to 0xFFFFD863L, // amber coin
    )

    private fun spriteRows(id: PixelIconId): List<String> = when (id) {
        PixelIconId.HELM -> listOf(
            "......rrrr......",
            ".....rrRRrr.....",
            "....rrGGGGrr....",
            "...kggggggggk...",
            "..kgbbbbbbbbgk..",
            "..kbbBBBBBBbbk..",
            "..kbkbbkkbbkbk..",
            "..kbk..kk..kbk..",
            "..kbk..kk..kbk..",
            "...kbk....kbk...",
            "...kbk....kbk...",
            "....kk....kk....",
            "................",
            "................",
            "................",
            "................",
        )
        PixelIconId.SHOULDERS -> listOf(
            "................",
            "................",
            "..kkk......kkk..",
            ".kgggk....kgggk.",
            "kgbbbgk..kgbbbgk",
            "kbBBBGk..kGBBBbk",
            "kbBbbgk..kgbbBbk",
            ".kGbbk....kbbGk.",
            "..kkk......kkk..",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
        )
        PixelIconId.ARMOR_WHITE -> listOf(
            "...kkk....kkk...",
            "..kwWwk..kwWwk..",
            ".kwwggwwwwggwwk.",
            ".kwWWgwwwwgWWwk.",
            "..kwwwwwggwwwk..",
            "..kwwwwgWWwwwk..",
            "..kwwwgWWWWwwk..",
            "..kggGGGGGGggk..",
            "..kwwWWggWWwwk..",
            "..kwwWWwwWWwwk..",
            "..kggGGGGGGggk..",
            "..kwwWWwwWWwwk..",
            "..kWWwwWWwwWWk..",
            "...kkkkkkkkkk...",
            "................",
            "................",
        )
        PixelIconId.CAPE -> listOf(
            "....kkk..kkk....",
            "...kggk..kggk...",
            "...krrrrrrrrk...",
            "..krrRRRRRRrrk..",
            "..krRrRRRRrRrk..",
            ".krrRrRRRRrRrrk.",
            ".krrRrrrrrrRrrk.",
            ".krrRrrrrrrRrrk.",
            "krrRRrrrrrrRRrrk",
            "krrRRrrrrrrRRrrk",
            "krRRRrrrrrrRRRrK",
            "kggGGggggggGGggk",
            ".kkkkkkkkkkkkkk.",
            "................",
            "................",
            "................",
        )
        PixelIconId.WEAPON_XIPHOS -> listOf(
            "............kk..",
            "...........kssk.",
            "..........kssSk.",
            ".........kssSk..",
            "........kssSk...",
            ".......kssSk....",
            "......kssSk.....",
            "...k.kssSk......",
            "..kggksSk.......",
            "...kggGk........",
            "...kttggk.......",
            "..kTtk..k.......",
            ".kgGk...........",
            ".kkk............",
            "................",
            "................",
        )
        PixelIconId.WEAPON_SPEAR -> listOf(
            ".............kk.",
            "............ksk.",
            "...........ksSk.",
            "..........kSSk..",
            ".........kggk...",
            "........kttGk...",
            ".......kTtk.....",
            "......kTtk......",
            ".....kTtk.......",
            "....kTtk........",
            "...kTtk.........",
            "..kTtk..........",
            ".kTtk...........",
            ".kkk............",
            "................",
            "................",
        )
        PixelIconId.WEAPON_AXE -> listOf(
            "........kkkk....",
            "....kkkkssssk...",
            "...kssSstGGsSk..",
            "...ksSskttksSk..",
            "...kssSkTtkSSk..",
            "....kkk.kTtkk...",
            ".......kTtk.....",
            "......kTtk......",
            ".....kTtk.......",
            "....kTtk........",
            "...kggk.........",
            "..kggk..........",
            "...kk...........",
            "................",
            "................",
            "................",
        )
        PixelIconId.WEAPON_BOW -> listOf(
            "....kkk.........",
            "...kgGk.w.......",
            "..kgk...w.......",
            ".ktk....w.......",
            ".ktk....w..kk...",
            ".ktk...sssssSk..",
            ".ktk....w..kk...",
            ".ktk....w.......",
            "..kgk...w.......",
            "...kgGk.w.......",
            "....kkk.........",
            "................",
            "................",
            "................",
            "................",
            "................",
        )
        PixelIconId.WEAPON_STAFF -> listOf(
            "..........kkkk..",
            ".........kcccck.",
            "........kcCCcck.",
            "........kcgGck..",
            ".........kGGk...",
            "........kggk....",
            ".......kTtk.....",
            "......kTtk......",
            ".....kTtk.......",
            "....kTtk........",
            "...kTtk.........",
            "..kggk..........",
            "..kkk...........",
            "................",
            "................",
            "................",
        )
        PixelIconId.WEAPON_MACE, PixelIconId.TOOL_MACE -> listOf(
            "......kkkkkkk...",
            ".....kbbgGgbbk..",
            ".....kbBBBBbbk..",
            ".....kbbgGgbbk..",
            ".....kBBBBBBBk..",
            "......kkTTtkk...",
            ".......kTtk.....",
            "......kTtk......",
            ".....kTtk.......",
            "....kTtk........",
            "...kggk.........",
            "..kGGk..........",
            "...kk...........",
            "................",
            "................",
            "................",
        )
        PixelIconId.SHIELD -> listOf(
            "....kkkkkkkk....",
            "..kkggggggggkk..",
            ".kgbbbbbbbbbbgk.",
            ".kgbBBBBBBBBbgk.",
            "kgbBBggggggBBbgk",
            "kgbBBgGGGGgBBbgk",
            "kgbBBggGGggBBbgk",
            "kgbBBgGGGGgBBbgk",
            "kgbBBggggggBBbgk",
            ".kgbBBBBBBBBbgk.",
            ".kgbbbbbbbbbbgk.",
            "..kkggggggggkk..",
            "....kkkkkkkk....",
            "................",
            "................",
            "................",
        )
        PixelIconId.RING -> listOf(
            "................",
            "......kkkk......",
            ".....kcccck.....",
            "....kcCCccck....",
            "....kggggggk....",
            "...kgk....kgk...",
            "..kgk......kgk..",
            "..kgk......kgk..",
            "..kGk......kGk..",
            "...kGk....kGk...",
            "....kGGGGGGk....",
            ".....kkkkkk.....",
            "................",
            "................",
            "................",
            "................",
        )
        PixelIconId.TOOL_BOOTS -> listOf(
            ".......ww.ww....",
            "......wWWwWWw...",
            ".....wWWkggk....",
            ".....wWkgbbk....",
            "......kggbbk....",
            "......kgbBBk....",
            ".....kbbBBBbk...",
            "...kkbbbbbbbbk..",
            "..kbbBBBBBBBBk..",
            "..kggggggggggk..",
            "..kTTTTTTTTTTk..",
            "...kkkkkkkkkk...",
            "................",
            "................",
            "................",
            "................",
        )
        PixelIconId.MOUNT_HORSE -> listOf(
            "........kkk.....",
            ".......kgggk....",
            "......ktGGttk...",
            ".....kttTttttk..",
            "...kkktttttttk..",
            "..kttttttttgk...",
            ".kttTttttttgk...",
            ".kTttttttttk....",
            "..ktk.ktk.ktk...",
            "..ktk.ktk.ktk...",
            "..kGk.kGk.kGk...",
            "...kk..kk..kk...",
            "................",
            "................",
            "................",
            "................",
        )
        PixelIconId.MOUNT_CHARIOT -> listOf(
            "................",
            "....kkkkkkk.....",
            "...kgggggggk....",
            "..kgbbbbbBBgk...",
            "..kgbGGGGGBgk...",
            "..kgbBBBBBBgk...",
            ".kkggggggggggk..",
            "ktggGGttttGGgtk.",
            "kttkkttttttkkttk",
            "kTtkkgkkkkggkTtk",
            ".kkk..kkkk..kkk.",
            "................",
            "................",
            "................",
            "................",
            "................",
        )
        PixelIconId.MOUNT_PEGASUS -> listOf(
            ".www...kkkk.....",
            "wWWww.kggggk....",
            "wWwwWkwwggwwk...",
            ".wwwWWwwWWwwk...",
            "..kwwwwwwwwgk...",
            "..kwWWwwwwwwk...",
            "..kwWWwwwwwk....",
            "...kwk.kwk.kwk..",
            "...kwk.kwk.kwk..",
            "...kck.kck.kck..",
            "....kk..kk..kk..",
            "................",
            "................",
            "................",
            "................",
            "................",
        )
        PixelIconId.UI_TEMPLE -> listOf(
            ".......kk.......",
            ".....kkggkk.....",
            "...kkwwwwwwkk...",
            ".kkggggggggggkk.",
            "..kwwWWwwWWwwk..",
            "..kww..ww..wwk..",
            "..kww..oo..wwk..",
            "..kww..yy..wwk..",
            "..kww..ww..wwk..",
            ".kkWWWWWWWWWWkk.",
            "kggggggggggggggk",
            "kWWWWWWWWWWWWWWk",
            ".kkkkkkkkkkkkkk.",
            "................",
            "................",
            "................",
        )
        PixelIconId.UI_DISENCHANT -> listOf(
            ".......kk.......",
            "......kmmk......",
            ".....kmmMmk.....",
            "....kmMMmmmk....",
            "....kMmmmmMk....",
            ".....kmMMmk.....",
            "..kk..kggk..kk..",
            "..kggkTTTTkggk..",
            "...kgTTTTTTgk...",
            "...kttttttttk...",
            "....kkkkkkkk....",
            "................",
            "................",
            "................",
            "................",
            "................",
        )
        PixelIconId.UI_BAG -> listOf(
            ".....kkkkkk.....",
            "....kttGGttk....",
            "...kttttttttk...",
            "..kttggggggttk..",
            "..kttTttTtTttk..",
            ".kttTTggggTTttk.",
            ".kttTTtGGtTTttk.",
            ".kttTTTTTTTTttk.",
            ".kttTTTTTTTTttk.",
            "..kTTTTTTTTTTk..",
            "...kkkkkkkkkk...",
            "................",
            "................",
            "................",
            "................",
            "................",
        )
        PixelIconId.UI_CHAR -> listOf(
            ".....kkkkkk.....",
            "....kggggggk....",
            "....kwwWWwwk....",
            "....kwkwwkwk....",
            ".....kwwwwk.....",
            "...kkggwwggkk...",
            "..kwwWWggWWwwk..",
            "..kwwWWwwWWwwk..",
            "..kggGGGGGGggk..",
            "..kwwWWwwWWwwk..",
            "...kkkkkkkkkk...",
            "................",
            "................",
            "................",
            "................",
            "................",
        )
        PixelIconId.UI_SKILLS, PixelIconId.UI_FURY -> listOf(
            ".......kkk......",
            "......kgyyk.....",
            ".....kgyyk......",
            "....kgyyyyk.....",
            "...kggggyygk....",
            ".......kgyk.....",
            "......kgyk......",
            ".....kggk.......",
            "....kgGk........",
            "...kGk..........",
            "...kk...........",
            "................",
            "................",
            "................",
            "................",
            "................",
        )
        PixelIconId.UI_CRAFT -> listOf(
            "....kkkkkk......",
            "...kssSSssk.....",
            "...kSSssSSk.....",
            "....kkTTtkk.....",
            "......kTtk......",
            ".....kTtk.......",
            "...kkgggkk......",
            "..kggGGGGGgk....",
            "...kSSSSSSk.....",
            "..kSSSSSSSSk....",
            "..kkkkkkkkkk....",
            "................",
            "................",
            "................",
            "................",
            "................",
        )
        PixelIconId.UI_MAP -> listOf(
            "................",
            ".kkk.kkkkk.kkk..",
            "kwWwkWwwwWkWwwk.",
            "kwgwkweEEwkWrok.",
            "kwWWkweEEwkWwWk.",
            "kwWwkWwwwWkWwwk.",
            "kwWWkwCCCwkWwWk.",
            "kwWwkWCCCWkWwwk.",
            "kWWwkWwwwWkWWwk.",
            ".kkk.kkkkk.kkk..",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
        )
        PixelIconId.UI_POTION -> listOf(
            "......kkkk......",
            "......kttk......",
            ".....kggggk.....",
            "......kwwk......",
            ".....keeeeek....",
            "....keEEEEeek...",
            "...keEeeyyeek...",
            "...keEEEEEEek...",
            "...keEEEEEEek...",
            "....kEEEEEEk....",
            ".....kkkkkk.....",
            "................",
            "................",
            "................",
            "................",
            "................",
        )
        PixelIconId.UI_TORCH -> listOf(
            ".......oo.......",
            "......oyyo......",
            ".....ooyyoo.....",
            "......oooo......",
            ".....kggggk.....",
            ".....kGGGGk.....",
            "......kttk......",
            "......kTtk......",
            "......kTtk......",
            "......kTtk......",
            "......kggk......",
            ".......kk.......",
            "................",
            "................",
            "................",
            "................",
        )
        PixelIconId.UI_BRAZIER -> listOf(
            ".......ee.......",
            "......eyye......",
            ".....eeyyee.....",
            "....kggggggk....",
            "...kgbBBBBbgk...",
            "....kBBBBBBk....",
            ".....kTTTTk.....",
            ".....kTttTk.....",
            "....kggGGggk....",
            "....kkkkkkkk....",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
        )
        PixelIconId.UI_TRAP -> listOf(
            "................",
            "................",
            "..k...k...k...k.",
            ".ksk.ksk.ksk.ksk",
            ".kSk.kSk.kSk.kSk",
            "kSSSSSSSSSSSSSSk",
            "ksSSSSgGGgSSSSsk",
            "kSSSSSSSSSSSSSSk",
            ".kkkkkkkkkkkkkk.",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
        )
        PixelIconId.UI_HEARTH -> listOf(
            "......kkkk......",
            "....kkcccckk....",
            "...kcCCwwCCck...",
            "..kcCwwwwwwCck..",
            "..kcCwwhhwwCck..",
            "..kcCwwhhwwCck..",
            "...kcCCwwCCck...",
            "....kkCCCCkk....",
            ".....kggggk.....",
            "......kkkk......",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
        )
        PixelIconId.UI_COIN -> listOf(
            "....kkkkkk......",
            "..kkggggggkk....",
            ".kgGGaaaaGGgk...",
            ".kgGaGGGGaGgk...",
            ".kgGaGaaGaGgk...",
            ".kgGaGGGGaGgk...",
            ".kgGGaaaaGGgk...",
            "..kkggggggkk....",
            "....kkkkkk......",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
        )
        PixelIconId.UI_OBOL -> listOf(
            "....kkkkkk......",
            "..kksssssskk....",
            ".ksSSggggSSsk...",
            ".ksSgGGGGgSsk...",
            ".ksSggGGggSsk...",
            ".ksSgGGGGgSsk...",
            ".ksSSggggSSsk...",
            "..kksssssskk....",
            "....kkkkkk......",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
        )
        PixelIconId.UI_EMBLEM -> listOf(
            "...kkkkkkkkkk...",
            "..kggggggggggk..",
            "..kgrRRRRRRrgk..",
            "..kgrRggggRrgk..",
            "..kgrRgGGgRrgk..",
            "...kgrRRRRrgk...",
            "....kgGGGGgk....",
            ".....kgGGgk.....",
            "......kggk......",
            ".......kk.......",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
        )
        PixelIconId.UI_SWORD -> spriteRows(PixelIconId.WEAPON_XIPHOS)
        PixelIconId.UI_SHIELD -> spriteRows(PixelIconId.SHIELD)
        PixelIconId.UI_DASH -> listOf(
            "................",
            "....wwwww.......",
            "..wWWwwwwww.....",
            "......ccccccc...",
            "..wwccCCcccccw..",
            "....wwcccCCww...",
            "..wwwwwcccccc...",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
        )
        PixelIconId.UI_TARGET -> listOf(
            "....kkkkkkkk....",
            "..kkrRRRRRRrkk..",
            ".krRwwwwwwwwRrk.",
            ".krRwRRRRRRwRrk.",
            "krRwRwwwwwwRwRrk",
            "krRwRwggggwRwRrk",
            "krRwRwwwwwwRwRrk",
            ".krRwRRRRRRwRrk.",
            ".krRwwwwwwwwRrk.",
            "..kkrRRRRRRrkk..",
            "....kkkkkkkk....",
            "................",
            "................",
            "................",
            "................",
            "................",
        )
        PixelIconId.UI_HAND -> listOf(
            "....kk.kk.kk....",
            "...kwwkwwkwwk...",
            "...kwwkwwkwwk...",
            ".kkkwwkwwkwwk...",
            "kwwkwwwwwwwwk...",
            "kwwkwwWWwwwwk...",
            ".kwwwwWWwwwwk...",
            "..kwwwWWwwwk....",
            "...kwwwwwwk.....",
            "....kggggk......",
            ".....kkkk.......",
            "................",
            "................",
            "................",
            "................",
            "................",
        )
    }

    fun getBitmap(id: PixelIconId, tintHex: Long? = null): ImageBitmap {
        val key = if (tintHex != null) "${id.name}_$tintHex" else id.name
        cache[key]?.let { return it }
        val rows = spriteRows(id)
        val h = rows.size
        val w = rows.maxOf { it.length }
        val bmp = ImageBitmap(w, h)
        val canvas = ComposeCanvas(bmp)
        val paint = Paint()
        for (y in 0 until h) {
            val row = rows[y]
            for (x in 0 until row.length) {
                val ch = row[x]
                if (ch == '.') continue
                val base = basePalette[ch] ?: basePalette[ch.lowercaseChar()] ?: 0xFFFF00FFL
                val finalHex = if (tintHex != null && (ch == 'b' || ch == 'B' || ch == 'w' || ch == 'r')) {
                    blendColor(base, tintHex, 0.35f)
                } else base
                paint.color = Color(finalHex)
                canvas.drawRect(x.toFloat(), y.toFloat(), (x + 1).toFloat(), (y + 1).toFloat(), paint)
            }
        }
        cache[key] = bmp
        return bmp
    }

    private fun blendColor(a: Long, b: Long, t: Float): Long {
        val r = (((a ushr 16) and 0xFF) * (1f - t) + ((b ushr 16) and 0xFF) * t).toLong().coerceIn(0, 255)
        val g = (((a ushr 8) and 0xFF) * (1f - t) + ((b ushr 8) and 0xFF) * t).toLong().coerceIn(0, 255)
        val bl = ((a and 0xFF) * (1f - t) + (b and 0xFF) * t).toLong().coerceIn(0, 255)
        return 0xFF000000L or (r shl 16) or (g shl 8) or bl
    }

    fun DrawScope.drawPixelIcon(id: PixelIconId, tintHex: Long? = null) {
        val bmp = getBitmap(id, tintHex)
        drawImage(
            image = bmp,
            dstOffset = IntOffset.Zero,
            dstSize = IntSize(size.width.roundToInt().coerceAtLeast(1), size.height.roundToInt().coerceAtLeast(1)),
            filterQuality = FilterQuality.None,
        )
    }

    fun iconForSlot(slot: EquipSlot): PixelIconId = when (slot) {
        EquipSlot.HELM -> PixelIconId.HELM
        EquipSlot.SHOULDERS -> PixelIconId.SHOULDERS
        EquipSlot.ARMOR -> PixelIconId.ARMOR_WHITE
        EquipSlot.CAPE -> PixelIconId.CAPE
        EquipSlot.WEAPON -> PixelIconId.WEAPON_XIPHOS
        EquipSlot.SHIELD -> PixelIconId.SHIELD
        EquipSlot.AMULET -> PixelIconId.RING
    }

    fun iconForItem(def: ItemDef): PixelIconId {
        val id = def.id.lowercase()
        return when (def.slot) {
            EquipSlot.WEAPON -> when {
                id.contains("lanza") || id.contains("tridente") -> PixelIconId.WEAPON_SPEAR
                id.contains("hacha") -> PixelIconId.WEAPON_AXE
                id.contains("arco") -> PixelIconId.WEAPON_BOW
                id.contains("baculo") || id.contains("cetro") || id.contains("rayo") -> PixelIconId.WEAPON_STAFF
                id.contains("martillo") || id.contains("maza") -> PixelIconId.WEAPON_MACE
                else -> PixelIconId.WEAPON_XIPHOS
            }
            else -> iconForSlot(def.slot)
        }
    }

    fun iconForMount(m: MountType): PixelIconId = when (m) {
        MountType.WARHORSE -> PixelIconId.MOUNT_HORSE
        MountType.CHARIOT -> PixelIconId.MOUNT_CHARIOT
        MountType.PEGASUS -> PixelIconId.MOUNT_PEGASUS
        MountType.NONE -> PixelIconId.TOOL_BOOTS
    }
}

@Composable
fun PixelIcon(
    id: PixelIconId,
    sizeDp: Dp = 20.dp,
    tintHex: Long? = null,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(sizeDp)) {
        with(PixelIconRenderer) {
            drawPixelIcon(id, tintHex)
        }
    }
}
