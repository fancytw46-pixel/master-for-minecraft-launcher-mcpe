package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.catalog.BedrockCatalog
import com.example.data.engine.CommandEngine
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesStore
import com.example.data.local.ToolboxPreferences
import com.example.data.local.WaypointEntity
import com.example.data.model.BuildShape
import com.example.data.model.DifficultyOption
import com.example.data.model.GameModeOption
import com.example.data.model.McpeVersionProfile
import com.example.data.model.TimePreset
import com.example.data.model.WeatherPreset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * System-level floating Master Toolbox bubble & quick panel rendered over Minecraft Bedrock.
 * Uses Android WindowManager TYPE_APPLICATION_OVERLAY (requires SYSTEM_ALERT_WINDOW).
 */
class FloatingToolboxService : Service() {

    private enum class OverlayTab(val label: String) {
        PLAYER("Player"),
        GAME("Game"),
        ITEMS("Items"),
        TP("TP"),
        BUILD("Build"),
    }

    companion object {
        const val ACTION_START = "com.example.action.START_FLOATING_TOOLBOX"
        const val ACTION_STOP = "com.example.action.STOP_FLOATING_TOOLBOX"
        const val ACTION_OPEN_PANEL = "com.example.action.OPEN_FLOATING_PANEL"

        private const val CHANNEL_ID = "craftmaster_overlay_channel"
        private const val NOTIFICATION_ID = 4107

        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

        fun canDrawOverlays(context: Context): Boolean =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(context)

        fun start(context: Context): Boolean {
            if (!canDrawOverlays(context)) return false
            val intent = Intent(context, FloatingToolboxService::class.java).apply {
                action = ACTION_START
            }
            ContextCompat.startForegroundService(context, intent)
            return true
        }

        fun stop(context: Context) {
            val intent = Intent(context, FloatingToolboxService::class.java).apply {
                action = ACTION_STOP
            }
            try {
                context.stopService(intent)
            } catch (_: Exception) {
                // Service may not be running.
            }
        }
    }

    private lateinit var windowManager: WindowManager
    private lateinit var prefsStore: PreferencesStore
    private lateinit var appDatabase: AppDatabase

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var currentPrefs = ToolboxPreferences()
    private var currentWaypoints: List<WaypointEntity> = emptyList()
    private var activeTab = OverlayTab.PLAYER
    private var lastCommand: String = "/gamemode creative @s"

    private var bubbleView: View? = null
    private var bubbleParams: WindowManager.LayoutParams? = null
    private var panelView: View? = null
    private var panelParams: WindowManager.LayoutParams? = null
    private var panelContentContainer: LinearLayout? = null
    private var panelCommandText: TextView? = null
    private var panelVersionBadge: TextView? = null
    private var tabButtons: Map<OverlayTab, TextView> = emptyMap()

    private val bgObsidian = Color.parseColor("#F00B0F14")
    private val bgSurface = Color.parseColor("#FF17202B")
    private val bgSurfaceLow = Color.parseColor("#FF111820")
    private val emerald = Color.parseColor("#FF22C55E")
    private val emeraldDim = Color.parseColor("#FF0E3320")
    private val cyan = Color.parseColor("#FF38BDF8")
    private val amber = Color.parseColor("#FFF59E0B")
    private val crimson = Color.parseColor("#FFEF4444")
    private val outline = Color.parseColor("#FF283645")
    private val textPrimary = Color.parseColor("#FFF1F5F9")
    private val textSecondary = Color.parseColor("#FF94A3B8")

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        prefsStore = PreferencesStore(applicationContext)
        appDatabase = AppDatabase.getInstance(applicationContext)

        if (!canDrawOverlays(this)) {
            stopSelf()
            return
        }

        createNotificationChannel()
        startOverlayForeground()
        _isRunning.value = true

        attachBubble()

        serviceScope.launch {
            prefsStore.preferences.collect { prefs ->
                currentPrefs = prefs
                panelVersionBadge?.text = "${prefs.selectedProfile.label} · ${prefs.selectedProfile.rangeLabel}"
                if (panelView != null) {
                    renderTabContent()
                }
            }
        }

        serviceScope.launch {
            appDatabase.waypointDao().observeAll().collect { list ->
                currentWaypoints = list
                if (panelView != null && activeTab == OverlayTab.TP) {
                    renderTabContent()
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_OPEN_PANEL -> {
                if (canDrawOverlays(this)) {
                    showPanel()
                }
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        _isRunning.value = false
        serviceScope.cancel()
        detachPanel()
        detachBubble()
        super.onDestroy()
    }

    private fun startOverlayForeground() {
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Floating Toolbox Overlay",
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = "Keeps the draggable CraftMaster Toolbox button visible over Minecraft."
                setShowBadge(false)
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm?.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, FloatingToolboxService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val openMenuIntent = PendingIntent.getService(
            this,
            2,
            Intent(this, FloatingToolboxService::class.java).apply { action = ACTION_OPEN_PANEL },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("CraftMaster Floating Toolbox")
            .setContentText("Tap to open app or expand the in-game menu.")
            .setContentIntent(openAppIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(0, "Menu", openMenuIntent)
            .addAction(0, "Stop", stopIntent)
            .build()
    }

    private fun overlayWindowType(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

    private fun attachBubble() {
        if (bubbleView != null) return

        val sizePx = dp(56)
        val container = FrameLayout(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(emerald, cyan),
            ).apply {
                shape = GradientDrawable.OVAL
            }
            setPadding(dp(3), dp(3), dp(3), dp(3))
            elevation = dp(10).toFloat()
        }

        val icon = ImageView(this).apply {
            setImageResource(R.drawable.ic_craftmaster_fg)
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#FF0D1518"))
            }
            clipToOutline = true
        }
        container.addView(
            icon,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
            ),
        )

        val dm = resources.displayMetrics
        val params = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            overlayWindowType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dm.widthPixels - sizePx - dp(12)
            y = (dm.heightPixels * 0.30f).roundToInt()
        }

        val touchSlop = ViewConfiguration.get(this).scaledTouchSlop
        var initialX = 0
        var initialY = 0
        var touchStartX = 0f
        var touchStartY = 0f
        var dragged = false

        container.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    touchStartX = event.rawX
                    touchStartY = event.rawY
                    dragged = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - touchStartX).roundToInt()
                    val dy = (event.rawY - touchStartY).roundToInt()
                    if (abs(dx) > touchSlop || abs(dy) > touchSlop) {
                        dragged = true
                    }
                    if (dragged) {
                        val metrics = resources.displayMetrics
                        params.x = (initialX + dx).coerceIn(0, metrics.widthPixels - sizePx)
                        params.y = (initialY + dy).coerceIn(dp(24), metrics.heightPixels - sizePx - dp(24))
                        runCatching { windowManager.updateViewLayout(container, params) }
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!dragged) {
                        togglePanel()
                    } else {
                        val metrics = resources.displayMetrics
                        val snapRight = params.x + sizePx / 2 >= metrics.widthPixels / 2
                        params.x = if (snapRight) metrics.widthPixels - sizePx - dp(8) else dp(8)
                        runCatching { windowManager.updateViewLayout(container, params) }
                    }
                    true
                }
                else -> false
            }
        }

        runCatching {
            windowManager.addView(container, params)
            bubbleView = container
            bubbleParams = params
        }.onFailure {
            Toast.makeText(this, "Could not display overlay bubble: ${it.message}", Toast.LENGTH_SHORT).show()
            stopSelf()
        }
    }

    private fun detachBubble() {
        bubbleView?.let { view ->
            runCatching { windowManager.removeView(view) }
        }
        bubbleView = null
        bubbleParams = null
    }

    private fun togglePanel() {
        if (panelView == null) {
            showPanel()
        } else {
            detachPanel()
        }
    }

    private fun showPanel() {
        if (panelView != null) return

        val dm = resources.displayMetrics
        val panelWidth = (dm.widthPixels * 0.88f).roundToInt().coerceAtMost(dp(420))
        val panelHeight = (dm.heightPixels * 0.62f).roundToInt().coerceIn(dp(340), dp(520))

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                setColor(bgObsidian)
                cornerRadius = dp(18).toFloat()
                setStroke(dp(1), emerald)
            }
            elevation = dp(16).toFloat()
            clipToOutline = true
        }

        // Header
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(bgSurface)
            setPadding(dp(12), dp(8), dp(6), dp(8))
        }

        val logo = ImageView(this).apply {
            setImageResource(R.drawable.ic_craftmaster_fg)
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = GradientDrawable().apply {
                cornerRadius = dp(8).toFloat()
                setColor(bgSurfaceLow)
            }
            clipToOutline = true
        }
        header.addView(logo, LinearLayout.LayoutParams(dp(28), dp(28)))

        val titleCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, dp(8), 0)
        }
        titleCol.addView(TextView(this).apply {
            text = "Master Toolbox"
            setTextColor(textPrimary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            typeface = Typeface.DEFAULT_BOLD
        })
        val badge = TextView(this).apply {
            text = "${currentPrefs.selectedProfile.label} · ${currentPrefs.selectedProfile.rangeLabel}"
            setTextColor(emerald)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = Typeface.MONOSPACE
        }
        panelVersionBadge = badge
        titleCol.addView(badge)
        header.addView(titleCol, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

        header.addView(makeSmallActionChip("App", cyan) {
            detachPanel()
            val launch = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(launch)
        })
        header.addView(makeSmallActionChip("—", textSecondary) { detachPanel() })
        header.addView(makeSmallActionChip("×", crimson) { stopSelf() })
        root.addView(header, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        // Tab strip
        val tabScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            setBackgroundColor(bgSurfaceLow)
            setPadding(dp(8), dp(6), dp(8), dp(6))
        }
        val tabRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val buttons = mutableMapOf<OverlayTab, TextView>()
        OverlayTab.entries.forEach { tab ->
            val btn = TextView(this).apply {
                text = tab.label
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                typeface = Typeface.DEFAULT_BOLD
                setPadding(dp(12), dp(7), dp(12), dp(7))
                setOnClickListener {
                    activeTab = tab
                    updateTabStyles()
                    renderTabContent()
                }
            }
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply { rightMargin = dp(6) }
            tabRow.addView(btn, lp)
            buttons[tab] = btn
        }
        tabButtons = buttons
        tabScroll.addView(tabRow)
        root.addView(tabScroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        // Scrollable tab content
        val scroll = ScrollView(this).apply {
            isVerticalScrollBarEnabled = true
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(10), dp(10), dp(10))
        }
        panelContentContainer = content
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))

        // Bottom command bar
        val cmdBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(bgSurface)
            setPadding(dp(12), dp(8), dp(8), dp(8))
        }
        val cmdText = TextView(this).apply {
            text = lastCommand
            setTextColor(textPrimary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = Typeface.MONOSPACE
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        }
        panelCommandText = cmdText
        cmdBar.addView(cmdText, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        cmdBar.addView(makeSmallActionChip("COPY", emerald) {
            copyToClipboard(lastCommand)
        })
        root.addView(cmdBar, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        val params = WindowManager.LayoutParams(
            panelWidth,
            panelHeight,
            overlayWindowType(),
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.CENTER
        }

        updateTabStyles()
        renderTabContent()

        runCatching {
            windowManager.addView(root, params)
            panelView = root
            panelParams = params
        }
    }

    private fun detachPanel() {
        panelView?.let { view ->
            runCatching { windowManager.removeView(view) }
        }
        panelView = null
        panelParams = null
        panelContentContainer = null
        panelCommandText = null
        panelVersionBadge = null
        tabButtons = emptyMap()
    }

    private fun updateTabStyles() {
        tabButtons.forEach { (tab, btn) ->
            val selected = tab == activeTab
            btn.setTextColor(if (selected) emerald else textSecondary)
            btn.background = GradientDrawable().apply {
                setColor(if (selected) emeraldDim else Color.TRANSPARENT)
                cornerRadius = dp(10).toFloat()
                if (selected) setStroke(dp(1), emerald)
            }
        }
    }

    private fun renderTabContent() {
        val container = panelContentContainer ?: return
        container.removeAllViews()
        val profile = currentPrefs.selectedProfile
        val selector = currentPrefs.targetSelector

        when (activeTab) {
            OverlayTab.PLAYER -> {
                container.addView(sectionTitle("GAME MODE (${profile.rangeLabel})"))
                container.addView(
                    chipRow(
                        GameModeOption.entries.map { mode ->
                            val label = if (mode.requiresModern && !profile.supportsSpectator) {
                                "${mode.label}*"
                            } else mode.label
                            label to {
                                emitAndCopy(CommandEngine.gameMode(mode, selector, profile).command)
                            }
                        },
                        emerald,
                    ),
                )
                container.addView(sectionTitle("EXPERIENCE & BUFFS"))
                container.addView(
                    chipRow(
                        listOf(
                            "+30 XP Lv" to { emitAndCopy(CommandEngine.addXpLevels(30, selector, profile).command) },
                            "+100 XP Lv" to { emitAndCopy(CommandEngine.addXpLevels(100, selector, profile).command) },
                            "Speed II" to { quickEffect("speed", 1, profile, selector) },
                            "Haste III" to { quickEffect("haste", 2, profile, selector) },
                            "Invincible" to { quickEffect("resistance", 4, profile, selector) },
                            "Regen" to { quickEffect("regeneration", 2, profile, selector) },
                            "Night Vision" to { quickEffect("night_vision", 0, profile, selector) },
                            "Water Breath" to { quickEffect("water_breathing", 0, profile, selector) },
                            "Fire Resist" to { quickEffect("fire_resistance", 0, profile, selector) },
                        ),
                        cyan,
                    ),
                )
                container.addView(
                    actionButton("Clear All Effects", crimson) {
                        emitAndCopy(CommandEngine.clearEffects(selector, profile).command)
                    },
                )
            }
            OverlayTab.GAME -> {
                container.addView(sectionTitle("TIME OF DAY"))
                container.addView(
                    chipRow(
                        TimePreset.entries.map { preset ->
                            preset.label to { emitAndCopy(CommandEngine.timeSet(preset.ticks).command) }
                        },
                        amber,
                    ),
                )
                container.addView(sectionTitle("WEATHER"))
                container.addView(
                    chipRow(
                        WeatherPreset.entries.map { w ->
                            w.label to { emitAndCopy(CommandEngine.weather(w).command) }
                        },
                        cyan,
                    ),
                )
                container.addView(sectionTitle("DIFFICULTY"))
                container.addView(
                    chipRow(
                        DifficultyOption.entries.map { d ->
                            d.label to { emitAndCopy(CommandEngine.difficulty(d, profile).command) }
                        },
                        emerald,
                    ),
                )
                container.addView(sectionTitle("QUICK GAMERULES"))
                container.addView(
                    chipRow(
                        listOf(
                            "KeepInv ON" to { emitAndCopy(CommandEngine.gamerule("keepinventory", true).command) },
                            "Coords ON" to { emitAndCopy(CommandEngine.gamerule("showcoordinates", true).command) },
                            "DayCycle OFF" to { emitAndCopy(CommandEngine.gamerule("dodaylightcycle", false).command) },
                            "MobGrief OFF" to { emitAndCopy(CommandEngine.gamerule("mobgriefing", false).command) },
                            "FireTick OFF" to { emitAndCopy(CommandEngine.gamerule("dofiretick", false).command) },
                        ),
                        emerald,
                    ),
                )
            }
            OverlayTab.ITEMS -> {
                container.addView(sectionTitle("QUICK ITEM GIVER"))
                val quickIds = listOf(
                    "diamond_sword", "netherite_sword", "diamond_pickaxe", "netherite_pickaxe",
                    "elytra", "firework_rocket", "enchanted_golden_apple", "totem_of_undying",
                    "diamond_block", "command_block", "barrier", "beacon",
                )
                val entries = quickIds.mapNotNull { id -> BedrockCatalog.items.firstOrNull { it.id == id } }
                entries.forEach { item ->
                    val qty = if (item.maxStack == 1) 1 else 64
                    container.addView(
                        listRow(item.displayName, if (profile == McpeVersionProfile.LEGACY) item.legacyId else item.id, cyan) {
                            emitAndCopy(CommandEngine.giveItem(item, qty, selector, profile).command)
                        },
                    )
                }
            }
            OverlayTab.TP -> {
                container.addView(sectionTitle("SAVED WAYPOINTS (${currentWaypoints.size})"))
                if (currentWaypoints.isEmpty()) {
                    container.addView(TextView(this).apply {
                        text = "No waypoints saved yet. Add coordinates in the CraftMaster app."
                        setTextColor(textSecondary)
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                        setPadding(dp(4), dp(8), dp(4), dp(8))
                    })
                } else {
                    currentWaypoints.forEach { wp ->
                        val coords = "${wp.x.roundToInt()}, ${wp.y.roundToInt()}, ${wp.z.roundToInt()} · ${wp.dimension}"
                        container.addView(
                            listRow(wp.name, coords, emerald) {
                                emitAndCopy(CommandEngine.teleport(wp.x, wp.y, wp.z, selector, profile).command)
                            },
                        )
                    }
                }
            }
            OverlayTab.BUILD -> {
                container.addView(sectionTitle("RAPID BUILD (/FILL)"))
                val block = BedrockCatalog.buildBlocks.first()
                BuildShape.entries.forEach { shape ->
                    val preview = CommandEngine.buildFill(shape, block, 9, 5, 9, profile)
                    val accent = if (shape == BuildShape.CLEAR) crimson else emerald
                    container.addView(
                        listRow(shape.label, preview.command, accent) {
                            emitAndCopy(preview.command)
                        },
                    )
                }
            }
        }
    }

    private fun quickEffect(
        id: String,
        amplifier: Int,
        profile: McpeVersionProfile,
        selector: String,
    ) {
        val entry = BedrockCatalog.potionEffects.firstOrNull { it.id == id } ?: return
        val cmd = CommandEngine.effect(entry, 9999, amplifier, currentPrefs.hidePotionParticles, selector, profile)
        emitAndCopy(cmd.command)
    }

    private fun emitAndCopy(command: String) {
        lastCommand = command
        panelCommandText?.text = command
        copyToClipboard(command)
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Minecraft Command", text))
        Toast.makeText(this, "Copied: $text", Toast.LENGTH_SHORT).show()
    }

    private fun sectionTitle(title: String): TextView = TextView(this).apply {
        text = title
        setTextColor(textSecondary)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
        typeface = Typeface.DEFAULT_BOLD
        setPadding(dp(2), dp(8), dp(2), dp(4))
    }

    private fun chipRow(items: List<Pair<String, () -> Unit>>, accent: Int): LinearLayout {
        val wrapper = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        items.chunked(2).forEach { pair ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            pair.forEachIndexed { idx, (label, onClick) ->
                val chip = TextView(this).apply {
                    text = label
                    gravity = Gravity.CENTER
                    setTextColor(textPrimary)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                    typeface = Typeface.DEFAULT_BOLD
                    setPadding(dp(8), dp(10), dp(8), dp(10))
                    background = GradientDrawable().apply {
                        setColor(bgSurface)
                        cornerRadius = dp(10).toFloat()
                        setStroke(dp(1), Color.argb(120, Color.red(accent), Color.green(accent), Color.blue(accent)))
                    }
                    setOnClickListener { onClick() }
                }
                val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    bottomMargin = dp(6)
                    if (idx == 0 && pair.size > 1) rightMargin = dp(6)
                }
                row.addView(chip, lp)
            }
            if (pair.size == 1) {
                row.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
            }
            wrapper.addView(row)
        }
        return wrapper
    }

    private fun listRow(
        title: String,
        subtitle: String,
        accent: Int,
        onClick: () -> Unit,
    ): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(9), dp(12), dp(9))
            background = GradientDrawable().apply {
                setColor(bgSurface)
                cornerRadius = dp(12).toFloat()
                setStroke(dp(1), outline)
            }
            setOnClickListener { onClick() }
        }
        row.addView(TextView(this).apply {
            text = title
            setTextColor(textPrimary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            typeface = Typeface.DEFAULT_BOLD
        })
        row.addView(TextView(this).apply {
            text = subtitle
            setTextColor(accent)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
            typeface = Typeface.MONOSPACE
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        })
        row.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
        ).apply { bottomMargin = dp(6) }
        return row
    }

    private fun actionButton(label: String, accent: Int, onClick: () -> Unit): TextView = TextView(this).apply {
        text = label
        gravity = Gravity.CENTER
        setTextColor(accent)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
        typeface = Typeface.DEFAULT_BOLD
        setPadding(dp(12), dp(10), dp(12), dp(10))
        background = GradientDrawable().apply {
            setColor(Color.argb(38, Color.red(accent), Color.green(accent), Color.blue(accent)))
            cornerRadius = dp(10).toFloat()
            setStroke(dp(1), accent)
        }
        setOnClickListener { onClick() }
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
        ).apply { topMargin = dp(6) }
    }

    private fun makeSmallActionChip(label: String, accent: Int, onClick: () -> Unit): TextView = TextView(this).apply {
        text = label
        gravity = Gravity.CENTER
        setTextColor(accent)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        typeface = Typeface.DEFAULT_BOLD
        minWidth = dp(40)
        minHeight = dp(38)
        setPadding(dp(10), dp(6), dp(10), dp(6))
        background = GradientDrawable().apply {
            setColor(Color.argb(35, Color.red(accent), Color.green(accent), Color.blue(accent)))
            cornerRadius = dp(10).toFloat()
        }
        setOnClickListener { onClick() }
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
        ).apply { leftMargin = dp(5) }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).roundToInt()
}
