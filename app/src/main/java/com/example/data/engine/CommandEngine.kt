package com.example.data.engine

import com.example.data.model.BuildBlockEntry
import com.example.data.model.BuildShape
import com.example.data.model.CommandPreview
import com.example.data.model.DifficultyOption
import com.example.data.model.EnchantmentEntry
import com.example.data.model.GameModeOption
import com.example.data.model.ItemEntry
import com.example.data.model.McpeVersionProfile
import com.example.data.model.MobEntry
import com.example.data.model.PotionEffectEntry
import com.example.data.model.WeatherPreset
import kotlin.math.roundToInt

/**
 * Pure, version-aware Bedrock command builder covering Legacy (0.14-1.12),
 * Transitional (1.13-1.19.40), and Modern (1.19.50-1.21+) syntax.
 */
object CommandEngine {

    fun resolveTarget(rawTarget: String, profile: McpeVersionProfile): String {
        val cleaned = rawTarget.trim()
        return when {
            cleaned.isEmpty() -> if (profile.supportsSelfSelector) "@s" else "@p"
            cleaned == "@s" && !profile.supportsSelfSelector -> "@p"
            else -> if (cleaned.contains(' ') && !cleaned.startsWith('"')) "\"$cleaned\"" else cleaned
        }
    }

    fun gameMode(mode: GameModeOption, target: String, profile: McpeVersionProfile): CommandPreview {
        val resolvedTarget = resolveTarget(target, profile)
        if (mode.requiresModern && !profile.supportsSpectator) {
            return CommandPreview(
                title = "Game Mode",
                command = "/gamemode ${if (profile == McpeVersionProfile.LEGACY) GameModeOption.CREATIVE.legacyArg else "creative"} $resolvedTarget",
                note = "Spectator mode requires 1.19.50+; fell back to Creative for ${profile.rangeLabel}."
            )
        }
        val modeArg = if (profile == McpeVersionProfile.LEGACY) mode.legacyArg else mode.modernArg
        return CommandPreview(
            title = "Game Mode",
            command = "/gamemode $modeArg $resolvedTarget",
            note = "Compatible with ${profile.rangeLabel}"
        )
    }

    fun addXpLevels(levels: Int, target: String, profile: McpeVersionProfile): CommandPreview {
        val safeLevels = levels.coerceIn(-1000, 1000)
        val resolvedTarget = resolveTarget(target, profile)
        return CommandPreview(
            title = "XP Levels",
            command = "/xp ${safeLevels}L $resolvedTarget",
            note = if (safeLevels < 0) "Removes levels" else "Adds $safeLevels experience levels"
        )
    }

    fun giveItem(
        item: ItemEntry,
        quantity: Int,
        target: String,
        profile: McpeVersionProfile,
    ): CommandPreview {
        val safeQty = quantity.coerceIn(1, 255)
        val resolvedTarget = resolveTarget(target, profile)
        val itemId = if (profile == McpeVersionProfile.LEGACY) item.legacyId else item.id
        val note = when {
            profile == McpeVersionProfile.LEGACY && item.minMinorVersion > 12 ->
                "Added after 1.12 — may not exist in ${profile.rangeLabel}."
            profile != McpeVersionProfile.MODERN && item.minMinorVersion >= 20 ->
                "Introduced in 1.20+ — check your build."
            else -> "Stack limit: ${item.maxStack}"
        }
        val cmd = if (item.dataValue != 0) {
            "/give $resolvedTarget $itemId $safeQty ${item.dataValue}"
        } else {
            "/give $resolvedTarget $itemId $safeQty"
        }
        return CommandPreview(title = "Give ${item.displayName}", command = cmd, note = note)
    }

    fun enchant(
        enchantment: EnchantmentEntry,
        level: Int,
        target: String,
        profile: McpeVersionProfile,
    ): CommandPreview {
        val safeLevel = level.coerceIn(1, enchantment.maxLevel)
        val resolvedTarget = resolveTarget(target, profile)
        return CommandPreview(
            title = "Enchant ${enchantment.displayName}",
            command = "/enchant $resolvedTarget ${enchantment.id} $safeLevel",
            note = "Hold a valid ${enchantment.appliesTo} item before running."
        )
    }

    fun effect(
        effect: PotionEffectEntry,
        durationSeconds: Int,
        amplifier: Int,
        hideParticles: Boolean,
        target: String,
        profile: McpeVersionProfile,
    ): CommandPreview {
        val safeDuration = durationSeconds.coerceIn(1, 1000000)
        val safeAmp = amplifier.coerceIn(0, 255)
        val resolvedTarget = resolveTarget(target, profile)
        val particleFlag = if (hideParticles) " true" else ""
        return CommandPreview(
            title = effect.displayName,
            command = "/effect $resolvedTarget ${effect.id} $safeDuration $safeAmp$particleFlag",
            note = "Level ${safeAmp + 1} for ${safeDuration}s"
        )
    }

    fun clearEffects(target: String, profile: McpeVersionProfile): CommandPreview {
        val resolvedTarget = resolveTarget(target, profile)
        return CommandPreview(
            title = "Clear Effects",
            command = "/effect $resolvedTarget clear",
            note = "Removes all active potion effects"
        )
    }

    fun summonMob(
        mob: MobEntry,
        relX: Int,
        relY: Int,
        relZ: Int,
        profile: McpeVersionProfile,
    ): CommandPreview {
        val note = when {
            profile == McpeVersionProfile.LEGACY && mob.minMinorVersion > 12 ->
                "Added after 1.12 — unavailable in ${profile.rangeLabel}."
            profile != McpeVersionProfile.MODERN && mob.minMinorVersion >= 20 ->
                "Added in 1.20+ — verify build compatibility."
            else -> "Spawns relative to executor"
        }
        return CommandPreview(
            title = "Summon ${mob.displayName}",
            command = "/summon ${mob.id} ~$relX ~$relY ~$relZ",
            note = note
        )
    }

    fun timeSet(ticks: Int): CommandPreview {
        val safeTicks = ticks.coerceIn(0, 24000)
        return CommandPreview(
            title = "Time",
            command = "/time set $safeTicks",
            note = "Works across all Bedrock versions"
        )
    }

    fun weather(preset: WeatherPreset): CommandPreview = CommandPreview(
        title = "Weather",
        command = "/weather ${preset.arg}",
        note = "Applies globally to current world"
    )

    fun difficulty(option: DifficultyOption, profile: McpeVersionProfile): CommandPreview {
        val arg = if (profile == McpeVersionProfile.LEGACY) option.legacyArg else option.modernArg
        return CommandPreview(
            title = "Difficulty",
            command = "/difficulty $arg",
            note = "Compatible with ${profile.rangeLabel}"
        )
    }

    fun gamerule(key: String, value: Boolean): CommandPreview = CommandPreview(
        title = "Gamerule",
        command = "/gamerule $key $value",
        note = "Requires cheats enabled in world settings"
    )

    fun teleport(
        x: Double,
        y: Double,
        z: Double,
        target: String,
        profile: McpeVersionProfile,
    ): CommandPreview {
        val resolvedTarget = resolveTarget(target, profile)
        return CommandPreview(
            title = "Teleport",
            command = "/tp $resolvedTarget ${formatCoord(x)} ${formatCoord(y)} ${formatCoord(z)}",
            note = "Absolute coordinates"
        )
    }

    fun buildFill(
        shape: BuildShape,
        block: BuildBlockEntry,
        width: Int,
        height: Int,
        depth: Int,
        profile: McpeVersionProfile,
    ): CommandPreview {
        val w = width.coerceIn(1, 32)
        val h = height.coerceIn(1, 32)
        val d = depth.coerceIn(1, 32)
        val halfW = w / 2
        val halfD = d / 2
        val blockToken = if (profile.supportsBlockStatesBrackets) {
            "${block.id} []"
        } else {
            "${block.legacyId} ${block.legacyData}"
        }
        val cmd = when (shape) {
            BuildShape.PLATFORM ->
                "/fill ~-${halfW} ~-1 ~-${halfD} ~${halfW} ~-1 ~${halfD} $blockToken"
            BuildShape.CUBE -> {
                val hollow = if (profile.supportsBlockStatesBrackets) "hollow" else "hollow"
                "/fill ~-${halfW} ~ ~-${halfD} ~${halfW} ~${h} ~${halfD} $blockToken $hollow"
            }
            BuildShape.WALL ->
                "/fill ~-${halfW} ~ ~2 ~${halfW} ~${h} ~2 $blockToken"
            BuildShape.CLEAR -> {
                val airToken = if (profile.supportsBlockStatesBrackets) "air []" else "air 0"
                "/fill ~-${halfW} ~ ~-${halfD} ~${halfW} ~${h} ~${halfD} $airToken"
            }
            BuildShape.PILLAR ->
                "/fill ~ ~ ~ ~ ~${h} ~ $blockToken"
        }
        val volume = when (shape) {
            BuildShape.PLATFORM -> (halfW * 2 + 1) * (halfD * 2 + 1)
            BuildShape.WALL -> (halfW * 2 + 1) * (h + 1)
            BuildShape.PILLAR -> h + 1
            else -> (halfW * 2 + 1) * (h + 1) * (halfD * 2 + 1)
        }
        val limitNote = if (volume > 32768) {
            "Exceeds Bedrock 32,768 block limit — reduce size."
        } else {
            "Estimated volume: $volume blocks (${profile.rangeLabel})"
        }
        return CommandPreview(title = shape.label, command = cmd, note = limitNote)
    }

    fun convertOverworldToNether(x: Double, y: Double, z: Double): Triple<Double, Double, Double> =
        Triple((x / 8.0).roundToOneDecimal(), y.roundToOneDecimal(), (z / 8.0).roundToOneDecimal())

    fun convertNetherToOverworld(x: Double, y: Double, z: Double): Triple<Double, Double, Double> =
        Triple((x * 8.0).roundToOneDecimal(), y.roundToOneDecimal(), (z * 8.0).roundToOneDecimal())

    private fun Double.roundToOneDecimal(): Double = (this * 10.0).roundToInt() / 10.0

    private fun formatCoord(value: Double): String {
        return if (value % 1.0 == 0.0) value.toLong().toString() else value.roundToOneDecimal().toString()
    }
}
