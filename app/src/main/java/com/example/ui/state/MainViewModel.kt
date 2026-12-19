package com.example.ui.state

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.BedrockCatalog
import com.example.data.engine.CommandEngine
import com.example.data.engine.McpeDetector
import com.example.data.engine.PackInspector
import com.example.service.FloatingToolboxService
import com.example.data.local.AppDatabase
import com.example.data.local.CommandPresetEntity
import com.example.data.local.ImportedPackEntity
import com.example.data.local.PreferencesStore
import com.example.data.local.ToolboxPreferences
import com.example.data.local.ToolboxRepository
import com.example.data.local.WaypointEntity
import com.example.data.model.BuildBlockEntry
import com.example.data.model.BuildShape
import com.example.data.model.CommandPreview
import com.example.data.model.DifficultyOption
import com.example.data.model.Dimension
import com.example.data.model.EnchantmentEntry
import com.example.data.model.GameModeOption
import com.example.data.model.GameToolState
import com.example.data.model.InstalledMcpeInfo
import com.example.data.model.ItemCategory
import com.example.data.model.ItemEntry
import com.example.data.model.McpeVersionProfile
import com.example.data.model.MobCategory
import com.example.data.model.MobEntry
import com.example.data.model.PlayerToolState
import com.example.data.model.PotionEffectEntry
import com.example.data.model.TimePreset
import com.example.data.model.ToolboxTab
import com.example.data.model.WeatherPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class MainUiState(
    val installedMcpe: InstalledMcpeInfo = InstalledMcpeInfo(isInstalled = false),
    val activeToolboxTab: ToolboxTab = ToolboxTab.PLAYER,
    val isFloatingMenuOpen: Boolean = false,
    val playerToolState: PlayerToolState = PlayerToolState(),
    val gameToolState: GameToolState = GameToolState(),
    // Items tab
    val itemSearchQuery: String = "",
    val selectedItemCategory: ItemCategory = ItemCategory.ALL,
    val selectedItem: ItemEntry = BedrockCatalog.items.first(),
    val itemQuantity: Int = 1,
    // Enchant tab
    val selectedEnchantment: EnchantmentEntry = BedrockCatalog.enchantments.first(),
    val enchantLevel: Int = 5,
    // Potion tab
    val selectedEffect: PotionEffectEntry = BedrockCatalog.potionEffects.first(),
    val effectDurationSec: Int = 120,
    val effectAmplifier: Int = 1,
    // Mob tab
    val mobSearchQuery: String = "",
    val selectedMobCategory: MobCategory = MobCategory.ALL,
    val selectedMob: MobEntry = BedrockCatalog.mobs.first(),
    val mobRelY: Int = 1,
    val mobRelZ: Int = 3,
    // Build tab
    val selectedBuildShape: BuildShape = BuildShape.PLATFORM,
    val selectedBuildBlock: BuildBlockEntry = BedrockCatalog.buildBlocks.first(),
    val buildWidth: Int = 9,
    val buildHeight: Int = 5,
    val buildDepth: Int = 9,
    // Live command preview
    val activeCommand: CommandPreview = CommandEngine.gameMode(
        GameModeOption.SURVIVAL,
        "@s",
        McpeVersionProfile.MODERN
    ),
    val isImportingPack: Boolean = false,
    val hasOverlayPermission: Boolean = false,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ToolboxRepository(AppDatabase.getInstance(application))
    private val prefsStore = PreferencesStore(application)

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    val preferences: StateFlow<ToolboxPreferences> = prefsStore.preferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ToolboxPreferences(),
    )

    val waypoints: StateFlow<List<WaypointEntity>> = repository.waypoints.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val presets: StateFlow<List<CommandPresetEntity>> = repository.presets.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val importedPacks: StateFlow<List<ImportedPackEntity>> = repository.importedPacks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val isSystemOverlayRunning: StateFlow<Boolean> = FloatingToolboxService.isRunning

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        refreshInstalledMcpe()
        refreshOverlayPermission()
    }

    fun refreshOverlayPermission() {
        val granted = FloatingToolboxService.canDrawOverlays(getApplication())
        _uiState.update { it.copy(hasOverlayPermission = granted) }
    }

    fun startSystemOverlay(): Boolean {
        val app = getApplication<Application>()
        val granted = FloatingToolboxService.canDrawOverlays(app)
        _uiState.update { it.copy(hasOverlayPermission = granted) }
        if (!granted) {
            _messages.tryEmit("Grant 'Display over other apps' permission first")
            return false
        }
        val started = FloatingToolboxService.start(app)
        if (started) {
            _messages.tryEmit("In-game floating button active")
        }
        return started
    }

    fun stopSystemOverlay() {
        FloatingToolboxService.stop(getApplication())
        _messages.tryEmit("In-game floating button stopped")
    }

    fun refreshInstalledMcpe() {
        viewModelScope.launch {
            val detected = withContext(Dispatchers.IO) {
                McpeDetector.detectInstalled(getApplication())
            }
            _uiState.update { it.copy(installedMcpe = detected) }
        }
    }

    fun selectVersionProfile(profile: McpeVersionProfile) {
        viewModelScope.launch {
            prefsStore.setVersionProfile(profile)
            val selector = preferences.value.targetSelector
            _uiState.update { state ->
                state.copy(
                    activeCommand = CommandEngine.gameMode(state.playerToolState.gameMode, selector, profile)
                )
            }
            _messages.tryEmit("Switched profile to ${profile.label} (${profile.rangeLabel})")
        }
    }

    fun setTargetSelector(selector: String) {
        viewModelScope.launch {
            prefsStore.setTargetSelector(selector.ifBlank { "@s" })
        }
    }

    fun setFloatingBubbleVisible(visible: Boolean) {
        viewModelScope.launch {
            prefsStore.setFloatingBubbleVisible(visible)
        }
    }

    fun setHidePotionParticles(hide: Boolean) {
        viewModelScope.launch {
            prefsStore.setHidePotionParticles(hide)
            updateEffectCommand()
        }
    }

    fun setFloatingMenuOpen(open: Boolean) {
        _uiState.update { it.copy(isFloatingMenuOpen = open) }
    }

    fun selectToolboxTab(tab: ToolboxTab) {
        _uiState.update { it.copy(activeToolboxTab = tab) }
        refreshActiveCommandForTab(tab)
    }

    private fun refreshActiveCommandForTab(tab: ToolboxTab) {
        val state = _uiState.value
        val profile = preferences.value.selectedProfile
        val selector = preferences.value.targetSelector
        val preview = when (tab) {
            ToolboxTab.PLAYER -> CommandEngine.gameMode(state.playerToolState.gameMode, selector, profile)
            ToolboxTab.GAME -> CommandEngine.timeSet(state.gameToolState.customTime)
            ToolboxTab.ITEMS -> CommandEngine.giveItem(state.selectedItem, state.itemQuantity, selector, profile)
            ToolboxTab.ENCHANT -> CommandEngine.enchant(state.selectedEnchantment, state.enchantLevel, selector, profile)
            ToolboxTab.POTION -> CommandEngine.effect(
                state.selectedEffect,
                state.effectDurationSec,
                state.effectAmplifier,
                preferences.value.hidePotionParticles,
                selector,
                profile
            )
            ToolboxTab.MOB -> CommandEngine.summonMob(state.selectedMob, 0, state.mobRelY, state.mobRelZ, profile)
            ToolboxTab.TELEPORT -> CommandEngine.teleport(0.0, 64.0, 0.0, selector, profile)
            ToolboxTab.BUILD -> CommandEngine.buildFill(
                state.selectedBuildShape,
                state.selectedBuildBlock,
                state.buildWidth,
                state.buildHeight,
                state.buildDepth,
                profile
            )
        }
        _uiState.update { it.copy(activeCommand = preview) }
    }

    // Player actions
    fun setGameMode(mode: GameModeOption) {
        val profile = preferences.value.selectedProfile
        val selector = preferences.value.targetSelector
        _uiState.update {
            it.copy(
                playerToolState = it.playerToolState.copy(gameMode = mode),
                activeCommand = CommandEngine.gameMode(mode, selector, profile),
            )
        }
    }

    fun setXpLevels(levels: Int) {
        val safe = levels.coerceIn(-100, 500)
        val profile = preferences.value.selectedProfile
        val selector = preferences.value.targetSelector
        _uiState.update {
            it.copy(
                playerToolState = it.playerToolState.copy(xpLevels = safe),
                activeCommand = CommandEngine.addXpLevels(safe, selector, profile),
            )
        }
    }

    fun togglePlayerBuff(
        effectId: String,
        enabled: Boolean,
        amplifier: Int = 1,
        displayName: String = effectId,
    ) {
        val profile = preferences.value.selectedProfile
        val selector = preferences.value.targetSelector
        _uiState.update { state ->
            val p = state.playerToolState
            val updated = when (effectId) {
                "speed" -> p.copy(speedEnabled = enabled)
                "haste" -> p.copy(hasteEnabled = enabled)
                "resistance" -> p.copy(resistanceEnabled = enabled)
                "regeneration" -> p.copy(regenerationEnabled = enabled)
                "night_vision" -> p.copy(nightVisionEnabled = enabled)
                "water_breathing" -> p.copy(waterBreathingEnabled = enabled)
                "jump_boost" -> p.copy(jumpBoostEnabled = enabled)
                "fire_resistance" -> p.copy(fireResistanceEnabled = enabled)
                else -> p
            }
            val cmd = if (enabled) {
                val entry = BedrockCatalog.potionEffects.firstOrNull { it.id == effectId }
                    ?: PotionEffectEntry(effectId, displayName)
                CommandEngine.effect(entry, 9999, amplifier, preferences.value.hidePotionParticles, selector, profile)
            } else {
                CommandPreview(
                    title = "Remove $displayName",
                    command = "/effect ${CommandEngine.resolveTarget(selector, profile)} $effectId 0",
                    note = "Cancels this effect immediately"
                )
            }
            state.copy(playerToolState = updated, activeCommand = cmd)
        }
    }

    fun clearAllPlayerEffects() {
        val profile = preferences.value.selectedProfile
        val selector = preferences.value.targetSelector
        _uiState.update {
            it.copy(
                playerToolState = it.playerToolState.copy(
                    speedEnabled = false,
                    hasteEnabled = false,
                    resistanceEnabled = false,
                    regenerationEnabled = false,
                    nightVisionEnabled = false,
                    waterBreathingEnabled = false,
                    jumpBoostEnabled = false,
                    fireResistanceEnabled = false,
                ),
                activeCommand = CommandEngine.clearEffects(selector, profile),
            )
        }
    }

    // Game actions
    fun setTimePreset(preset: TimePreset) {
        _uiState.update {
            it.copy(
                gameToolState = it.gameToolState.copy(timePreset = preset, customTime = preset.ticks),
                activeCommand = CommandEngine.timeSet(preset.ticks),
            )
        }
    }

    fun setWeather(preset: WeatherPreset) {
        _uiState.update {
            it.copy(
                gameToolState = it.gameToolState.copy(weather = preset),
                activeCommand = CommandEngine.weather(preset),
            )
        }
    }

    fun setDifficulty(option: DifficultyOption) {
        val profile = preferences.value.selectedProfile
        _uiState.update {
            it.copy(
                gameToolState = it.gameToolState.copy(difficulty = option),
                activeCommand = CommandEngine.difficulty(option, profile),
            )
        }
    }

    fun toggleGamerule(key: String, value: Boolean) {
        _uiState.update { state ->
            val updated = state.gameToolState.gamerules.toMutableMap().apply { put(key, value) }
            state.copy(
                gameToolState = state.gameToolState.copy(gamerules = updated),
                activeCommand = CommandEngine.gamerule(key, value),
            )
        }
    }

    // Items actions
    fun updateItemSearch(query: String) {
        _uiState.update { it.copy(itemSearchQuery = query) }
    }

    fun selectItemCategory(category: ItemCategory) {
        _uiState.update { it.copy(selectedItemCategory = category) }
    }

    fun selectItem(item: ItemEntry) {
        val profile = preferences.value.selectedProfile
        val selector = preferences.value.targetSelector
        _uiState.update { state ->
            val qty = state.itemQuantity.coerceAtMost(item.maxStack)
            state.copy(
                selectedItem = item,
                itemQuantity = qty.coerceAtLeast(1),
                activeCommand = CommandEngine.giveItem(item, qty.coerceAtLeast(1), selector, profile),
            )
        }
    }

    fun setItemQuantity(qty: Int) {
        val profile = preferences.value.selectedProfile
        val selector = preferences.value.targetSelector
        _uiState.update { state ->
            val safe = qty.coerceIn(1, 64)
            state.copy(
                itemQuantity = safe,
                activeCommand = CommandEngine.giveItem(state.selectedItem, safe, selector, profile),
            )
        }
    }

    // Enchant actions
    fun selectEnchantment(enchantment: EnchantmentEntry) {
        val profile = preferences.value.selectedProfile
        val selector = preferences.value.targetSelector
        _uiState.update { state ->
            val lvl = enchantment.maxLevel
            state.copy(
                selectedEnchantment = enchantment,
                enchantLevel = lvl,
                activeCommand = CommandEngine.enchant(enchantment, lvl, selector, profile),
            )
        }
    }

    fun setEnchantLevel(level: Int) {
        val profile = preferences.value.selectedProfile
        val selector = preferences.value.targetSelector
        _uiState.update { state ->
            val safe = level.coerceIn(1, state.selectedEnchantment.maxLevel)
            state.copy(
                enchantLevel = safe,
                activeCommand = CommandEngine.enchant(state.selectedEnchantment, safe, selector, profile),
            )
        }
    }

    // Potion actions
    fun selectPotionEffect(effect: PotionEffectEntry) {
        _uiState.update {
            it.copy(
                selectedEffect = effect,
                effectAmplifier = it.effectAmplifier.coerceIn(0, effect.maxAmplifier),
            )
        }
        updateEffectCommand()
    }

    fun setEffectDuration(seconds: Int) {
        _uiState.update { it.copy(effectDurationSec = seconds.coerceIn(10, 9999)) }
        updateEffectCommand()
    }

    fun setEffectAmplifier(amp: Int) {
        _uiState.update {
            it.copy(effectAmplifier = amp.coerceIn(0, it.selectedEffect.maxAmplifier))
        }
        updateEffectCommand()
    }

    private fun updateEffectCommand() {
        val state = _uiState.value
        val profile = preferences.value.selectedProfile
        val selector = preferences.value.targetSelector
        _uiState.update {
            it.copy(
                activeCommand = CommandEngine.effect(
                    state.selectedEffect,
                    state.effectDurationSec,
                    state.effectAmplifier,
                    preferences.value.hidePotionParticles,
                    selector,
                    profile,
                )
            )
        }
    }

    // Mob actions
    fun updateMobSearch(query: String) {
        _uiState.update { it.copy(mobSearchQuery = query) }
    }

    fun selectMobCategory(category: MobCategory) {
        _uiState.update { it.copy(selectedMobCategory = category) }
    }

    fun selectMob(mob: MobEntry) {
        val profile = preferences.value.selectedProfile
        _uiState.update { state ->
            state.copy(
                selectedMob = mob,
                activeCommand = CommandEngine.summonMob(mob, 0, state.mobRelY, state.mobRelZ, profile),
            )
        }
    }

    fun setMobOffsets(relY: Int, relZ: Int) {
        val profile = preferences.value.selectedProfile
        _uiState.update { state ->
            val y = relY.coerceIn(0, 12)
            val z = relZ.coerceIn(1, 20)
            state.copy(
                mobRelY = y,
                mobRelZ = z,
                activeCommand = CommandEngine.summonMob(state.selectedMob, 0, y, z, profile),
            )
        }
    }

    // Build actions
    fun selectBuildShape(shape: BuildShape) {
        val profile = preferences.value.selectedProfile
        _uiState.update { state ->
            state.copy(
                selectedBuildShape = shape,
                activeCommand = CommandEngine.buildFill(
                    shape,
                    state.selectedBuildBlock,
                    state.buildWidth,
                    state.buildHeight,
                    state.buildDepth,
                    profile,
                ),
            )
        }
    }

    fun selectBuildBlock(block: BuildBlockEntry) {
        val profile = preferences.value.selectedProfile
        _uiState.update { state ->
            state.copy(
                selectedBuildBlock = block,
                activeCommand = CommandEngine.buildFill(
                    state.selectedBuildShape,
                    block,
                    state.buildWidth,
                    state.buildHeight,
                    state.buildDepth,
                    profile,
                ),
            )
        }
    }

    fun setBuildDimensions(width: Int, height: Int, depth: Int) {
        val profile = preferences.value.selectedProfile
        _uiState.update { state ->
            val w = width.coerceIn(1, 24)
            val h = height.coerceIn(1, 24)
            val d = depth.coerceIn(1, 24)
            state.copy(
                buildWidth = w,
                buildHeight = h,
                buildDepth = d,
                activeCommand = CommandEngine.buildFill(
                    state.selectedBuildShape,
                    state.selectedBuildBlock,
                    w,
                    h,
                    d,
                    profile,
                ),
            )
        }
    }

    // Clipboard & presets
    fun copyCommand(command: String) {
        val clipboard = getApplication<Application>()
            .getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Minecraft Command", command))
        _messages.tryEmit("Copied: $command")
    }

    fun savePreset(preview: CommandPreview, category: String = _uiState.value.activeToolboxTab.label) {
        viewModelScope.launch {
            repository.savePreset(
                CommandPresetEntity(
                    title = preview.title,
                    category = category,
                    command = preview.command,
                    versionProfileId = preferences.value.selectedProfile.id,
                )
            )
            _messages.tryEmit("Saved preset: ${preview.title}")
        }
    }

    fun deletePreset(id: Int) {
        viewModelScope.launch {
            repository.deletePreset(id)
        }
    }

    // Waypoints
    fun saveWaypoint(name: String, x: Double, y: Double, z: Double, dimension: Dimension) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            _messages.tryEmit("Enter a waypoint name")
            return
        }
        viewModelScope.launch {
            repository.saveWaypoint(
                WaypointEntity(
                    name = trimmed,
                    x = x,
                    y = y,
                    z = z,
                    dimension = dimension.name,
                )
            )
            val preview = CommandEngine.teleport(
                x,
                y,
                z,
                preferences.value.targetSelector,
                preferences.value.selectedProfile
            )
            _uiState.update { it.copy(activeCommand = preview.copy(title = "TP → $trimmed")) }
            _messages.tryEmit("Saved waypoint: $trimmed")
        }
    }

    fun copyWaypointCommand(waypoint: WaypointEntity) {
        val preview = CommandEngine.teleport(
            waypoint.x,
            waypoint.y,
            waypoint.z,
            preferences.value.targetSelector,
            preferences.value.selectedProfile,
        ).copy(title = "TP → ${waypoint.name}")
        _uiState.update { it.copy(activeCommand = preview) }
        copyCommand(preview.command)
    }

    fun deleteWaypoint(id: Int) {
        viewModelScope.launch {
            repository.deleteWaypoint(id)
        }
    }

    // Packs
    fun importPack(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isImportingPack = true) }
            val result = withContext(Dispatchers.IO) {
                PackInspector.importAndInspect(getApplication(), uri)
            }
            _uiState.update { it.copy(isImportingPack = false) }
            result.onSuccess { info ->
                repository.saveImportedPack(
                    ImportedPackEntity(
                        displayName = info.displayName,
                        fileName = info.fileName,
                        storedPath = info.storedPath,
                        packType = info.packType.name,
                        description = info.description,
                        uuid = info.uuid,
                        packVersion = info.packVersion,
                        minEngineVersion = info.minEngineVersion,
                        formatVersion = info.formatVersion,
                        fileSizeBytes = info.fileSizeBytes,
                    )
                )
                _messages.tryEmit("Imported: ${info.displayName}")
            }.onFailure {
                _messages.tryEmit("Could not import archive: ${it.message ?: "unknown error"}")
            }
        }
    }

    fun openPackInMinecraft(pack: ImportedPackEntity) {
        val pkg = if (_uiState.value.installedMcpe.isInstalled) {
            _uiState.value.installedMcpe.packageName
        } else null
        val ok = McpeDetector.openPackInMinecraft(getApplication(), pack.storedPath, pkg)
        if (!ok) {
            _messages.tryEmit("Could not open pack file — file may have been removed.")
        }
    }

    fun deletePack(pack: ImportedPackEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteImportedPack(pack)
        }
    }

    fun launchMinecraft(packageName: String? = null) {
        val app = getApplication<Application>()
        if (preferences.value.floatingBubbleVisible && FloatingToolboxService.canDrawOverlays(app)) {
            FloatingToolboxService.start(app)
        } else if (preferences.value.floatingBubbleVisible && !FloatingToolboxService.canDrawOverlays(app)) {
            _messages.tryEmit("Grant overlay permission to show the floating button inside Minecraft")
        }
        val targetPkg = packageName ?: _uiState.value.installedMcpe.packageName
        val launched = McpeDetector.launchMinecraft(app, targetPkg)
        if (!launched) {
            _messages.tryEmit("Minecraft Bedrock is not installed on this device.")
        }
    }

    fun emitMessage(msg: String) {
        _messages.tryEmit(msg)
    }
}
