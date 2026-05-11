package com.kienvo.jettrivia.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameStateDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(gameState: GameStateEntity)

    // Trả về Flow để ViewModel tự động hứng thay đổi
    @Query("SELECT * FROM game_state_table WHERE userId = :userId LIMIT 1")
    fun getGameState(userId: Int): Flow<GameStateEntity?>
}
