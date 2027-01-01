package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.RotateLeft
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.FilterVintage
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.FilterCatalog
import com.example.data.catalog.StickerCatalog
import com.example.data.model.AdjustParam
import com.example.data.model.AspectCropOption
import com.example.data.model.EditorColorPalette
import com.example.data.model.EditorTab
import com.example.data.model.ExportFormat
import com.example.data.model.FilterPreset
import com.example.data.model.StickerOverlay
import com.example.data.model.TextOverlay
import com.example.engine.ImageProcessor
import com.example.ui.components.ExportBottomSheet
import com.example.ui.components.GradientActionButton
import com.example.ui.theme.BrandPrimaryGradient
import com.example.ui.theme.EditorFontChoice
import com.example.ui.theme.MagicPink
import com.example.ui.theme.MagicViolet
import com.example.ui.viewmodel.EditorUiState
import kotlin.math.roundToInt

@Composable
fun EditorScreen(
    darkTheme: Boolean,
    state: EditorUiState,
    isExporting: Boolean,
    onBack: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onReset: () -> Unit,
    onSaveProject: () -> Unit,
    onExport: (ExportFormat, Int, Boolean, String?) -> Unit,
    onSelectTab: (EditorTab) -> Unit,
    onSelectAdjustParam: (AdjustParam) -> Unit,
    onSliderDragStart: () -> Unit,
    onSliderDragEnd: () -> Unit,
    onUpdateAdjustParam: (AdjustParam, Float) -> Unit,
    onQuickAiAutoGrade: () -> Unit,
    onSelectFilterCategory: (String) -> Unit,
    onApplyFilter: (String) -> Unit,
    onUpdateFilterIntensity: (Float) -> Unit,
    onSetCropAspect: (AspectCropOption) -> Unit,
    onRotate90: (Boolean) -> Unit,
    onSetStraighten: (Float) -> Unit,
    onFlipH: () -> Unit,
    onFlipV: () -> Unit,
    onSetComparing: (Boolean) -> Unit,
    onAddText: (String) -> Unit,
    onSelectText: (String?) -> Unit,
    onUpdateSelectedText: ((TextOverlay) -> TextOverlay) -> Unit,
    onMoveText: (String, Float, Float) -> Unit,
    onDeleteText: (String) -> Unit,
    onAddSticker: (String) -> Unit,
    onSelectSticker: (String?) -> Unit,
    onMoveSticker: (String, Float, Float) -> Unit,
    onScaleSticker: (Float) -> Unit,
    onRotateSticker: (Float) -> Unit,
    onDeleteSticker: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var showExportSheet by remember { mutableStateOf(false) }
    var showAddTextDialog by remember { mutableStateOf(false) }
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(if (darkTheme) Color(0xFF0A0716) else Color(0xFFF5F1FF))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Editor Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("editor_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                IconButton(
                    onClick = onUndo,
                    enabled = state.canUndo,
                    modifier = Modifier.testTag("editor_undo_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo")
                }
                IconButton(
                    onClick = onRedo,
                    enabled = state.canRedo,
                    modifier = Modifier.testTag("editor_redo_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Redo, contentDescription = "Redo")
                }
                IconButton(
                    onClick = onReset,
                    enabled = state.adjustments.isModified || state.textOverlays.isNotEmpty() || state.stickerOverlays.isNotEmpty(),
                    modifier = Modifier.testTag("editor_reset_button")
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset edits")
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onSaveProject, modifier = Modifier.testTag("editor_save_button")) {
                    Icon(Icons.Rounded.Save, contentDescription = "Save project")
                }
                GradientActionButton(
                    text = "Export",
                    onClick = { showExportSheet = true },
                    modifier = Modifier
                        .height(40.dp)
                        .padding(end = 8.dp)
                        .testTag("editor_export_button"),
                    icon = { Icon(Icons.Rounded.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp)) }
                )
            }
        }

        // Live Canvas Workspace
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(if (darkTheme) Color(0xFF140F28) else Color(0xFFEAE2FA))
                .onSizeChanged { canvasSize = it }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = {
                            onSelectText(null)
                            onSelectSticker(null)
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            val activeBitmap = if (state.isComparingOriginal) state.originalBitmap else state.previewBitmap
            if (state.isLoadingImage) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = MagicPink)
                    Spacer(Modifier.height(10.dp))
                    Text("Loading photo…", style = MaterialTheme.typography.bodyMedium)
                }
            } else if (activeBitmap != null) {
                Image(
                    bitmap = activeBitmap.asImageBitmap(),
                    contentDescription = "Edited photo preview",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )

                // Interactive Sticker Overlays
                if (!state.isComparingOriginal) {
                    state.stickerOverlays.forEach { sticker ->
                        val selected = state.selectedStickerId == sticker.id
                        DraggableStickerItem(
                            sticker = sticker,
                            selected = selected,
                            canvasSize = canvasSize,
                            onSelect = { onSelectSticker(sticker.id) },
                            onMove = { dx, dy ->
                                onMoveSticker(
                                    sticker.id,
                                    dx / canvasSize.width.coerceAtLeast(1),
                                    dy / canvasSize.height.coerceAtLeast(1)
                                )
                            },
                            onDelete = { onDeleteSticker(sticker.id) }
                        )
                    }

                    // Interactive Text Overlays
                    state.textOverlays.forEach { overlay ->
                        val selected = state.selectedTextId == overlay.id
                        DraggableTextItem(
                            overlay = overlay,
                            selected = selected,
                            canvasSize = canvasSize,
                            onSelect = { onSelectText(overlay.id) },
                            onMove = { dx, dy ->
                                onMoveText(
                                    overlay.id,
                                    dx / canvasSize.width.coerceAtLeast(1),
                                    dy / canvasSize.height.coerceAtLeast(1)
                                )
                            },
                            onDelete = { onDeleteText(overlay.id) }
                        )
                    }
                }

                // Compare Before/After pill button (hold or tap toggle)
                Surface(
                    onClick = { onSetComparing(!state.isComparingOriginal) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (state.isComparingOriginal) MagicPink else Color(0xAA0A0716),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .testTag("editor_compare_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Compare,
                            contentDescription = "Before and after compare",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (state.isComparingOriginal) "BEFORE" else "Compare",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                    }
                }

                if (state.isRendering) {
                    Surface(
                        color = Color(0xAA0A0716),
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        CircularProgressIndicator(
                            color = MagicPink,
                            strokeWidth = 2.dp,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(16.dp)
                        )
                    }
                }
            }
        }

        // Dynamic Bottom Tool Dock
        Surface(
            color = if (darkTheme) Color(0xFF15102B) else Color.White,
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                when (state.activeTab) {
                    EditorTab.ADJUST -> AdjustToolPanel(
                        state = state,
                        onSelectParam = onSelectAdjustParam,
                        onDragStart = onSliderDragStart,
                        onDragEnd = onSliderDragEnd,
                        onValueChange = onUpdateAdjustParam,
                        onQuickAiAutoGrade = onQuickAiAutoGrade
                    )
                    EditorTab.FILTERS -> FiltersToolPanel(
                        state = state,
                        onSelectCategory = onSelectFilterCategory,
                        onApplyFilter = onApplyFilter,
                        onIntensityChange = onUpdateFilterIntensity,
                        onDragStart = onSliderDragStart,
                        onDragEnd = onSliderDragEnd
                    )
                    EditorTab.CROP -> CropToolPanel(
                        state = state,
                        onSelectAspect = onSetCropAspect,
                        onRotate90 = onRotate90,
                        onStraightenChange = onSetStraighten,
                        onFlipH = onFlipH,
                        onFlipV = onFlipV,
                        onDragStart = onSliderDragStart,
                        onDragEnd = onSliderDragEnd
                    )
                    EditorTab.TEXT -> TextToolPanel(
                        selectedOverlay = state.textOverlays.firstOrNull { it.id == state.selectedTextId },
                        onOpenAddDialog = { showAddTextDialog = true },
                        onUpdateSelected = onUpdateSelectedText
                    )
                    EditorTab.STICKERS -> StickersToolPanel(
                        hasSelectedSticker = state.selectedStickerId != null,
                        onAddSticker = onAddSticker,
                        onScale = onScaleSticker,
                        onRotate = onRotateSticker
                    )
                    EditorTab.AI -> Unit
                }

                // Bottom Tab Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val tabs = listOf(
                        EditorTab.ADJUST to Icons.Rounded.Tune,
                        EditorTab.FILTERS to Icons.Rounded.FilterVintage,
                        EditorTab.CROP to Icons.Rounded.Crop,
                        EditorTab.TEXT to Icons.Rounded.TextFields,
                        EditorTab.STICKERS to Icons.Rounded.EmojiEmotions,
                        EditorTab.AI to Icons.Rounded.AutoAwesome
                    )
                    tabs.forEach { (tab, icon) ->
                        val active = state.activeTab == tab
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectTab(tab) }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("editor_tab_${tab.name.lowercase()}"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.label,
                                tint = when {
                                    tab == EditorTab.AI -> MagicPink
                                    active -> MagicViolet
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = when {
                                    tab == EditorTab.AI -> MagicPink
                                    active -> MagicViolet
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showExportSheet) {
        ExportBottomSheet(
            darkTheme = darkTheme,
            isExporting = isExporting,
            onDismiss = { showExportSheet = false },
            onExport = onExport
        )
    }

    if (showAddTextDialog) {
        var newText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddTextDialog = false },
            title = { Text("Add Text Overlay") },
            text = {
                OutlinedTextField(
                    value = newText,
                    onValueChange = { newText = it },
                    placeholder = { Text("Write something magical…") },
                    singleLine = false,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_add_text_input")
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onAddText(newText)
                        showAddTextDialog = false
                    },
                    enabled = newText.isNotBlank(),
                    modifier = Modifier.testTag("editor_add_text_confirm")
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTextDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AdjustToolPanel(
    state: EditorUiState,
    onSelectParam: (AdjustParam) -> Unit,
    onDragStart: () -> Unit,
    onDragEnd: () -> Unit,
    onValueChange: (AdjustParam, Float) -> Unit,
    onQuickAiAutoGrade: () -> Unit
) {
    val param = state.selectedAdjustParam
    val value = state.adjustments.valueFor(param)
    val displayPct = ((value - param.defaultValue) * 100f).roundToInt()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${param.label}  ${if (displayPct > 0) "+$displayPct" else "$displayPct"}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                onClick = onQuickAiAutoGrade,
                shape = RoundedCornerShape(12.dp),
                color = MagicViolet.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, MagicPink.copy(alpha = 0.55f)),
                modifier = Modifier.testTag("editor_ai_auto_grade_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, tint = MagicPink, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("AI Auto", style = MaterialTheme.typography.labelMedium, color = MagicPink)
                }
            }
        }

        Slider(
            value = value,
            onValueChange = {
                onDragStart()
                onValueChange(param, it)
            },
            onValueChangeFinished = onDragEnd,
            valueRange = param.min..param.max,
            colors = SliderDefaults.colors(
                thumbColor = MagicPink,
                activeTrackColor = MagicViolet
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .testTag("editor_adjust_slider")
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AdjustParam.entries) { item ->
                val selected = item == param
                val modified = kotlin.math.abs(state.adjustments.valueFor(item) - item.defaultValue) > 0.01f
                FilterChip(
                    selected = selected,
                    onClick = { onSelectParam(item) },
                    label = {
                        Text(
                            text = if (modified) "${item.label} •" else item.label,
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    modifier = Modifier.testTag("adjust_chip_${item.name.lowercase()}")
                )
            }
        }
    }
}

@Composable
private fun FiltersToolPanel(
    state: EditorUiState,
    onSelectCategory: (String) -> Unit,
    onApplyFilter: (String) -> Unit,
    onIntensityChange: (Float) -> Unit,
    onDragStart: () -> Unit,
    onDragEnd: () -> Unit
) {
    val filteredPresets = remember(state.selectedFilterCategory) {
        if (state.selectedFilterCategory == "All") FilterCatalog.presets
        else FilterCatalog.presets.filter { it.category == state.selectedFilterCategory || it.id == "original" }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 4.dp)
    ) {
        if (state.adjustments.filterId != "original") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Intensity", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.width(12.dp))
                Slider(
                    value = state.adjustments.filterIntensity,
                    onValueChange = {
                        onDragStart()
                        onIntensityChange(it)
                    },
                    onValueChangeFinished = onDragEnd,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(thumbColor = MagicPink, activeTrackColor = MagicViolet),
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Text("${(state.adjustments.filterIntensity * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(FilterCatalog.categories) { cat ->
                FilterChip(
                    selected = state.selectedFilterCategory == cat,
                    onClick = { onSelectCategory(cat) },
                    label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredPresets, key = { it.id }) { preset ->
                FilterThumbCard(
                    preset = preset,
                    thumbBase = state.filterThumbBase,
                    selected = state.adjustments.filterId == preset.id,
                    onClick = { onApplyFilter(preset.id) }
                )
            }
        }
    }
}

@Composable
private fun FilterThumbCard(
    preset: FilterPreset,
    thumbBase: Bitmap?,
    selected: Boolean,
    onClick: () -> Unit
) {
    val thumbBitmap = remember(thumbBase, preset.id) {
        thumbBase?.let { ImageProcessor.applyFilterThumbnail(it, preset) }
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(68.dp)
            .clickable(onClick = onClick)
            .testTag("filter_item_${preset.id}")
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(
                    width = if (selected) 2.5.dp else 1.dp,
                    color = if (selected) MagicPink else Color(preset.accentHex).copy(alpha = 0.45f),
                    shape = RoundedCornerShape(14.dp)
                )
                .background(Color(preset.accentHex).copy(alpha = 0.25f))
        ) {
            if (thumbBitmap != null) {
                Image(
                    bitmap = thumbBitmap.asImageBitmap(),
                    contentDescription = "${preset.name} filter preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = preset.name,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            ),
            color = if (selected) MagicPink else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CropToolPanel(
    state: EditorUiState,
    onSelectAspect: (AspectCropOption) -> Unit,
    onRotate90: (Boolean) -> Unit,
    onStraightenChange: (Float) -> Unit,
    onFlipH: () -> Unit,
    onFlipV: () -> Unit,
    onDragStart: () -> Unit,
    onDragEnd: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Straighten ${state.adjustments.straightenDegrees.roundToInt()}°",
                style = MaterialTheme.typography.labelLarge
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = { onRotate90(false) }, modifier = Modifier.testTag("crop_rotate_left")) {
                    Icon(Icons.AutoMirrored.Rounded.RotateLeft, contentDescription = "Rotate left 90°")
                }
                IconButton(onClick = { onRotate90(true) }, modifier = Modifier.testTag("crop_rotate_right")) {
                    Icon(Icons.AutoMirrored.Rounded.RotateRight, contentDescription = "Rotate right 90°")
                }
                IconButton(onClick = onFlipH, modifier = Modifier.testTag("crop_flip_h")) {
                    Icon(Icons.Rounded.Flip, contentDescription = "Flip horizontally")
                }
                IconButton(onClick = onFlipV, modifier = Modifier.testTag("crop_flip_v")) {
                    Icon(
                        Icons.Rounded.Flip,
                        contentDescription = "Flip vertically",
                        modifier = Modifier.rotate(90f)
                    )
                }
            }
        }
        Slider(
            value = state.adjustments.straightenDegrees,
            onValueChange = {
                onDragStart()
                onStraightenChange(it)
            },
            onValueChangeFinished = onDragEnd,
            valueRange = -30f..30f,
            colors = SliderDefaults.colors(thumbColor = MagicPink, activeTrackColor = MagicViolet),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AspectCropOption.entries) { ratio ->
                FilterChip(
                    selected = state.adjustments.cropAspect == ratio,
                    onClick = { onSelectAspect(ratio) },
                    label = { Text(ratio.label) },
                    modifier = Modifier.testTag("crop_ratio_${ratio.name.lowercase()}")
                )
            }
        }
    }
}

@Composable
private fun TextToolPanel(
    selectedOverlay: TextOverlay?,
    onOpenAddDialog: () -> Unit,
    onUpdateSelected: ((TextOverlay) -> TextOverlay) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onOpenAddDialog,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("text_add_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Add Text")
            }
            if (selectedOverlay != null) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Shadow", style = MaterialTheme.typography.labelSmall)
                    Switch(
                        checked = selectedOverlay.hasShadow,
                        onCheckedChange = { checked -> onUpdateSelected { it.copy(hasShadow = checked) } }
                    )
                    Text("Outline", style = MaterialTheme.typography.labelSmall)
                    Switch(
                        checked = selectedOverlay.hasOutline,
                        onCheckedChange = { checked -> onUpdateSelected { it.copy(hasOutline = checked) } }
                    )
                }
            }
        }

        if (selectedOverlay != null) {
            // Font picker (8 bundled Google Fonts)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(EditorFontChoice.entries) { font ->
                    val chosen = selectedOverlay.fontId == font.id
                    Surface(
                        onClick = { onUpdateSelected { it.copy(fontId = font.id) } },
                        shape = RoundedCornerShape(12.dp),
                        color = if (chosen) MagicViolet else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = font.label,
                            fontFamily = font.fontFamily,
                            color = if (chosen) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Color swatches + size slider
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(EditorColorPalette) { color ->
                    val argb = (color.value shr 32).toLong()
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (selectedOverlay.colorArgb == argb) 3.dp else 1.dp,
                                color = if (selectedOverlay.colorArgb == argb) MagicPink else Color.Gray,
                                shape = CircleShape
                            )
                            .clickable { onUpdateSelected { it.copy(colorArgb = argb) } }
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Size", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.width(8.dp))
                Slider(
                    value = selectedOverlay.sizeSp,
                    onValueChange = { sz -> onUpdateSelected { it.copy(sizeSp = sz) } },
                    valueRange = 16f..56f,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            Text(
                text = "Tap Add Text, then drag it directly on the photo to position.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StickersToolPanel(
    hasSelectedSticker: Boolean,
    onAddSticker: (String) -> Unit,
    onScale: (Float) -> Unit,
    onRotate: (Float) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(StickerCatalog.categories.first().id) }
    val items = remember(selectedCategory) {
        StickerCatalog.categories.firstOrNull { it.id == selectedCategory }?.items ?: emptyList()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        if (hasSelectedSticker) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Selected:", style = MaterialTheme.typography.labelMedium)
                OutlinedButton(onClick = { onScale(-0.15f) }, modifier = Modifier.height(40.dp)) { Text("−") }
                OutlinedButton(onClick = { onScale(0.15f) }, modifier = Modifier.height(40.dp)) { Text("+") }
                OutlinedButton(onClick = { onRotate(15f) }, modifier = Modifier.height(40.dp)) { Text("↻ 15°") }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(StickerCatalog.categories, key = { it.id }) { cat ->
                FilterChip(
                    selected = selectedCategory == cat.id,
                    onClick = { selectedCategory = cat.id },
                    label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 52.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(116.dp)
        ) {
            items(items) { glyph ->
                val isBadge = glyph.all { it.isLetterOrDigit() } && glyph.length >= 2
                Box(
                    modifier = Modifier
                        .padding(3.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onAddSticker(glyph) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isBadge) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(BrandPrimaryGradient)
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = glyph,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    } else {
                        Text(text = glyph, fontSize = 26.sp, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

@Composable
private fun DraggableTextItem(
    overlay: TextOverlay,
    selected: Boolean,
    canvasSize: IntSize,
    onSelect: () -> Unit,
    onMove: (Float, Float) -> Unit,
    onDelete: () -> Unit
) {
    val fontChoice = EditorFontChoice.fromId(overlay.fontId)
    val xPx = (overlay.xFraction * canvasSize.width).roundToInt()
    val yPx = (overlay.yFraction * canvasSize.height).roundToInt()

    Box(
        modifier = Modifier
            .offset { IntOffset(xPx - canvasSize.width / 2, yPx - canvasSize.height / 2) }
            .rotate(overlay.rotationDeg)
            .pointerInput(overlay.id) {
                detectTapGestures(onTap = { onSelect() })
            }
            .pointerInput(overlay.id) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onSelect()
                    onMove(dragAmount.x, dragAmount.y)
                }
            }
            .then(
                if (selected) Modifier.border(1.5.dp, MagicPink, RoundedCornerShape(8.dp)) else Modifier
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        if (overlay.hasOutline) {
            Text(
                text = overlay.text,
                fontFamily = fontChoice.fontFamily,
                fontSize = overlay.sizeSp.sp,
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = Color(overlay.outlineColorArgb),
                    drawStyle = Stroke(width = 6f, join = StrokeJoin.Round)
                )
            )
        }
        Text(
            text = overlay.text,
            fontFamily = fontChoice.fontFamily,
            fontSize = overlay.sizeSp.sp,
            style = MaterialTheme.typography.headlineMedium.copy(
                color = Color(overlay.colorArgb),
                shadow = if (overlay.hasShadow) Shadow(
                    color = Color(0xAA0A0716),
                    offset = Offset(0f, 3f),
                    blurRadius = 8f
                ) else null
            )
        )
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 12.dp, y = (-12).dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(MagicPink)
                    .clickable(onClick = onDelete),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Delete text", tint = Color.White, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
private fun DraggableStickerItem(
    sticker: StickerOverlay,
    selected: Boolean,
    canvasSize: IntSize,
    onSelect: () -> Unit,
    onMove: (Float, Float) -> Unit,
    onDelete: () -> Unit
) {
    val xPx = (sticker.xFraction * canvasSize.width).roundToInt()
    val yPx = (sticker.yFraction * canvasSize.height).roundToInt()
    val isBadge = sticker.glyph.all { it.isLetterOrDigit() } && sticker.glyph.length >= 2

    Box(
        modifier = Modifier
            .offset { IntOffset(xPx - canvasSize.width / 2, yPx - canvasSize.height / 2) }
            .rotate(sticker.rotationDeg)
            .pointerInput(sticker.id) {
                detectTapGestures(onTap = { onSelect() })
            }
            .pointerInput(sticker.id) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onSelect()
                    onMove(dragAmount.x, dragAmount.y)
                }
            }
            .then(
                if (selected) Modifier.border(1.5.dp, MagicViolet, RoundedCornerShape(10.dp)) else Modifier
            )
            .padding(6.dp)
    ) {
        if (isBadge) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(BrandPrimaryGradient)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = sticker.glyph,
                    fontSize = (18f * sticker.scale).sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        } else {
            Text(
                text = sticker.glyph,
                fontSize = (42f * sticker.scale).sp
            )
        }
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 10.dp, y = (-10).dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(MagicPink)
                    .clickable(onClick = onDelete),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Delete sticker", tint = Color.White, modifier = Modifier.size(14.dp))
            }
        }
    }
}
