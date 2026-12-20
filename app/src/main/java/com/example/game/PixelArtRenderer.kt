package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas as ComposeCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

object PixelArtRenderer {

    private const val TILE_PX = 18
    private val tileCache = HashMap<String, ImageBitmap>()

    private fun hash2d(x: Int, y: Int, seed: Int): Int {
        var h = x * 374761393 + y * 668265263 + seed * 1442695041
        h = (h xor (h ushr 13)) * 1274126177
        return h xor (h ushr 16)
    }

    private fun getCachedTile(region: RegionId, type: TileType, variant: Int): ImageBitmap {
        val key = "${region.name}_${type.name}_$variant"
        tileCache[key]?.let { return it }
        val bmp = ImageBitmap(TILE_PX, TILE_PX)
        val c = ComposeCanvas(bmp)
        val p = Paint()

        fun px(x: Int, y: Int, w: Int, h: Int, hex: Long) {
            p.color = Color(hex)
            c.drawRect(x.toFloat(), y.toFloat(), (x + w).toFloat(), (y + h).toFloat(), p)
        }

        // Base fill per tile & region
        when (type) {
            TileType.GRASS -> {
                val (base, mid, dark, light, flower) = when (region) {
                    RegionId.LERNA -> listOf(0xFF284F38L, 0xFF224430L, 0xFF1A3626L, 0xFF366949L, 0xFF8EF086L)
                    else -> listOf(0xFF3F6E35L, 0xFF38632FL, 0xFF2D5126L, 0xFF568A45L, 0xFFF5E6A3L)
                }
                px(0, 0, TILE_PX, TILE_PX, base)
                for (y in 0 until TILE_PX) for (x in 0 until TILE_PX) {
                    val h = hash2d(x, y, variant * 17 + region.ordinal)
                    val m = (h and 31)
                    if (m < 4) px(x, y, 1, 1, dark)
                    else if (m < 10) px(x, y, 1, 1, mid)
                    else if (m == 14) px(x, y, 1, 1, light)
                }
                // Organic tufts of grass blades
                val bladeCount = 3 + (variant % 2)
                for (i in 0 until bladeCount) {
                    val h = hash2d(i, variant, 91)
                    val bx = ((h and 0xF) % (TILE_PX - 3)) + 1
                    val by = (((h ushr 4) and 0xF) % (TILE_PX - 4)) + 2
                    px(bx, by, 1, 2, light)
                    px(bx + 1, by + 1, 1, 1, light)
                    px(bx, by + 2, 1, 1, dark)
                }
                // Delicate Mediterranean wildflowers on select variants
                if (variant == 1 || variant == 3) {
                    val fx = 4 + (variant * 3) % 10
                    val fy = 5 + (variant * 4) % 9
                    px(fx, fy, 2, 1, if (variant == 3 && region != RegionId.LERNA) 0xFFFFFFFFL else flower)
                    px(fx, fy - 1, 1, 1, flower)
                }
            }

            TileType.DIRT -> {
                px(0, 0, TILE_PX, TILE_PX, 0xFF9C7B4E)
                for (y in 0 until TILE_PX) for (x in 0 until TILE_PX) {
                    val h = hash2d(x, y, variant * 29 + 5) and 31
                    if (h < 5) px(x, y, 1, 1, 0xFF8A6A40)
                    else if (h < 9) px(x, y, 1, 1, 0xFFAE8C5C)
                    else if (h == 18) px(x, y, 1, 1, 0xFF765934)
                }
                // Scattered pebbles
                val px1 = (hash2d(variant, 1, 7) and 0xF) % (TILE_PX - 3) + 1
                val py1 = (hash2d(variant, 2, 7) and 0xF) % (TILE_PX - 3) + 1
                px(px1, py1, 2, 1, 0xFFBEB299)
                px(px1, py1 + 1, 2, 1, 0xFF6B5335)
                if (variant % 2 == 0) {
                    px(TILE_PX - px1 - 2, TILE_PX - py1 - 2, 1, 1, 0xFFD0C3A6)
                }
            }

            TileType.SAND -> {
                px(0, 0, TILE_PX, TILE_PX, 0xFFDFC48F)
                for (y in 0 until TILE_PX) {
                    val ripple = ((y + variant * 2) % 6 == 0)
                    for (x in 0 until TILE_PX) {
                        val h = hash2d(x, y, variant * 31 + 11) and 31
                        if (ripple && h < 18) px(x, y, 1, 1, 0xFFCEB17A)
                        else if (h < 5) px(x, y, 1, 1, 0xFFEBD3A4)
                        else if (h == 27) px(x, y, 1, 1, 0xFFBEA06B)
                    }
                }
                if (variant == 2) {
                    px(6, 10, 2, 1, 0xFFF7EBD0)
                    px(7, 11, 1, 1, 0xFFE0B4A4)
                }
            }

            TileType.MARBLE -> {
                // Smooth warm Pentelic limestone with subtle irregular veins — ZERO checkerboard
                val tones = listOf(0xFFE7DFCBL, 0xFFE2D9C2L, 0xFFE9E2D0L, 0xFFDED4BBL)
                px(0, 0, TILE_PX, TILE_PX, tones[variant and 3])
                // Soft hairline mortar edge (top & left only, subtle)
                px(0, 0, TILE_PX, 1, 0x339C8E70)
                px(0, 0, 1, TILE_PX, 0x269C8E70)
                px(1, 1, TILE_PX - 2, 1, 0x26FFFFFF)
                // Delicate organic marble veins
                for (i in 0 until 7) {
                    val vx = ((i * 2 + variant * 3) % (TILE_PX - 2)) + 1
                    val vy = ((i * 2 + (hash2d(i, variant, 44) and 3)) % (TILE_PX - 2)) + 1
                    px(vx, vy, 2, 1, 0xFFCFC3A6)
                }
                for (y in 2 until TILE_PX) for (x in 2 until TILE_PX) {
                    val h = hash2d(x, y, variant * 13 + 77) and 63
                    if (h == 0) px(x, y, 1, 1, 0xFFF3EEE2)
                    else if (h == 1) px(x, y, 1, 1, 0xFFD1C5A8)
                }
            }

            TileType.STONE_FLOOR -> {
                // Irregular weathered slate/limestone flagstones — NO checkerboard
                val base = if (region == RegionId.TARTARUS) 0xFF2B2229L else 0xFF47444BL
                val hi = if (region == RegionId.TARTARUS) 0xFF392D36L else 0xFF57535BL
                val lo = if (region == RegionId.TARTARUS) 0xFF1F181EL else 0xFF36333AL
                px(0, 0, TILE_PX, TILE_PX, base)
                // Flagstone offsets per variant
                px(0, 0, TILE_PX, 1, lo)
                px(0, 9, TILE_PX, 1, lo)
                val splitX = 6 + (variant * 3) % 7
                px(splitX, 0, 1, 9, lo)
                px((splitX + 5) % TILE_PX, 9, 1, 9, lo)
                px(1, 1, splitX - 1, 1, hi)
                for (y in 0 until TILE_PX) for (x in 0 until TILE_PX) {
                    val h = hash2d(x, y, variant * 19 + 33) and 31
                    if (h < 3) px(x, y, 1, 1, hi)
                    else if (h == 12) px(x, y, 1, 1, lo)
                }
            }

            TileType.CLOUD -> {
                px(0, 0, TILE_PX, TILE_PX, 0xFFCAD8E8)
                for (y in 0 until TILE_PX) for (x in 0 until TILE_PX) {
                    val dx = x - 9f
                    val dy = y - 9f
                    val dist = dx * dx + dy * dy
                    val h = hash2d(x, y, variant * 23) and 31
                    if (dist < 28f + (variant * 4) && h < 20) px(x, y, 1, 1, 0xFFE3ECF5)
                    else if (dist > 68f && h < 16) px(x, y, 1, 1, 0xFFAABCCF)
                }
            }

            TileType.WATER -> {
                px(0, 0, TILE_PX, TILE_PX, 0xFF216993)
                for (y in 0 until TILE_PX) for (x in 0 until TILE_PX) {
                    val h = hash2d(x, y, variant * 11 + 19) and 31
                    if (h < 5) px(x, y, 1, 1, 0xFF1A587E)
                    else if (h < 9) px(x, y, 1, 1, 0xFF2E7EA8)
                }
                px(2 + variant, 5, 5, 1, 0xFF5FB6DC)
                px(9 - variant, 12, 4, 1, 0xFF4CA4CC)
            }

            TileType.SWAMP_WATER -> {
                px(0, 0, TILE_PX, TILE_PX, 0xFF255941)
                for (y in 0 until TILE_PX) for (x in 0 until TILE_PX) {
                    val h = hash2d(x, y, variant * 13 + 41) and 31
                    if (h < 5) px(x, y, 1, 1, 0xFF1D4834)
                    else if (h < 8) px(x, y, 1, 1, 0xFF337354)
                }
                if (variant % 2 == 0) px(6, 7, 3, 2, 0xFF56A873)
            }

            TileType.LAVA -> {
                px(0, 0, TILE_PX, TILE_PX, 0xFFB83310)
                for (y in 0 until TILE_PX) for (x in 0 until TILE_PX) {
                    val h = hash2d(x, y, variant * 29 + 7) and 31
                    if (h < 7) px(x, y, 1, 1, 0xFFE35C1C)
                    else if (h < 10) px(x, y, 1, 1, 0xFFFFB242)
                    else if (h == 21) px(x, y, 1, 1, 0xFF7D1F08)
                }
            }

            TileType.WALL -> {
                when (region) {
                    RegionId.TARTARUS -> {
                        px(0, 0, TILE_PX, TILE_PX, 0xFF241619)
                        px(0, 0, TILE_PX, 2, 0xFF3C2528)
                        px(2, 6, 6, 5, 0xFF1A0F12)
                        px(10, 10, 6, 5, 0xFF332024)
                    }
                    RegionId.OLYMPUS -> {
                        px(0, 0, TILE_PX, TILE_PX, 0xFF6B81A3)
                        px(0, 0, TILE_PX, 3, 0xFFAEC0D9)
                        px(0, 15, TILE_PX, 3, 0xFF475873)
                        px(8, 3, 2, 12, 0xFF8AA0BF)
                    }
                    RegionId.CRETE -> {
                        px(0, 0, TILE_PX, TILE_PX, 0xFF595043)
                        px(0, 0, TILE_PX, 2, 0xFF857966)
                        px(0, 8, TILE_PX, 1, 0xFF383229)
                        px(8, 0, 1, 8, 0xFF383229)
                        px(4, 9, 1, 9, 0xFF383229)
                    }
                    RegionId.SIRENS -> {
                        // Sea cliff rock
                        px(0, 0, TILE_PX, TILE_PX, 0xFF4A5963)
                        px(0, 0, TILE_PX, 3, 0xFF7B8E9B)
                        px(0, 13, TILE_PX, 5, 0xFF2C3E4A)
                        px(3, 5, 4, 4, 0xFF627582)
                    }
                    else -> {
                        // Dense Mediterranean cypress cliff & forest edge
                        px(0, 0, TILE_PX, TILE_PX, 0xFF1F3824)
                        for (y in 0 until TILE_PX) for (x in 0 until TILE_PX) {
                            val h = hash2d(x, y, variant * 17 + 61) and 31
                            if (h < 7) px(x, y, 1, 1, 0xFF2A4A30)
                            else if (h < 12) px(x, y, 1, 1, 0xFF16291A)
                            else if (h == 19) px(x, y, 1, 1, 0xFF3D663E)
                        }
                    }
                }
            }
        }

        tileCache[key] = bmp
        return bmp
    }

    private fun isWhiteColor(hex: Long): Boolean {
        val r = ((hex shr 16) and 0xFF) / 255f
        val g = ((hex shr 8) and 0xFF) / 255f
        val b = (hex and 0xFF) / 255f
        val luma = 0.299f * r + 0.587f * g + 0.114f * b
        return luma > 0.78f
    }

    fun DrawScope.renderHeroSprite(
        center: Offset,
        scale: Float,
        appearance: HeroAppearance,
        heroClass: HeroClass,
        facingX: Float,
        facingY: Float,
        walkPhase: Float,
        attackSwing: Float,
        shieldActive: Boolean,
        hitFlash: Float = 0f,
        mount: MountType = MountType.NONE,
        equippedDefs: Map<EquipSlot, ItemDef> = emptyMap(),
    ) {
        val outline = Color(0xFF14110D)
        val skin = Color(appearance.skinColorHex)
        val armorDef = equippedDefs[EquipSlot.ARMOR]
        val capeDef = equippedDefs[EquipSlot.CAPE]
        val helmDef = equippedDefs[EquipSlot.HELM]
        val shoulderDef = equippedDefs[EquipSlot.SHOULDERS]
        val weaponDef = equippedDefs[EquipSlot.WEAPON]
        val shieldDef = equippedDefs[EquipSlot.SHIELD]

        val tunicHex = armorDef?.visualColorHex ?: appearance.tunicColorHex
        val isWhiteTunic = (armorDef?.isWhiteTunic == true) || isWhiteColor(tunicHex)
        val tunic = Color(tunicHex)
        val tunicShade = if (isWhiteTunic) Color(0xFFDAD2C1) else tunic.copy(
            red = (tunic.red * 0.78f),
            green = (tunic.green * 0.78f),
            blue = (tunic.blue * 0.78f),
        )
        val trimColor = Color(armorDef?.trimColorHex ?: if (isWhiteTunic) 0xFFD9AC4EL else 0xFFF5C962L)
        val cape = Color(capeDef?.visualColorHex ?: appearance.capeColorHex)
        val hair = Color(appearance.hairColorHex)
        val eyes = Color(appearance.eyeColorHex)
        val gold = Color(0xFFF5C962)
        val widthFactor = when (appearance.build) {
            GenderBuild.CLASICO -> 1.0f
            GenderBuild.AMAZONA -> 0.90f
            GenderBuild.TITANICO -> 1.13f
        }
        val mountOffsetY = if (mount != MountType.NONE) -7.5f * scale else 0f
        val bob = sin(walkPhase * 2f) * 1.5f * scale
        val legSwing = sin(walkPhase) * 3.0f * scale
        val flip = if (facingX < -0.1f) -1f else 1f
        val strokeW = (1.35f * scale).coerceAtLeast(1.1f)

        // Crisp cast ground shadow
        drawOval(
            color = Color.Black.copy(alpha = 0.40f),
            topLeft = Offset(center.x - (if (mount != MountType.NONE) 17f else 11.5f) * scale, center.y + 8.5f * scale),
            size = Size((if (mount != MountType.NONE) 34f else 23f) * scale, 7.5f * scale),
        )

        // Mount under hero
        if (mount != MountType.NONE) {
            val mBob = sin(walkPhase * 2.2f) * 2f * scale
            when (mount) {
                MountType.WARHORSE -> {
                    drawRoundRect(Color(0xFF5D3A24), Offset(center.x - 13f * scale, center.y - 1f * scale + mBob), Size(26f * scale, 11f * scale), CornerRadius(4f * scale))
                    drawRoundRect(outline, Offset(center.x - 13f * scale, center.y - 1f * scale + mBob), Size(26f * scale, 11f * scale), CornerRadius(4f * scale), style = Stroke(strokeW))
                    drawRect(Color(0xFFB88424), Offset(center.x + flip * 7f * scale - 2f * scale, center.y - 8f * scale + mBob), Size(6f * scale, 9f * scale))
                }
                MountType.CHARIOT -> {
                    drawRoundRect(Color(0xFFB88424), Offset(center.x - 15f * scale, center.y - 1f * scale + mBob), Size(30f * scale, 10f * scale), CornerRadius(3f * scale))
                    drawRoundRect(outline, Offset(center.x - 15f * scale, center.y - 1f * scale + mBob), Size(30f * scale, 10f * scale), CornerRadius(3f * scale), style = Stroke(strokeW))
                    drawCircle(Color(0xFF4F3E28), 6f * scale, Offset(center.x - 12f * scale, center.y + 7f * scale))
                    drawCircle(outline, 6f * scale, Offset(center.x - 12f * scale, center.y + 7f * scale), style = Stroke(strokeW))
                    drawCircle(Color(0xFF4F3E28), 6f * scale, Offset(center.x + 12f * scale, center.y + 7f * scale))
                    drawCircle(outline, 6f * scale, Offset(center.x + 12f * scale, center.y + 7f * scale), style = Stroke(strokeW))
                }
                MountType.PEGASUS -> {
                    val wingFlap = sin(walkPhase * 3.5f) * 6f * scale
                    drawRoundRect(Color(0xFFF6F9FE), Offset(center.x - 13f * scale, center.y - 1f * scale + mBob), Size(26f * scale, 11f * scale), CornerRadius(4f * scale))
                    drawRoundRect(outline, Offset(center.x - 13f * scale, center.y - 1f * scale + mBob), Size(26f * scale, 11f * scale), CornerRadius(4f * scale), style = Stroke(strokeW))
                    val lw = Path().apply {
                        moveTo(center.x - 4f * scale, center.y + mBob)
                        lineTo(center.x - 21f * scale, center.y - 14f * scale + wingFlap)
                        lineTo(center.x - 12f * scale, center.y + 4f * scale + mBob)
                        close()
                    }
                    val rw = Path().apply {
                        moveTo(center.x + 4f * scale, center.y + mBob)
                        lineTo(center.x + 21f * scale, center.y - 14f * scale + wingFlap)
                        lineTo(center.x + 12f * scale, center.y + 4f * scale + mBob)
                        close()
                    }
                    drawPath(lw, Color(0xFFE3F0FF))
                    drawPath(lw, outline, style = Stroke(strokeW * 0.8f))
                    drawPath(rw, Color(0xFFE3F0FF))
                    drawPath(rw, outline, style = Stroke(strokeW * 0.8f))
                }
                MountType.NONE -> Unit
            }
        }

        val hy = center.y + mountOffsetY

        // Flowing Cape with crisp dark outline
        val capeSway = sin(walkPhase * 1.6f) * 2.5f * scale
        val capePath = Path().apply {
            moveTo(center.x - 7.5f * widthFactor * scale, hy - 6.5f * scale + bob)
            lineTo(center.x + 7.5f * widthFactor * scale, hy - 6.5f * scale + bob)
            lineTo(center.x + (10f - flip * 2.4f) * scale + capeSway, hy + 10.5f * scale + bob)
            lineTo(center.x - (10f + flip * 2.4f) * scale + capeSway, hy + 10.5f * scale + bob)
            close()
        }
        drawPath(capePath, color = cape)
        drawPath(capePath, color = outline, style = Stroke(width = strokeW * 0.9f))
        if (capeDef != null && capeDef.rarity >= Rarity.RARE) {
            drawPath(capePath, color = capeDef.rarity.color.copy(alpha = 0.72f), style = Stroke(width = 1.0f * scale))
        }

        // Sandaled Legs
        if (mount == MountType.NONE) {
            val lTop = Offset(center.x - 5.6f * scale, hy + 4.5f * scale + legSwing * 0.35f)
            val rTop = Offset(center.x + 1.4f * scale, hy + 4.5f * scale - legSwing * 0.35f)
            drawRoundRect(skin, lTop, Size(4.2f * scale, 6.2f * scale), CornerRadius(1.2f * scale))
            drawRect(Color(0xFF7D5029), Offset(lTop.x, lTop.y + 3.8f * scale), Size(4.2f * scale, 2.8f * scale))
            drawRoundRect(outline, lTop, Size(4.2f * scale, 6.6f * scale), CornerRadius(1.2f * scale), style = Stroke(strokeW * 0.8f))

            drawRoundRect(skin, rTop, Size(4.2f * scale, 6.2f * scale), CornerRadius(1.2f * scale))
            drawRect(Color(0xFF7D5029), Offset(rTop.x, rTop.y + 3.8f * scale), Size(4.2f * scale, 2.8f * scale))
            drawRoundRect(outline, rTop, Size(4.2f * scale, 6.6f * scale), CornerRadius(1.2f * scale), style = Stroke(strokeW * 0.8f))
        }

        // Classic Greek Tunic / Armor Body (with pleated chiton folds & ornate border!)
        val bw = 15.2f * widthFactor * scale
        val bx = center.x - bw / 2f
        val by = hy - 6.8f * scale + bob
        val bh = 13.6f * scale
        drawRoundRect(
            color = if (hitFlash > 0f) Color.White else tunic,
            topLeft = Offset(bx, by),
            size = Size(bw, bh),
            cornerRadius = CornerRadius(2.4f * scale),
        )
        // Pleated linen folds on white Greek tunics
        if (isWhiteTunic && hitFlash <= 0f) {
            drawRect(tunicShade, Offset(bx + bw * 0.20f, by + 1f * scale), Size(1.3f * scale, bh - 2f * scale))
            drawRect(tunicShade, Offset(bx + bw * 0.48f, by + 1f * scale), Size(1.3f * scale, bh - 2f * scale))
            drawRect(tunicShade, Offset(bx + bw * 0.76f, by + 1f * scale), Size(1.3f * scale, bh - 2f * scale))
        }
        // Greek waistband + ornate skirt hem trim
        drawRect(trimColor, Offset(bx, by + bh * 0.56f), Size(bw, 2.1f * scale))
        drawRect(trimColor, Offset(bx, by + bh - 2.3f * scale), Size(bw, 1.9f * scale))
        // Subtle gold buckle in center of belt
        drawRect(gold, Offset(center.x - 1.5f * scale, by + bh * 0.54f), Size(3f * scale, 2.6f * scale))
        // Diagonal sash across white tunics for classic Hellenistic look
        if (isWhiteTunic && hitFlash <= 0f) {
            drawLine(
                color = trimColor.copy(alpha = 0.85f),
                start = Offset(bx + 1.5f * scale, by + 1.2f * scale),
                end = Offset(bx + bw - 1.5f * scale, by + bh * 0.58f),
                strokeWidth = 1.6f * scale,
            )
        }
        drawRoundRect(outline, Offset(bx, by), Size(bw, bh), CornerRadius(2.4f * scale), style = Stroke(strokeW))

        // Pauldrons / Fibula clasps
        val pColor = Color(shoulderDef?.visualColorHex ?: 0xFFF5C962)
        val pRadius = (if (shoulderDef != null) 3.6f else 2.6f) * scale
        drawCircle(pColor, pRadius, Offset(bx + 1.2f * scale, by + 1.8f * scale))
        drawCircle(outline, pRadius, Offset(bx + 1.2f * scale, by + 1.8f * scale), style = Stroke(strokeW * 0.8f))
        drawCircle(pColor, pRadius, Offset(bx + bw - 1.2f * scale, by + 1.8f * scale))
        drawCircle(outline, pRadius, Offset(bx + bw - 1.2f * scale, by + 1.8f * scale), style = Stroke(strokeW * 0.8f))

        // Head with crisp pixel outline
        val headCenter = Offset(center.x, hy - 12.6f * scale + bob)
        drawCircle(if (hitFlash > 0f) Color.White else skin, 6.7f * scale, headCenter)
        drawCircle(outline, 6.7f * scale, headCenter, style = Stroke(strokeW))
        drawArc(hair, 175f, 190f, true, Offset(center.x - 7.1f * scale, hy - 19.6f * scale + bob), Size(14.2f * scale, 11f * scale))

        // Equipped Helm / Laurels layer
        if (helmDef != null) {
            val hCol = Color(helmDef.visualColorHex)
            drawArc(hCol, 180f, 180f, true, Offset(center.x - 7.2f * scale, hy - 20f * scale + bob), Size(14.4f * scale, 9.6f * scale))
            drawArc(outline, 180f, 180f, false, Offset(center.x - 7.2f * scale, hy - 20f * scale + bob), Size(14.4f * scale, 9.6f * scale), style = Stroke(strokeW * 0.8f))
            if (helmDef.rarity >= Rarity.RARE) {
                drawRect(Color(0xFFD63B3B), Offset(center.x - 2f * scale, hy - 24f * scale + bob), Size(4f * scale, 5.2f * scale))
                drawRect(outline, Offset(center.x - 2f * scale, hy - 24f * scale + bob), Size(4f * scale, 5.2f * scale), style = Stroke(strokeW * 0.7f))
            }
        } else {
            when (heroClass) {
                HeroClass.HOPLITA, HeroClass.HIJO_ARES -> {
                    drawRect(Color(0xFFD63B3B), Offset(center.x - 1.8f * scale, hy - 22.5f * scale + bob), Size(3.6f * scale, 4.4f * scale))
                    drawRect(outline, Offset(center.x - 1.8f * scale, hy - 22.5f * scale + bob), Size(3.6f * scale, 4.4f * scale), style = Stroke(strokeW * 0.7f))
                }
                HeroClass.ORACULO, HeroClass.ELEMENTALISTA -> {
                    drawArc(gold, 190f, 160f, false, Offset(center.x - 8f * scale, hy - 19.6f * scale + bob), Size(16f * scale, 8.2f * scale), style = Stroke(width = 1.9f * scale))
                }
                HeroClass.CAZADOR -> {
                    drawCircle(Color(0xFF9BD4FF), 2.3f * scale, Offset(center.x, hy - 17.5f * scale + bob))
                }
            }
        }

        // Expressive Eyes
        val ex = facingX.coerceIn(-0.6f, 0.6f) * 2.2f * scale
        drawCircle(eyes, 1.25f * scale, Offset(center.x - 2.2f * scale + ex, hy - 11.8f * scale + bob))
        drawCircle(eyes, 1.25f * scale, Offset(center.x + 2.2f * scale + ex, hy - 11.8f * scale + bob))

        // Weapon + offhand shield
        val wColor = Color(weaponDef?.visualColorHex ?: 0xFFEAF0F7)
        val angleDeg = (atan2(facingY, facingX) * 180f / PI.toFloat()) + (attackSwing * 58f)
        rotate(degrees = angleDeg, pivot = Offset(center.x, hy + bob)) {
            when (heroClass) {
                HeroClass.HOPLITA, HeroClass.HIJO_ARES -> {
                    if (weaponDef != null && weaponDef.rarity >= Rarity.EPIC) {
                        drawLine(weaponDef.rarity.color.copy(alpha = 0.45f), Offset(center.x + 8f * scale, hy + bob), Offset(center.x + 24f * scale, hy + bob), strokeWidth = 6.5f * scale, cap = StrokeCap.Round)
                    }
                    drawLine(outline, Offset(center.x + 8f * scale, hy + bob), Offset(center.x + 22.5f * scale, hy + bob), strokeWidth = 5.2f * scale, cap = StrokeCap.Round)
                    drawLine(wColor, Offset(center.x + 8f * scale, hy + bob), Offset(center.x + 21.5f * scale, hy + bob), strokeWidth = 3.0f * scale, cap = StrokeCap.Round)
                    drawRect(gold, Offset(center.x + 7f * scale, hy - 3.6f * scale + bob), Size(2.4f * scale, 7.2f * scale))
                }
                HeroClass.ORACULO, HeroClass.ELEMENTALISTA -> {
                    drawLine(outline, Offset(center.x + 6f * scale, hy + 4f * scale + bob), Offset(center.x + 20f * scale, hy - 2f * scale + bob), strokeWidth = 4.4f * scale, cap = StrokeCap.Round)
                    drawLine(Color(0xFF9D7234), Offset(center.x + 6f * scale, hy + 4f * scale + bob), Offset(center.x + 20f * scale, hy - 2f * scale + bob), strokeWidth = 2.4f * scale, cap = StrokeCap.Round)
                    drawCircle(wColor, 4.0f * scale, Offset(center.x + 21f * scale, hy - 2f * scale + bob))
                    drawCircle(outline, 4.0f * scale, Offset(center.x + 21f * scale, hy - 2f * scale + bob), style = Stroke(strokeW * 0.7f))
                }
                HeroClass.CAZADOR -> {
                    drawArc(outline, -65f, 130f, false, Offset(center.x + 5f * scale, hy - 9f * scale + bob), Size(12.5f * scale, 18.5f * scale), style = Stroke(width = 4.2f * scale))
                    drawArc(wColor, -65f, 130f, false, Offset(center.x + 5f * scale, hy - 9f * scale + bob), Size(12.5f * scale, 18.5f * scale), style = Stroke(width = 2.4f * scale))
                }
            }
        }

        // Visible off-hand Aspis shield
        if (shieldDef != null && heroClass != HeroClass.CAZADOR) {
            val sx = center.x - flip * 9.2f * scale
            drawCircle(Color(shieldDef.visualColorHex), 5.8f * scale, Offset(sx, hy + 1f * scale + bob))
            drawCircle(gold, 5.8f * scale, Offset(sx, hy + 1f * scale + bob), style = Stroke(width = 1.6f * scale))
            drawCircle(outline, 6.2f * scale, Offset(sx, hy + 1f * scale + bob), style = Stroke(width = strokeW * 0.7f))
        }

        // Shield aura
        if (shieldActive) {
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0x55FFE699), Color(0x00F5C962)), Offset(center.x, hy - 2f * scale), 25f * scale),
                radius = 25f * scale,
                center = Offset(center.x, hy - 2f * scale),
            )
            drawCircle(Color(0xCCFFE699), 21f * scale, Offset(center.x, hy - 2f * scale), style = Stroke(width = 2.2f * scale))
        }
    }

    fun DrawScope.renderWorld(
        map: RegionBuilder.RegionMapData,
        camX: Float,
        camY: Float,
        zoom: Float,
        shakeX: Float,
        shakeY: Float,
        timeSec: Float,
        timeOfDay: TimeOfDay,
        weather: WeatherType,
        lightningAlpha: Float,
        playerX: Float,
        playerY: Float,
        facingX: Float,
        facingY: Float,
        walkPhase: Float,
        attackSwing: Float,
        shieldActive: Boolean,
        playerHitFlash: Float,
        appearance: HeroAppearance,
        heroClass: HeroClass,
        mount: MountType,
        equippedDefs: Map<EquipSlot, ItemDef>,
        selectedTargetId: String?,
        enemies: List<EnemyEntity>,
        projectiles: List<Projectile>,
        slashes: List<SlashArc>,
        particles: List<Particle>,
        floatingTexts: List<FloatingText>,
        pickups: List<PickupEntity>,
        crops: List<CropPlot>,
        chests: List<TreasureChest>,
        nodes: List<HarvestNode>,
        critters: List<AmbientCritter>,
        torches: List<PlacedTorch>,
        relicClaimed: Boolean,
        textMeasurer: TextMeasurer,
        acidPuddles: List<AcidPuddle> = emptyList(),
        brokenAmphoras: Set<String> = emptySet(),
        npcMarkerFn: (String) -> String? = { null },
        objectivePos: Triple<Float, Float, String>? = null,
        groundCracks: List<GroundCrack> = emptyList(),
        safeTopPx: Float = 220f,
        safeBottomPx: Float = 220f,
        safeLeftPx: Float = 24f,
        safeRightPx: Float = 24f,
        puzzles: List<PuzzleElement> = emptyList(),
        crackedWalls: List<CrackedWall> = emptyList(),
        parryActive: Boolean = false,
        colorblindMode: Boolean = false,
        language: GameLanguage = GameLanguage.ES,
        gadgets: List<DeployedGadget> = emptyList(),
        sanctuaryLevel: Int = 1,
        sanctuaryAnvilLevel: Int = 1,
        trophiesUnlocked: Set<BossTrophy> = emptySet(),
        patronGod: DeityPatron = DeityPatron.ATENEA,
    ) {
        val ts = GameCatalog.TILE_SIZE
        val vw = size.width
        val vh = size.height
        val mapW = GameCatalog.MAP_COLS * ts
        val mapH = GameCatalog.MAP_ROWS * ts

        // Strict camera clamping so NO dark void ever appears outside map bounds
        val halfViewW = vw / (2f * zoom)
        val halfViewH = vh / (2f * zoom)
        val clampedCamX = if (halfViewW * 2f >= mapW) mapW / 2f else camX.coerceIn(halfViewW, mapW - halfViewW)
        val clampedCamY = if (halfViewH * 2f >= mapH) mapH / 2f else camY.coerceIn(halfViewH, mapH - halfViewH)

        val ox = vw / 2f - clampedCamX * zoom + shakeX
        val oy = vh / 2f - clampedCamY * zoom + shakeY
        fun wx(x: Float) = x * zoom + ox
        fun wy(y: Float) = y * zoom + oy

        // Natural perimeter sea/cliff backing (in case ultra-tall screens exceed map bounds)
        val outerColor = when (map.id) {
            RegionId.ARCADIA -> Color(0xFF1E3A24)
            RegionId.SIRENS -> Color(0xFF1B5B82)
            RegionId.LERNA -> Color(0xFF1A3628)
            RegionId.CRETE -> Color(0xFF332D26)
            RegionId.OLYMPUS -> Color(0xFF8AA8CE)
            RegionId.TARTARUS -> Color(0xFF1D1013)
            RegionId.ARENA -> Color(0xFF2B241E)
        }
        drawRect(outerColor)

        val minC = ((clampedCamX - halfViewW) / ts).toInt().coerceIn(0, GameCatalog.MAP_COLS - 1)
        val maxC = ((clampedCamX + halfViewW) / ts + 1).toInt().coerceIn(0, GameCatalog.MAP_COLS - 1)
        val minR = ((clampedCamY - halfViewH) / ts).toInt().coerceIn(0, GameCatalog.MAP_ROWS - 1)
        val maxR = ((clampedCamY + halfViewH) / ts + 1).toInt().coerceIn(0, GameCatalog.MAP_ROWS - 1)

        // Cached pixel-art tile rendering (FilterQuality.None -> crisp pixels, zero checkerboard!)
        for (r in minR..maxR) {
            for (c in minC..maxC) {
                val t = map.tiles[r][c]
                val x0 = wx(c * ts).roundToInt()
                val y0 = wy(r * ts).roundToInt()
                val x1 = wx((c + 1) * ts).roundToInt()
                val y1 = wy((r + 1) * ts).roundToInt()
                val w = (x1 - x0).coerceAtLeast(1) + 1
                val h = (y1 - y0).coerceAtLeast(1) + 1
                val variant = (hash2d(c, r, map.id.ordinal) ushr 1) and 3
                val bmp = getCachedTile(map.id, t, variant)

                drawImage(
                    image = bmp,
                    dstOffset = IntOffset(x0, y0),
                    dstSize = IntSize(w, h),
                    filterQuality = FilterQuality.None,
                )

                // Organic autotiled shoreline transition (wet sand lip + rounded foam + animated waves!)
                if (t == TileType.WATER) {
                    val nLand = r > 0 && !map.tiles[r - 1][c].water
                    val sLand = r < GameCatalog.MAP_ROWS - 1 && !map.tiles[r + 1][c].water
                    val wLand = c > 0 && !map.tiles[r][c - 1].water
                    val eLand = c < GameCatalog.MAP_COLS - 1 && !map.tiles[r][c + 1].water
                    val wetSand = Color(0xCCBEA06B)
                    val foamCol = Color(0xBBEBF9FF)
                    val wave = sin(timeSec * 3.1f + c * 0.9f + r * 0.5f) * 1.6f * zoom
                    if (nLand) {
                        drawRect(wetSand, Offset(x0.toFloat(), y0.toFloat()), Size(w.toFloat(), 5.5f * zoom))
                        drawRect(foamCol, Offset(x0.toFloat(), y0 + 4.5f * zoom + wave), Size(w.toFloat(), 2.8f * zoom))
                    }
                    if (sLand) {
                        drawRect(wetSand, Offset(x0.toFloat(), y0 + h - 5.5f * zoom), Size(w.toFloat(), 5.5f * zoom))
                        drawRect(foamCol, Offset(x0.toFloat(), y0 + h - 7.5f * zoom - wave), Size(w.toFloat(), 2.4f * zoom))
                    }
                    if (wLand) {
                        drawRect(wetSand, Offset(x0.toFloat(), y0.toFloat()), Size(5.5f * zoom, h.toFloat()))
                        drawRect(foamCol, Offset(x0 + 4.5f * zoom + wave, y0.toFloat()), Size(2.4f * zoom, h.toFloat()))
                    }
                    if (eLand) {
                        drawRect(wetSand, Offset(x0 + w - 5.5f * zoom, y0.toFloat()), Size(5.5f * zoom, h.toFloat()))
                        drawRect(foamCol, Offset(x0 + w - 7.5f * zoom - wave, y0.toFloat()), Size(2.4f * zoom, h.toFloat()))
                    }
                    // Rounded organic shore corners where two land edges meet
                    if (nLand && wLand) drawCircle(wetSand, 9f * zoom, Offset(x0.toFloat(), y0.toFloat()))
                    if (nLand && eLand) drawCircle(wetSand, 9f * zoom, Offset(x0 + w.toFloat(), y0.toFloat()))
                    if (sLand && wLand) drawCircle(wetSand, 9f * zoom, Offset(x0.toFloat(), y0 + h.toFloat()))
                    if (sLand && eLand) drawCircle(wetSand, 9f * zoom, Offset(x0 + w.toFloat(), y0 + h.toFloat()))
                    // Gentle wave glints inside open water
                    val sh = sin(timeSec * 2.4f + c * 0.9f + r * 0.7f) * 4f * zoom
                    if ((c + r) % 2 == 0) {
                        drawRect(Color(0x66BCEBFF), Offset(x0 + 6f * zoom + sh, y0 + 13f * zoom), Size(14f * zoom, 2.2f * zoom))
                    }
                    if ((c * 3 + r) % 5 == 0) {
                        val glint = ((sin(timeSec * 3.8f + c + r) + 1f) * 0.5f)
                        drawCircle(Color(0xFFFFFFFF).copy(alpha = 0.25f + glint * 0.45f), 1.8f * zoom, Offset(x0 + 22f * zoom, y0 + 20f * zoom))
                    }
                } else if (t == TileType.SWAMP_WATER) {
                    val mudLip = Color(0xBB3A4D30)
                    if (r > 0 && !map.tiles[r - 1][c].water) drawRect(mudLip, Offset(x0.toFloat(), y0.toFloat()), Size(w.toFloat(), 5f * zoom))
                    if (r < GameCatalog.MAP_ROWS - 1 && !map.tiles[r + 1][c].water) drawRect(mudLip, Offset(x0.toFloat(), y0 + h - 5f * zoom), Size(w.toFloat(), 5f * zoom))
                    if (c > 0 && !map.tiles[r][c - 1].water) drawRect(mudLip, Offset(x0.toFloat(), y0.toFloat()), Size(5f * zoom, h.toFloat()))
                    if (c < GameCatalog.MAP_COLS - 1 && !map.tiles[r][c + 1].water) drawRect(mudLip, Offset(x0 + w - 5f * zoom, y0.toFloat()), Size(5f * zoom, h.toFloat()))
                    val bub = sin(timeSec * 2.1f + c * 1.4f + r)
                    if (bub > 0.6f) {
                        drawCircle(Color(0x9999F592), (2f + bub * 1.8f) * zoom, Offset(x0 + 16f * zoom, y0 + 16f * zoom))
                    }
                } else if (t == TileType.LAVA) {
                    val glow = (sin(timeSec * 3.0f + c * 0.8f + r * 0.6f) + 1f) * 0.5f
                    drawRect(Color(0xFFFFA838).copy(alpha = 0.14f + glow * 0.16f), Offset(x0.toFloat(), y0.toFloat()), Size(w.toFloat(), h.toFloat()))
                } else if (t == TileType.DIRT) {
                    val grassCol = if (map.id == RegionId.LERNA) Color(0xCC284F38) else Color(0xCC3F6E35)
                    val gUp = r > 0 && map.tiles[r - 1][c] == TileType.GRASS
                    val gDown = r < GameCatalog.MAP_ROWS - 1 && map.tiles[r + 1][c] == TileType.GRASS
                    val gLeft = c > 0 && map.tiles[r][c - 1] == TileType.GRASS
                    val gRight = c < GameCatalog.MAP_COLS - 1 && map.tiles[r][c + 1] == TileType.GRASS
                    val stoneLip = Color(0xFFBEB299)
                    val stoneShade = Color(0xFF756852)
                    if (gUp) {
                        drawRect(grassCol, Offset(x0.toFloat(), y0.toFloat()), Size(w.toFloat(), 2.6f * zoom))
                        drawRect(stoneLip.copy(alpha = 0.72f), Offset(x0 + 2f * zoom, y0 + 2.2f * zoom), Size((w - 4f * zoom).coerceAtLeast(1f), 2.0f * zoom))
                    }
                    if (gDown) {
                        drawRect(grassCol, Offset(x0.toFloat(), y0 + h - 3.0f * zoom), Size(w.toFloat(), 2.8f * zoom))
                        drawRect(stoneShade.copy(alpha = 0.68f), Offset(x0 + 2f * zoom, y0 + h - 4.6f * zoom), Size((w - 4f * zoom).coerceAtLeast(1f), 1.8f * zoom))
                    }
                    if (gLeft) {
                        drawRect(grassCol, Offset(x0.toFloat(), y0.toFloat()), Size(2.4f * zoom, h.toFloat()))
                        drawRect(stoneLip.copy(alpha = 0.62f), Offset(x0 + 2.2f * zoom, y0 + 2f * zoom), Size(1.8f * zoom, (h - 4f * zoom).coerceAtLeast(1f)))
                    }
                    if (gRight) {
                        drawRect(grassCol, Offset(x0 + w - 2.6f * zoom, y0.toFloat()), Size(2.6f * zoom, h.toFloat()))
                        drawRect(stoneShade.copy(alpha = 0.62f), Offset(x0 + w - 4.2f * zoom, y0 + 2f * zoom), Size(1.8f * zoom, (h - 4f * zoom).coerceAtLeast(1f)))
                    }
                    // Softened rounded corner stepping stones where two edges meet
                    if (gUp && gLeft) drawCircle(grassCol, 6.2f * zoom, Offset(x0.toFloat(), y0.toFloat()))
                    if (gUp && gRight) drawCircle(grassCol, 6.2f * zoom, Offset((x0 + w).toFloat(), y0.toFloat()))
                    if (gDown && gLeft) drawCircle(grassCol, 6.2f * zoom, Offset(x0.toFloat(), (y0 + h).toFloat()))
                    if (gDown && gRight) drawCircle(grassCol, 6.2f * zoom, Offset((x0 + w).toFloat(), (y0 + h).toFloat()))
                    if ((gUp && gLeft) || (gDown && gRight)) {
                        drawRoundRect(stoneLip, Offset(x0 + 4f * zoom, y0 + 4f * zoom), Size(6f * zoom, 4.5f * zoom), CornerRadius(1.5f * zoom))
                    }
                    // Central Olympic sun/meander mosaic medallion inside interior 3x3 plaza tiles
                    val isCenterPlaza = !gUp && !gDown && !gLeft && !gRight &&
                        ((map.id == RegionId.ARCADIA && c == 14 && r == 11) || (c == 15 && r == 12 && map.tiles[r][c] == TileType.DIRT))
                    if (isCenterPlaza) {
                        val mc = Offset(x0 + w / 2f, y0 + h / 2f)
                        drawCircle(Color(0xFFDFD5BE), 13f * zoom, mc)
                        drawCircle(Color(0xFFB88424), 13f * zoom, mc, style = Stroke(2.0f * zoom))
                        drawCircle(Color(0xFFD9AC4E), 9f * zoom, mc, style = Stroke(1.3f * zoom))
                        drawCircle(Color(0xFF8C5B29), 4.5f * zoom, mc)
                        for (k in 0 until 8) {
                            val a = k * (PI.toFloat() / 4f)
                            drawLine(
                                color = Color(0xFFF5C962),
                                start = Offset(mc.x + cos(a) * 5f * zoom, mc.y + sin(a) * 5f * zoom),
                                end = Offset(mc.x + cos(a) * 11f * zoom, mc.y + sin(a) * 11f * zoom),
                                strokeWidth = 1.4f * zoom,
                            )
                        }
                    }
                } else if (t == TileType.MARBLE) {
                    if (r < GameCatalog.MAP_ROWS - 1 && map.tiles[r + 1][c] != TileType.MARBLE) {
                        drawRect(Color(0x555D503B), Offset(x0.toFloat(), y0 + h - 4f * zoom), Size(w.toFloat(), 4f * zoom))
                    }
                } else if (t == TileType.WALL) {
                    // Soft inner shadow / organic cliff bevel so outer borders never look flat
                    if (r == 0 || r == GameCatalog.MAP_ROWS - 1 || c == 0 || c == GameCatalog.MAP_COLS - 1) {
                        drawRect(Color.Black.copy(alpha = 0.22f), Offset(x0.toFloat(), y0.toFloat()), Size(w.toFloat(), h.toFloat()))
                    }
                }
            }
        }

        // Acid puddle hazards (Hydra / Dryad / Chronos)
        acidPuddles.forEach { ap ->
            val ax = wx(ap.x)
            val ay = wy(ap.y)
            val fade = (ap.life / 1.2f).coerceIn(0f, 1f)
            val ar = ap.radius * zoom
            drawOval(Color(0x9935B853).copy(alpha = 0.55f * fade), Offset(ax - ar, ay - ar * 0.72f), Size(ar * 2f, ar * 1.44f))
            drawOval(Color(0xAA8EF086).copy(alpha = 0.65f * fade), Offset(ax - ar, ay - ar * 0.72f), Size(ar * 2f, ar * 1.44f), style = Stroke(2f * zoom))
            val bub = sin(timeSec * 5f + ap.x) * 3f * zoom
            drawCircle(Color(0xCCBBFFAA).copy(alpha = fade), 3.2f * zoom, Offset(ax + bub, ay - 2f * zoom))
        }

        // Crop plots
        crops.filter { it.region == map.id }.forEach { crop ->
            val cx = wx(crop.x)
            val cy = wy(crop.y)
            drawRoundRect(Color(0xFF533920), Offset(cx - 14f * zoom, cy - 11f * zoom), Size(28f * zoom, 22f * zoom), CornerRadius(4f * zoom))
            drawRoundRect(Color(0xFF362211), Offset(cx - 14f * zoom, cy - 11f * zoom), Size(28f * zoom, 22f * zoom), CornerRadius(4f * zoom), style = Stroke(1.2f * zoom))
            val out = Color(0xFF1A120C)
            when (crop.stage) {
                0 -> drawRect(Color(0xFF3E2915), Offset(cx - 9f * zoom, cy - 4f * zoom), Size(18f * zoom, 3f * zoom))
                1 -> {
                    drawRect(Color(0xFF2D6636), Offset(cx - 0.9f * zoom, cy - 1f * zoom), Size(1.8f * zoom, 5f * zoom))
                    val sp = Path().apply {
                        moveTo(cx, cy + zoom)
                        lineTo(cx - 4.5f * zoom, cy - 3.5f * zoom)
                        lineTo(cx - 0.5f * zoom, cy - 4.5f * zoom)
                        close()
                    }
                    val sp2 = Path().apply {
                        moveTo(cx, cy + zoom)
                        lineTo(cx + 4.5f * zoom, cy - 3.5f * zoom)
                        lineTo(cx + 0.5f * zoom, cy - 4.5f * zoom)
                        close()
                    }
                    drawPath(sp, Color(0xFF63D471))
                    drawPath(sp, out, style = Stroke(0.75f * zoom))
                    drawPath(sp2, Color(0xFF4CA844))
                    drawPath(sp2, out, style = Stroke(0.75f * zoom))
                }
                2 -> {
                    for (dx in listOf(-5.5f, 0f, 5.5f)) {
                        drawRect(Color(0xFF2D6636), Offset(cx + (dx - 0.8f) * zoom, cy - 5f * zoom), Size(1.6f * zoom, 9f * zoom))
                        val leaf = Path().apply {
                            moveTo(cx + dx * zoom, cy - 6.5f * zoom)
                            lineTo(cx + (dx + 3.2f) * zoom, cy - 2f * zoom)
                            lineTo(cx + (dx - 3.2f) * zoom, cy - 2f * zoom)
                            close()
                        }
                        drawPath(leaf, Color(0xFF56C461))
                        drawPath(leaf, out, style = Stroke(0.7f * zoom))
                    }
                }
                else -> {
                    drawCircle(Color(0x33FFE699), 11f * zoom, Offset(cx, cy - 2f * zoom))
                    for (dx in listOf(-6f, 0f, 6f)) {
                        drawRect(Color(0xFF3E6E2F), Offset(cx + (dx - 0.8f) * zoom, cy - 6f * zoom), Size(1.6f * zoom, 10f * zoom))
                        drawRect(Color(0xFFF5C962), Offset(cx + (dx - 2.0f) * zoom, cy - 8.5f * zoom), Size(4.0f * zoom, 4.0f * zoom))
                        drawRect(out, Offset(cx + (dx - 2.0f) * zoom, cy - 8.5f * zoom), Size(4.0f * zoom, 4.0f * zoom), style = Stroke(0.65f * zoom))
                    }
                }
            }
        }

        // Boss & Cyclops seismic ground cracks
        groundCracks.forEach { gc ->
            val cx = wx(gc.x)
            val cy = wy(gc.y)
            val fade = (gc.life / gc.maxLife).coerceIn(0f, 1f)
            val r = gc.radius * zoom
            val fissureCol = Color(0xFF1A120E).copy(alpha = 0.72f * fade)
            val rimCol = Color(0xFF7A5B3E).copy(alpha = 0.45f * fade)
            drawCircle(fissureCol.copy(alpha = 0.25f * fade), r * 0.42f, Offset(cx, cy))
            for (i in 0 until 6) {
                val ang = (i * 60f + (gc.seed % 37)) * PI.toFloat() / 180f
                val midR = r * 0.52f
                val jitter = (((i + gc.seed) % 3) - 1) * 0.22f
                val mx = cx + cos(ang + jitter) * midR
                val my = cy + sin(ang + jitter) * midR
                val ex = cx + cos(ang) * r
                val ey = cy + sin(ang) * r
                drawLine(rimCol, Offset(cx, cy), Offset(mx, my), strokeWidth = 3.2f * zoom, cap = StrokeCap.Round)
                drawLine(fissureCol, Offset(cx, cy), Offset(mx, my), strokeWidth = 1.8f * zoom, cap = StrokeCap.Round)
                drawLine(fissureCol, Offset(mx, my), Offset(ex, ey), strokeWidth = 1.2f * zoom, cap = StrokeCap.Round)
            }
        }

        // Harvest nodes (ores & botanical herbs — crisp outlined pixel art, zero flat blobs!)
        nodes.filter { it.region == map.id && it.respawnTimer <= 0f }.forEach { n ->
            val nx = wx(n.x)
            val ny = wy(n.y)
            val outline = Color(0xFF18140F)
            drawOval(Color.Black.copy(alpha = 0.28f), Offset(nx - 11f * zoom, ny + 4.5f * zoom), Size(22f * zoom, 6f * zoom))
            when (n.kind) {
                HarvestKind.ORE_BRONZE -> {
                    val rock = Path().apply {
                        moveTo(nx - 11f * zoom, ny + 5f * zoom)
                        lineTo(nx - 8f * zoom, ny - 6f * zoom)
                        lineTo(nx - 1f * zoom, ny - 10f * zoom)
                        lineTo(nx + 7f * zoom, ny - 5f * zoom)
                        lineTo(nx + 11f * zoom, ny + 5f * zoom)
                        close()
                    }
                    drawPath(rock, Color(0xFF5A5D66))
                    val facet = Path().apply {
                        moveTo(nx - 1f * zoom, ny - 10f * zoom)
                        lineTo(nx + 7f * zoom, ny - 5f * zoom)
                        lineTo(nx + 2f * zoom, ny + 5f * zoom)
                        lineTo(nx - 4f * zoom, ny + 1f * zoom)
                        close()
                    }
                    drawPath(facet, Color(0xFF757985))
                    // Sharp bronze ore crystals
                    drawRect(Color(0xFFD49238), Offset(nx - 5.5f * zoom, ny - 4f * zoom), Size(4f * zoom, 4f * zoom))
                    drawRect(Color(0xFFFFE082), Offset(nx + 1.5f * zoom, ny - 2f * zoom), Size(4.2f * zoom, 3.6f * zoom))
                    drawRect(Color(0xFFB57224), Offset(nx - 1.5f * zoom, ny + 1f * zoom), Size(3.5f * zoom, 3f * zoom))
                    drawPath(rock, outline, style = Stroke(1.1f * zoom))
                }
                HarvestKind.ORE_OBSIDIAN -> {
                    val rock = Path().apply {
                        moveTo(nx - 12f * zoom, ny + 5f * zoom)
                        lineTo(nx - 7f * zoom, ny - 9f * zoom)
                        lineTo(nx + 1f * zoom, ny - 12f * zoom)
                        lineTo(nx + 9f * zoom, ny - 6f * zoom)
                        lineTo(nx + 12f * zoom, ny + 5f * zoom)
                        close()
                    }
                    drawPath(rock, Color(0xFF231D2E))
                    val shard = Path().apply {
                        moveTo(nx - 2f * zoom, ny - 11f * zoom)
                        lineTo(nx + 3f * zoom, ny - 5f * zoom)
                        lineTo(nx, ny + 2f * zoom)
                        lineTo(nx - 5f * zoom, ny - 3f * zoom)
                        close()
                    }
                    drawPath(shard, Color(0xFF8C5CE6))
                    drawRect(Color(0xFFC9A6FF), Offset(nx - 1.5f * zoom, ny - 8f * zoom), Size(2.4f * zoom, 5f * zoom))
                    drawPath(rock, outline, style = Stroke(1.1f * zoom))
                }
                HarvestKind.HERB_SACRED -> {
                    val pulse = 0.72f + 0.28f * sin(timeSec * 3.5f + n.x)
                    drawCircle(Color(0xFF7BE082).copy(alpha = 0.16f * pulse), 10f * zoom, Offset(nx, ny - 3f * zoom))
                    // Central & side serrated herb stems + leaves
                    val sway = sin(timeSec * 2.2f + n.x * 0.1f) * 1.1f * zoom
                    drawLine(Color(0xFF245930), Offset(nx, ny + 5f * zoom), Offset(nx + sway, ny - 8f * zoom), strokeWidth = 2.0f * zoom, cap = StrokeCap.Round)
                    val lLeaf = Path().apply {
                        moveTo(nx, ny + 2f * zoom)
                        lineTo(nx - 8f * zoom, ny - 2f * zoom + sway * 0.4f)
                        lineTo(nx - 4f * zoom, ny - 5.5f * zoom)
                        close()
                    }
                    val rLeaf = Path().apply {
                        moveTo(nx, ny + 1f * zoom)
                        lineTo(nx + 8.5f * zoom, ny - 2.5f * zoom + sway * 0.4f)
                        lineTo(nx + 4f * zoom, ny - 6f * zoom)
                        close()
                    }
                    drawPath(lLeaf, Color(0xFF47A854))
                    drawPath(lLeaf, outline, style = Stroke(0.9f * zoom))
                    drawPath(rLeaf, Color(0xFF63D471))
                    drawPath(rLeaf, outline, style = Stroke(0.9f * zoom))
                    // Golden sacred blossom petals at top
                    drawCircle(Color(0xFFFFF2B2), 2.3f * zoom, Offset(nx - 2.4f * zoom + sway, ny - 7.5f * zoom))
                    drawCircle(Color(0xFFFFF2B2), 2.3f * zoom, Offset(nx + 2.4f * zoom + sway, ny - 7.5f * zoom))
                    drawCircle(Color(0xFFF5C962), 2.1f * zoom, Offset(nx + sway, ny - 8.2f * zoom))
                    drawCircle(outline, 2.3f * zoom, Offset(nx + sway, ny - 8.2f * zoom), style = Stroke(0.7f * zoom))
                }
                HarvestKind.HERB_LUNAR -> {
                    val pulse = 0.72f + 0.28f * sin(timeSec * 3.8f + n.x)
                    drawCircle(Color(0xFF7FD4FF).copy(alpha = 0.20f * pulse), 11f * zoom, Offset(nx, ny - 4f * zoom))
                    val sway = sin(timeSec * 2.0f + n.y * 0.1f) * 1.1f * zoom
                    drawLine(Color(0xFF28596E), Offset(nx, ny + 5f * zoom), Offset(nx + sway, ny - 9f * zoom), strokeWidth = 2.0f * zoom, cap = StrokeCap.Round)
                    val lLeaf = Path().apply {
                        moveTo(nx, ny + 2f * zoom)
                        lineTo(nx - 7.5f * zoom, ny - 1.5f * zoom)
                        lineTo(nx - 3f * zoom, ny - 5f * zoom)
                        close()
                    }
                    val rLeaf = Path().apply {
                        moveTo(nx, ny + 2f * zoom)
                        lineTo(nx + 7.5f * zoom, ny - 1.5f * zoom)
                        lineTo(nx + 3f * zoom, ny - 5f * zoom)
                        close()
                    }
                    drawPath(lLeaf, Color(0xFF3E84A8))
                    drawPath(lLeaf, outline, style = Stroke(0.85f * zoom))
                    drawPath(rLeaf, Color(0xFF5DA9FF))
                    drawPath(rLeaf, outline, style = Stroke(0.85f * zoom))
                    // 4-point lunar star blossom
                    val star = Path().apply {
                        moveTo(nx + sway, ny - 13f * zoom)
                        lineTo(nx + 2.5f * zoom + sway, ny - 9.5f * zoom)
                        lineTo(nx + 6f * zoom + sway, ny - 8.5f * zoom)
                        lineTo(nx + 2.5f * zoom + sway, ny - 7.5f * zoom)
                        lineTo(nx + sway, ny - 4.5f * zoom)
                        lineTo(nx - 2.5f * zoom + sway, ny - 7.5f * zoom)
                        lineTo(nx - 6f * zoom + sway, ny - 8.5f * zoom)
                        lineTo(nx - 2.5f * zoom + sway, ny - 9.5f * zoom)
                        close()
                    }
                    drawPath(star, Color(0xFFDFF4FF))
                    drawPath(star, outline, style = Stroke(0.8f * zoom))
                }
            }
        }

        // Portals (labels culled & de-overlapped below)
        map.portals.forEach { portal ->
            val px = wx(portal.x)
            val py = wy(portal.y)
            val pulse = sin(timeSec * 3.5f) * 3f * zoom
            drawCircle(Brush.radialGradient(listOf(Color(0xCCFFE699), Color(0x665DA9FF), Color.Transparent), Offset(px, py), 28f * zoom + pulse), 28f * zoom + pulse, Offset(px, py))
            drawCircle(Color(0xFFFFE699), 12f * zoom, Offset(px, py), style = Stroke(width = 2.4f * zoom))
        }

        // Relic Pedestal
        if (!relicClaimed && map.relicX > 0f) {
            val rx = wx(map.relicX)
            val ry = wy(map.relicY)
            val bob = sin(timeSec * 3.2f) * 4f * zoom
            drawCircle(Color(0xFF8E8268), 16f * zoom, Offset(rx, ry + 4f * zoom))
            drawCircle(Brush.radialGradient(listOf(Color(0xDDFFE699), Color(0x55FFBE3B), Color.Transparent), Offset(rx, ry - 10f * zoom + bob), 30f * zoom), 30f * zoom, Offset(rx, ry - 10f * zoom + bob))
            val path = Path().apply {
                moveTo(rx, ry - 20f * zoom + bob)
                lineTo(rx + 9f * zoom, ry - 10f * zoom + bob)
                lineTo(rx, ry + bob)
                lineTo(rx - 9f * zoom, ry - 10f * zoom + bob)
                close()
            }
            drawPath(path, Color(0xFFFFD863))
            drawPath(path, Color.White, style = Stroke(width = 1.4f * zoom))
        }

        // Enemy telegraphs (differentiated per archetype: LINE charge, CONE petrify, RING sonic/seismic, CIRCLE)
        enemies.filter { !it.dead }.forEach { e ->
            val ex = wx(e.x)
            val ey = wy(e.y)
            if (e.id == selectedTargetId) {
                val r = (e.kind.radius + 9f + sin(timeSec * 7f) * 2f) * zoom
                drawCircle(Color(0xFFFFE699), r, Offset(ex, ey + 2f * zoom), style = Stroke(width = 2.6f * zoom))
            }
            if (e.telegraphTimer > 0f) {
                val progress = 1f - (e.telegraphTimer / e.telegraphDuration).coerceIn(0f, 1f)
                val rng = e.telegraphRange * zoom
                when (e.telegraphShape) {
                    "LINE" -> {
                        val endX = ex + cos(e.telegraphAngle) * rng
                        val endY = ey + sin(e.telegraphAngle) * rng
                        drawLine(Color(0x55E05252), Offset(ex, ey), Offset(endX, endY), strokeWidth = 28f * zoom, cap = StrokeCap.Round)
                        drawLine(Color(0xEEFF4747), Offset(ex, ey), Offset(ex + cos(e.telegraphAngle) * rng * progress, ey + sin(e.telegraphAngle) * rng * progress), strokeWidth = 10f * zoom, cap = StrokeCap.Round)
                    }
                    "CONE" -> {
                        val deg = e.telegraphAngle * 180f / PI.toFloat()
                        drawArc(Color(0x4463D471), deg - 27f, 54f, true, Offset(ex - rng, ey - rng), Size(rng * 2f, rng * 2f))
                        drawArc(Color(0xCC8EF086), deg - 27f, 54f, true, Offset(ex - rng * progress, ey - rng * progress), Size(rng * 2f * progress, rng * 2f * progress), style = Stroke(2.6f * zoom))
                    }
                    "RING" -> {
                        val col = if (e.kind.archetype == EnemyArchetype.SONIC_SIREN) Color(0xFF7FD4FF) else Color(0xFFFFAE42)
                        drawCircle(col.copy(alpha = 0.22f), rng, Offset(ex, ey))
                        drawCircle(col, rng * progress, Offset(ex, ey), style = Stroke(width = 3.2f * zoom))
                        drawCircle(col.copy(alpha = 0.8f), rng, Offset(ex, ey), style = Stroke(width = 1.6f * zoom))
                    }
                    else -> {
                        val rad = (e.kind.radius + if (e.kind.isBoss) 38f else 22f) * zoom
                        val tColor = if (e.interruptible) Color(0xFFFFD863) else Color(0xFFE05252)
                        drawCircle(tColor.copy(alpha = 0.26f), rad, Offset(ex, ey))
                        drawCircle(tColor, rad * progress, Offset(ex, ey), style = Stroke(width = 2.5f * zoom))
                    }
                }
            }
        }

        // Chests
        chests.filter { it.region == map.id }.forEach { ch ->
            val cx = wx(ch.x)
            val cy = wy(ch.y)
            drawOval(Color.Black.copy(alpha = 0.28f), Offset(cx - 12f * zoom, cy + 5f * zoom), Size(24f * zoom, 7f * zoom))
            drawRoundRect(if (ch.opened) Color(0xFF473728) else Color(0xFF8C531E), Offset(cx - 11f * zoom, cy - 8f * zoom), Size(22f * zoom, 16f * zoom), CornerRadius(3f * zoom))
            drawRect(if (ch.opened) Color(0xFF6B5D4A) else Color(0xFFF5C962), Offset(cx - 11f * zoom, cy - 2f * zoom), Size(22f * zoom, 3f * zoom))
            drawRoundRect(Color(0xFF14110D), Offset(cx - 11f * zoom, cy - 8f * zoom), Size(22f * zoom, 16f * zoom), CornerRadius(3f * zoom), style = Stroke(1.2f * zoom))
        }

        // Pixel-art world pickups (coin pouches, herbs, glowing crystals + optional colorblind shapes)
        pickups.forEach { p ->
            with(EnemySpriteRenderer) {
                drawPickupSprite(p, wx(p.x), wy(p.y), zoom, timeSec, colorblindMode = colorblindMode)
            }
        }

        // Environmental Puzzle Elements (pressure plates, ordered braziers, rotating Apollo solar mirrors)
        puzzles.filter { it.region == map.id }.forEach { pz ->
            val px = wx(pz.x)
            val py = wy(pz.y)
            val outline = Color(0xFF14110D)
            when (pz.kind) {
                PuzzleKind.PRESSURE_PLATE -> {
                    val col = if (pz.active || pz.solved) Color(0xFF7BE082) else Color(0xFF7A7368)
                    drawRoundRect(Color(0xFF3E3830), Offset(px - 14f * zoom, py - 10f * zoom), Size(28f * zoom, 20f * zoom), CornerRadius(3f * zoom))
                    drawRoundRect(col, Offset(px - 10f * zoom, py - 7f * zoom), Size(20f * zoom, 14f * zoom), CornerRadius(2f * zoom))
                    drawRoundRect(outline, Offset(px - 10f * zoom, py - 7f * zoom), Size(20f * zoom, 14f * zoom), CornerRadius(2f * zoom), style = Stroke(1.2f * zoom))
                }
                PuzzleKind.BRAZIER_ORDER -> {
                    val lit = pz.active || pz.solved
                    val runeGlow = if (pz.solved) Color(0xFF7BE082) else if (lit) Color(0xFFFFD863) else Color(0xFF8C7A5B)
                    // Ambient stone rune circle when lit
                    if (lit) {
                        val pulse = 0.65f + 0.35f * sin(timeSec * 5f + pz.orderIndex)
                        drawCircle(runeGlow.copy(alpha = 0.16f * pulse), 22f * zoom, Offset(px, py + 2f * zoom))
                        drawCircle(runeGlow.copy(alpha = 0.42f * pulse), 18f * zoom, Offset(px, py + 2f * zoom), style = Stroke(1.2f * zoom))
                    }
                    // Ground shadow & stepped Greek marble altar plinth
                    drawOval(Color.Black.copy(alpha = 0.34f), Offset(px - 14f * zoom, py + 5f * zoom), Size(28f * zoom, 7.5f * zoom))
                    drawRect(Color(0xFF7E7565), Offset(px - 13f * zoom, py + 2f * zoom), Size(26f * zoom, 5f * zoom))
                    drawRect(outline, Offset(px - 13f * zoom, py + 2f * zoom), Size(26f * zoom, 5f * zoom), style = Stroke(1.0f * zoom))
                    drawRect(Color(0xFFB3A78E), Offset(px - 10f * zoom, py - 9f * zoom), Size(20f * zoom, 11.5f * zoom))
                    drawRect(Color(0xFFD9CFB6), Offset(px - 10f * zoom, py - 9f * zoom), Size(6f * zoom, 11.5f * zoom))
                    drawRect(outline, Offset(px - 10f * zoom, py - 9f * zoom), Size(20f * zoom, 11.5f * zoom), style = Stroke(1.0f * zoom))
                    // Carved bronze bowl rim
                    drawRect(if (lit) Color(0xFFD9AC4E) else Color(0xFF7A6A4E), Offset(px - 12f * zoom, py - 12.5f * zoom), Size(24f * zoom, 4f * zoom))
                    drawRect(outline, Offset(px - 12f * zoom, py - 12.5f * zoom), Size(24f * zoom, 4f * zoom), style = Stroke(0.95f * zoom))
                    // Carved Roman-numeral rune bars (I, II, III) — pure crisp geometric pixel art, no plain text
                    val bars = pz.orderIndex.coerceIn(1, 3)
                    val totalW = bars * 3.2f + (bars - 1) * 1.8f
                    var bx = px - (totalW / 2f) * zoom
                    for (bi in 0 until bars) {
                        drawRect(if (lit) runeGlow else Color(0xFF4F4639), Offset(bx, py - 6.8f * zoom), Size(2.4f * zoom, 6.2f * zoom))
                        bx += 5.0f * zoom
                    }
                    // Animated altar flame & floating embers when ignited
                    if (lit) {
                        val fl = sin(timeSec * 12f + pz.orderIndex) * 1.7f * zoom
                        drawCircle(Color(0xFFFF7A1A), 7.8f * zoom, Offset(px, py - 17.5f * zoom))
                        drawCircle(if (pz.solved) Color(0xFFA8FFB0) else Color(0xFFFFEC80), 4.2f * zoom, Offset(px + fl * 0.6f, py - 19f * zoom))
                        drawCircle(Color.White, 1.8f * zoom, Offset(px + fl * 0.4f, py - 19.5f * zoom))
                        val emberY = py - 24f * zoom - ((timeSec * 18f + pz.orderIndex * 7f) % 10f) * zoom
                        drawRect(Color(0xFFFFE066), Offset(px + fl * 1.2f, emberY), Size(1.8f * zoom, 1.8f * zoom))
                    }
                }
                PuzzleKind.SOLAR_MIRROR -> {
                    drawOval(Color.Black.copy(alpha = 0.30f), Offset(px - 11f * zoom, py + 5f * zoom), Size(22f * zoom, 6f * zoom))
                    drawRect(Color(0xFF6B5A3B), Offset(px - 6f * zoom, py - 2f * zoom), Size(12f * zoom, 8f * zoom))
                    val aligned = pz.angleStep == pz.targetAngle || pz.solved
                    val angRad = (pz.angleStep * 90f - 90f) * PI.toFloat() / 180f
                    val beamLen = if (aligned) 95f * zoom else 44f * zoom
                    drawLine(
                        color = if (aligned) Color(0xEEFFE699) else Color(0x88FFD863),
                        start = Offset(px, py - 10f * zoom),
                        end = Offset(px + cos(angRad) * beamLen, py - 10f * zoom + sin(angRad) * beamLen),
                        strokeWidth = if (aligned) 4.2f * zoom else 2.2f * zoom,
                        cap = StrokeCap.Round,
                    )
                    drawCircle(if (aligned) Color(0xFFFFE699) else Color(0xFFA8D8F0), 9.5f * zoom, Offset(px, py - 10f * zoom))
                    drawCircle(outline, 9.5f * zoom, Offset(px, py - 10f * zoom), style = Stroke(1.3f * zoom))
                }
            }
        }

        // Breakable Metroidvania Cracked Walls (require Mace of Hephaestus)
        crackedWalls.filter { it.region == map.id && !it.broken }.forEach { cw ->
            val cx = wx(cw.x)
            val cy = wy(cw.y)
            drawRoundRect(Color(0xFF4A433D), Offset(cx - 17f * zoom, cy - 18f * zoom), Size(34f * zoom, 32f * zoom), CornerRadius(3f * zoom))
            drawRoundRect(Color(0xFF1A1410), Offset(cx - 17f * zoom, cy - 18f * zoom), Size(34f * zoom, 32f * zoom), CornerRadius(3f * zoom), style = Stroke(1.5f * zoom))
            val pulse = 0.55f + 0.45f * sin(timeSec * 3.8f)
            val crackCol = Color(0xFFFFAE42).copy(alpha = pulse)
            drawLine(crackCol, Offset(cx - 10f * zoom, cy - 12f * zoom), Offset(cx + 2f * zoom, cy - 2f * zoom), strokeWidth = 2.0f * zoom)
            drawLine(crackCol, Offset(cx + 2f * zoom, cy - 2f * zoom), Offset(cx - 5f * zoom, cy + 9f * zoom), strokeWidth = 1.8f * zoom)
            drawLine(crackCol, Offset(cx + 2f * zoom, cy - 2f * zoom), Offset(cx + 11f * zoom, cy + 6f * zoom), strokeWidth = 1.6f * zoom)
        }

        // Collect screen-space label rects using DYNAMIC safe bounds derived from real orientation & HUD density!
        val drawnLabels = mutableListOf<Rect>()
        val safeLeft = safeLeftPx.coerceAtLeast(8f)
        val safeRight = (vw - safeRightPx).coerceAtLeast(safeLeft + 80f)
        val safeTop = safeTopPx.coerceAtLeast(24f)
        val safeBottom = (vh - safeBottomPx).coerceAtLeast(safeTop + 80f)

        fun drawSafeLabel(text: String, cx: Float, y: Float, color: Color, fontSizeSp: Float, withBg: Boolean = true) {
            val m = textMeasurer.measure(
                text,
                TextStyle(color = color, fontSize = fontSizeSp.sp, fontWeight = FontWeight.Bold),
            )
            val lw = m.size.width + if (withBg) 12f else 0f
            val lh = m.size.height + if (withBg) 5f else 0f
            val left = cx - lw / 2f
            val rect = Rect(left, y, left + lw, y + lh)
            if (rect.left < safeLeft || rect.right > safeRight || rect.top < safeTop || rect.bottom > safeBottom) return
            if (drawnLabels.any { it.overlaps(rect) }) return
            // Smooth alpha fade within 26px of HUD edges so labels gently vanish instead of abruptly clipping
            val edgeDist = minOf(
                rect.left - safeLeft,
                safeRight - rect.right,
                rect.top - safeTop,
                safeBottom - rect.bottom,
            )
            val fadeAlpha = (edgeDist / 26f).coerceIn(0f, 1f)
            if (fadeAlpha <= 0.08f) return
            drawnLabels.add(rect)
            if (withBg) {
                drawRoundRect(Color(0xD20D131D).copy(alpha = 0.82f * fadeAlpha), rect.topLeft, Size(lw, lh), CornerRadius(6f))
            }
            val faded = textMeasurer.measure(
                text,
                TextStyle(color = color.copy(alpha = fadeAlpha), fontSize = fontSizeSp.sp, fontWeight = FontWeight.Bold),
            )
            drawText(faded, topLeft = Offset(cx - faded.size.width / 2f, y + if (withBg) 2.5f else 0f))
        }

        // Y-Sorted Entities & Props
        val drawList = mutableListOf<Pair<Float, DrawScope.() -> Unit>>()
        map.props.forEach { prop ->
            val isBroken = prop.type == PropType.AMPHORA && "${map.id.name}_amp_${prop.x.toInt()}_${prop.y.toInt()}" in brokenAmphoras
            drawList.add(prop.y to {
                if (isBroken) drawBrokenAmphora(wx(prop.x), wy(prop.y), zoom)
                else if (prop.type == PropType.SANCTUARY_HOUSE) {
                    drawSanctuaryHouse(wx(prop.x), wy(prop.y), zoom, timeSec, sanctuaryLevel, sanctuaryAnvilLevel, trophiesUnlocked, patronGod)
                } else drawProp(prop, wx(prop.x), wy(prop.y), zoom, timeSec)
            })
        }
        gadgets.filter { it.region == map.id }.forEach { gd ->
            drawList.add(gd.y to { drawDeployedGadget(gd, wx(gd.x), wy(gd.y), zoom, timeSec) })
        }
        torches.filter { it.region == map.id }.forEach { t -> drawList.add(t.y to { drawTorch(wx(t.x), wy(t.y), zoom, timeSec) }) }
        map.npcs.forEach { npc ->
            val patrolX = npc.x + sin(timeSec * 0.7f) * npc.patrolDx
            val patrolY = npc.y + cos(timeSec * 0.7f) * npc.patrolDy
            drawList.add(patrolY to { drawNpc(npc, wx(patrolX), wy(patrolY), zoom, timeSec, textMeasurer, npcMarkerFn(npc.id)) })
        }
        enemies.filter { !it.dead }.forEach { e ->
            drawList.add(e.y to { drawEnemy(e, wx(e.x), wy(e.y), zoom, timeSec, textMeasurer) })
        }
        drawList.add(
            playerY to {
                renderHeroSprite(
                    center = Offset(wx(playerX), wy(playerY)),
                    scale = 1.24f * zoom,
                    appearance = appearance,
                    heroClass = heroClass,
                    facingX = facingX,
                    facingY = facingY,
                    walkPhase = walkPhase,
                    attackSwing = attackSwing,
                    shieldActive = shieldActive,
                    hitFlash = playerHitFlash,
                    mount = mount,
                    equippedDefs = equippedDefs,
                )
                if (parryActive) {
                    val hx = wx(playerX)
                    val hy = wy(playerY)
                    drawCircle(Color(0x55FFE699), 26f * zoom, Offset(hx, hy - 2f * zoom))
                    drawCircle(Color(0xFFFFF4BD), 24f * zoom, Offset(hx, hy - 2f * zoom), style = Stroke(3.2f * zoom))
                }
            },
        )
        drawList.sortBy { it.first }
        drawList.forEach { it.second(this) }

        // Viewport-culled non-overlapping world labels (drawn cleanly above sprites)
        map.npcs.forEach { npc ->
            val patrolX = npc.x + sin(timeSec * 0.7f) * npc.patrolDx
            val patrolY = npc.y + cos(timeSec * 0.7f) * npc.patrolDy
            drawSafeLabel(npc.name, wx(patrolX), wy(patrolY) + 12f * zoom, Color(0xFFF5EEDC), (8.2f * zoom).coerceIn(7.5f, 10.5f))
        }
        map.portals.forEach { portal ->
            val pLabel = if (language == GameLanguage.EN) GameI18n.regionTitle(language, portal.targetRegion) else portal.label
            drawSafeLabel(pLabel, wx(portal.x), wy(portal.y) - 29f * zoom, Color(0xFFFFE699), (8.2f * zoom).coerceIn(7.5f, 10.5f))
        }

        // Ambient critters
        critters.forEach { cr ->
            val cx = wx(cr.x)
            val cy = wy(cr.y) + sin(timeSec * cr.bobSpeed) * 4f * zoom
            drawCircle(Color(cr.colorHex).copy(alpha = 0.80f), 2.8f * zoom, Offset(cx, cy))
        }

        // Soft drifting cloud shadows & soaring pixel birds in outdoor regions
        if (timeOfDay == TimeOfDay.NOON || timeOfDay == TimeOfDay.DAWN || timeOfDay == TimeOfDay.DUSK) {
            if (map.id == RegionId.ARCADIA || map.id == RegionId.SIRENS || map.id == RegionId.OLYMPUS) {
                for (i in 0 until 2) {
                    val sx = ((timeSec * 14f + i * vw * 0.65f) % (vw + 260f)) - 130f
                    val sy = vh * (0.30f + i * 0.36f) + sin(timeSec * 0.25f + i) * 20f
                    drawOval(Color.Black.copy(alpha = 0.08f), Offset(sx, sy), Size(220f, 95f))
                }
                for (b in 0 until 2) {
                    val bx = ((timeSec * 36f + b * vw * 0.55f) % (vw + 100f)) - 50f
                    val by = vh * (0.20f + b * 0.26f) + sin(timeSec * 1.4f + b * 2f) * 14f
                    val flap = sin(timeSec * 9f + b) * 4.2f
                    // Faint shadow below soaring bird
                    drawOval(Color.Black.copy(alpha = 0.14f), Offset(bx - 6f, by + 26f), Size(12f, 4f))
                    // V-wing silhouette
                    drawLine(Color(0xFFF5EEDC), Offset(bx - 7f, by + flap), Offset(bx, by), strokeWidth = 1.9f, cap = StrokeCap.Round)
                    drawLine(Color(0xFFF5EEDC), Offset(bx, by), Offset(bx + 7f, by + flap), strokeWidth = 1.9f, cap = StrokeCap.Round)
                }
            }
        }

        // Sunlit pollen motes by day OR glowing fireflies at dusk/night
        val isNightLike = timeOfDay == TimeOfDay.DUSK || timeOfDay == TimeOfDay.NIGHT || timeOfDay == TimeOfDay.ECLIPSE
        val moteColor = if (isNightLike) Color(0xFFE8FF8A) else Color(0xFFFFF4C2)
        for (i in 0 until 14) {
            val mx = ((i * 113f + timeSec * (10f + (i % 3) * 5f)) % vw)
            val my = ((i * 167f + sin(timeSec * 0.9f + i) * 26f) % vh)
            val a = if (isNightLike) 0.35f + 0.5f * ((sin(timeSec * 3f + i) + 1f) * 0.5f) else 0.22f
            drawCircle(moteColor.copy(alpha = a), if (isNightLike) 2.3f else 1.7f, Offset(mx, my))
        }

        // Slashes, projectiles, particles, floating combat text
        slashes.forEach { s ->
            val ratio = (s.life / s.maxLife).coerceIn(0f, 1f)
            val rad = s.radius * zoom
            val startDeg = s.angle * 180f / PI.toFloat() - s.sweep / 2f
            drawArc(Color(s.colorHex).copy(alpha = ratio * 0.9f), startDeg, s.sweep, false, Offset(wx(s.x) - rad, wy(s.y) - rad), Size(rad * 2f, rad * 2f), style = Stroke(width = (10f * ratio + 2f) * zoom, cap = StrokeCap.Round))
        }
        projectiles.forEach { p ->
            val px = wx(p.x)
            val py = wy(p.y)
            drawCircle(Color(p.colorHex).copy(alpha = 0.35f), p.radius * 2f * zoom, Offset(px, py))
            drawCircle(Color(p.colorHex), p.radius * zoom, Offset(px, py))
            drawCircle(Color.White, p.radius * 0.45f * zoom, Offset(px, py))
        }
        particles.forEach { pt ->
            val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
            drawCircle(Color(pt.colorHex).copy(alpha = alpha), pt.size * zoom, Offset(wx(pt.x), wy(pt.y)))
        }
        floatingTexts.forEach { ft ->
            val alpha = (ft.life / ft.maxLife).coerceIn(0f, 1f)
            val measured = textMeasurer.measure(ft.text, TextStyle(color = Color(ft.colorHex).copy(alpha = alpha), fontSize = (12.5f * ft.scale).sp, fontWeight = FontWeight.ExtraBold))
            val tx = wx(ft.x) - measured.size.width / 2f
            val ty = wy(ft.y)
            // Crisp dark drop-shadow for readability over white tunics or marble
            val shadow = textMeasurer.measure(ft.text, TextStyle(color = Color.Black.copy(alpha = alpha * 0.8f), fontSize = (12.5f * ft.scale).sp, fontWeight = FontWeight.ExtraBold))
            drawText(shadow, topLeft = Offset(tx + 1.2f, ty + 1.2f))
            drawText(measured, topLeft = Offset(tx, ty))
        }

        // Dynamic Time-of-Day + Warm Altar/Torchlight
        if (timeOfDay.tintAlpha > 0f) drawRect(Color(timeOfDay.tintColor).copy(alpha = timeOfDay.tintAlpha))
        val glow = when (timeOfDay) {
            TimeOfDay.ECLIPSE -> 0.56f
            TimeOfDay.NIGHT -> 0.46f
            TimeOfDay.DUSK -> 0.25f
            else -> 0.12f
        }
        if (glow > 0.15f) {
            drawCircle(Brush.radialGradient(listOf(Color(0xFFFFD88A).copy(alpha = glow * 0.7f), Color.Transparent), Offset(wx(playerX), wy(playerY)), 118f * zoom), 118f * zoom, Offset(wx(playerX), wy(playerY)))
        }
        torches.filter { it.region == map.id }.forEach { t ->
            val fl = 1f + sin(timeSec * 10f + t.x) * 0.08f
            drawCircle(Brush.radialGradient(listOf(Color(0xFFFFB85C).copy(alpha = glow * 1.1f), Color.Transparent), Offset(wx(t.x), wy(t.y)), 115f * zoom * fl), 115f * zoom * fl, Offset(wx(t.x), wy(t.y)))
        }
        map.props.filter { it.type == PropType.BRAZIER || it.type == PropType.CAMPFIRE || it.type == PropType.HERMES_SHRINE }.forEach { pr ->
            val fl = 1f + sin(timeSec * 8f + pr.x) * 0.07f
            val col = if (pr.type == PropType.HERMES_SHRINE) Color(0xFF7FD4FF) else Color(0xFFFFAE42)
            drawCircle(Brush.radialGradient(listOf(col.copy(alpha = (glow + 0.06f) * 0.75f), Color.Transparent), Offset(wx(pr.x), wy(pr.y)), 80f * zoom * fl), 80f * zoom * fl, Offset(wx(pr.x), wy(pr.y)))
        }

        // Weather VFX
        when (weather) {
            WeatherType.RAIN, WeatherType.STORM -> {
                val cnt = if (weather == WeatherType.STORM) 55 else 35
                val dc = if (weather == WeatherType.STORM) Color(0x88CBE5FF) else Color(0x66A8D4FF)
                for (i in 0 until cnt) {
                    val rx = (i * 97f + timeSec * 240f) % vw
                    val ry = (i * 151f + timeSec * 620f) % vh
                    drawLine(dc, Offset(rx, ry), Offset(rx - 7f, ry + 18f), strokeWidth = 1.6f)
                }
            }
            WeatherType.MIST -> drawRect(Color(0x28DCE8F2))
            WeatherType.ASH -> {
                for (i in 0 until 26) {
                    val ax = (i * 83f + timeSec * 38f) % vw
                    val ay = (i * 129f + timeSec * 52f) % vh
                    drawCircle(Color(0xAAFF9A52), 2.4f, Offset(ax, ay))
                }
            }
            WeatherType.CLEAR -> Unit
        }
        if (lightningAlpha > 0f) drawRect(Color.White.copy(alpha = lightningAlpha))

        // Edge compass indicator pointing toward active quest objective (Boss, Relic, NPC, or Portal)
        val objective = objectivePos
            ?: enemies.firstOrNull { !it.dead && it.kind.isBoss }?.let { Triple(it.x, it.y, GameI18n.t(language, "compass_boss")) }
            ?: if (!relicClaimed && map.relicX > 0f) Triple(map.relicX, map.relicY, GameI18n.t(language, "compass_relic")) else null
        if (objective != null) {
            val oxScreen = wx(objective.first)
            val oyScreen = wy(objective.second)
            val onScreen = oxScreen in safeLeft..safeRight && oyScreen in safeTop..safeBottom
            if (!onScreen) {
                val angle = atan2(objective.second - playerY, objective.first - playerX)
                val distMeters = (hypot(objective.first - playerX, objective.second - playerY) / GameCatalog.TILE_SIZE * 2f).roundToInt()
                val edgePadX = (safeLeft + 28f).coerceAtMost(vw * 0.25f)
                val edgeRightPad = (safeRight - 28f).coerceAtLeast(vw * 0.75f)
                val edgeTop = (safeTop + 26f).coerceAtMost(vh * 0.45f)
                val edgeBottom = (safeBottom - 26f).coerceAtLeast(vh * 0.55f)
                val ix = (vw / 2f + cos(angle) * (vw * 0.42f)).coerceIn(edgePadX, edgeRightPad)
                val iy = (vh / 2f + sin(angle) * (vh * 0.34f)).coerceIn(edgeTop, edgeBottom)

                rotate(degrees = angle * 180f / PI.toFloat(), pivot = Offset(ix, iy)) {
                    val tri = Path().apply {
                        moveTo(ix + 12f, iy)
                        lineTo(ix - 8f, iy - 7f)
                        lineTo(ix - 4f, iy)
                        lineTo(ix - 8f, iy + 7f)
                        close()
                    }
                    drawPath(tri, Color(0xFFFFD863))
                    drawPath(tri, Color(0xFF1A140A), style = Stroke(1.5f))
                }
                val lbl = textMeasurer.measure(
                    "${objective.third} ${distMeters}m",
                    TextStyle(color = Color(0xFFFFE699), fontSize = 9.sp, fontWeight = FontWeight.ExtraBold),
                )
                drawRoundRect(
                    Color(0xD90E141E),
                    Offset(ix - lbl.size.width / 2f - 4f, iy + 10f),
                    Size(lbl.size.width + 8f, lbl.size.height + 2f),
                    CornerRadius(4f),
                )
                drawText(lbl, topLeft = Offset(ix - lbl.size.width / 2f, iy + 11f))
            }
        }
    }

    private fun DrawScope.drawProp(prop: WorldProp, x: Float, y: Float, z: Float, timeSec: Float) {
        val outline = Color(0xFF18140F)
        drawOval(Color.Black.copy(alpha = 0.30f), Offset(x - 16f * z, y + 6f * z), Size(32f * z, 9f * z))
        when (prop.type) {
            PropType.OLIVE_TREE -> {
                drawRect(Color(0xFF5D4028), Offset(x - 4.5f * z, y - 9f * z), Size(9f * z, 20f * z))
                drawRect(outline, Offset(x - 4.5f * z, y - 9f * z), Size(9f * z, 20f * z), style = Stroke(1.0f * z))
                drawCircle(Color(0xFF315A30), 18.5f * z, Offset(x, y - 17f * z))
                drawCircle(Color(0xFF477840), 14f * z, Offset(x - 6f * z, y - 21f * z))
                drawCircle(Color(0xFF5E9454), 11f * z, Offset(x + 7f * z, y - 22f * z))
                drawCircle(Color(0xFF7CB26E), 6f * z, Offset(x - 4f * z, y - 26f * z))
            }
            PropType.CYPRESS_TREE -> {
                drawRect(Color(0xFF4F3420), Offset(x - 3f * z, y - 4f * z), Size(6f * z, 14f * z))
                val path = Path().apply {
                    moveTo(x, y - 48f * z)
                    lineTo(x + 12f * z, y - 4f * z)
                    lineTo(x - 12f * z, y - 4f * z)
                    close()
                }
                drawPath(path, Color(0xFF1E4A35))
                val hi = Path().apply {
                    moveTo(x, y - 48f * z)
                    lineTo(x + 2f * z, y - 5f * z)
                    lineTo(x - 10f * z, y - 5f * z)
                    close()
                }
                drawPath(hi, Color(0xFF2D6648))
                drawPath(path, outline, style = Stroke(1.0f * z))
            }
            PropType.PALM_TREE -> {
                drawRect(Color(0xFF8C6239), Offset(x - 3.5f * z, y - 26f * z), Size(7f * z, 34f * z))
                drawOval(Color(0xFF3B753A), Offset(x - 21f * z, y - 32f * z), Size(20f * z, 8f * z))
                drawOval(Color(0xFF5CA859), Offset(x + 1f * z, y - 32f * z), Size(20f * z, 8f * z))
                drawOval(Color(0xFF4E944D), Offset(x - 12f * z, y - 38f * z), Size(24f * z, 8f * z))
            }
            PropType.COLUMN -> {
                drawRect(Color(0xFFB5A98E), Offset(x - 11f * z, y + 2f * z), Size(22f * z, 7f * z))
                drawRect(Color(0xFFEBE2CC), Offset(x - 7.5f * z, y - 36f * z), Size(15f * z, 38f * z))
                // Vertical fluting lines
                drawRect(Color(0xFFCCC0A4), Offset(x - 4f * z, y - 35f * z), Size(1.4f * z, 36f * z))
                drawRect(Color(0xFFCCC0A4), Offset(x + 2.5f * z, y - 35f * z), Size(1.4f * z, 36f * z))
                drawRect(Color(0xFFF6EFE0), Offset(x - 12f * z, y - 42f * z), Size(24f * z, 6.5f * z))
                drawRect(outline, Offset(x - 12f * z, y - 42f * z), Size(24f * z, 6.5f * z), style = Stroke(0.9f * z))
            }
            PropType.FALLEN_COLUMN -> {
                drawRoundRect(Color(0xFFDCD2BA), Offset(x - 16f * z, y - 4f * z), Size(32f * z, 11f * z), CornerRadius(3f * z))
                drawRect(Color(0xFFBDB094), Offset(x - 10f * z, y - 4f * z), Size(2f * z, 11f * z))
                drawRect(Color(0xFFBDB094), Offset(x + 2f * z, y - 4f * z), Size(2f * z, 11f * z))
                drawRoundRect(outline, Offset(x - 16f * z, y - 4f * z), Size(32f * z, 11f * z), CornerRadius(3f * z), style = Stroke(0.9f * z))
            }
            PropType.AMPHORA -> {
                drawOval(Color(0xFFB85D3B), Offset(x - 5.5f * z, y - 9f * z), Size(11f * z, 14f * z))
                drawRect(Color(0xFF9E4B2E), Offset(x - 3f * z, y - 13f * z), Size(6f * z, 5f * z))
                drawRect(Color(0xFFDF8B5E), Offset(x - 4.5f * z, y - 4f * z), Size(9f * z, 2f * z))
                drawOval(outline, Offset(x - 5.5f * z, y - 9f * z), Size(11f * z, 14f * z), style = Stroke(0.9f * z))
            }
            PropType.BUSH -> {
                // Outlined polygonal Mediterranean laurel shrub (no circular blobs or eye-like dots!)
                drawRect(Color(0xFF4E341D), Offset(x - 2f * z, y + 1f * z), Size(4f * z, 6f * z))
                val canopy = Path().apply {
                    moveTo(x - 10.5f * z, y + 2f * z)
                    lineTo(x - 11.5f * z, y - 4.5f * z)
                    lineTo(x - 6f * z, y - 9.5f * z)
                    lineTo(x, y - 11.5f * z)
                    lineTo(x + 6.5f * z, y - 9f * z)
                    lineTo(x + 11.5f * z, y - 3.5f * z)
                    lineTo(x + 10f * z, y + 2.5f * z)
                    close()
                }
                drawPath(canopy, Color(0xFF2B5930))
                val crownHi = Path().apply {
                    moveTo(x - 6.5f * z, y - 4f * z)
                    lineTo(x - 4.5f * z, y - 8.5f * z)
                    lineTo(x + 2.5f * z, y - 9.5f * z)
                    lineTo(x + 6.5f * z, y - 5f * z)
                    lineTo(x + 1f * z, y - 2.5f * z)
                    close()
                }
                drawPath(crownHi, Color(0xFF498245))
                drawPath(canopy, outline, style = Stroke(1.05f * z))
                // Small scattered terracotta berries
                drawRect(Color(0xFFC9442E), Offset(x - 5.5f * z, y - 2.5f * z), Size(2.2f * z, 2.2f * z))
                drawRect(Color(0xFFE0614A), Offset(x + 4.0f * z, y - 4.2f * z), Size(2.0f * z, 2.0f * z))
            }
            PropType.TEMPLE_SHRINE -> {
                // Monumental pixel-art Greek temple: stepped stylobate, fluted columns, recessed sanctuary, pediment, altar & flank braziers
                drawRect(Color(0xFF9C9076), Offset(x - 36f * z, y + 6f * z), Size(72f * z, 6f * z))
                drawRect(Color(0xFFB8AC92), Offset(x - 32f * z, y + 1f * z), Size(64f * z, 5.5f * z))
                drawRect(Color(0xFFD9CFB6), Offset(x - 28f * z, y - 2.5f * z), Size(56f * z, 4f * z))
                // Recessed sanctuary & warm inner glow
                drawRect(Color(0xFF28231C), Offset(x - 25f * z, y - 31f * z), Size(50f * z, 29f * z))
                drawRect(Color(0xFF423828), Offset(x - 10f * z, y - 21f * z), Size(20f * z, 19f * z))
                drawCircle(Color(0x55FFCA64), 10f * z, Offset(x, y - 10f * z))
                // Fluted Doric columns with shadow edge
                for (i in 0 until 4) {
                    val cx = x - 23f * z + i * 15.3f * z
                    drawRect(Color(0xFFF3ECDC), Offset(cx - 3.3f * z, y - 31f * z), Size(6.6f * z, 29f * z))
                    drawRect(Color(0xFFC9BCA0), Offset(cx + 1.2f * z, y - 31f * z), Size(2.0f * z, 29f * z))
                    drawRect(Color(0xFFFAF5E8), Offset(cx - 4.4f * z, y - 33f * z), Size(8.8f * z, 2.5f * z))
                }
                // Frieze + triangular pediment with gold trim
                drawRect(Color(0xFFEAE1CB), Offset(x - 30f * z, y - 35.5f * z), Size(60f * z, 4.5f * z))
                val roof = Path().apply {
                    moveTo(x, y - 54f * z)
                    lineTo(x + 36f * z, y - 33f * z)
                    lineTo(x - 36f * z, y - 33f * z)
                    close()
                }
                drawPath(roof, Color(0xFFF5EDE0))
                drawPath(roof, outline, style = Stroke(1.3f * z))
                drawPath(roof, Color(0xFFD9AC4E), style = Stroke(2.0f * z))
                drawCircle(Color(0xFFF5C962), 4.0f * z, Offset(x, y - 41f * z))
                // Animated flanking braziers
                val fl = sin(timeSec * 11f + prop.x) * 1.4f * z
                for (sx in listOf(-33f, 33f)) {
                    drawRect(Color(0xFF4F3E28), Offset(x + (sx - 3.2f) * z, y - 3f * z), Size(6.4f * z, 9f * z))
                    drawCircle(Color(0xFFFF7A1A), 4.2f * z, Offset(x + sx * z, y - 5.5f * z))
                    drawCircle(Color(0xFFFFE680), 2.3f * z, Offset(x + sx * z + fl * 0.5f, y - 6.5f * z))
                }
            }
            PropType.COAST_ROCK -> {
                drawOval(Color(0xFF556773), Offset(x - 15f * z, y - 9f * z), Size(30f * z, 18f * z))
                drawOval(Color(0xFF7B909E), Offset(x - 10f * z, y - 8f * z), Size(16f * z, 9f * z))
                drawOval(outline, Offset(x - 15f * z, y - 9f * z), Size(30f * z, 18f * z), style = Stroke(1.0f * z))
            }
            PropType.RUIN_ARCH -> {
                drawRect(Color(0xFFDCD3BC), Offset(x - 24f * z, y - 32f * z), Size(10f * z, 38f * z))
                drawRect(Color(0xFFDCD3BC), Offset(x + 14f * z, y - 32f * z), Size(10f * z, 38f * z))
                drawRect(Color(0xFFECE4D2), Offset(x - 26f * z, y - 38f * z), Size(52f * z, 9f * z))
            }
            PropType.BRAZIER -> {
                drawRect(Color(0xFF4F3E28), Offset(x - 8f * z, y - 6f * z), Size(16f * z, 12f * z))
                drawRect(Color(0xFFB88424), Offset(x - 10f * z, y - 10f * z), Size(20f * z, 4f * z))
                drawCircle(Color(0xFFFF7A1A), 7f * z, Offset(x, y - 14f * z))
                drawCircle(Color(0xFFFFE066), 4f * z, Offset(x + sin(timeSec * 12f + prop.x) * 2f * z, y - 16f * z))
            }
            PropType.CAMPFIRE -> {
                drawRect(Color(0xFF5D3A1F), Offset(x - 10f * z, y), Size(20f * z, 4f * z))
                drawCircle(Color(0xFFFF6E1A), 9f * z, Offset(x, y - 6f * z))
                drawCircle(Color(0xFFFFDF6B), 5f * z, Offset(x, y - 9f * z))
            }
            PropType.STATUE -> {
                drawRect(Color(0xFF9E9480), Offset(x - 14f * z, y - 2f * z), Size(28f * z, 10f * z))
                drawRoundRect(Color(0xFFEAE2CE), Offset(x - 8f * z, y - 34f * z), Size(16f * z, 32f * z), CornerRadius(5f * z))
                drawCircle(Color(0xFFF5EFE0), 7.5f * z, Offset(x, y - 39f * z))
            }
            PropType.ANVIL -> {
                drawRect(Color(0xFF3E3F4A), Offset(x - 11f * z, y - 4f * z), Size(22f * z, 10f * z))
                drawRect(Color(0xFF6A6D7E), Offset(x - 14f * z, y - 10f * z), Size(28f * z, 6f * z))
            }
            PropType.OBELISK -> {
                val path = Path().apply { moveTo(x, y - 44f * z); lineTo(x + 9f * z, y + 6f * z); lineTo(x - 9f * z, y + 6f * z); close() }
                drawPath(path, Color(0xFF424A5C))
                drawCircle(Color(0xFF7FD4FF), 3.5f * z, Offset(x, y - 22f * z))
            }
            PropType.HERMES_SHRINE -> {
                drawCircle(Color(0xFF5DA9FF).copy(alpha = 0.25f + sin(timeSec * 3f) * 0.1f), 19f * z, Offset(x, y - 8f * z))
                drawRect(Color(0xFFE8DFC9), Offset(x - 9f * z, y - 20f * z), Size(18f * z, 24f * z))
                drawCircle(Color(0xFF7FD4FF), 5f * z, Offset(x, y - 14f * z))
                drawCircle(Color(0xFFFFE699), 3f * z, Offset(x, y - 24f * z))
            }
            PropType.LORE_STELE -> {
                drawRoundRect(Color(0xFF8C877E), Offset(x - 9f * z, y - 26f * z), Size(18f * z, 30f * z), CornerRadius(3f * z))
                drawRect(Color(0xFFF5C962), Offset(x - 5f * z, y - 18f * z), Size(10f * z, 2f * z))
                drawRect(Color(0xFFF5C962), Offset(x - 5f * z, y - 13f * z), Size(10f * z, 2f * z))
            }
            PropType.ROCK -> {
                drawOval(Color(0xFF666970), Offset(x - 13f * z, y - 8f * z), Size(26f * z, 17f * z))
                drawOval(outline, Offset(x - 13f * z, y - 8f * z), Size(26f * z, 17f * z), style = Stroke(0.9f * z))
            }
            PropType.TARTARUS_PORTAL -> {
                val pulse = sin(timeSec * 4.5f) * 3f * z
                drawCircle(Brush.radialGradient(listOf(Color(0xEEFF5E8E), Color(0x997B2CFF), Color.Transparent), Offset(x, y - 6f * z), 28f * z + pulse), 28f * z + pulse, Offset(x, y - 6f * z))
                drawOval(Color(0xFF220E2E), Offset(x - 12f * z, y - 22f * z), Size(24f * z, 30f * z))
                drawOval(Color(0xFFC27EFF), Offset(x - 12f * z, y - 22f * z), Size(24f * z, 30f * z), style = Stroke(2.2f * z))
                drawOval(Color(0xFFFFAE42), Offset(x - 8f * z, y - 17f * z), Size(16f * z, 20f * z), style = Stroke(1.3f * z))
            }
            PropType.SANCTUARY_HOUSE, PropType.CRACKED_WALL, PropType.PUZZLE_BRAZIER, PropType.PRESSURE_PLATE, PropType.SOLAR_MIRROR -> Unit
        }
    }

    private fun DrawScope.drawSanctuaryHouse(
        x: Float,
        y: Float,
        z: Float,
        timeSec: Float,
        level: Int,
        anvilLevel: Int,
        trophies: Set<BossTrophy>,
        patronGod: DeityPatron,
    ) {
        val outline = Color(0xFF18140F)
        drawOval(Color.Black.copy(alpha = 0.34f), Offset(x - 38f * z, y + 8f * z), Size(76f * z, 14f * z))
        // Foundation stepped by level
        val wallColor = when {
            level >= 3 -> Color(0xFFF7F2E6)
            level == 2 -> Color(0xFFEAE1CB)
            else -> Color(0xFFCBBBA0)
        }
        val roofColor = when {
            level >= 3 -> Color(0xFFD9AC4E)
            level == 2 -> Color(0xFFB55132)
            else -> Color(0xFF8C5332)
        }
        // Main house body
        drawRect(Color(0xFF7D725D), Offset(x - 34f * z, y + 4f * z), Size(68f * z, 6f * z))
        drawRect(wallColor, Offset(x - 30f * z, y - 24f * z), Size(60f * z, 28f * z))
        drawRect(outline, Offset(x - 30f * z, y - 24f * z), Size(60f * z, 28f * z), style = Stroke(1.2f * z))
        // Arched wooden doorway
        drawRect(Color(0xFF472C1A), Offset(x - 8f * z, y - 14f * z), Size(16f * z, 18f * z))
        drawRect(Color(0xFFD9AC4E), Offset(x + 3.5f * z, y - 6f * z), Size(2.2f * z, 2.2f * z))
        drawRect(outline, Offset(x - 8f * z, y - 14f * z), Size(16f * z, 18f * z), style = Stroke(1f * z))
        // Windows with warm hearth glow
        for (wxOff in listOf(-21f, 13f)) {
            drawRect(Color(0xFFFFD882), Offset(x + wxOff * z, y - 16f * z), Size(8f * z, 7f * z))
            drawRect(outline, Offset(x + wxOff * z, y - 16f * z), Size(8f * z, 7f * z), style = Stroke(0.9f * z))
        }
        // Columns for level 2+
        if (level >= 2) {
            for (cxOff in listOf(-28f, -12f, 12f, 28f)) {
                drawRect(Color(0xFFFAF5E8), Offset(x + (cxOff - 2.2f) * z, y - 24f * z), Size(4.4f * z, 28f * z))
            }
        }
        // Pediment roof
        val roof = Path().apply {
            moveTo(x, y - 46f * z)
            lineTo(x + 36f * z, y - 23f * z)
            lineTo(x - 36f * z, y - 23f * z)
            close()
        }
        drawPath(roof, roofColor)
        drawPath(roof, outline, style = Stroke(1.3f * z))
        if (level >= 3) {
            drawPath(roof, Color(0xFFFFE699), style = Stroke(1.5f * z))
        }
        // Mini patron deity statue on right pedestal
        val godCol = when (patronGod) {
            DeityPatron.ZEUS -> Color(0xFF7FD4FF)
            DeityPatron.APOLO -> Color(0xFFFFD863)
            DeityPatron.ARES -> Color(0xFFE05252)
            DeityPatron.ARTEMISA -> Color(0xFF98F5EE)
            DeityPatron.HADES -> Color(0xFFC27EFF)
            DeityPatron.ATENEA -> Color(0xFFF5E6A3)
        }
        drawRect(Color(0xFF9E9480), Offset(x + 33f * z, y + 1f * z), Size(10f * z, 7f * z))
        drawRect(Color(0xFFF5EFE0), Offset(x + 35f * z, y - 13f * z), Size(6f * z, 14f * z))
        drawCircle(godCol, 3.2f * z, Offset(x + 38f * z, y - 16f * z))
        // Glowing runic anvil on left side when upgraded
        drawRect(Color(0xFF3E3F4A), Offset(x - 44f * z, y + 1f * z), Size(11f * z, 7f * z))
        drawRect(if (anvilLevel >= 2) Color(0xFFFFAE42) else Color(0xFF6A6D7E), Offset(x - 46f * z, y - 3f * z), Size(15f * z, 4.5f * z))
        if (anvilLevel >= 2) {
            val fl = 0.6f + 0.4f * sin(timeSec * 6f)
            drawCircle(Color(0xFFFFAE42).copy(alpha = 0.30f * fl), 11f * z, Offset(x - 38.5f * z, y - 2f * z))
        }
        // Unlocked boss trophy gems along front frieze
        trophies.take(6).forEachIndexed { i, _ ->
            val tx = x - 20f * z + i * 8f * z
            drawRect(Color(0xFFFFE699), Offset(tx, y - 27f * z), Size(3.5f * z, 3.5f * z))
        }
    }

    private fun DrawScope.drawDeployedGadget(gd: DeployedGadget, x: Float, y: Float, z: Float, timeSec: Float) {
        val outline = Color(0xFF14110D)
        when (gd.kind) {
            DeployableKind.HEALING_BRAZIER -> {
                val pulse = 0.72f + 0.28f * sin(timeSec * 5f + gd.x)
                drawCircle(Color(0xFF63D471).copy(alpha = 0.14f * pulse), gd.radius * z, Offset(x, y))
                drawCircle(Color(0xFF8EF086).copy(alpha = 0.45f * pulse), gd.radius * z, Offset(x, y), style = Stroke(1.6f * z))
                drawRect(Color(0xFF4F3E28), Offset(x - 6f * z, y - 4f * z), Size(12f * z, 9f * z))
                drawRect(Color(0xFFD9AC4E), Offset(x - 8f * z, y - 7f * z), Size(16f * z, 3.5f * z))
                drawCircle(Color(0xFF63D471), 5.5f * z, Offset(x, y - 10f * z))
                drawCircle(Color(0xFFDFFFE2), 2.8f * z, Offset(x + sin(timeSec * 10f) * 1.4f * z, y - 11.5f * z))
            }
            DeployableKind.SPIKE_TRAP -> {
                drawRoundRect(Color(0xFF3E3B42), Offset(x - 11f * z, y - 7f * z), Size(22f * z, 14f * z), CornerRadius(3f * z))
                drawRoundRect(outline, Offset(x - 11f * z, y - 7f * z), Size(22f * z, 14f * z), CornerRadius(3f * z), style = Stroke(1.1f * z))
                for (dx in listOf(-6f, 0f, 6f)) {
                    val tooth = Path().apply {
                        moveTo(x + (dx - 2.6f) * z, y + 2f * z)
                        lineTo(x + dx * z, y - 6f * z)
                        lineTo(x + (dx + 2.6f) * z, y + 2f * z)
                        close()
                    }
                    drawPath(tooth, if (gd.cooldown > 0f) Color(0xFF6E7582) else Color(0xFFDCE4F0))
                    drawPath(tooth, outline, style = Stroke(0.75f * z))
                }
            }
        }
    }

    private fun DrawScope.drawTorch(x: Float, y: Float, z: Float, timeSec: Float) {
        drawRect(Color(0xFF614021), Offset(x - 2f * z, y - 14f * z), Size(4f * z, 18f * z))
        drawCircle(Color(0xFFFF7A1A), 5.5f * z, Offset(x, y - 17f * z))
        drawCircle(Color(0xFFFFEC85), 3f * z, Offset(x + sin(timeSec * 14f + x) * 1.5f * z, y - 18f * z))
    }

    private fun DrawScope.drawBrokenAmphora(x: Float, y: Float, z: Float) {
        drawOval(Color(0xFF8C462A), Offset(x - 7f * z, y + 1f * z), Size(5f * z, 3f * z))
        drawOval(Color(0xFFB85D3B), Offset(x + 1f * z, y + 2f * z), Size(6f * z, 3.5f * z))
        drawRect(Color(0xFFDF8B5E), Offset(x - 2f * z, y - 1f * z), Size(4f * z, 2.5f * z))
    }

    private fun DrawScope.drawNpc(npc: WorldNpc, x: Float, y: Float, z: Float, timeSec: Float, textMeasurer: TextMeasurer, markerType: String?) {
        val outline = Color(0xFF14110D)
        val bob = sin(timeSec * 2.5f + npc.x) * 1.2f * z
        drawOval(Color.Black.copy(alpha = 0.34f), Offset(x - 10.5f * z, y + 7f * z), Size(21f * z, 6f * z))
        drawRoundRect(Color(npc.tunicHex), Offset(x - 7.5f * z, y - 7f * z + bob), Size(15f * z, 16.5f * z), CornerRadius(3f * z))
        drawRect(Color(0xFFD9AC4E), Offset(x - 7.5f * z, y + 3f * z + bob), Size(15f * z, 2f * z))
        drawRoundRect(outline, Offset(x - 7.5f * z, y - 7f * z + bob), Size(15f * z, 16.5f * z), CornerRadius(3f * z), style = Stroke(1.2f * z))
        drawCircle(Color(0xFFE9C6A5), 6.2f * z, Offset(x, y - 13f * z + bob))
        drawCircle(outline, 6.2f * z, Offset(x, y - 13f * z + bob), style = Stroke(1.2f * z))
        drawArc(Color(npc.hairHex), 180f, 180f, true, Offset(x - 6.7f * z, y - 19.2f * z + bob), Size(13.4f * z, 10f * z))
        // Classic RPG Quest Markers: golden '!' (main), blue '!' (side), golden '?' (turn-in)
        val (glyph, col) = when (markerType) {
            "TURN_IN" -> "?" to Color(0xFFFFE699)
            "MAIN" -> "!" to Color(0xFFFFD863)
            "SIDE" -> "!" to Color(0xFF5DA9FF)
            else -> "" to Color.Transparent
        }
        if (glyph.isNotEmpty()) {
            val my = y - 37f * z + sin(timeSec * 4.5f) * 2.5f * z
            drawCircle(Color(0xDD101620), 7.5f * z, Offset(x, my + 7f * z))
            drawCircle(col, 7.5f * z, Offset(x, my + 7f * z), style = Stroke(1.2f * z))
            val badge = textMeasurer.measure(glyph, TextStyle(color = col, fontSize = (11f * z).coerceIn(10f, 15f).sp, fontWeight = FontWeight.Black))
            drawText(badge, topLeft = Offset(x - badge.size.width / 2f, my - 1f * z))
        }
    }

    private fun DrawScope.drawEnemy(e: EnemyEntity, x: Float, y: Float, z: Float, timeSec: Float, textMeasurer: TextMeasurer) {
        val spriteSize = (if (e.kind.isRaidBoss) 68f else if (e.kind.isBoss) 58f else e.kind.radius * 2.35f) * z
        with(EnemySpriteRenderer) {
            drawEnemySprite(
                kind = e.kind,
                center = Offset(x, y - 4f * z),
                sizePx = spriteSize,
                timeSec = timeSec,
                animPhase = e.animPhase,
                flipLeft = e.facingLeft,
                hitFlash = e.hitFlash > 0f,
                drawShadow = true,
                isBossAura = e.kind.isBoss,
            )
        }
        val topY = y - spriteSize * 0.56f
        // HP Bar
        val bw = (if (e.kind.isBoss) 46f else 30f) * z
        val ratio = (e.hp.toFloat() / e.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
        drawRect(Color(0xDD0D111A), Offset(x - bw / 2f, topY - 6f * z), Size(bw, 4.6f * z))
        drawRect(if (e.kind.isBoss) Color(0xFFFFBE3B) else Color(0xFFE05252), Offset(x - bw / 2f, topY - 6f * z), Size(bw * ratio, 4.6f * z))
        // Yellow Posture / Stagger bar for bosses & elites (or when staggered)
        if (e.kind.isBoss || e.isElite || e.stagger > 0f || e.staggeredTimer > 0f) {
            val sRatio = if (e.staggeredTimer > 0f) 1f else (e.stagger / e.maxStagger.coerceAtLeast(1f)).coerceIn(0f, 1f)
            drawRect(Color(0xDD0D111A), Offset(x - bw / 2f, topY - 1.2f * z), Size(bw, 3.0f * z))
            drawRect(if (e.staggeredTimer > 0f) Color.White else Color(0xFFFFD84D), Offset(x - bw / 2f, topY - 1.2f * z), Size(bw * sRatio, 3.0f * z))
        }
        // Cast bar above casting mob
        if (e.telegraphTimer > 0f && e.castLabel.isNotEmpty()) {
            val cp = (1f - e.telegraphTimer / e.telegraphDuration).coerceIn(0f, 1f)
            drawRect(Color(0xDD101620), Offset(x - bw / 2f, topY - 12f * z), Size(bw, 4.2f * z))
            drawRect(if (e.interruptible) Color(0xFFFFD863) else Color(0xFF5DA9FF), Offset(x - bw / 2f, topY - 12f * z), Size(bw * cp, 4.2f * z))
        }
        if (e.statuses.isNotEmpty() || e.staggeredTimer > 0f) {
            val icons = (if (e.staggeredTimer > 0f) "💫" else "") + e.statuses.take(3).joinToString("") { it.type.icon }
            val m = textMeasurer.measure(icons, TextStyle(fontSize = (9f * z).coerceIn(8f, 12f).sp))
            drawText(m, topLeft = Offset(x - m.size.width / 2f, topY - 24f * z))
        }
    }

    fun DrawScope.renderCircularMinimap(
        map: RegionBuilder.RegionMapData,
        playerX: Float,
        playerY: Float,
        facingX: Float,
        facingY: Float,
        enemies: List<EnemyEntity>,
        explored: Set<Int>,
        relicClaimed: Boolean,
        eventPos: Pair<Float, Float>? = null,
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.minDimension / 2f
        val clip = Path().apply { addOval(Rect(cx - radius, cy - radius, cx + radius, cy + radius)) }
        clipPath(clip) {
            drawRect(Color(0xFF0A0F17))
            val sx = size.width / (GameCatalog.MAP_COLS * GameCatalog.TILE_SIZE)
            val sy = size.height / (GameCatalog.MAP_ROWS * GameCatalog.TILE_SIZE)
            val tw = size.width / GameCatalog.MAP_COLS
            val th = size.height / GameCatalog.MAP_ROWS
            for (r in 0 until GameCatalog.MAP_ROWS) {
                for (c in 0 until GameCatalog.MAP_COLS) {
                    val key = r * 100 + c
                    if (explored.isNotEmpty() && key !in explored) continue
                    val color = when (map.tiles[r][c]) {
                        TileType.GRASS -> Color(0xFF3E6C34)
                        TileType.DIRT -> Color(0xFF937148)
                        TileType.SAND -> Color(0xFFD1B783)
                        TileType.MARBLE -> Color(0xFFE0D7C0)
                        TileType.STONE_FLOOR -> Color(0xFF47444B)
                        TileType.WATER -> Color(0xFF236E99)
                        TileType.SWAMP_WATER -> Color(0xFF265C43)
                        TileType.LAVA -> Color(0xFFD94A18)
                        TileType.CLOUD -> Color(0xFFB5C7DD)
                        TileType.WALL -> Color(0xFF1A222E)
                    }
                    drawRect(color, Offset(c * tw, r * th), Size(tw + 0.8f, th + 0.8f))
                }
            }
            map.portals.forEach { p -> drawCircle(Color(0xFF5DA9FF), 3.1f, Offset(p.x * sx, p.y * sy)) }
            if (!relicClaimed && map.relicX > 0f) drawCircle(Color(0xFFFFE699), 4.0f, Offset(map.relicX * sx, map.relicY * sy))
            eventPos?.let { (ex, ey) ->
                drawCircle(Color(0xFFFFAE42), 5.2f, Offset(ex * sx, ey * sy), style = Stroke(1.8f))
                drawCircle(Color(0xFFFFE699), 2.4f, Offset(ex * sx, ey * sy))
            }
            enemies.filter { !it.dead }.forEach { e ->
                drawCircle(if (e.kind.isBoss) Color(0xFFFF4A4A) else Color(0xFFE07652), if (e.kind.isBoss) 3.6f else 1.9f, Offset(e.x * sx, e.y * sy))
            }
            // Player directional facing arrow
            val px = playerX * sx
            val py = playerY * sy
            val angleDeg = atan2(facingY, facingX) * 180f / PI.toFloat()
            rotate(degrees = angleDeg, pivot = Offset(px, py)) {
                val arrow = Path().apply {
                    moveTo(px + 5.6f, py)
                    lineTo(px - 3.8f, py - 3.6f)
                    lineTo(px - 2.0f, py)
                    lineTo(px - 3.8f, py + 3.6f)
                    close()
                }
                drawPath(arrow, Color.White)
                drawPath(arrow, Color(0xFFD9AC4E), style = Stroke(0.9f))
            }
        }
        // Ornate double gold bezel ring
        drawCircle(Color(0xFF2B2214), radius - 1.5f, Offset(cx, cy), style = Stroke(width = 4.2f))
        drawCircle(Color(0xFFD9AC4E), radius - 1.5f, Offset(cx, cy), style = Stroke(width = 2.0f))
        // Subtle cardinal ticks (N / E / S / W)
        drawLine(Color(0xFFFFE699), Offset(cx, 1.5f), Offset(cx, 6.5f), strokeWidth = 1.6f)
        drawLine(Color(0xFFD9AC4E), Offset(cx, size.height - 6.5f), Offset(cx, size.height - 1.5f), strokeWidth = 1.3f)
        drawLine(Color(0xFFD9AC4E), Offset(1.5f, cy), Offset(6.5f, cy), strokeWidth = 1.3f)
        drawLine(Color(0xFFD9AC4E), Offset(size.width - 6.5f, cy), Offset(size.width - 1.5f, cy), strokeWidth = 1.3f)
    }
}
