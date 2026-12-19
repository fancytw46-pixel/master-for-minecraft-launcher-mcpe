package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.engine.CommandEngine
import com.example.data.local.WaypointEntity
import com.example.data.model.Dimension
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassPanel
import com.example.ui.components.SectionLabel
import com.example.ui.components.StatusPill
import com.example.ui.state.MainViewModel
import com.example.ui.theme.AmethystViolet
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RedstoneCrimson
import kotlin.math.roundToInt

@Composable
fun WaypointsScreen(
    waypoints: List<WaypointEntity>,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier,
) {
    var name by remember { mutableStateOf("") }
    var xText by remember { mutableStateOf("0") }
    var yText by remember { mutableStateOf("64") }
    var zText by remember { mutableStateOf("0") }
    var dimension by remember { mutableStateOf(Dimension.OVERWORLD) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "Waypoints & TP",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "Save coordinates and convert Overworld ↔ Nether portals",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Add waypoint form
        item {
            GlassPanel(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Waypoint Name") },
                        placeholder = { Text("Base, Nether Portal, Stronghold...") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("waypoint_name_input"),
                        shape = RoundedCornerShape(12.dp),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = xText,
                            onValueChange = { xText = it },
                            label = { Text("X") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("waypoint_x_input"),
                            shape = RoundedCornerShape(12.dp),
                        )
                        OutlinedTextField(
                            value = yText,
                            onValueChange = { yText = it },
                            label = { Text("Y") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("waypoint_y_input"),
                            shape = RoundedCornerShape(12.dp),
                        )
                        OutlinedTextField(
                            value = zText,
                            onValueChange = { zText = it },
                            label = { Text("Z") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("waypoint_z_input"),
                            shape = RoundedCornerShape(12.dp),
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Dimension.entries.forEach { dim ->
                            FilterChip(
                                selected = dimension == dim,
                                onClick = { dimension = dim },
                                label = { Text(dim.label) },
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                val x = xText.toDoubleOrNull()
                                val y = yText.toDoubleOrNull()
                                val z = zText.toDoubleOrNull()
                                if (x == null || y == null || z == null) {
                                    viewModel.emitMessage("Enter valid numeric coordinates")
                                    return@OutlinedButton
                                }
                                if (dimension == Dimension.OVERWORLD) {
                                    val (nx, ny, nz) = CommandEngine.convertOverworldToNether(x, y, z)
                                    xText = nx.toString()
                                    yText = ny.toString()
                                    zText = nz.toString()
                                    dimension = Dimension.NETHER
                                } else {
                                    val (ox, oy, oz) = CommandEngine.convertNetherToOverworld(x, y, z)
                                    xText = ox.toString()
                                    yText = oy.toString()
                                    zText = oz.toString()
                                    dimension = Dimension.OVERWORLD
                                }
                            },
                            modifier = Modifier.testTag("convert_coords_button"),
                        ) {
                            Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (dimension == Dimension.OVERWORLD) "To Nether" else "To OW")
                        }

                        Button(
                            onClick = {
                                val x = xText.toDoubleOrNull()
                                val y = yText.toDoubleOrNull()
                                val z = zText.toDoubleOrNull()
                                if (x == null || y == null || z == null) {
                                    viewModel.emitMessage("Enter valid numeric coordinates")
                                    return@Button
                                }
                                viewModel.saveWaypoint(name, x, y, z, dimension)
                                name = ""
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("save_waypoint_button"),
                        ) {
                            Icon(Icons.Rounded.AddLocationAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save")
                        }
                    }
                }
            }
        }

        item {
            SectionLabel("Saved Locations (${waypoints.size})")
        }

        if (waypoints.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.MyLocation,
                    title = stringResource(R.string.empty_waypoints_title),
                    hint = stringResource(R.string.empty_waypoints_hint),
                )
            }
        } else {
            items(waypoints, key = { it.id }) { wp ->
                val dim = runCatching { Dimension.valueOf(wp.dimension) }.getOrDefault(Dimension.OVERWORLD)
                val accent = when (dim) {
                    Dimension.OVERWORLD -> EmeraldPrimary
                    Dimension.NETHER -> RedstoneCrimson
                    Dimension.END -> AmethystViolet
                }
                GlassPanel(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = wp.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                StatusPill(
                                    text = dim.shortLabel,
                                    accentColor = accent,
                                    containerColor = accent.copy(alpha = 0.14f),
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "X: ${wp.x.roundToInt()}   Y: ${wp.y.roundToInt()}   Z: ${wp.z.roundToInt()}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = DiamondCyan,
                            )
                        }
                        IconButton(
                            onClick = { viewModel.copyWaypointCommand(wp) },
                            modifier = Modifier.testTag("copy_waypoint_${wp.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = stringResource(R.string.cd_copy_command),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        IconButton(
                            onClick = { viewModel.deleteWaypoint(wp.id) },
                            modifier = Modifier.testTag("delete_waypoint_${wp.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = stringResource(R.string.cd_delete_item),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}
