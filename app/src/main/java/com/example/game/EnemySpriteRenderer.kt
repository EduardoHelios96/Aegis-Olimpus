package com.example.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas as ComposeCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Offscreen-cached, matrix-driven pixel-art renderer for every mythological creature & boss.
 * Uses FilterQuality.None so sprites remain razor-sharp on mobile portrait and Bestiary cards.
 */
object EnemySpriteRenderer {

    private const val MAX_CACHE_ENTRIES = 96
    private val spriteCache = object : LinkedHashMap<String, ImageBitmap>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ImageBitmap>?): Boolean =
            size > MAX_CACHE_ENTRIES
    }

    private fun outlineMask(grid: Array<CharArray>): Array<BooleanArray> {
        val h = grid.size
        val w = grid[0].size
        val out = Array(h) { BooleanArray(w) }
        for (y in 0 until h) for (x in 0 until w) {
            if (grid[y][x] != '.') continue
            var near = false
            for (dy in -1..1) for (dx in -1..1) {
                if (abs(dx) + abs(dy) != 1) continue
                val nx = x + dx
                val ny = y + dy
                if (ny in 0 until h && nx in 0 until w && grid[ny][nx] != '.') {
                    near = true
                }
            }
            out[y][x] = near
        }
        return out
    }

    private fun bakeMatrix(
        key: String,
        rows: List<String>,
        palette: Map<Char, Long>,
    ): ImageBitmap {
        spriteCache[key]?.let { return it }
        val h = rows.size
        val w = rows.maxOf { it.length }
        val grid = Array(h) { y -> CharArray(w) { x -> rows[y].getOrElse(x) { '.' } } }
        val outlines = outlineMask(grid)
        val bmp = ImageBitmap(w, h)
        val c = ComposeCanvas(bmp)
        val paint = Paint()
        val outlineColor = Color(0xFF14100C)

        for (y in 0 until h) {
            for (x in 0 until w) {
                val ch = grid[y][x]
                if (ch != '.') {
                    val col = palette[ch] ?: 0xFFFF00FFL
                    paint.color = Color(col)
                    c.drawRect(x.toFloat(), y.toFloat(), (x + 1).toFloat(), (y + 1).toFloat(), paint)
                } else if (outlines[y][x]) {
                    paint.color = outlineColor
                    c.drawRect(x.toFloat(), y.toFloat(), (x + 1).toFloat(), (y + 1).toFloat(), paint)
                }
            }
        }
        spriteCache[key] = bmp
        return bmp
    }

    private fun getSpriteFrame(kind: EnemyKind, frame: Int): ImageBitmap {
        val f = frame and 1
        val key = "${kind.name}_$f"
        spriteCache[key]?.let { return it }

        val (rows, palette) = when (kind) {
            EnemyKind.SATYR -> Pair(
                if (f == 0) listOf(
                    "....H..H........",
                    "...hHhhHh...w...",
                    "....ssss....w...",
                    "...seeees...w...",
                    "...sbbbbs..w....",
                    "....tttt...w....",
                    "...ttggtt.w.....",
                    "...t.tt.tw......",
                    "....ffff.w......",
                    "...ff..ff.......",
                    "...ff..ff.......",
                    "...f....f.......",
                    "..kk....kk......",
                    "................",
                ) else listOf(
                    "....H..H........",
                    "...hHhhHh....w..",
                    "....ssss.....w..",
                    "...seeees...w...",
                    "...sbbbbs..w....",
                    "....tttt..w.....",
                    "...ttggtt.w.....",
                    "...t.tt.tw......",
                    "....ffff.w......",
                    "..ff...ff.......",
                    "..ff....ff......",
                    "..f......f......",
                    ".kk......kk.....",
                    "................",
                ),
                mapOf(
                    'H' to 0xFFD9C7A3, 'h' to 0xFF8C7352, 's' to 0xFFD9A67E,
                    'e' to 0xFFFFE699, 'b' to 0xFF5A3821, 't' to 0xFFC78F65,
                    'g' to 0xFF8C6239, 'f' to 0xFF6B4628, 'k' to 0xFF2B2118,
                    'w' to 0xFF7D5029,
                ),
            )

            EnemyKind.SKELETON_HOPLITE -> Pair(
                if (f == 0) listOf(
                    "......rr........",
                    ".....rrrr...S...",
                    "....bbbbbb..S...",
                    "....b.bb.b..S...",
                    ".....bbbb...S...",
                    "..GG..ww..wwS...",
                    ".GggGwwww.w.S...",
                    ".GggG.ww..w.S...",
                    ".GggG.ww..w.S...",
                    "..GG.w..w...S...",
                    ".....w..w...S...",
                    ".....w..w...S...",
                    "....ww..ww......",
                    "................",
                ) else listOf(
                    "......rr...S....",
                    ".....rrrr..S....",
                    "....bbbbbb.S....",
                    "....b.bb.b.S....",
                    ".....bbbb..S....",
                    "..GG..ww..wwS...",
                    ".GggGwwww.w.S...",
                    ".GggG.ww..w.S...",
                    ".GggG.ww..w.S...",
                    "..GG.w..w...S...",
                    "....w...w...S...",
                    "...w.....w..S...",
                    "..ww.....ww.....",
                    "................",
                ),
                mapOf(
                    'r' to 0xFFC73832, 'b' to 0xFFEAE2CE, 'w' to 0xFFD4CBB4,
                    'G' to 0xFFC99B3B, 'g' to 0xFF6E5734, 'S' to 0xFFB8BEC9,
                ),
            )

            EnemyKind.CENTAUR -> Pair(
                if (f == 0) listOf(
                    "...........hh...",
                    "..........ssss..",
                    "..........seeb..",
                    "..........tttt..",
                    "........b.ttttt.",
                    "........bBtt.tB.",
                    "........b.tt..B.",
                    "...ccccccccc.B..",
                    "..ccccccccccb...",
                    ".tccc...cccc....",
                    ".t.cc...cc.c....",
                    "...c.....c..c...",
                    "...k.....k..k...",
                    "................",
                ) else listOf(
                    "...........hh...",
                    "..........ssss..",
                    "..........seeb..",
                    "..........tttt..",
                    "........b.ttttt.",
                    "........bBtt.tB.",
                    "........b.tt..B.",
                    "...ccccccccc.B..",
                    "..ccccccccccb...",
                    "t.ccc...cccc....",
                    "t.cc.....cc.c...",
                    "..c.......c..c..",
                    ".k.........k..k.",
                    "................",
                ),
                mapOf(
                    'h' to 0xFF4A2E1A, 's' to 0xFFE0B088, 'e' to 0xFF1A140C,
                    'b' to 0xFF7D5029, 't' to 0xFFD69F72, 'B' to 0xFFC99B3B,
                    'c' to 0xFF8C5328, 'k' to 0xFF2B2016,
                ),
            )

            EnemyKind.BOAR, EnemyKind.BOSS_BOAR -> Pair(
                if (f == 0) listOf(
                    if (kind.isBoss) "......ggGGgg...." else "................",
                    "....dddddddd....",
                    "..ddBBBBBBBBdd..",
                    ".dBBBBBBBBBBBBd.",
                    ".dBBBeBBBBBBBBd.",
                    "wBBBBBssBBBBBBd.",
                    ".wwBBBssBBBBBBd.",
                    "...dBB..BBBBdd..",
                    "...dd...dd.dd...",
                    "...k....k...k...",
                    "................",
                ) else listOf(
                    if (kind.isBoss) ".....ggGGgg....." else "................",
                    "....dddddddd....",
                    "..ddBBBBBBBBdd..",
                    ".dBBBBBBBBBBBBd.",
                    ".dBBBeBBBBBBBBd.",
                    "wBBBBBssBBBBBBd.",
                    ".wwBBBssBBBBBBd.",
                    "..dBB...BBBBd...",
                    "..dd.....dd..dd.",
                    "..k......k...k..",
                    "................",
                ),
                mapOf(
                    'd' to if (kind.isBoss) 0xFF3A1D14 else 0xFF472B1C,
                    'B' to if (kind.isBoss) 0xFF6B3222 else 0xFF784930,
                    'e' to if (kind.isBoss) 0xFFFF4A4A else 0xFFFFD863,
                    's' to 0xFF9E6E52, 'w' to 0xFFF5EFE0,
                    'g' to 0xFFD9AC4E, 'G' to 0xFFFFE699, 'k' to 0xFF1F1610,
                ),
            )

            EnemyKind.SIREN -> Pair(
                if (f == 0) listOf(
                    "......hhhh......",
                    ".....hsssss.....",
                    "....hhseeess....",
                    "....hh.sss.h....",
                    "...h..ccgcc..h..",
                    "......ssgss.....",
                    ".......ttt......",
                    "......ttTTt.....",
                    ".....ttTTt......",
                    "....ttTTt.......",
                    "...ffTTTt.......",
                    "..ff..ff........",
                    "................",
                ) else listOf(
                    "......hhhh......",
                    ".....hsssss.....",
                    "....hhseeess....",
                    "....hh.sss.h....",
                    "...h..ccgcc..h..",
                    "......ssgss.....",
                    ".......ttt......",
                    "......ttTTt.....",
                    ".......ttTTt....",
                    "........ttTTt...",
                    ".......tTTTff...",
                    "........ff..ff..",
                    "................",
                ),
                mapOf(
                    'h' to 0xFF287C9E, 's' to 0xFFEAC8B0, 'e' to 0xFF7FF0FF,
                    'c' to 0xFF4EC2C9, 'g' to 0xFFF5C962, 't' to 0xFF278D96,
                    'T' to 0xFF64E2D8, 'f' to 0xFF98F5EE,
                ),
            )

            EnemyKind.HARPY -> Pair(
                if (f == 0) listOf(
                    ".ww..........ww.",
                    "wWWw..hhhh..wWWw",
                    "wWWWwhsbbshwWWWw",
                    ".wWWWsbeebsWWWw.",
                    "..wWW.bbbb.WWw..",
                    "...w..BBBB..w...",
                    ".....BBBBBB.....",
                    "......BBBB......",
                    "......k..k......",
                    ".....kk..kk.....",
                    "................",
                ) else listOf(
                    "................",
                    "......hhhh......",
                    ".....hsbbsh.....",
                    "...wwsbeebsww...",
                    "..wWW.bbbb.WWw..",
                    ".wWWWBBBBBBWWWw.",
                    "wWWWWBBBBBBWWWWw",
                    ".ww...BBBB...ww.",
                    "......k..k......",
                    ".....kk..kk.....",
                    "................",
                ),
                mapOf(
                    'w' to 0xFF534078, 'W' to 0xFF8C72B8, 'h' to 0xFF6B5294,
                    's' to 0xFFD9B29A, 'b' to 0xFFD9AC4E, 'e' to 0xFFFF5E5E,
                    'B' to 0xFF755240, 'k' to 0xFFF5C962,
                ),
            )

            EnemyKind.TRITON -> Pair(
                if (f == 0) listOf(
                    ".....G.g.G..G.G.",
                    ".....ggggg..GGG.",
                    ".....ssess...G..",
                    ".....sssss...G..",
                    "...ssTTTTTss.G..",
                    "...s.TTgTT.s.G..",
                    ".....TTTTT...G..",
                    "....tTTTTTt..G..",
                    "...ttTTTTtt..G..",
                    "...tt.tt.tt.....",
                    "..ff..ff..ff....",
                    "................",
                ) else listOf(
                    ".....G.g.G...G..",
                    ".....ggggg..GGG.",
                    ".....ssess..G.G.",
                    ".....sssss...G..",
                    "...ssTTTTTss.G..",
                    "...s.TTgTT.s.G..",
                    ".....TTTTT...G..",
                    "....tTTTTTt..G..",
                    "...ttTTTTtt..G..",
                    "....tt.tt.tt....",
                    "...ff..ff..ff...",
                    "................",
                ),
                mapOf(
                    'G' to 0xFFFFD863, 'g' to 0xFF2B9C88, 's' to 0xFF5EC2B2,
                    'e' to 0xFF1A2429, 'T' to 0xFF2B7A8C, 't' to 0xFF1F5D6E,
                    'f' to 0xFF8CEBE0,
                ),
            )

            EnemyKind.CRAB_GIANT -> Pair(
                if (f == 0) listOf(
                    ".cc..........cc.",
                    "cCCc........cCCc",
                    ".cC..RRRRRR..Cc.",
                    "..r.RrrrrrrR.r..",
                    "...RRrerrerRR...",
                    "..RRRRRRRRRRRR..",
                    ".r.RrrrrrrrR..r.",
                    "r..r.rr..rr...r.",
                    "r....r....r...r.",
                    "................",
                ) else listOf(
                    "cc............cc",
                    "cCCc........cCCc",
                    ".cc..RRRRRR..cc.",
                    "..r.RrrrrrrR.r..",
                    "...RRrerrerRR...",
                    "..RRRRRRRRRRRR..",
                    ".r..RrrrrrrR..r.",
                    ".r..r.rr..r...r.",
                    "r....r.....r..r.",
                    "................",
                ),
                mapOf(
                    'c' to 0xFF9E3024, 'C' to 0xFFEB6B4B, 'R' to 0xFFC9442E,
                    'r' to 0xFF87291A, 'e' to 0xFFFFE699,
                ),
            )

            EnemyKind.BOSS_SCYLLA -> Pair(
                if (f == 0) listOf(
                    "......G.GG.G........",
                    "......gggggg........",
                    ".....hsseeessh......",
                    "....hh.ssss.hhh.....",
                    "...h..cTTTTc..h.....",
                    ".....TTTTTTT........",
                    "..s..TTTTTTTT..s....",
                    ".ss..TTTTTTTT..ss...",
                    ".sTTtTTTTTTTTtTTs...",
                    ".TT..tTTTTTTt..TT...",
                    "..t...TT..TT...t....",
                    "..ff..t....t..ff....",
                    "......f....f........",
                    "....................",
                ) else listOf(
                    "......G.GG.G........",
                    "......gggggg........",
                    ".....hsseeessh......",
                    "....hh.ssss.hhh.....",
                    "...h..cTTTTc..h.....",
                    ".....TTTTTTT........",
                    ".ss..TTTTTTTT..ss...",
                    ".s...TTTTTTTT...s...",
                    "..TTtTTTTTTTTtTT....",
                    "..tT.tTTTTTTt.Tt....",
                    "...t..TT..TT..t.....",
                    "...ff.t....t.ff.....",
                    "......ff..ff........",
                    "....................",
                ),
                mapOf(
                    'G' to 0xFFFFE699, 'g' to 0xFF398DA6, 'h' to 0xFF1F5D78,
                    's' to 0xFF9BE4F0, 'e' to 0xFFFF5E5E, 'c' to 0xFFF5C962,
                    'T' to 0xFF216D82, 't' to 0xFF42B5BF, 'f' to 0xFF9BF2EC,
                ),
            )

            EnemyKind.MEDUSA -> Pair(
                if (f == 0) listOf(
                    "...g.g..g..g.g..",
                    "..gGgGGgGgGGgGg.",
                    "...gGssssssGg...",
                    "....sseeeess....",
                    "....s.ssss.s....",
                    ".....ggGGgg.....",
                    "....gGGggGGg....",
                    ".....sGGGGs.....",
                    "......GGGG......",
                    ".....GGGGGG.....",
                    "....GGg..gGG....",
                    "...GGg....gGG...",
                    "..gGg......gG...",
                    "................",
                ) else listOf(
                    "..g..g.g..g..g..",
                    ".gGGgGgGGgGgGGg.",
                    "...gGssssssGg...",
                    "....sseeeess....",
                    "....s.ssss.s....",
                    ".....ggGGgg.....",
                    "....gGGggGGg....",
                    ".....sGGGGs.....",
                    "......GGGG......",
                    ".....GGGGGG.....",
                    "......gGGgGGg...",
                    ".......gGGgGG...",
                    "........gGGg....",
                    "................",
                ),
                mapOf(
                    'g' to 0xFF265C39, 'G' to 0xFF56BA6B, 's' to 0xFFD9E0C8,
                    'e' to 0xFFB8FF4A,
                ),
            )

            EnemyKind.PYTHON -> Pair(
                if (f == 0) listOf(
                    ".....GGGG.......",
                    "....GeGGgG..r...",
                    "....GGGGGg.r....",
                    ".....GGGg.......",
                    "......GGGG......",
                    "...GGGGyyGG.....",
                    "..GGyyGGGyyGG...",
                    "..GGGGGyyGGGg...",
                    "...ggGGGGGGgg...",
                    "................",
                ) else listOf(
                    "......GGGG......",
                    ".....GeGGgG..r..",
                    ".....GGGGGg.r...",
                    "......GGGg......",
                    ".....GGGG.......",
                    "..GGGGyyGGG.....",
                    ".GGyyGGGyyGG....",
                    "..GGGGGyyGGgg...",
                    "...ggGGGGGGg....",
                    "................",
                ),
                mapOf(
                    'G' to 0xFF427A3E, 'g' to 0xFF2A5228, 'y' to 0xFFD4B54A,
                    'e' to 0xFFFF5E5E, 'r' to 0xFFFF4A4A,
                ),
            )

            EnemyKind.DRYAD -> Pair(
                if (f == 0) listOf(
                    "...g..pp..g.....",
                    "..gGggppggGg....",
                    "...gGssssGg.....",
                    "....sseeess.....",
                    "...g.bbbb.g.....",
                    "...GbbbbbbG.....",
                    "....bbGGbb......",
                    "....bGGGGb......",
                    "...bbbGGbbb.....",
                    "...b..bb..b.....",
                    "..b...bb...b....",
                    "................",
                ) else listOf(
                    "..g...pp...g....",
                    "...gGgpggGg.....",
                    "...gGssssGg.....",
                    "....sseeess.....",
                    "...g.bbbb.g.....",
                    "...GbbbbbbG.....",
                    "....bbGGbb......",
                    "....bGGGGb......",
                    "...bbbGGbbb.....",
                    "...b..bb..b.....",
                    "....b.bb.b......",
                    "................",
                ),
                mapOf(
                    'g' to 0xFF2F5E38, 'G' to 0xFF7BE082, 'p' to 0xFFC27EFF,
                    's' to 0xFFBCC9A9, 'e' to 0xFF9BF086, 'b' to 0xFF543C29,
                ),
            )

            EnemyKind.BOSS_HYDRA -> Pair(
                if (f == 0) listOf(
                    ".hh.....hh.....hh...",
                    "hGGh...hGGh...hGGh..",
                    "hGGe...hGGe...hGGe..",
                    ".ggG....ggG....ggG..",
                    "..GG....GG....GG....",
                    "...GG..GGGG..GG.....",
                    "....GGGGGGGGGG......",
                    "...gGGGGyyGGGGg.....",
                    "..gGGGGyyyyGGGGg....",
                    "..GGGGGGGGGGGGGGg...",
                    "...gGG..GG..GGg..g..",
                    "...kk...kk...kk..gg.",
                    "....................",
                ) else listOf(
                    "hh......hh......hh..",
                    "hGGh...hGGh....hGGh.",
                    "hGGe...hGGe....hGGe.",
                    ".ggG....ggG.....ggG.",
                    "...GG...GG.....GG...",
                    "....GG.GGGG...GG....",
                    "....GGGGGGGGGG......",
                    "...gGGGGyyGGGGg.....",
                    "..gGGGGyyyyGGGGg....",
                    "..GGGGGGGGGGGGGGg...",
                    "...gGG..GG..GGg...g.",
                    "...kk...kk...kk..gg.",
                    "....................",
                ),
                mapOf(
                    'h' to 0xFFFFE699, 'G' to 0xFF398C52, 'g' to 0xFF215934,
                    'y' to 0xFF95E080, 'e' to 0xFFFF4A4A, 'k' to 0xFF1F3824,
                ),
            )

            EnemyKind.AUTOMATON -> Pair(
                if (f == 0) listOf(
                    "......rr........",
                    "....BBBBBB......",
                    "...BbbffbbB.....",
                    "...BBBBBBBB.....",
                    ".BBbBBBBBBbBB...",
                    ".BB.BBffBB.BB...",
                    ".BB.BffffB.BB...",
                    ".BB.BBBBBB.BB...",
                    "....bbBBbb......",
                    "....BB..BB......",
                    "....BB..BB......",
                    "...bbb..bbb.....",
                    "................",
                ) else listOf(
                    "......rr........",
                    "....BBBBBB......",
                    "...BbbffbbB.....",
                    "...BBBBBBBB.....",
                    ".BBbBBBBBBbBB...",
                    ".BB.BffffB.BB...",
                    ".BB.BffFFB.BB...",
                    ".BB.BBBBBB.BB...",
                    "....bbBBbb......",
                    "...BB....BB.....",
                    "...BB....BB.....",
                    "..bbb....bbb....",
                    "................",
                ),
                mapOf(
                    'r' to 0xFFD63B3B, 'B' to 0xFFC99238, 'b' to 0xFF8C6220,
                    'f' to 0xFFFF7A1A, 'F' to 0xFFFFE699,
                ),
            )

            EnemyKind.DARK_HOPLITE -> Pair(
                if (f == 0) listOf(
                    ".....rrr....S...",
                    "....ddddd...S...",
                    "...ddeeedd..S...",
                    "...ddddddd..S...",
                    ".GG.DDDDD.d.S...",
                    "GggGDDGDD.d.S...",
                    "GggGDDDDD...S...",
                    "GggG.ddd....S...",
                    ".GG.dd.dd...S...",
                    "....dd.dd...S...",
                    "...kk...kk......",
                    "................",
                ) else listOf(
                    ".....rrr...S....",
                    "....ddddd..S....",
                    "...ddeeedd.S....",
                    "...ddddddd.S....",
                    ".GG.DDDDD.dS....",
                    "GggGDDGDD.dS....",
                    "GggGDDDDD..S....",
                    "GggG.ddd...S....",
                    ".GG.dd.dd..S....",
                    "...dd...dd.S....",
                    "..kk.....kk.....",
                    "................",
                ),
                mapOf(
                    'r' to 0xFFFF3838, 'd' to 0xFF282633, 'D' to 0xFF3E3A4D,
                    'e' to 0xFFFF5E5E, 'G' to 0xFFD9AC4E, 'g' to 0xFF1F1C26,
                    'S' to 0xFFAAB5C7, 'k' to 0xFF141118,
                ),
            )

            EnemyKind.CYCLOPS -> Pair(
                if (f == 0) listOf(
                    ".....ssssss.....",
                    "....ssWWWWss..m.",
                    "....ssWEEWss..m.",
                    "....ssWWWWss.mmm",
                    "....sbbbbbbs.mmm",
                    "..ssTTTTTTTT.m..",
                    "..ssTTTTTTTT.m..",
                    "..ssTTTTTTTT.m..",
                    "...sllLLLLll....",
                    "...sLLLLLLLL....",
                    "....LL....LL....",
                    "...kkk....kkk...",
                    "................",
                ) else listOf(
                    ".....ssssss.....",
                    "....ssWWWWss.mmm",
                    "....ssWEEWss.mmm",
                    "....ssWWWWss..m.",
                    "....sbbbbbbs..m.",
                    "..ssTTTTTTTT.m..",
                    "..ssTTTTTTTT.m..",
                    "..ssTTTTTTTT.m..",
                    "...sllLLLLll....",
                    "...sLLLLLLLL....",
                    "...LL......LL...",
                    "..kkk......kkk..",
                    "................",
                ),
                mapOf(
                    's' to 0xFFB8876E, 'W' to 0xFFF5F5F0, 'E' to 0xFFFF881A,
                    'b' to 0xFF4F3420, 'T' to 0xFF9C6E58, 'l' to 0xFF6B4628,
                    'L' to 0xFF4A301B, 'm' to 0xFF7D5029, 'k' to 0xFF2B2016,
                ),
            )

            EnemyKind.BOSS_MINOTAUR -> Pair(
                if (f == 0) listOf(
                    ".WW..........WW.....",
                    "wWW..bbbbbb..WWw.SS.",
                    "..wwbBBeeBBbww..SSSS",
                    "...bBBBBBBBBb...SSSS",
                    "...bBBBGGGBBb...SSh.",
                    ".bbBBBBBBBBBBbb..h..",
                    "bBBBBBBBBBBBBBBb.h..",
                    "bBBBBBBBBBBBBBBb.h..",
                    ".bbBBllllllBBbb..h..",
                    "...BBllllllBB...h...",
                    "...BB..BB..BB...h...",
                    "...kk..kk..kk.......",
                    "....................",
                ) else listOf(
                    ".WW..........WW..SS.",
                    "wWW..bbbbbb..WWwSSSS",
                    "..wwbBBeeBBbww..SSSS",
                    "...bBBBBBBBBb...SSh.",
                    "...bBBBGGGBBb....h..",
                    ".bbBBBBBBBBBBbb..h..",
                    "bBBBBBBBBBBBBBBb.h..",
                    "bBBBBBBBBBBBBBBb.h..",
                    ".bbBBllllllBBbb..h..",
                    "...BBllllllBB...h...",
                    "..BB...BB...BB..h...",
                    "..kk...kk...kk......",
                    "....................",
                ),
                mapOf(
                    'W' to 0xFFF7F1E1, 'w' to 0xFFCFC4AC, 'b' to 0xFF422219,
                    'B' to 0xFF733C2B, 'e' to 0xFFFF3838, 'G' to 0xFFF5C962,
                    'l' to 0xFF543A24, 'S' to 0xFFCED4DE, 'h' to 0xFF7D5029,
                    'k' to 0xFF1F1410,
                ),
            )

            EnemyKind.CHIMERA -> Pair(
                if (f == 0) listOf(
                    "..yYyyyy......g...",
                    ".yYYssss.....gGg..",
                    ".yYseees..h..gGg..",
                    "..yYYYY..hHh..g...",
                    "..YYYYYYYYY..gg...",
                    "...YYYYYYYY.gg....",
                    "...YYyyyyYYgg.....",
                    "...YY....YY.......",
                    "...k......k.......",
                    "..................",
                ) else listOf(
                    "..yYyyyy.....g....",
                    ".yYYssss....gGg...",
                    ".yYseees..h.gGg...",
                    "..yYYYY..hHh.g....",
                    "..YYYYYYYYY..gg...",
                    "...YYYYYYYY.gg....",
                    "...YYyyyyYYgg.....",
                    "..YY......YY......",
                    "..k........k......",
                    "..................",
                ),
                mapOf(
                    'y' to 0xFF9C591E, 'Y' to 0xFFE39E3B, 's' to 0xFFF2C879,
                    'e' to 0xFFFF4A4A, 'h' to 0xFFD9D2C5, 'H' to 0xFF9E9480,
                    'g' to 0xFF3E8C4E, 'G' to 0xFF7BE082, 'k' to 0xFF2B1A0D,
                ),
            )

            EnemyKind.TITAN -> Pair(
                if (f == 0) listOf(
                    "......cc..cc....L...",
                    ".....cCCCCCCc...L...",
                    ".....CCeeeeCC...L...",
                    ".....CCCCCCCC..LL...",
                    "..ccBBBBBBBBBBccL...",
                    "..c.BBBBccBBBB..L...",
                    "....BBBBccBBBB..L...",
                    ".....ccBBBBcc...L...",
                    "......cCCCCc........",
                    ".....cCC..CCc.......",
                    "....ccc....ccc......",
                    "...................."
                ) else listOf(
                    "......cc..cc...L....",
                    ".....cCCCCCCc..L....",
                    ".....CCeeeeCC..L....",
                    ".....CCCCCCCC..L....",
                    "..ccBBBBBBBBBBccL...",
                    "..c.BBBBccBBBB..L...",
                    "....BBBBccBBBB..L...",
                    ".....ccBBBBcc...L...",
                    "......cCCCCc........",
                    "....cCC....CCc......",
                    "...ccc......ccc.....",
                    "...................."
                ),
                mapOf(
                    'c' to 0xFF5DA9FF, 'C' to 0xFFD9F0FF, 'e' to 0xFFFFE699,
                    'B' to 0xFF3D528C, 'L' to 0xFF9BD4FF,
                ),
            )

            EnemyKind.BOSS_TYPHON -> Pair(
                if (f == 0) listOf(
                    ".LL...G.GG.G...LL...",
                    "LccL..BBBBBB..LccL..",
                    "LcccLBBeBBeeBLcccL..",
                    ".LccLBBBBBBBBBLccL..",
                    "..Lc.BBLLLLBB..cL...",
                    ".....BBLccLBB.......",
                    "....cBBLLLLBBc......",
                    "...cccBBBBBBccc.....",
                    "..ccccccccccccc.....",
                    "...ccc..cc..ccc.....",
                    "....................",
                ) else listOf(
                    "..L...G.GG.G...L....",
                    ".LccL.BBBBBB.LccL...",
                    "LcccLBBeBBeeBLcccL..",
                    "LcccLBBBBBBBBBLcccL.",
                    ".Lcc.BBLLLLBB..ccL..",
                    ".....BBLccLBB.......",
                    "....cBBLLLLBBc......",
                    "..ccccBBBBBBcccc....",
                    "...cccccccccccc.....",
                    "....ccc.cc.ccc......",
                    "....................",
                ),
                mapOf(
                    'L' to 0xFFFFE699, 'c' to 0xFF5DA9FF, 'G' to 0xFFF5C962,
                    'B' to 0xFF283A6E, 'e' to 0xFFFF5E5E,
                ),
            )

            EnemyKind.CERBERUS -> Pair(
                if (f == 0) listOf(
                    "..dd..dd..dd......f.",
                    ".dDDddDDddDDd....ff.",
                    ".dDeDdDeDdDeD...f...",
                    "..dGGGGGGGGd...d....",
                    "...dDDDDDDDDddd.....",
                    "...dDDDDDDDDDDd.....",
                    "...ddDDDDDDdd.......",
                    "...dd..dd..dd.......",
                    "...k...k...k........",
                    "....................",
                ) else listOf(
                    ".dd..dd...dd.....ff.",
                    ".dDDddDDddDDd...f...",
                    ".dDeDdDeDdDeD..f....",
                    "..dGGGGGGGGd...d....",
                    "...dDDDDDDDDddd.....",
                    "...dDDDDDDDDDDd.....",
                    "..dd.DDDDDD.dd......",
                    "..dd..dd..dd........",
                    "..k...k...k.........",
                    "....................",
                ),
                mapOf(
                    'd' to 0xFF1A141E, 'D' to 0xFF332638, 'e' to 0xFFFF6E1A,
                    'G' to 0xFFC9442E, 'f' to 0xFFFFAE42, 'k' to 0xFF120C14,
                ),
            )

            EnemyKind.WOLF -> Pair(
                if (f == 0) listOf(
                    "....gg..gg......",
                    "...gGGggGGg.....",
                    "..gGGeGGGGGg..g.",
                    "...gGGGGGGGGgg..",
                    "....GGGGGGGGG...",
                    "....ggGGGGgg....",
                    "...gg..gg..gg...",
                    "...k...k...k....",
                    "................",
                ) else listOf(
                    "....gg..gg......",
                    "...gGGggGGg...g.",
                    "..gGGeGGGGGg.g..",
                    "...gGGGGGGGGgg..",
                    "....GGGGGGGGG...",
                    "...gg.GGGG.gg...",
                    "..gg...gg...gg..",
                    "..k....k....k...",
                    "................",
                ),
                mapOf(
                    'g' to 0xFF3E4C5E, 'G' to 0xFF6B7B91, 'e' to 0xFFFFE699, 'k' to 0xFF1E242E,
                ),
            )

            EnemyKind.SHADE -> Pair(
                if (f == 0) listOf(
                    "......ppppp..SSS",
                    ".....pPPPPPp..SS",
                    ".....pPeeePp...S",
                    ".....pPPPPPp..h.",
                    "....pPPPPPPPp.h.",
                    "...pPPPPPPPPph..",
                    "...pPppPPppPh...",
                    "...pp.pPPp.ph...",
                    "......p..p......",
                    "................",
                ) else listOf(
                    "......ppppp.SSSS",
                    ".....pPPPPPp.SSS",
                    ".....pPeeePp..S.",
                    ".....pPPPPPp..h.",
                    "....pPPPPPPPph..",
                    "...pPPPPPPPPph..",
                    "...pPppPPppPh...",
                    "....p.pPPp.ph...",
                    ".....p....p.....",
                    "................",
                ),
                mapOf(
                    'p' to 0xFF281A38, 'P' to 0xFF543C75, 'e' to 0xFF7FD4FF,
                    'S' to 0xFFB8E2FF, 'h' to 0xFF635B73,
                ),
            )

            EnemyKind.BOSS_CHRONOS -> Pair(
                if (f == 0) listOf(
                    "...G.G.G.G.G...SSSS.",
                    "..g..ppppppp..SSSS..",
                    "..G.pPeeeeePp...SS..",
                    "....pPPPPPPPp...h...",
                    "..ppPPPPGPPPPp..h...",
                    ".pPPPPPGPGPPPPph....",
                    ".pPPPPPGPGPPPPph....",
                    "..ppPPPGPGPPPph.....",
                    "...pPPP.P.PPPh......",
                    "...p..p...p..p......",
                    "....................",
                ) else listOf(
                    "..G..G.G.G..G..SSSSS",
                    "..g..ppppppp..SSSS..",
                    "..G.pPeeeeePp..SS...",
                    "....pPPPPPPPp...h...",
                    "..ppPPPPGPPPPp..h...",
                    ".pPPPPPGPGPPPPph....",
                    ".pPPPPPGPGPPPPph....",
                    "..ppPPPGPGPPPph.....",
                    "....pPP.P.PPp.h.....",
                    "....p.p...p.p.......",
                    "....................",
                ),
                mapOf(
                    'G' to 0xFFFFE699, 'g' to 0xFFC99B3B, 'p' to 0xFF1F122B,
                    'P' to 0xFF4F2B6B, 'e' to 0xFF7FD4FF, 'S' to 0xFFE6CFFF,
                    'h' to 0xFF7A6A4A,
                ),
            )

            EnemyKind.CHAMPION_AI -> Pair(
                if (f == 0) listOf(
                    "......rr........",
                    ".....rrrr...S...",
                    "....GGGGGG..S...",
                    "....GeeeeG..S...",
                    "..gg.RRRR.r.S...",
                    ".gGGgRRRR.r.S...",
                    ".gGGgRRRR...S...",
                    "..gg.RRRR...S...",
                    ".....r..r.......",
                    "....rr..rr......",
                    "....kk..kk......",
                    "................",
                ) else listOf(
                    "......rr...S....",
                    ".....rrrr..S....",
                    "....GGGGGG.S....",
                    "....GeeeeG.S....",
                    "..gg.RRRR.rS....",
                    ".gGGgRRRR.rS....",
                    ".gGGgRRRR..S....",
                    "..gg.RRRR..S....",
                    "....r....r......",
                    "...rr....rr.....",
                    "...kk....kk.....",
                    "................",
                ),
                mapOf(
                    'r' to 0xFFC93228, 'R' to 0xFF9E2B25, 'G' to 0xFFF5C962,
                    'g' to 0xFF8C6220, 'e' to 0xFFFFE699, 'S' to 0xFFEAF0F7,
                    'k' to 0xFF2B2016,
                ),
            )
        }
        return bakeMatrix(key, rows, palette)
    }

    /**
     * Draw an enemy sprite centered at [center], sized proportionally to [pixelScale].
     * Reused in both world Canvas and Bestiary cards so the Bestiary shows the EXACT same pixel art.
     */
    fun DrawScope.drawEnemySprite(
        kind: EnemyKind,
        center: Offset,
        sizePx: Float,
        timeSec: Float,
        animPhase: Float = 0f,
        flipLeft: Boolean = false,
        hitFlash: Boolean = false,
        drawShadow: Boolean = true,
        isBossAura: Boolean = kind.isBoss,
    ) {
        val frame = (((timeSec * if (kind == EnemyKind.HARPY || kind == EnemyKind.BOSS_HYDRA) 5.5f else 3.2f) + animPhase).toInt()) and 1
        val bmp = getSpriteFrame(kind, frame)
        val aspect = bmp.width.toFloat() / bmp.height.coerceAtLeast(1)
        val drawH = sizePx
        val drawW = sizePx * aspect
        val bob = sin(timeSec * 5.2f + animPhase) * (sizePx * 0.035f)

        if (drawShadow) {
            drawOval(
                color = Color.Black.copy(alpha = 0.36f),
                topLeft = Offset(center.x - drawW * 0.42f, center.y + drawH * 0.34f),
                size = Size(drawW * 0.84f, drawH * 0.19f),
            )
        }

        if (isBossAura) {
            val auraCol = if (kind.isRaidBoss) Color(0x66FFBE3B) else Color(0x55E05252)
            drawCircle(
                brush = Brush.radialGradient(listOf(auraCol, Color.Transparent), center, drawH * 0.78f),
                radius = drawH * 0.78f,
                center = center,
            )
            drawCircle(
                color = if (kind.isRaidBoss) Color(0xBBFFBE3B) else Color(0x99E05252),
                radius = drawH * 0.56f + sin(timeSec * 4f) * 2.5f,
                center = Offset(center.x, center.y + drawH * 0.25f),
                style = Stroke(width = 2.0f),
            )
        }

        val x0 = (center.x - drawW / 2f).roundToInt()
        val y0 = (center.y - drawH / 2f + bob).roundToInt()
        val filter = if (hitFlash) ColorFilter.tint(Color.White) else null

        if (flipLeft) {
            withTransform({
                scale(scaleX = -1f, scaleY = 1f, pivot = Offset(center.x, center.y))
            }) {
                drawImage(
                    image = bmp,
                    dstOffset = IntOffset(x0, y0),
                    dstSize = IntSize(drawW.roundToInt().coerceAtLeast(1), drawH.roundToInt().coerceAtLeast(1)),
                    colorFilter = filter,
                    filterQuality = FilterQuality.None,
                )
            }
        } else {
            drawImage(
                image = bmp,
                dstOffset = IntOffset(x0, y0),
                dstSize = IntSize(drawW.roundToInt().coerceAtLeast(1), drawH.roundToInt().coerceAtLeast(1)),
                colorFilter = filter,
                filterQuality = FilterQuality.None,
            )
        }
    }

    /** Draw pixel-art loot drop icons in the world (coin pouch, potion, weapon/armor relic, herb) with rarity beams & optional colorblind shapes. */
    fun DrawScope.drawPickupSprite(p: PickupEntity, x: Float, y: Float, z: Float, timeSec: Float, colorblindMode: Boolean = false) {
        val bob = sin(p.bobPhase + timeSec * 1.2f) * 2.8f * z
        val outline = Color(0xFF14100C)
        drawOval(Color.Black.copy(alpha = 0.28f), Offset(x - 7f * z, y + 4f * z), Size(14f * z, 4.5f * z))

        // Vertical rarity light beam for uncommon / rare / epic / mythic loot
        if (p.rarity >= Rarity.UNCOMMON) {
            val beamH = when (p.rarity) {
                Rarity.MYTHIC -> 62f
                Rarity.EPIC -> 48f
                Rarity.RARE -> 38f
                else -> 26f
            } * z
            val beamW = (if (p.rarity >= Rarity.EPIC) 10f else 7f) * z
            val beamCol = p.rarity.color
            val pulse = 0.72f + 0.28f * sin(timeSec * 4.5f + p.x)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, beamCol.copy(alpha = 0.42f * pulse), beamCol.copy(alpha = 0.10f)),
                    startY = y - beamH,
                    endY = y + 4f * z,
                ),
                topLeft = Offset(x - beamW / 2f, y - beamH),
                size = Size(beamW, beamH + 4f * z),
            )
            drawOval(beamCol.copy(alpha = 0.50f * pulse), Offset(x - 9f * z, y + 2f * z), Size(18f * z, 6f * z), style = Stroke(1.2f * z))
        }

        val resolvedKind = when {
            p.drachmas > 0 -> PickupKind.COINS
            p.kind != PickupKind.MATERIAL -> p.kind
            p.matId == "pez" || p.matId == "anguila" || p.matId == "carpa_mitica" -> PickupKind.FISH
            else -> PickupKind.MATERIAL
        }

        when (resolvedKind) {
            PickupKind.COINS -> {
                // Golden Drachma pouch
                drawCircle(Color(0x44FFE699), 11f * z, Offset(x, y - 2f * z + bob))
                drawOval(Color(0xFFB58038), Offset(x - 5.5f * z, y - 5f * z + bob), Size(11f * z, 9.5f * z))
                drawRect(Color(0xFFD9AC4E), Offset(x - 3f * z, y - 7f * z + bob), Size(6f * z, 2.5f * z))
                drawRect(Color(0xFFFFE699), Offset(x - 2f * z, y - 1f * z + bob), Size(4f * z, 3f * z))
                drawOval(outline, Offset(x - 5.5f * z, y - 5f * z + bob), Size(11f * z, 9.5f * z), style = Stroke(1f * z))
            }
            PickupKind.POTION -> {
                // Outlined Greek amphora-vial potion
                drawCircle(Color(0x4463D471), 10f * z, Offset(x, y - 2f * z + bob))
                drawRect(Color(0xFF9E7B4E), Offset(x - 2f * z, y - 9f * z + bob), Size(4f * z, 2.5f * z))
                drawOval(Color(0xFFD94A4A), Offset(x - 4.8f * z, y - 6f * z + bob), Size(9.6f * z, 9.5f * z))
                drawOval(Color(0xFFFF9A9A), Offset(x - 2.6f * z, y - 4.2f * z + bob), Size(3f * z, 3.2f * z))
                drawOval(outline, Offset(x - 4.8f * z, y - 6f * z + bob), Size(9.6f * z, 9.5f * z), style = Stroke(1f * z))
            }
            PickupKind.WEAPON -> {
                // Crossguard blade angled cleanly
                drawCircle(p.rarity.color.copy(alpha = 0.30f), 11f * z, Offset(x, y - 3f * z + bob))
                val blade = Path().apply {
                    moveTo(x + 6.5f * z, y - 9.5f * z + bob)
                    lineTo(x + 2.5f * z, y - 1.5f * z + bob)
                    lineTo(x - 3f * z, y + 3f * z + bob)
                    lineTo(x - 4.5f * z, y + 1.5f * z + bob)
                    lineTo(x + 0.5f * z, y - 3.5f * z + bob)
                    close()
                }
                drawPath(blade, Color(0xFFEAF0F7))
                drawPath(blade, outline, style = Stroke(1f * z))
                drawRect(Color(0xFFF5C962), Offset(x - 5.5f * z, y - 1f * z + bob), Size(7f * z, 2.2f * z))
                drawRect(Color(0xFF7D5029), Offset(x - 5.8f * z, y + 1.2f * z + bob), Size(2.6f * z, 3.6f * z))
            }
            PickupKind.HELM -> {
                // Crested Corinthian bronze/gold helm
                drawCircle(p.rarity.color.copy(alpha = 0.30f), 11f * z, Offset(x, y - 3f * z + bob))
                drawRect(Color(0xFFD63B3B), Offset(x - 2f * z, y - 10.5f * z + bob), Size(4f * z, 4f * z))
                drawArc(Color(0xFFD9AC4E), 180f, 180f, true, Offset(x - 5.5f * z, y - 7f * z + bob), Size(11f * z, 11f * z))
                drawRect(Color(0xFFD9AC4E), Offset(x - 5.5f * z, y - 1.5f * z + bob), Size(11f * z, 5f * z))
                drawRect(outline, Offset(x - 1f * z, y - 1f * z + bob), Size(2f * z, 4f * z))
                drawArc(outline, 180f, 180f, false, Offset(x - 5.5f * z, y - 7f * z + bob), Size(11f * z, 11f * z), style = Stroke(1f * z))
            }
            PickupKind.ARMOR -> {
                // Pleated Greek white/gold chiton tunic
                drawCircle(p.rarity.color.copy(alpha = 0.30f), 11f * z, Offset(x, y - 2f * z + bob))
                drawRect(Color(0xFFF7F3E8), Offset(x - 5.5f * z, y - 6f * z + bob), Size(11f * z, 10f * z))
                drawRect(Color(0xFFD9AC4E), Offset(x - 5.5f * z, y - 1f * z + bob), Size(11f * z, 2f * z))
                drawRect(Color(0xFFDAD2C1), Offset(x - 2f * z, y - 5.5f * z + bob), Size(1.3f * z, 9f * z))
                drawRect(Color(0xFFDAD2C1), Offset(x + 1.5f * z, y - 5.5f * z + bob), Size(1.3f * z, 9f * z))
                drawRect(outline, Offset(x - 5.5f * z, y - 6f * z + bob), Size(11f * z, 10f * z), style = Stroke(1f * z))
            }
            PickupKind.CHEST -> {
                // Miniature bronze loot chest
                drawRect(Color(0xFF8C531E), Offset(x - 6f * z, y - 5f * z + bob), Size(12f * z, 9f * z))
                drawRect(Color(0xFFF5C962), Offset(x - 6f * z, y - 1.5f * z + bob), Size(12f * z, 2f * z))
                drawRect(Color(0xFFFFE699), Offset(x - 1.4f * z, y - 2.4f * z + bob), Size(2.8f * z, 3.6f * z))
                drawRect(outline, Offset(x - 6f * z, y - 5f * z + bob), Size(12f * z, 9f * z), style = Stroke(1f * z))
            }
            PickupKind.FISH -> {
                val fishCol = when (p.matId) {
                    "carpa_mitica" -> Color(0xFFFFBE3B)
                    "anguila" -> Color(0xFF5DA9FF)
                    else -> Color(0xFF7FD4FF)
                }
                val tail = Path().apply {
                    moveTo(x + 4f * z, y - 2f * z + bob)
                    lineTo(x + 8f * z, y - 5.5f * z + bob)
                    lineTo(x + 8f * z, y + 1.5f * z + bob)
                    close()
                }
                drawPath(tail, fishCol)
                drawPath(tail, outline, style = Stroke(0.85f * z))
                drawOval(fishCol, Offset(x - 6.5f * z, y - 5.5f * z + bob), Size(11.5f * z, 7f * z))
                drawOval(outline, Offset(x - 6.5f * z, y - 5.5f * z + bob), Size(11.5f * z, 7f * z), style = Stroke(0.9f * z))
                drawCircle(Color(0xFF14100C), 1.0f * z, Offset(x - 3.6f * z, y - 2.5f * z + bob))
            }
            PickupKind.MATERIAL -> {
                if (p.matId == "hierba" || p.matId == "lunar" || p.matId == "olivo") {
                    val c = if (p.matId == "lunar") Color(0xFF8CD9FF) else Color(0xFF63D471)
                    val stem = if (p.matId == "lunar") Color(0xFF3E6C8C) else Color(0xFF2D6636)
                    drawRect(stem, Offset(x - 0.9f * z, y - 3f * z + bob), Size(1.8f * z, 7f * z))
                    val leafL = Path().apply {
                        moveTo(x, y + bob)
                        lineTo(x - 5.5f * z, y - 3.5f * z + bob)
                        lineTo(x - 1.5f * z, y - 4.5f * z + bob)
                        close()
                    }
                    val leafR = Path().apply {
                        moveTo(x, y + bob)
                        lineTo(x + 5.5f * z, y - 3.5f * z + bob)
                        lineTo(x + 1.5f * z, y - 4.5f * z + bob)
                        close()
                    }
                    drawPath(leafL, c)
                    drawPath(leafL, outline, style = Stroke(0.8f * z))
                    drawPath(leafR, c)
                    drawPath(leafR, outline, style = Stroke(0.8f * z))
                    drawCircle(if (p.matId == "lunar") Color(0xFFEAF7FF) else Color(0xFFFFE699), 2.1f * z, Offset(x, y - 5.5f * z + bob))
                } else {
                    // Glowing crystal / material shard
                    drawCircle(p.rarity.color.copy(alpha = 0.32f), 11f * z, Offset(x, y - 2f * z + bob))
                    val diamond = Path().apply {
                        moveTo(x, y - 8f * z + bob)
                        lineTo(x + 5.5f * z, y - 2f * z + bob)
                        lineTo(x, y + 4f * z + bob)
                        lineTo(x - 5.5f * z, y - 2f * z + bob)
                        close()
                    }
                    drawPath(diamond, if (p.rarity >= Rarity.RARE) p.rarity.color else Color(0xFFFFE699))
                    drawPath(diamond, outline, style = Stroke(1f * z))
                }
            }
        }

        // Colorblind mode: crisp distinct shape above loot so rarity is readable without relying on hue
        if (colorblindMode && p.rarity >= Rarity.UNCOMMON) {
            val sy = y - 16f * z + bob
            val s = 4.2f * z
            val shape = when (p.rarity) {
                Rarity.UNCOMMON -> Path().apply { moveTo(x, sy - s); lineTo(x + s, sy); lineTo(x, sy + s); lineTo(x - s, sy); close() } // Diamond
                Rarity.RARE -> Path().apply { moveTo(x, sy - s); lineTo(x + s, sy + s); lineTo(x - s, sy + s); close() } // Triangle
                Rarity.EPIC -> Path().apply { addRect(androidx.compose.ui.geometry.Rect(x - s, sy - s, x + s, sy + s)) } // Square
                Rarity.MYTHIC -> Path().apply {
                    moveTo(x, sy - s * 1.25f); lineTo(x + s * 0.45f, sy - s * 0.35f); lineTo(x + s * 1.25f, sy)
                    lineTo(x + s * 0.45f, sy + s * 0.35f); lineTo(x, sy + s * 1.25f); lineTo(x - s * 0.45f, sy + s * 0.35f)
                    lineTo(x - s * 1.25f, sy); lineTo(x - s * 0.45f, sy - s * 0.35f); close()
                } // 4-pt Star
                else -> null
            }
            shape?.let {
                drawPath(it, Color.White)
                drawPath(it, outline, style = Stroke(1.0f * z))
            }
        }
    }
}
