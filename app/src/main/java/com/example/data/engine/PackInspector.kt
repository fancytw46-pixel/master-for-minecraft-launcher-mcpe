package com.example.data.engine

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.model.PackType
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.zip.ZipFile

data class InspectedPackResult(
    val displayName: String,
    val fileName: String,
    val storedPath: String,
    val packType: PackType,
    val description: String,
    val uuid: String,
    val packVersion: String,
    val minEngineVersion: String,
    val formatVersion: Int,
    val fileSizeBytes: Long,
)

object PackInspector {

    private const val MAX_ENTRY_JSON_BYTES = 256 * 1024

    fun importAndInspect(context: Context, uri: Uri): Result<InspectedPackResult> = runCatching {
        val rawName = queryDisplayName(context, uri) ?: "imported_pack_${System.currentTimeMillis()}.mcpack"
        val safeName = rawName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val packsDir = File(context.filesDir, "packs").apply { mkdirs() }
        val destFile = File(packsDir, "${System.currentTimeMillis()}_$safeName")

        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(destFile).use { output ->
                input.copyTo(output)
            }
        } ?: error("Unable to open selected document")

        val extType = guessTypeFromExtension(safeName)
        var displayName = safeName.substringBeforeLast('.')
        var description = ""
        var uuid = ""
        var packVersion = ""
        var minEngineVersion = ""
        var formatVersion = 0
        var detectedType = extType

        try {
            ZipFile(destFile).use { zip ->
                val manifestEntry = zip.entries().asSequence().firstOrNull { entry ->
                    !entry.isDirectory && entry.name.endsWith("manifest.json", ignoreCase = true)
                }
                if (manifestEntry != null && manifestEntry.size <= MAX_ENTRY_JSON_BYTES) {
                    val jsonText = zip.getInputStream(manifestEntry).bufferedReader().use { it.readText() }
                    val root = JSONObject(jsonText)
                    formatVersion = root.optInt("format_version", 0)
                    val header = root.optJSONObject("header")
                    if (header != null) {
                        val nameVal = header.optString("name").trim()
                        if (nameVal.isNotEmpty()) displayName = nameVal
                        description = header.optString("description").trim()
                        uuid = header.optString("uuid").trim()
                        packVersion = parseVersionArray(header.optJSONArray("version"))
                        minEngineVersion = parseVersionArray(header.optJSONArray("min_engine_version"))
                    }
                    val modules = root.optJSONArray("modules")
                    if (modules != null && modules.length() > 0) {
                        val firstType = modules.optJSONObject(0)?.optString("type")?.lowercase() ?: ""
                        detectedType = when {
                            extType == PackType.ADDON -> PackType.ADDON
                            firstType == "resources" -> PackType.RESOURCE
                            firstType == "data" || firstType == "script" -> PackType.BEHAVIOR
                            firstType == "skin_pack" -> PackType.SKIN
                            firstType == "world_template" -> PackType.TEMPLATE
                            else -> extType
                        }
                    }
                } else {
                    val hasLevelDat = zip.entries().asSequence().any {
                        it.name.endsWith("level.dat", ignoreCase = true)
                    }
                    if (hasLevelDat) {
                        detectedType = PackType.WORLD
                    }
                }
            }
        } catch (_: Exception) {
            // Non-zip or malformed archive; keep file record with fallback metadata.
        }

        InspectedPackResult(
            displayName = displayName,
            fileName = safeName,
            storedPath = destFile.absolutePath,
            packType = detectedType,
            description = description.ifEmpty { "Imported via Android document picker" },
            uuid = uuid.ifEmpty { UUID.randomUUID().toString() },
            packVersion = packVersion.ifEmpty { "1.0.0" },
            minEngineVersion = minEngineVersion.ifEmpty { "Unspecified" },
            formatVersion = formatVersion,
            fileSizeBytes = destFile.length(),
        )
    }

    private fun parseVersionArray(arr: org.json.JSONArray?): String {
        if (arr == null || arr.length() == 0) return ""
        return (0 until arr.length()).joinToString(".") { arr.optString(it) }
    }

    private fun guessTypeFromExtension(name: String): PackType {
        val lower = name.lowercase()
        return when {
            lower.endsWith(".mcaddon") -> PackType.ADDON
            lower.endsWith(".mcworld") -> PackType.WORLD
            lower.endsWith(".mctemplate") -> PackType.TEMPLATE
            lower.endsWith(".mcpack") -> PackType.RESOURCE
            else -> PackType.UNKNOWN
        }
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                }
        } catch (_: Exception) {
            null
        }
    }
}
