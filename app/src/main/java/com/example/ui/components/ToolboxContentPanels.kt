package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.BedrockCatalog
import com.example.data.local.ToolboxPreferences
import com.example.data.local.WaypointEntity
import com.example.data.model.BuildShape
import com.example.data.model.DifficultyOption
import com.example.data.model.GameModeOption
import com.example.data.model.ItemCategory
import com.example.data.model.McpeVersionProfile
import com.example.data.model.MobCategory
import com.example.data.model.TimePreset
import com.example.data.model.ToolboxTab
import com.example.data.model.WeatherPreset
import com.example.ui.state.MainUiState
import com.example.ui.state.MainViewModel
import com.example.ui.theme.AmethystViolet
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EnchantAmber
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RedstoneCrimson
import kotlin.math.roundToInt

@Composable
fun ToolboxCategoryBody(
    tab: ToolboxTab,
    state: MainUiState,
    prefs: ToolboxPreferences,
    waypoints: List<WaypointEntity>,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when (tab) {
            ToolboxTab.PLAYER -> PlayerCategoryContent(state, prefs, viewModel)
            ToolboxTab.GAME -> GameCategoryContent(state, prefs, viewModel)
            ToolboxTab.ITEMS -> ItemsCategoryContent(state, viewModel)
            ToolboxTab.ENCHANT -> EnchantCategoryContent(state, viewModel)
            ToolboxTab.POTION -> PotionCategoryContent(state, prefs, viewModel)
            ToolboxTab.MOB -> MobCategoryContent(state, viewModel)
            ToolboxTab.TELEPORT -> TeleportQuickContent(waypoints, viewModel)
            ToolboxTab.BUILD -> BuildCategoryContent(state, viewModel)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlayerCategoryContent(
    state: MainUiState,
    prefs: ToolboxPreferences,
    viewModel: MainViewModel,
) {
    val p = state.playerToolState
    SectionLabel("Game Mode (${prefs.selectedProfile.rangeLabel})")
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        GameModeOption.entries.forEach { mode ->
            val selected = p.gameMode == mode
            val unsupported = mode.requiresModern && !prefs.selectedProfile.supportsSpectator
            FilterChip(
                selected = selected,
                onClick = { viewModel.setGameMode(mode) },
                label = {
                    Text(
                        text = if (unsupported) "${mode.label} (1.19.50+)" else mode.label,
                        maxLines = 1,
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier.testTag("gamemode_${mode.modernArg}"),
            )
        }
    }

    SectionLabel("Target Selector")
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val selectors = if (prefs.selectedProfile.supportsSelfSelector) {
            listOf("@s", "@p", "@a", "@r")
        } else {
            listOf("@p", "@a", "@r")
        }
        selectors.forEach { selector ->
            FilterChip(
                selected = prefs.targetSelector == selector,
                onClick = { viewModel.setTargetSelector(selector) },
                label = {
                    Text(
                        text = selector,
                        fontFamily = JetBrainsMonoFontFamily,
                    )
                },
            )
        }
    }

    GlassPanel {
        Column(modifier = Modifier.padding(12.dp)) {
            IntStepperControl(
                label = "Add XP Levels",
                value = p.xpLevels,
                min = -50,
                max = 500,
                step = 10,
                onValueChange = viewModel::setXpLevels,
            )
            Slider(
                value = p.xpLevels.toFloat(),
                onValueChange = { viewModel.setXpLevels(it.roundToInt()) },
                valueRange = 0f..200f,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                ),
            )
        }
    }

    SectionLabel("Player Buffs & Abilities")
    ToolboxToggleRow(
        icon = Icons.Rounded.Speed,
        title = "Sprint Speed",
        subtitle = "Speed II movement boost",
        checked = p.speedEnabled,
        accentColor = DiamondCyan,
        onCheckedChange = { viewModel.togglePlayerBuff("speed", it, 1, "Speed") },
        testTag = "toggle_speed",
    )
    ToolboxToggleRow(
        icon = Icons.Rounded.Bolt,
        title = "Fast Mining (Haste)",
        subtitle = "Haste III break speed",
        checked = p.hasteEnabled,
        accentColor = EnchantAmber,
        onCheckedChange = { viewModel.togglePlayerBuff("haste", it, 2, "Haste") },
        testTag = "toggle_haste",
    )
    ToolboxToggleRow(
        icon = Icons.Rounded.Shield,
        title = "Invincible (Resistance)",
        subtitle = "Resistance V damage shield",
        checked = p.resistanceEnabled,
        accentColor = EmeraldPrimary,
        onCheckedChange = { viewModel.togglePlayerBuff("resistance", it, 4, "Resistance") },
        testTag = "toggle_resistance",
    )
    ToolboxToggleRow(
        icon = Icons.Rounded.Favorite,
        title = "Regeneration",
        subtitle = "Continuous health recovery",
        checked = p.regenerationEnabled,
        accentColor = RedstoneCrimson,
        onCheckedChange = { viewModel.togglePlayerBuff("regeneration", it, 2, "Regeneration") },
        testTag = "toggle_regen",
    )
    ToolboxToggleRow(
        icon = Icons.Rounded.Visibility,
        title = "Night Vision",
        subtitle = "Full brightness in caves",
        checked = p.nightVisionEnabled,
        accentColor = AmethystViolet,
        onCheckedChange = { viewModel.togglePlayerBuff("night_vision", it, 0, "Night Vision") },
        testTag = "toggle_night_vision",
    )
    ToolboxToggleRow(
        icon = Icons.Rounded.WaterDrop,
        title = "Water Breathing",
        subtitle = "Infinite oxygen underwater",
        checked = p.waterBreathingEnabled,
        accentColor = DiamondCyan,
        onCheckedChange = { viewModel.togglePlayerBuff("water_breathing", it, 0, "Water Breathing") },
        testTag = "toggle_water_breathing",
    )
    ToolboxToggleRow(
        icon = Icons.Rounded.LocalFireDepartment,
        title = "Fire Resistance",
        subtitle = "Lava and fire immunity",
        checked = p.fireResistanceEnabled,
        accentColor = EnchantAmber,
        onCheckedChange = { viewModel.togglePlayerBuff("fire_resistance", it, 0, "Fire Resistance") },
        testTag = "toggle_fire_res",
    )

    OutlinedButton(
        onClick = viewModel::clearAllPlayerEffects,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("clear_effects_button"),
    ) {
        Icon(Icons.Rounded.CleaningServices, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("Clear All Active Effects")
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GameCategoryContent(
    state: MainUiState,
    prefs: ToolboxPreferences,
    viewModel: MainViewModel,
) {
    val g = state.gameToolState
    SectionLabel("Time of Day")
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TimePreset.entries.forEach { preset ->
            FilterChip(
                selected = g.timePreset == preset,
                onClick = { viewModel.setTimePreset(preset) },
                label = { Text(preset.label) },
                modifier = Modifier.testTag("time_${preset.label.lowercase()}"),
            )
        }
    }

    SectionLabel("Weather")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        WeatherPreset.entries.forEach { preset ->
            FilterChip(
                selected = g.weather == preset,
                onClick = { viewModel.setWeather(preset) },
                label = { Text(preset.label) },
                modifier = Modifier.testTag("weather_${preset.arg}"),
            )
        }
    }

    SectionLabel("Difficulty (${prefs.selectedProfile.rangeLabel})")
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DifficultyOption.entries.forEach { option ->
            FilterChip(
                selected = g.difficulty == option,
                onClick = { viewModel.setDifficulty(option) },
                label = { Text(option.label) },
                modifier = Modifier.testTag("difficulty_${option.modernArg}"),
            )
        }
    }

    SectionLabel("World Gamerules")
    BedrockCatalog.gamerules.forEach { rule ->
        val enabled = g.gamerules[rule.key] ?: rule.defaultValue
        ToolboxToggleRow(
            icon = Icons.Rounded.WbSunny,
            title = rule.displayName,
            subtitle = rule.description,
            checked = enabled,
            accentColor = EmeraldPrimary,
            onCheckedChange = { viewModel.toggleGamerule(rule.key, it) },
            testTag = "gamerule_${rule.key}",
        )
    }
}

@Composable
private fun ItemsCategoryContent(
    state: MainUiState,
    viewModel: MainViewModel,
) {
    OutlinedTextField(
        value = state.itemSearchQuery,
        onValueChange = viewModel::updateItemSearch,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("item_search_input"),
        placeholder = { Text("Search items, armor, blocks...") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ItemCategory.entries.forEach { category ->
            FilterChip(
                selected = state.selectedItemCategory == category,
                onClick = { viewModel.selectItemCategory(category) },
                label = { Text(category.label) },
            )
        }
    }

    GlassPanel {
        Column(modifier = Modifier.padding(12.dp)) {
            IntStepperControl(
                label = "Quantity (${state.selectedItem.displayName})",
                value = state.itemQuantity,
                min = 1,
                max = state.selectedItem.maxStack,
                step = if (state.selectedItem.maxStack == 1) 1 else 8,
                onValueChange = viewModel::setItemQuantity,
            )
            Slider(
                value = state.itemQuantity.toFloat(),
                onValueChange = { viewModel.setItemQuantity(it.roundToInt()) },
                valueRange = 1f..state.selectedItem.maxStack.toFloat().coerceAtLeast(1f),
                enabled = state.selectedItem.maxStack > 1,
            )
        }
    }

    val filtered = remember(state.itemSearchQuery, state.selectedItemCategory) {
        BedrockCatalog.items.filter { item ->
            val matchCat = state.selectedItemCategory == ItemCategory.ALL ||
                item.category == state.selectedItemCategory
            val matchQuery = state.itemSearchQuery.isBlank() ||
                item.displayName.contains(state.itemSearchQuery, ignoreCase = true) ||
                item.id.contains(state.itemSearchQuery, ignoreCase = true)
            matchCat && matchQuery
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        filtered.forEach { item ->
            val selected = item.id == state.selectedItem.id
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.selectItem(item) }
                    .testTag("item_${item.id}"),
                shape = RoundedCornerShape(14.dp),
                color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(
                    1.dp,
                    if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Inventory2,
                        contentDescription = null,
                        tint = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = item.id,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (item.minMinorVersion >= 16) {
                        StatusPill(
                            text = "1.${item.minMinorVersion}+",
                            accentColor = EnchantAmber,
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EnchantCategoryContent(
    state: MainUiState,
    viewModel: MainViewModel,
) {
    GlassPanel {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = state.selectedEnchantment.displayName,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.tertiary,
            )
            Text(
                text = "Applies to: ${state.selectedEnchantment.appliesTo}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            IntStepperControl(
                label = "Enchantment Level",
                value = state.enchantLevel,
                min = 1,
                max = state.selectedEnchantment.maxLevel,
                onValueChange = viewModel::setEnchantLevel,
            )
            Slider(
                value = state.enchantLevel.toFloat(),
                onValueChange = { viewModel.setEnchantLevel(it.roundToInt()) },
                valueRange = 1f..state.selectedEnchantment.maxLevel.toFloat().coerceAtLeast(1f),
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.tertiary,
                    activeTrackColor = MaterialTheme.colorScheme.tertiary,
                ),
            )
        }
    }

    BedrockCatalog.enchantments.forEach { ench ->
        val selected = ench.id == state.selectedEnchantment.id
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { viewModel.selectEnchantment(ench) }
                .testTag("enchant_${ench.id}"),
            shape = RoundedCornerShape(14.dp),
            color = if (selected) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(
                1.dp,
                if (selected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant
            ),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ench.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = ench.appliesTo,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = "Max ${ench.maxLevel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }
        }
    }
}

@Composable
private fun PotionCategoryContent(
    state: MainUiState,
    prefs: ToolboxPreferences,
    viewModel: MainViewModel,
) {
    GlassPanel {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "${state.selectedEffect.displayName} (Lv ${state.effectAmplifier + 1})",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            IntStepperControl(
                label = "Duration (seconds)",
                value = state.effectDurationSec,
                min = 10,
                max = 9999,
                step = 30,
                onValueChange = viewModel::setEffectDuration,
            )
            IntStepperControl(
                label = "Amplifier",
                value = state.effectAmplifier,
                min = 0,
                max = state.selectedEffect.maxAmplifier,
                onValueChange = viewModel::setEffectAmplifier,
            )
            ToolboxToggleRow(
                icon = Icons.Rounded.Visibility,
                title = "Hide Particles",
                subtitle = "Cleaner screen view",
                checked = prefs.hidePotionParticles,
                accentColor = AmethystViolet,
                onCheckedChange = viewModel::setHidePotionParticles,
                testTag = "toggle_hide_particles",
            )
        }
    }

    BedrockCatalog.potionEffects.forEach { eff ->
        val selected = eff.id == state.selectedEffect.id
        val accent = if (eff.isPositive) EmeraldPrimary else RedstoneCrimson
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { viewModel.selectPotionEffect(eff) }
                .testTag("potion_${eff.id}"),
            shape = RoundedCornerShape(14.dp),
            color = if (selected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(
                1.dp,
                if (selected) accent else MaterialTheme.colorScheme.outlineVariant
            ),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(accent, RoundedCornerShape(3.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = eff.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = eff.id,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = if (eff.isPositive) "Buff" else "Debuff",
                    style = MaterialTheme.typography.labelMedium,
                    color = accent,
                )
            }
        }
    }
}

@Composable
private fun MobCategoryContent(
    state: MainUiState,
    viewModel: MainViewModel,
) {
    OutlinedTextField(
        value = state.mobSearchQuery,
        onValueChange = viewModel::updateMobSearch,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mob_search_input"),
        placeholder = { Text("Search mobs & bosses...") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MobCategory.entries.forEach { category ->
            FilterChip(
                selected = state.selectedMobCategory == category,
                onClick = { viewModel.selectMobCategory(category) },
                label = { Text(category.label) },
            )
        }
    }

    GlassPanel {
        Column(modifier = Modifier.padding(12.dp)) {
            IntStepperControl(
                label = "Height Offset (~Y)",
                value = state.mobRelY,
                min = 0,
                max = 12,
                onValueChange = { viewModel.setMobOffsets(it, state.mobRelZ) },
            )
            IntStepperControl(
                label = "Distance Ahead (~Z)",
                value = state.mobRelZ,
                min = 1,
                max = 20,
                onValueChange = { viewModel.setMobOffsets(state.mobRelY, it) },
            )
        }
    }

    val filtered = remember(state.mobSearchQuery, state.selectedMobCategory) {
        BedrockCatalog.mobs.filter { mob ->
            val matchCat = state.selectedMobCategory == MobCategory.ALL || mob.category == state.selectedMobCategory
            val matchQuery = state.mobSearchQuery.isBlank() ||
                mob.displayName.contains(state.mobSearchQuery, ignoreCase = true) ||
                mob.id.contains(state.mobSearchQuery, ignoreCase = true)
            matchCat && matchQuery
        }
    }

    filtered.forEach { mob ->
        val selected = mob.id == state.selectedMob.id
        val accent = when (mob.category) {
            MobCategory.FRIENDLY -> EmeraldPrimary
            MobCategory.NEUTRAL -> DiamondCyan
            MobCategory.HOSTILE -> EnchantAmber
            MobCategory.BOSS -> RedstoneCrimson
            else -> EmeraldPrimary
        }
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { viewModel.selectMob(mob) }
                .testTag("mob_${mob.id}"),
            shape = RoundedCornerShape(14.dp),
            color = if (selected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, if (selected) accent else MaterialTheme.colorScheme.outlineVariant),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Pets, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(mob.displayName, style = MaterialTheme.typography.titleMedium)
                    Text(mob.category.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (mob.minMinorVersion >= 16) {
                    StatusPill(
                        text = "1.${mob.minMinorVersion}+",
                        accentColor = accent,
                        containerColor = accent.copy(alpha = 0.14f),
                    )
                }
            }
        }
    }
}

@Composable
private fun TeleportQuickContent(
    waypoints: List<WaypointEntity>,
    viewModel: MainViewModel,
) {
    if (waypoints.isEmpty()) {
        EmptyStateCard(
            icon = Icons.Rounded.MyLocation,
            title = "No Quick Waypoints",
            hint = "Open the Waypoints tab to add bases, portals, and mines for instant /tp commands.",
        )
        return
    }
    SectionLabel("Saved Waypoints")
    waypoints.forEach { wp ->
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { viewModel.copyWaypointCommand(wp) }
                .testTag("quick_tp_${wp.id}"),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.MyLocation,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(wp.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${wp.x.roundToInt()}, ${wp.y.roundToInt()}, ${wp.z.roundToInt()} · ${wp.dimension}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text("Copy /tp", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BuildCategoryContent(
    state: MainUiState,
    viewModel: MainViewModel,
) {
    SectionLabel("Rapid Build Shape")
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        BuildShape.entries.forEach { shape ->
            FilterChip(
                selected = state.selectedBuildShape == shape,
                onClick = { viewModel.selectBuildShape(shape) },
                label = { Text(shape.label) },
                modifier = Modifier.testTag("build_shape_${shape.name.lowercase()}"),
            )
        }
    }

    // Visual schematic preview drawn on Canvas
    GlassPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = state.selectedBuildShape.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${state.buildWidth}×${state.buildHeight}×${state.buildDepth}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            BuildSchematicPreview(
                shape = state.selectedBuildShape,
                accent = if (state.selectedBuildShape == BuildShape.CLEAR) RedstoneCrimson else EmeraldPrimary,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(86.dp),
            )
        }
    }

    GlassPanel {
        Column(modifier = Modifier.padding(12.dp)) {
            IntStepperControl(
                label = "Width (X)",
                value = state.buildWidth,
                min = 1,
                max = 24,
                step = 2,
                onValueChange = { viewModel.setBuildDimensions(it, state.buildHeight, state.buildDepth) },
            )
            IntStepperControl(
                label = "Height (Y)",
                value = state.buildHeight,
                min = 1,
                max = 24,
                onValueChange = { viewModel.setBuildDimensions(state.buildWidth, it, state.buildDepth) },
            )
            IntStepperControl(
                label = "Depth (Z)",
                value = state.buildDepth,
                min = 1,
                max = 24,
                step = 2,
                onValueChange = { viewModel.setBuildDimensions(state.buildWidth, state.buildHeight, it) },
            )
        }
    }

    SectionLabel("Block Material")
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        BedrockCatalog.buildBlocks.forEach { block ->
            FilterChip(
                selected = state.selectedBuildBlock.id == block.id,
                onClick = { viewModel.selectBuildBlock(block) },
                label = { Text(block.displayName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = {
                    Icon(
                        Icons.Rounded.Construction,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
            )
        }
    }

    Button(
        onClick = { viewModel.copyCommand(state.activeCommand.command) },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("copy_build_command"),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
    ) {
        Text("Copy /fill Command", fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun BuildSchematicPreview(
    shape: BuildShape,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val gridColor = accent.copy(alpha = 0.14f)
        for (i in 1..6) {
            val gx = w * i / 7f
            drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
        }
        val cx = w / 2f
        val cy = h / 2f
        when (shape) {
            BuildShape.PLATFORM -> {
                drawRect(accent.copy(alpha = 0.28f), Offset(cx - 72f, cy + 4f), Size(144f, 18f))
                drawRect(accent, Offset(cx - 72f, cy + 4f), Size(144f, 18f), style = Stroke(3f))
            }
            BuildShape.CUBE -> {
                drawRect(accent.copy(alpha = 0.12f), Offset(cx - 48f, cy - 28f), Size(96f, 56f))
                drawRect(accent, Offset(cx - 48f, cy - 28f), Size(96f, 56f), style = Stroke(4f))
                drawRect(accent.copy(alpha = 0.5f), Offset(cx - 32f, cy - 16f), Size(64f, 34f), style = Stroke(2f))
            }
            BuildShape.WALL -> {
                drawRect(accent.copy(alpha = 0.35f), Offset(cx - 74f, cy - 24f), Size(148f, 48f))
                drawRect(accent, Offset(cx - 74f, cy - 24f), Size(148f, 48f), style = Stroke(3f))
            }
            BuildShape.CLEAR -> {
                drawRect(accent.copy(alpha = 0.12f), Offset(cx - 56f, cy - 28f), Size(112f, 56f))
                drawLine(accent, Offset(cx - 56f, cy - 28f), Offset(cx + 56f, cy + 28f), strokeWidth = 3f)
                drawLine(accent, Offset(cx + 56f, cy - 28f), Offset(cx - 56f, cy + 28f), strokeWidth = 3f)
            }
            BuildShape.PILLAR -> {
                drawRect(accent.copy(alpha = 0.4f), Offset(cx - 16f, cy - 34f), Size(32f, 68f))
                drawRect(accent, Offset(cx - 16f, cy - 34f), Size(32f, 68f), style = Stroke(3f))
            }
        }
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(top = 4.dp),
    )
}
