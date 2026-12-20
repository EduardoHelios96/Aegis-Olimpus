package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class Sfx {
    SLASH, HIT, CRIT, DASH, SKILL, POTION, TORCH, COIN, HARVEST, FISH, CRAFT,
    LEVEL_UP, RELIC, THUNDER, PLAYER_HURT, PERFECT_DODGE, INTERRUPT, MOUNT,
    MINE, REPAIR, ACHIEVEMENT, AMBIENT_NOTE,
    STEP_GRASS, STEP_SAND, STEP_STONE, STEP_WATER,
    LOOT_RARE, LOOT_EPIC, LOOT_MYTHIC, SHRINE_BLESS,
    PARRY_CLANG, STAGGER_BREAK, ELEMENTAL_BLAST, CHAIN_LIGHTNING,
    BRONZE_HORN, PUZZLE_STEP, PUZZLE_SOLVED, WALL_SMASH, PORTAL_TARTARUS,
    BANNER_EPIC, FURY_ULT, TRAP_SNAP, BRAZIER_HEAL, FISH_BITE, SANCTUARY_UPGRADE,
    UI_OPEN, UI_CLOSE, EQUIP, MOUNT_UNLOCK, AMBIENT_BIOME,
}

/**
 * Concurrency-safe, rate-limited procedural synthesizer with bounded active voices
 * to avoid AudioTrack exhaustion or stutter during intense combat.
 */
class SoundEngine {
    @Volatile
    var muted: Boolean = false

    @Volatile
    var musicVolume: Float = 0.7f

    @Volatile
    var sfxVolume: Float = 0.85f

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050
    private val activeVoices = AtomicInteger(0)
    private val maxVoices = 5
    private val lastPlayedMs = ConcurrentHashMap<Sfx, Long>()

    fun play(sfx: Sfx, regionHint: RegionId = RegionId.ARCADIA) {
        if (muted) return
        val gain = if (sfx == Sfx.AMBIENT_NOTE || sfx == Sfx.AMBIENT_BIOME) musicVolume else sfxVolume
        if (gain <= 0.01f) return
        val now = System.currentTimeMillis()
        val minInterval = when (sfx) {
            Sfx.HIT, Sfx.SLASH -> 65L
            Sfx.COIN -> 50L
            Sfx.STEP_GRASS, Sfx.STEP_SAND, Sfx.STEP_STONE, Sfx.STEP_WATER -> 270L
            Sfx.AMBIENT_NOTE -> 4000L
            Sfx.AMBIENT_BIOME -> 6500L
            Sfx.UI_OPEN, Sfx.UI_CLOSE -> 80L
            else -> 40L
        }
        val prev = lastPlayedMs[sfx] ?: 0L
        if (now - prev < minInterval) return
        if (activeVoices.get() >= maxVoices) return

        lastPlayedMs[sfx] = now
        activeVoices.incrementAndGet()
        scope.launch {
            var track: AudioTrack? = null
            try {
                val samples = synthesize(sfx, regionHint, gain.coerceIn(0f, 1f))
                if (samples.isEmpty()) return@launch
                val byteSize = samples.size * 2
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setBufferSizeInBytes(byteSize.coerceAtLeast(1024))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(samples, 0, samples.size)
                track.play()
                val sleepMs = (samples.size * 1000L / sampleRate) + 35L
                Thread.sleep(sleepMs)
            } catch (_: Throwable) {
                // Keep gameplay loop safe on emulators with restricted audio buffers
            } finally {
                runCatching { track?.release() }
                activeVoices.decrementAndGet()
            }
        }
    }

    private fun synthesize(sfx: Sfx, region: RegionId, g: Float): ShortArray = when (sfx) {
        Sfx.SLASH -> sweep(540f, 180f, 0.10f, 0.30f * g, noiseMix = 0.35f)
        Sfx.HIT -> sweep(185f, 65f, 0.09f, 0.38f * g, noiseMix = 0.25f)
        Sfx.CRIT -> chord(listOf(520f, 780f, 1040f), 0.15f, 0.32f * g)
        Sfx.DASH -> sweep(420f, 120f, 0.13f, 0.24f * g, noiseMix = 0.55f)
        Sfx.SKILL -> sweep(240f, 720f, 0.20f, 0.28f * g, noiseMix = 0.10f)
        Sfx.POTION -> chord(listOf(440f, 554f, 659f), 0.22f, 0.25f * g)
        Sfx.TORCH -> sweep(280f, 110f, 0.14f, 0.24f * g, noiseMix = 0.60f)
        Sfx.COIN -> arpeggio(listOf(880f, 1175f), 0.07f, 0.22f * g)
        Sfx.HARVEST -> arpeggio(listOf(523f, 659f, 784f), 0.06f, 0.22f * g)
        Sfx.FISH -> arpeggio(listOf(392f, 523f, 784f), 0.07f, 0.24f * g)
        Sfx.CRAFT -> arpeggio(listOf(330f, 440f, 660f), 0.08f, 0.26f * g)
        Sfx.MINE -> sweep(740f, 240f, 0.11f, 0.30f * g, noiseMix = 0.22f)
        Sfx.REPAIR -> arpeggio(listOf(587f, 740f), 0.07f, 0.24f * g)
        Sfx.INTERRUPT -> chord(listOf(660f, 880f), 0.14f, 0.34f * g)
        Sfx.MOUNT -> arpeggio(listOf(294f, 440f, 587f), 0.08f, 0.24f * g)
        Sfx.LEVEL_UP -> arpeggio(listOf(440f, 554f, 659f, 880f), 0.10f, 0.32f * g)
        Sfx.RELIC -> arpeggio(listOf(392f, 494f, 587f, 784f, 988f), 0.12f, 0.34f * g)
        Sfx.ACHIEVEMENT -> arpeggio(listOf(523f, 659f, 784f, 1046f), 0.09f, 0.30f * g)
        Sfx.THUNDER -> sweep(110f, 40f, 0.42f, 0.36f * g, noiseMix = 0.72f)
        Sfx.PLAYER_HURT -> sweep(160f, 55f, 0.16f, 0.38f * g, noiseMix = 0.30f)
        Sfx.PERFECT_DODGE -> arpeggio(listOf(660f, 990f, 1320f), 0.06f, 0.30f * g)
        Sfx.STEP_GRASS -> sweep(210f, 95f, 0.055f, 0.10f * g, noiseMix = 0.78f)
        Sfx.STEP_SAND -> sweep(310f, 140f, 0.06f, 0.09f * g, noiseMix = 0.88f)
        Sfx.STEP_STONE -> sweep(440f, 180f, 0.045f, 0.11f * g, noiseMix = 0.35f)
        Sfx.STEP_WATER -> sweep(280f, 110f, 0.085f, 0.13f * g, noiseMix = 0.82f)
        Sfx.LOOT_RARE -> arpeggio(listOf(587f, 880f, 1175f), 0.08f, 0.25f * g)
        Sfx.LOOT_EPIC -> arpeggio(listOf(523f, 659f, 988f, 1319f), 0.08f, 0.28f * g)
        Sfx.LOOT_MYTHIC -> arpeggio(listOf(440f, 659f, 880f, 1109f, 1760f), 0.09f, 0.32f * g)
        Sfx.SHRINE_BLESS -> chord(listOf(392f, 494f, 587f, 784f), 0.36f, 0.24f * g)
        Sfx.PARRY_CLANG -> chord(listOf(1046f, 1568f, 2093f), 0.19f, 0.34f * g)
        Sfx.STAGGER_BREAK -> sweep(240f, 65f, 0.28f, 0.40f * g, noiseMix = 0.42f)
        Sfx.ELEMENTAL_BLAST -> sweep(160f, 42f, 0.32f, 0.42f * g, noiseMix = 0.65f)
        Sfx.CHAIN_LIGHTNING -> arpeggio(listOf(1175f, 1568f, 988f, 1760f), 0.045f, 0.26f * g)
        Sfx.BRONZE_HORN -> chord(listOf(146.83f, 220.00f, 293.66f), 0.55f, 0.30f * g)
        Sfx.PUZZLE_STEP -> arpeggio(listOf(494f, 659f), 0.065f, 0.22f * g)
        Sfx.PUZZLE_SOLVED -> arpeggio(listOf(392f, 523f, 659f, 784f, 1046f), 0.09f, 0.32f * g)
        Sfx.WALL_SMASH -> sweep(150f, 38f, 0.26f, 0.40f * g, noiseMix = 0.72f)
        Sfx.PORTAL_TARTARUS -> sweep(110f, 340f, 0.34f, 0.28f * g, noiseMix = 0.30f)
        Sfx.BANNER_EPIC -> chord(listOf(220f, 329.63f, 440f, 659.25f), 0.72f, 0.28f * g)
        Sfx.FURY_ULT -> chord(listOf(293.66f, 440f, 587.33f, 880f, 1174.66f), 0.55f, 0.38f * g)
        Sfx.TRAP_SNAP -> sweep(680f, 120f, 0.09f, 0.35f * g, noiseMix = 0.45f)
        Sfx.BRAZIER_HEAL -> arpeggio(listOf(523.25f, 659.25f, 783.99f), 0.14f, 0.18f * g)
        Sfx.FISH_BITE -> arpeggio(listOf(659.25f, 987.77f), 0.06f, 0.26f * g)
        Sfx.SANCTUARY_UPGRADE -> arpeggio(listOf(392f, 493.88f, 587.33f, 783.99f, 1046.5f), 0.11f, 0.34f * g)
        Sfx.UI_OPEN -> arpeggio(listOf(440f, 587.33f), 0.035f, 0.14f * g)
        Sfx.UI_CLOSE -> arpeggio(listOf(523.25f, 392f), 0.035f, 0.12f * g)
        Sfx.EQUIP -> arpeggio(listOf(620f, 930f), 0.045f, 0.20f * g)
        Sfx.MOUNT_UNLOCK -> chord(listOf(293.66f, 440f, 587.33f, 739.99f), 0.48f, 0.30f * g)
        Sfx.AMBIENT_BIOME -> when (region) {
            RegionId.ARCADIA -> arpeggio(listOf(1046f, 1318f, 1175f), 0.07f, 0.06f * g) // soft Mediterranean bird breeze
            RegionId.SIRENS -> sweep(190f, 95f, 1.15f, 0.11f * g, noiseMix = 0.90f) // gentle Aegean surf
            RegionId.LERNA -> sweep(120f, 75f, 0.85f, 0.09f * g, noiseMix = 0.65f) // damp marsh breath
            RegionId.CRETE, RegionId.TARTARUS -> chord(listOf(98f, 146.83f), 1.1f, 0.08f * g) // echoing cavern resonance
            RegionId.OLYMPUS, RegionId.ARENA -> chord(listOf(392f, 587.33f, 783.99f), 0.95f, 0.07f * g) // celestial wind chord
        }
        Sfx.AMBIENT_NOTE -> {
            val scale = when (region) {
                RegionId.ARCADIA -> listOf(293.66f, 329.63f, 392.00f, 440.00f)
                RegionId.SIRENS -> listOf(261.63f, 329.63f, 392.00f, 493.88f)
                RegionId.LERNA -> listOf(220.00f, 246.94f, 261.63f, 329.63f)
                RegionId.CRETE -> listOf(196.00f, 233.08f, 293.66f, 311.13f)
                RegionId.OLYMPUS -> listOf(349.23f, 440.00f, 523.25f, 659.25f)
                RegionId.TARTARUS -> listOf(146.83f, 174.61f, 207.65f, 220.00f)
                RegionId.ARENA -> listOf(293.66f, 349.23f, 440.00f, 523.25f)
            }
            val n1 = scale.random()
            val n2 = scale.random()
            arpeggio(listOf(n1, n2), 0.38f, 0.11f * g)
        }
    }

    private fun sweep(
        startHz: Float,
        endHz: Float,
        durationSec: Float,
        volume: Float,
        noiseMix: Float = 0f,
    ): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val freq = startHz + (endHz - startHz) * t
            phase += 2.0 * PI * freq / sampleRate
            val env = exp(-t * 3.8).toFloat()
            val tone = sin(phase).toFloat()
            val noise = Random.nextFloat() * 2f - 1f
            val s = (tone * (1f - noiseMix) + noise * noiseMix) * env * volume
            out[i] = (s.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun chord(freqs: List<Float>, durationSec: Float, volume: Float): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val env = exp(-t * 4.2).toFloat()
            var sum = 0f
            for (f in freqs) {
                sum += sin(2.0 * PI * f * i / sampleRate).toFloat()
            }
            val s = (sum / freqs.size) * env * volume
            out[i] = (s.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun arpeggio(notes: List<Float>, noteDur: Float, volume: Float): ShortArray {
        val perNote = (sampleRate * noteDur).toInt()
        val out = ShortArray(perNote * notes.size)
        notes.forEachIndexed { idx, freq ->
            val offset = idx * perNote
            for (i in 0 until perNote) {
                val t = i.toFloat() / perNote
                val env = exp(-t * 2.8).toFloat()
                val s = sin(2.0 * PI * freq * i / sampleRate).toFloat() * env * volume
                out[offset + i] = (s.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
            }
        }
        return out
    }
}
