package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hero_saves")
data class SaveEntity(
    @PrimaryKey val id: Int = 1,
    val heroName: String,
    val heroClass: String,
    val level: Int,
    val jsonState: String,
    val updatedAt: Long = System.currentTimeMillis(),
)
