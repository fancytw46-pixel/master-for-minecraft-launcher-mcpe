package com.example.data.local

import kotlinx.coroutines.flow.Flow
import java.io.File

class ToolboxRepository(private val db: AppDatabase) {
    val waypoints: Flow<List<WaypointEntity>> = db.waypointDao().observeAll()
    val presets: Flow<List<CommandPresetEntity>> = db.commandPresetDao().observeAll()
    val importedPacks: Flow<List<ImportedPackEntity>> = db.importedPackDao().observeAll()

    suspend fun saveWaypoint(entity: WaypointEntity) = db.waypointDao().insert(entity)
    suspend fun deleteWaypoint(id: Int) = db.waypointDao().deleteById(id)

    suspend fun savePreset(entity: CommandPresetEntity) = db.commandPresetDao().insert(entity)
    suspend fun deletePreset(id: Int) = db.commandPresetDao().deleteById(id)

    suspend fun saveImportedPack(entity: ImportedPackEntity) = db.importedPackDao().insert(entity)
    suspend fun deleteImportedPack(pack: ImportedPackEntity) {
        try {
            File(pack.storedPath).delete()
        } catch (_: Exception) {
            // File may already be missing.
        }
        db.importedPackDao().deleteById(pack.id)
    }
}
