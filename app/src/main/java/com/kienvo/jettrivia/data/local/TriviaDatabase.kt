package com.kienvo.jettrivia.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [GameStateEntity::class, UserEntity::class], version = 2, exportSchema = false)
abstract class TriviaDatabase : RoomDatabase() {
    abstract fun gameStateDao(): GameStateDao
    abstract fun userDao(): UserDao
}
