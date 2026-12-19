package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WaypointDao {
    @Query("SELECT * FROM waypoints ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<WaypointEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: WaypointEntity)

    @Query("DELETE FROM waypoints WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface CommandPresetDao {
    @Query("SELECT * FROM command_presets ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<CommandPresetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CommandPresetEntity)

    @Query("DELETE FROM command_presets WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface ImportedPackDao {
    @Query("SELECT * FROM imported_packs ORDER BY importedAt DESC")
    fun observeAll(): Flow<List<ImportedPackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ImportedPackEntity)

    @Query("DELETE FROM imported_packs WHERE id = :id")
    suspend fun deleteById(id: Int)
}
