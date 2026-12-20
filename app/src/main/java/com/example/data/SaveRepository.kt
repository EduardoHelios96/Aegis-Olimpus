package com.example.data

import com.example.game.SaveSnapshot
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class SaveRepository(private val saveDao: SaveDao) {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(SaveSnapshot::class.java)

    val observedSave: Flow<SaveEntity?> = saveDao.observeSave()

    suspend fun loadSnapshot(): SaveSnapshot? = withContext(Dispatchers.IO) {
        val entity = saveDao.getSaveOnce() ?: return@withContext null
        parseAndMigrate(entity.jsonState)
    }

    suspend fun saveSnapshot(snapshot: SaveSnapshot) = withContext(Dispatchers.IO) {
        val json = adapter.toJson(snapshot.copy(saveVersion = 7))
        saveDao.upsertSave(
            SaveEntity(
                id = 1,
                heroName = snapshot.heroName,
                heroClass = snapshot.heroClass.name,
                level = snapshot.level,
                jsonState = json,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    fun exportToJson(snapshot: SaveSnapshot): String =
        adapter.indent("  ").toJson(snapshot.copy(saveVersion = 7))

    fun importFromJson(rawJson: String): SaveSnapshot? = parseAndMigrate(rawJson)

    private fun parseAndMigrate(json: String): SaveSnapshot? {
        return runCatching {
            val parsed = adapter.fromJson(json) ?: return null
            // Safe migration from v1-v6 snapshots -> v7 Sanctuary, Fishing, Tactics, Fury & i18n schema
            parsed.copy(
                saveVersion = 7,
                hp = parsed.hp.coerceAtLeast(1),
                mp = parsed.mp.coerceAtLeast(0),
                level = parsed.level.coerceAtLeast(1),
                drachmas = parsed.drachmas.coerceAtLeast(0),
                obols = parsed.obols.coerceAtLeast(0),
                emblems = parsed.emblems.coerceAtLeast(0),
                potions = parsed.potions.coerceAtLeast(0),
                torches = parsed.torches.coerceAtLeast(0),
                braziers = parsed.braziers.coerceAtLeast(0),
                traps = parsed.traps.coerceAtLeast(0),
                sanctuaryLevel = parsed.sanctuaryLevel.coerceIn(1, 3),
                sanctuaryGardenLevel = parsed.sanctuaryGardenLevel.coerceIn(1, 3),
                sanctuaryAnvilLevel = parsed.sanctuaryAnvilLevel.coerceIn(1, 2),
                musicVolume = parsed.musicVolume.coerceIn(0f, 1f),
                sfxVolume = parsed.sfxVolume.coerceIn(0f, 1f),
                shakeIntensity = parsed.shakeIntensity.coerceIn(0f, 1f),
                divineAthenaAres = parsed.divineAthenaAres.coerceIn(-100, 100),
                divineZeusPoseidon = parsed.divineZeusPoseidon.coerceIn(-100, 100),
                ngPlusLevel = parsed.ngPlusLevel.coerceAtLeast(0),
                tartarusBestChamber = parsed.tartarusBestChamber.coerceAtLeast(0),
            )
        }.getOrNull()
    }

    suspend fun clearSave() = withContext(Dispatchers.IO) {
        saveDao.deleteSave()
    }
}
