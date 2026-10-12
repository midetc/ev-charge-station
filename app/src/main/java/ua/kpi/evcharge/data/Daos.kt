package ua.kpi.evcharge.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StationDao {
    @Query("SELECT * FROM stations ORDER BY name")
    fun observeAll(): Flow<List<ChargingStation>>

    @Query("SELECT * FROM stations WHERE id = :id")
    fun observeById(id: Long): Flow<ChargingStation?>

    @Query("SELECT * FROM stations WHERE id = :id")
    suspend fun getById(id: Long): ChargingStation?

    @Query("SELECT COUNT(*) FROM stations")
    suspend fun count(): Int

    @Insert
    suspend fun insert(station: ChargingStation): Long

    @Update
    suspend fun update(station: ChargingStation)

    @Delete
    suspend fun delete(station: ChargingStation)
}

@Dao
interface SessionDao {
    @Query("SELECT * FROM sessions ORDER BY startedAt DESC")
    fun observeAll(): Flow<List<ChargingSession>>

    @Query("SELECT * FROM sessions WHERE state = 'ACTIVE' LIMIT 1")
    fun observeActive(): Flow<ChargingSession?>

    @Query("SELECT * FROM sessions WHERE state = 'ACTIVE' LIMIT 1")
    suspend fun getActive(): ChargingSession?

    @Insert
    suspend fun insert(session: ChargingSession): Long

    @Update
    suspend fun update(session: ChargingSession)
}
