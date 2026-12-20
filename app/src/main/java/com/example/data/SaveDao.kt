package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SaveDao {
    @Query("SELECT * FROM hero_saves WHERE id = 1 LIMIT 1")
    fun observeSave(): Flow<SaveEntity?>

    @Query("SELECT * FROM hero_saves WHERE id = 1 LIMIT 1")
    suspend fun getSaveOnce(): SaveEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSave(entity: SaveEntity)

    @Query("DELETE FROM hero_saves WHERE id = 1")
    suspend fun deleteSave()
}
