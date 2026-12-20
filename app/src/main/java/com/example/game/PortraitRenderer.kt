package com.example.game

import androidx.compose.ui.graphics.Canvas as ComposeCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt

/**
 * Offscreen-cached matrix pixel-art portraits for key NPCs (Casandra, Dorón, Hefesto, Circe, etc.)
 * with animated talking mouth frame for classic RPG bottom dialogue panels.
 */
object PortraitRenderer {
    private val cache = mutableMapOf<String, ImageBitmap>()

    private fun bake(key: String, rows: List<String>, palette: Map<Char, Long>): ImageBitmap {
        cache[key]?.let { return it }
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
                paint.color = Color(palette[ch] ?: 0xFFFF00FFL)
                canvas.drawRect(x.toFloat(), y.toFloat(), (x + 1).toFloat(), (y + 1).toFloat(), paint)
            }
        }
        cache[key] = bmp
        return bmp
    }

    fun getPortrait(npcId: String, tunicHex: Long, hairHex: Long, talking: Boolean): ImageBitmap {
        val mChar = if (talking) 'o' else 'm'
        val key = "${npcId}_${tunicHex}_${hairHex}_$mChar"
        cache[key]?.let { return it }

        val rows = when (npcId) {
            "casandra" -> listOf(
                ".....GGGGGG.....",
                "....GhhGGhhG....",
                "...hhHHHHHHhh...",
                "..hhHssssssHhh..",
                "..hHsseeeessHh..",
                "..hHssseesssHh..",
                "..hHssssssssHh..",
                "..hHsss${mChar}${mChar}sssHh..",
                "...HssssssssH...",
                "...hh.ssss.hh...",
                "..GGttTTTttGG...",
                ".gGGtTTTTTTtGGg.",
                ".ttttTgGGgTtttt.",
                ".ttttTTTTTTtttt.",
                "tttttTTTTTTttttt",
                "tttttTTTTTTttttt",
            )
            "doron", "hefesto" -> listOf(
                "....hhhhhhh.....",
                "...hHHHHHHHh....",
                "..hHsssssssHh...",
                "..Hssbbssbbss...",
                "..Hssseessess...",
                "..Hssssssssss...",
                "..Hssbbbbbbss...",
                "...bbbs${mChar}${mChar}sbbb...",
                "...bbbbbbbbbb...",
                "..bb.ssssss.bb..",
                ".GGbbTTTTbbGG...",
                "gGGGtTTTTtGGGg..",
                "ttttTTGGTTtttt..",
                "ttttTTTTTTtttt..",
                "ttttTTTTTTtttt..",
                "ttttTTTTTTtttt..",
            )
            "circe", "lira" -> listOf(
                "....gggggggg....",
                "...gHHHHHHHHg...",
                "..HHhHHHHHHhHH..",
                "..HHssssssssHH..",
                "..HhsseeeesshH..",
                "..HhssseessshH..",
                "..HhssssssssHH..",
                "..HHsss${mChar}${mChar}sssHH..",
                "...HssssssssH...",
                "...h..ssss..h...",
                "..GGtTTTTTTtGG..",
                ".gGGtTggggTtGGg.",
                ".ttttTTTTTTtttt.",
                ".ttttTGGGGttttt.",
                "tttttTTTTTTttttt",
                "tttttTTTTTTttttt",
            )
            else -> listOf(
                ".....rrrrrr.....",
                "....rrRRRRrr....",
                "...GGGhhhhGGG...",
                "..GGssssssssGG..",
                "..GGsseeeessGG..",
                "..GGssssssssGG..",
                "...GssssssssG...",
                "...Gsss${mChar}${mChar}sssG...",
                "....ssssssss....",
                ".....ssssss.....",
                "..GGtTTTTTTtGG..",
                ".gGGtTTGGTTtGGg.",
                ".ttttTTTTTTtttt.",
                ".ttttTTTTTTtttt.",
                "tttttTTTTTTttttt",
                "tttttTTTTTTttttt",
            )
        }

        val palette = mapOf(
            'H' to hairHex,
            'h' to darken(hairHex, 0.72f),
            's' to 0xFFEBC9A7,
            'e' to 0xFF1A140C,
            'm' to 0xFF9E5A4E,
            'o' to 0xFF5A2018,
            'b' to darken(hairHex, 0.85f),
            'T' to tunicHex,
            't' to darken(tunicHex, 0.82f),
            'G' to 0xFFF5C962,
            'g' to 0xFFB88424,
            'r' to 0xFFC93228,
            'R' to 0xFF8C1E18,
        )
        return bake(key, rows, palette)
    }

    private fun darken(hex: Long, f: Float): Long {
        val a = (hex ushr 24) and 0xFF
        val r = (((hex ushr 16) and 0xFF) * f).toLong().coerceIn(0, 255)
        val g = (((hex ushr 8) and 0xFF) * f).toLong().coerceIn(0, 255)
        val b = ((hex and 0xFF) * f).toLong().coerceIn(0, 255)
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }

    fun DrawScope.drawNpcPortrait(npcId: String, tunicHex: Long, hairHex: Long, talking: Boolean) {
        val bmp = getPortrait(npcId, tunicHex, hairHex, talking)
        drawImage(
            image = bmp,
            dstOffset = IntOffset.Zero,
            dstSize = IntSize(size.width.roundToInt().coerceAtLeast(1), size.height.roundToInt().coerceAtLeast(1)),
            filterQuality = FilterQuality.None,
        )
    }
}
