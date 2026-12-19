package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "waypoints")
data class WaypointEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val x: Double,
    val y: Double,
    val z: Double,
    val dimension: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "command_presets")
data class CommandPresetEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String,
    val command: String,
    val versionProfileId: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "imported_packs")
data class ImportedPackEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val displayName: String,
    val fileName: String,
    val storedPath: String,
    val packType: String,
    val description: String,
    val uuid: String,
    val packVersion: String,
    val minEngineVersion: String,
    val formatVersion: Int,
    val fileSizeBytes: Long,
    val importedAt: Long = System.currentTimeMillis(),
)
