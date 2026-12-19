package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.McpeVersionProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.toolboxDataStore by preferencesDataStore(name = "craftmaster_prefs")

data class ToolboxPreferences(
    val selectedProfile: McpeVersionProfile = McpeVersionProfile.MODERN,
    val targetSelector: String = "@s",
    val floatingBubbleVisible: Boolean = true,
    val hidePotionParticles: Boolean = false,
)

class PreferencesStore(private val context: Context) {

    private object Keys {
        val VERSION_PROFILE = stringPreferencesKey("version_profile")
        val TARGET_SELECTOR = stringPreferencesKey("target_selector")
        val FLOATING_BUBBLE = booleanPreferencesKey("floating_bubble_visible")
        val HIDE_PARTICLES = booleanPreferencesKey("hide_potion_particles")
    }

    val preferences: Flow<ToolboxPreferences> = context.toolboxDataStore.data.map { prefs ->
        ToolboxPreferences(
            selectedProfile = McpeVersionProfile.fromId(prefs[Keys.VERSION_PROFILE]),
            targetSelector = prefs[Keys.TARGET_SELECTOR] ?: "@s",
            floatingBubbleVisible = prefs[Keys.FLOATING_BUBBLE] ?: true,
            hidePotionParticles = prefs[Keys.HIDE_PARTICLES] ?: false,
        )
    }

    suspend fun setVersionProfile(profile: McpeVersionProfile) {
        context.toolboxDataStore.edit { it[Keys.VERSION_PROFILE] = profile.id }
    }

    suspend fun setTargetSelector(selector: String) {
        context.toolboxDataStore.edit { it[Keys.TARGET_SELECTOR] = selector }
    }

    suspend fun setFloatingBubbleVisible(visible: Boolean) {
        context.toolboxDataStore.edit { it[Keys.FLOATING_BUBBLE] = visible }
    }

    suspend fun setHidePotionParticles(hide: Boolean) {
        context.toolboxDataStore.edit { it[Keys.HIDE_PARTICLES] = hide }
    }
}
