package de.suadin.moti.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PresetDao {
    @Query("SELECT * FROM presets ORDER BY type, sortOrder, id")
    fun observeAll(): Flow<List<Preset>>

    @Query("SELECT * FROM presets ORDER BY type, sortOrder, id")
    suspend fun getAll(): List<Preset>

    @Query("SELECT COUNT(*) FROM presets")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<Preset>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: Preset): Long

    @Delete
    suspend fun delete(item: Preset)
}

@Dao
interface LogDao {
    @Query("SELECT * FROM log_entries ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<LogEntry>>

    @Query("SELECT * FROM log_entries ORDER BY timestamp")
    suspend fun all(): List<LogEntry>

    @Insert
    suspend fun insert(entry: LogEntry): Long

    @Query("DELETE FROM log_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT id FROM log_entries WHERE name = :name AND timestamp >= :from AND timestamp < :to ORDER BY timestamp DESC, id DESC LIMIT 1")
    suspend fun latestIdByNameBetween(name: String, from: Long, to: Long): Long?
}

@Dao
interface RealWeightDao {
    @Query("SELECT * FROM real_weights ORDER BY timestamp DESC LIMIT 1")
    fun observeLatest(): Flow<RealWeight?>

    @Query("SELECT * FROM real_weights ORDER BY timestamp")
    fun observeAll(): Flow<List<RealWeight>>

    @Query("SELECT * FROM real_weights ORDER BY timestamp")
    suspend fun all(): List<RealWeight>

    @Insert
    suspend fun insert(item: RealWeight): Long

    @Query("DELETE FROM real_weights WHERE id = :id")
    suspend fun deleteById(id: Long)
}
