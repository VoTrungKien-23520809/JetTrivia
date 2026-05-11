package com.kienvo.jettrivia.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_table")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val username: String,
    val passwordHash: String // Trong thực tế nên băm (hash) password, demo có thể lưu plain text
)
