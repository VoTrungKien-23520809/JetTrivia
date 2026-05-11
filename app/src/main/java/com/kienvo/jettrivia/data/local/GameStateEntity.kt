package com.kienvo.jettrivia.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_state_table")
data class GameStateEntity(
    @PrimaryKey
    val userId: Int,
    val questionIndex: Int = 0,
    val score: Int = 0,
    val answersHistory: String = "" // JSON or comma-separated string mapping questionIndex to selected answer index
)
