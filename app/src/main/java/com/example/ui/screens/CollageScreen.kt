package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.catalog.StickerCatalog
import com.example.data.model.CollageLayout
import com.example.data.model.ExportFormat
import com.example.ui.components.ExportBottomSheet
import com.example.ui.components.GradientActionButton
import com.example.ui.theme.MagicPink
import com.example.ui.theme.MagicViolet
import com.example.ui.viewmodel.CollageUiState
import kotlin.math.roundToInt

private val CollageBackgroundSwatches = listOf(
    0xFF1A1436L to 0xFF3B0764L,
    0xFF0A0716L to 0xFF0A0716L,
    0xFFFFFFFFL to 0xFFFFFFFFL,
    0xFFFCE7F3L to 0xFFEDE9FEL,
    0xFF8B5CF6L to 0xFFEC4899L,
    0xFF0F172AL to 0xFF1E3A8AL,
    0xFFFDBA74L to 0xFFF472B6L,
    0xFF14532DL to 0xFF064E3BL
)

@Composable
fun CollageScreen(
    darkTheme: Boolean,
    state: CollageUiState,
    isExporting: Boolean,
    onBack: () -> Unit,
    onPickPhotos: () -> Unit,
    onAddSamplePhotos: () -> Unit,
    onRemoveTile: (String) -> Unit,
    onSelectTile: (String?) -> Unit,
    onZoomTile: (String, Float) -> Unit,
    onPanTile: (String, Float, Float) -> Unit,
    onSelectLayout: (CollageLayout) -> Unit,
    onBorderChange: (Float) -> Unit,
    onCornerChange: (Float) -> Unit,
    onSelectBackground: (Long, Long) -> Unit,
    onAddText: (String) -> Unit,
    onAddSticker: (String) -> Unit,
    onClearOverlays: () -> Unit,
    onExport: (ExportFormat, Int, Boolean, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var showExport by remember { mutableStateOf(false) }
    var showTextDialog by remember { mutableStateOf(false) }
    val selectedTile = state.tiles.firstOrNull { it.id == state.selectedTileId }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Collage Maker",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${state.tiles.size}/12 photos • high-res square",
                    style = MaterialTheme.typography.labelMedium,
                    color = MagicPink
                )
            }
            GradientActionButton(
                text = "Export",
                onClick = { showExport = true },
                modifier = Modifier
                    .height(42.dp)
                    .testTag("collage_export_button"),
                icon = { Icon(Icons.Rounded.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp)) }
            )
        }

        // Live Collage Preview Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(if (darkTheme) Color(0xFF1A1436) else Color(0xFFEDE8FC)),
            contentAlignment = Alignment.Center
        ) {
            val bmp = state.previewBitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "Collage preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                CircularProgressIndicator(color = MagicPink)
            }
            if (state.isRendering) {
                CircularProgressIndicator(
                    color = MagicPink,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(20.dp),
                    strokeWidth = 2.dp
                )
            }
        }

        // Photo Strip (2–12 photos)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Photos (${state.tiles.size}/12)", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = onAddSamplePhotos, modifier = Modifier.testTag("collage_add_sample")) {
                        Text("+ Sample")
                    }
                    OutlinedButton(
                        onClick = onPickPhotos,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("collage_add_photos_button")
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add")
                    }
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.tiles, key = { it.id }) { tile ->
                    val isSelected = state.selectedTileId == tile.id
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) MagicPink else MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectTile(tile.id) }
                    ) {
                        state.tileBitmaps[tile.sourceUri]?.let { bmp ->
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Collage tile",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } ?: AsyncImage(
                            model = tile.sourceUri,
                            contentDescription = "Collage tile",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (state.tiles.size > 2) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(3.dp)
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xCC0A0716))
                                    .clickable { onRemoveTile(tile.id) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Remove photo", tint = Color.White, modifier = Modifier.size(12.dp))
                            }
                        }
                    }
                }
            }

            // Tile Pan/Zoom Adjustment
            if (selectedTile != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            "Adjust Selected Tile (Zoom ${"%.1f".format(selectedTile.zoom)}×)",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Slider(
                            value = selectedTile.zoom,
                            onValueChange = { onZoomTile(selectedTile.id, it) },
                            valueRange = 1f..3f,
                            colors = SliderDefaults.colors(thumbColor = MagicPink, activeTrackColor = MagicViolet)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            OutlinedButton(onClick = { onPanTile(selectedTile.id, -0.25f, 0f) }) { Text("←") }
                            OutlinedButton(onClick = { onPanTile(selectedTile.id, 0.25f, 0f) }) { Text("→") }
                            OutlinedButton(onClick = { onPanTile(selectedTile.id, 0f, -0.25f) }) { Text("↑") }
                            OutlinedButton(onClick = { onPanTile(selectedTile.id, 0f, 0.25f) }) { Text("↓") }
                        }
                    }
                }
            }
        }

        // Layouts
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                "Layout",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CollageLayout.entries) { layout ->
                    FilterChip(
                        selected = state.layout == layout,
                        onClick = { onSelectLayout(layout) },
                        label = { Text(layout.label) },
                        modifier = Modifier.testTag("collage_layout_${layout.id}")
                    )
                }
            }
        }

        // Borders & Corners
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Border Spacing", style = MaterialTheme.typography.labelLarge)
                Text("${state.borderWidth.roundToInt()} px", style = MaterialTheme.typography.labelMedium, color = MagicPink)
            }
            Slider(
                value = state.borderWidth,
                onValueChange = onBorderChange,
                valueRange = 0f..48f,
                colors = SliderDefaults.colors(thumbColor = MagicPink, activeTrackColor = MagicViolet)
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Corner Roundness", style = MaterialTheme.typography.labelLarge)
                Text("${state.cornerRadius.roundToInt()} px", style = MaterialTheme.typography.labelMedium, color = MagicPink)
            }
            Slider(
                value = state.cornerRadius,
                onValueChange = onCornerChange,
                valueRange = 0f..64f,
                colors = SliderDefaults.colors(thumbColor = MagicPink, activeTrackColor = MagicViolet)
            )
        }

        // Background Colors & Gradients
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Background",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(CollageBackgroundSwatches) { (start, end) ->
                    val selected = state.bgStartColor == start && state.bgEndColor == end
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(start), Color(end))))
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) MagicPink else Color.Gray.copy(alpha = 0.5f),
                                shape = CircleShape
                            )
                            .clickable { onSelectBackground(start, end) }
                    )
                }
            }
        }

        // Quick Stickers & Text Overlays
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Text & Stickers", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = { showTextDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Icon(Icons.Rounded.TextFields, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Text")
                    }
                    if (state.textOverlays.isNotEmpty() || state.stickerOverlays.isNotEmpty()) {
                        IconButton(onClick = onClearOverlays) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Clear overlays")
                        }
                    }
                }
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(StickerCatalog.allStickers.take(24)) { glyph ->
                    Surface(
                        onClick = { onAddSticker(glyph) },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = glyph,
                            fontSize = 22.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }

    if (showExport) {
        ExportBottomSheet(
            darkTheme = darkTheme,
            isExporting = isExporting,
            onDismiss = { showExport = false },
            onExport = onExport
        )
    }

    if (showTextDialog) {
        var text by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showTextDialog = false },
            title = { Text("Add Collage Title") },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text("e.g. Summer Memories") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onAddText(text)
                        showTextDialog = false
                    },
                    enabled = text.isNotBlank()
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTextDialog = false }) { Text("Cancel") }
            }
        )
    }
}
