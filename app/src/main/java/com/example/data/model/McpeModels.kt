package com.example.data.model

import androidx.annotation.StringRes

enum class McpeVersionProfile(
    val id: String,
    val label: String,
    val rangeLabel: String,
    val storageHint: String,
    val formatVersion: Int,
    val supportsSelfSelector: Boolean,
    val supportsSpectator: Boolean,
    val supportsBlockStatesBrackets: Boolean,
    val supportsModernGiveSyntax: Boolean,
    val description: String,
) {
    LEGACY(
        id = "legacy",
        label = "Legacy",
        rangeLabel = "0.14 – 1.12",
        storageHint = "Internal Storage/games/com.mojang/",
        formatVersion = 1,
        supportsSelfSelector = false,
        supportsSpectator = false,
        supportsBlockStatesBrackets = false,
        supportsModernGiveSyntax = false,
        description = "Uses @p selector, numeric data values, and public games/com.mojang path."
    ),
    TRANSITIONAL(
        id = "transitional",
        label = "Classic+",
        rangeLabel = "1.13 – 1.19.40",
        storageHint = "Android/data/com.mojang.minecraftpe/files/games/com.mojang/",
        formatVersion = 2,
        supportsSelfSelector = true,
        supportsSpectator = false,
        supportsBlockStatesBrackets = false,
        supportsModernGiveSyntax = false,
        description = "Supports @s selector, manifest v2, and legacy /fill data-value syntax."
    ),
    MODERN(
        id = "modern",
        label = "Modern",
        rangeLabel = "1.19.50 – 1.21+",
        storageHint = "Scoped Storage (.mcpack / .mcaddon intent import)",
        formatVersion = 2,
        supportsSelfSelector = true,
        supportsSpectator = true,
        supportsBlockStatesBrackets = true,
        supportsModernGiveSyntax = true,
        description = "Supports @s, Spectator mode, bracketed block states, and modern commands."
    );

    companion object {
        fun fromId(id: String?): McpeVersionProfile =
            entries.firstOrNull { it.id == id } ?: MODERN

        fun detectFromVersionName(versionName: String?): McpeVersionProfile {
            if (versionName.isNullOrBlank()) return MODERN
            val parts = versionName.trim().split(".")
            val major = parts.getOrNull(0)?.toIntOrNull() ?: return MODERN
            val minor = parts.getOrNull(1)?.toIntOrNull() ?: 0
            val patch = parts.getOrNull(2)?.toIntOrNull() ?: 0
            return when {
                major == 0 -> LEGACY
                major == 1 && minor <= 12 -> LEGACY
                major == 1 && minor < 19 -> TRANSITIONAL
                major == 1 && minor == 19 && patch < 50 -> TRANSITIONAL
                else -> MODERN
            }
        }
    }
}

data class InstalledMcpeInfo(
    val isInstalled: Boolean,
    val packageName: String = "com.mojang.minecraftpe",
    val versionName: String? = null,
    val versionCode: Long = 0L,
    val detectedProfile: McpeVersionProfile = McpeVersionProfile.MODERN,
    val allDetectedPackages: List<String> = emptyList(),
)

enum class ToolboxTab(val label: String) {
    PLAYER("Player"),
    GAME("Game"),
    ITEMS("Items"),
    ENCHANT("Enchant"),
    POTION("Potion"),
    MOB("Mob"),
    TELEPORT("Teleport"),
    BUILD("Build"),
}

enum class GameModeOption(
    val label: String,
    val modernArg: String,
    val legacyArg: String,
    val requiresModern: Boolean = false,
) {
    SURVIVAL("Survival", "survival", "0"),
    CREATIVE("Creative", "creative", "1"),
    ADVENTURE("Adventure", "adventure", "2"),
    SPECTATOR("Spectator", "spectator", "6", requiresModern = true),
}

enum class TimePreset(val label: String, val ticks: Int) {
    DAWN("Dawn", 23000),
    DAY("Day", 1000),
    NOON("Noon", 6000),
    DUSK("Dusk", 12000),
    NIGHT("Night", 13000),
    MIDNIGHT("Midnight", 18000),
}

enum class WeatherPreset(val label: String, val arg: String) {
    CLEAR("Clear", "clear"),
    RAIN("Rain", "rain"),
    THUNDER("Thunder", "thunder"),
}

enum class DifficultyOption(val label: String, val modernArg: String, val legacyArg: String) {
    PEACEFUL("Peaceful", "peaceful", "0"),
    EASY("Easy", "easy", "1"),
    NORMAL("Normal", "normal", "2"),
    HARD("Hard", "hard", "3"),
}

enum class ItemCategory(val label: String) {
    ALL("All"),
    WEAPONS("Weapons"),
    TOOLS("Tools"),
    ARMOR("Armor"),
    FOOD("Food"),
    BLOCKS("Blocks"),
    MISC("Misc"),
}

data class ItemEntry(
    val id: String,
    val displayName: String,
    val category: ItemCategory,
    val legacyId: String,
    val maxStack: Int = 64,
    val minMinorVersion: Int = 0,
    val dataValue: Int = 0,
)

data class EnchantmentEntry(
    val id: String,
    val displayName: String,
    val maxLevel: Int,
    val appliesTo: String,
)

data class PotionEffectEntry(
    val id: String,
    val displayName: String,
    val maxAmplifier: Int = 4,
    val isPositive: Boolean = true,
)

enum class MobCategory(val label: String) {
    ALL("All"),
    FRIENDLY("Friendly"),
    NEUTRAL("Neutral"),
    HOSTILE("Hostile"),
    BOSS("Boss"),
}

data class MobEntry(
    val id: String,
    val displayName: String,
    val category: MobCategory,
    val minMinorVersion: Int = 0,
)

enum class BuildShape(val label: String, val description: String) {
    PLATFORM("Platform", "Solid flat floor under feet"),
    CUBE("Hollow Box", "Enclosed shelter box"),
    WALL("Wall", "Straight defensive barrier"),
    CLEAR("Clear Area", "Replace area with air"),
    PILLAR("Tower", "Vertical column pillar"),
}

data class BuildBlockEntry(
    val id: String,
    val displayName: String,
    val legacyId: String,
    val legacyData: Int = 0,
)

data class GameruleEntry(
    val key: String,
    val displayName: String,
    val defaultValue: Boolean,
    val description: String,
)

enum class Dimension(val label: String, val shortLabel: String) {
    OVERWORLD("Overworld", "OW"),
    NETHER("Nether", "N"),
    END("The End", "END"),
}

enum class PackType(val label: String) {
    RESOURCE("Resource Pack"),
    BEHAVIOR("Behavior Pack"),
    ADDON("Addon Bundle"),
    WORLD("World Map"),
    SKIN("Skin Pack"),
    TEMPLATE("World Template"),
    UNKNOWN("Archive"),
}

data class PlayerToolState(
    val gameMode: GameModeOption = GameModeOption.SURVIVAL,
    val xpLevels: Int = 30,
    val speedEnabled: Boolean = false,
    val speedLevel: Int = 2,
    val hasteEnabled: Boolean = false,
    val resistanceEnabled: Boolean = false,
    val regenerationEnabled: Boolean = false,
    val nightVisionEnabled: Boolean = false,
    val waterBreathingEnabled: Boolean = false,
    val jumpBoostEnabled: Boolean = false,
    val jumpBoostLevel: Int = 2,
    val fireResistanceEnabled: Boolean = false,
)

data class GameToolState(
    val timePreset: TimePreset = TimePreset.DAY,
    val customTime: Int = 1000,
    val weather: WeatherPreset = WeatherPreset.CLEAR,
    val difficulty: DifficultyOption = DifficultyOption.NORMAL,
    val gamerules: Map<String, Boolean> = mapOf(
        "keepinventory" to true,
        "mobgriefing" to true,
        "dodaylightcycle" to true,
        "doweathercycle" to true,
        "showcoordinates" to true,
        "pvp" to true,
        "dofiretick" to false,
        "doimmediaterespawn" to false,
    ),
)

data class CommandPreview(
    val title: String,
    val command: String,
    val note: String? = null,
)
