package com.adlam.wordsearch.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scores")
data class ScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val playerName: String,
    val score: Int,
    val timeSeconds: Int,
    val theme: String,
    val difficulty: String,
    val hintsUsed: Int,
    val date: Long
)
