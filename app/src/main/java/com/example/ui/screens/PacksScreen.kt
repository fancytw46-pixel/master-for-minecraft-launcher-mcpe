package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ImportedPackEntity
import com.example.data.local.ToolboxPreferences
import com.example.data.model.PackType
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassPanel
import com.example.ui.components.SectionLabel
import com.example.ui.components.StatusPill
import com.example.ui.state.MainUiState
import com.example.ui.state.MainViewModel
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EnchantAmber
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun PacksScreen(
    state: MainUiState,
    prefs: ToolboxPreferences,
    packs: List<ImportedPackEntity>,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier,
) {
    val openPackLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.importPack(uri)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Packs & Addons",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Inspect manifests & send directly to Minecraft",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Banner import card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_pack_textures),
                        contentDescription = "Texture and addon packs",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(14.dp)),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Import Archive",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Supports .mcpack, .mcaddon, .mcworld, .mctemplate, and .zip",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { openPackLauncher.launch(arrayOf("*/*")) },
                            enabled = !state.isImportingPack,
                            modifier = Modifier.testTag("import_pack_button"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            if (state.isImportingPack) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            } else {
                                Icon(
                                    Icons.Rounded.UploadFile,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (state.isImportingPack) "Inspecting..." else "Pick File")
                        }
                    }
                }
            }
        }

        // Storage path guide tailored to old vs new MCPE
        item {
            GlassPanel(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FolderOpen,
                        contentDescription = null,
                        tint = DiamondCyan,
                        modifier = Modifier.size(20.dp),
                    )
                    Column {
                        Text(
                            text = "${prefs.selectedProfile.label} Storage (${prefs.selectedProfile.rangeLabel})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = prefs.selectedProfile.storageHint,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = DiamondCyan,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Tap the launch icon on any imported pack to hand it to Minecraft via Android FileProvider.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        item {
            SectionLabel("Local Pack Catalog (${packs.size})")
        }

        if (packs.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Extension,
                    title = stringResource(R.string.empty_packs_title),
                    hint = stringResource(R.string.empty_packs_hint),
                )
            }
        } else {
            items(packs, key = { it.id }) { pack ->
                PackItemCard(
                    pack = pack,
                    onOpen = { viewModel.openPackInMinecraft(pack) },
                    onDelete = { viewModel.deletePack(pack) },
                )
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}

@Composable
private fun PackItemCard(
    pack: ImportedPackEntity,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
) {
    val type = runCatching { PackType.valueOf(pack.packType) }.getOrDefault(PackType.UNKNOWN)
    val accent = when (type) {
        PackType.RESOURCE -> EmeraldPrimary
        PackType.BEHAVIOR, PackType.ADDON -> DiamondCyan
        PackType.WORLD, PackType.TEMPLATE -> EnchantAmber
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val sizeKb = (pack.fileSizeBytes / 1024L).coerceAtLeast(1L)

    GlassPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    StatusPill(
                        text = type.label,
                        accentColor = accent,
                        containerColor = accent.copy(alpha = 0.14f),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = pack.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = pack.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = onOpen,
                    modifier = Modifier.testTag("launch_pack_${pack.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = stringResource(R.string.cd_launch_pack),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_pack_${pack.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = stringResource(R.string.cd_delete_item),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "v${pack.packVersion} · Min ${pack.minEngineVersion} · ${sizeKb} KB",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
