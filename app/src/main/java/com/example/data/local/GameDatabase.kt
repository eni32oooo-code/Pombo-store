package com.example.data.local

import androidx.room.*
import com.example.data.model.GameEntity
import com.example.data.model.SecurityLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM games")
    fun getAllGames(): Flow<List<GameEntity>>

    @Query("SELECT * FROM games WHERE id = :id")
    suspend fun getGameById(id: String): GameEntity?

    @Query("SELECT * FROM games WHERE id = :id")
    fun getGameByIdFlow(id: String): Flow<GameEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGames(games: List<GameEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGame(game: GameEntity)

    @Update
    suspend fun updateGame(game: GameEntity)

    @Query("UPDATE games SET status = :status, downloadProgress = :progress WHERE id = :id")
    suspend fun updateDownloadStatus(id: String, status: String, progress: Float)

    @Query("UPDATE games SET arcadeHighScore = :score WHERE id = :id")
    suspend fun updateHighScore(id: String, score: Int)

    @Query("UPDATE games SET isFavorite = :favorite WHERE id = :id")
    suspend fun updateFavorite(id: String, favorite: Boolean)
}

@Dao
interface SecurityLogDao {
    @Query("SELECT * FROM security_logs ORDER BY timestamp DESC LIMIT 50")
    fun getRecentLogs(): Flow<List<SecurityLogEntity>>

    @Query("SELECT * FROM security_logs WHERE gameId = :gameId ORDER BY timestamp DESC")
    fun getLogsByGame(gameId: String): Flow<List<SecurityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: SecurityLogEntity)

    @Query("DELETE FROM security_logs")
    suspend fun clearLogs()
}

@Database(entities = [GameEntity::class, SecurityLogEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao
    abstract fun securityLogDao(): SecurityLogDao
}
