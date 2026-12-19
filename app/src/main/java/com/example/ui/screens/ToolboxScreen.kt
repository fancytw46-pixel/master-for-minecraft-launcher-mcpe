package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.ToolboxPreferences
import com.example.data.local.WaypointEntity
import com.example.data.model.ToolboxTab
import com.example.ui.components.CommandOutputBar
import com.example.ui.components.StatusPill
import com.example.ui.components.ToolboxCategoryBody
import com.example.ui.components.toolboxTabIcon
import com.example.ui.state.MainUiState
import com.example.ui.state.MainViewModel
import com.example.ui.theme.EmeraldPrimary

@Composable
fun ToolboxScreen(
    state: MainUiState,
    prefs: ToolboxPreferences,
    waypoints: List<WaypointEntity>,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Toolbox Menu",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Version-adapted commands for ${prefs.selectedProfile.rangeLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            StatusPill(
                text = prefs.selectedProfile.label,
                accentColor = EmeraldPrimary,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                leadingDot = true,
            )
            IconButton(
                onClick = { viewModel.setFloatingMenuOpen(true) },
                modifier = Modifier.testTag("popout_menu_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Widgets,
                    contentDescription = "Open floating menu dialog",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }

        // Scrollable category strip matching classic Master icons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ToolboxTab.entries.forEach { tab ->
                val active = tab == state.activeToolboxTab
                Surface(
                    modifier = Modifier
                        .clickable { viewModel.selectToolboxTab(tab) }
                        .testTag("toolbox_tab_${tab.label.lowercase()}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(
                        1.dp,
                        if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = toolboxTabIcon(tab),
                            contentDescription = null,
                            tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Main tool body
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            ToolboxCategoryBody(
                tab = state.activeToolboxTab,
                state = state,
                prefs = prefs,
                waypoints = waypoints,
                viewModel = viewModel,
            )
        }

        // Docked live command output
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            CommandOutputBar(
                preview = state.activeCommand,
                onCopy = viewModel::copyCommand,
                onSave = { viewModel.savePreset(it) },
            )
        }
    }
}
