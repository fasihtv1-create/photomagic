package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.LayersClear
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.StickerCatalog
import com.example.data.model.AiToolType
import com.example.data.model.AiToolUiState
import com.example.data.model.ExportFormat
import com.example.ui.components.BeforeAfterSlider
import com.example.ui.components.ExportBottomSheet
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.theme.BrandPrimaryGradient
import com.example.ui.theme.MagicPink
import com.example.ui.theme.MagicViolet
import com.example.ui.viewmodel.AiScreenState

private val BgReplacePresets = listOf(
    "Golden sunset beach",
    "Cyberpunk neon Tokyo",
    "Luxury white marble studio",
    "Dreamy cherry blossom park",
    "Parisian balcony morning"
)

private val AiEffectPresets = listOf(
    "Studio anime illustration",
    "Classic oil painting",
    "90s Kodak analog film",
    "Neon synthwave night",
    "Soft pastel watercolor",
    "Editorial B&W fashion"
)

@Composable
fun AiToolsScreen(
    darkTheme: Boolean,
    state: AiScreenState,
    isExporting: Boolean,
    onBack: () -> Unit,
    onPickPhoto: () -> Unit,
    onSelectSample: (String) -> Unit,
    onSelectTool: (AiToolType) -> Unit,
    onPromptChange: (String) -> Unit,
    onRunTool: () -> Unit,
    onApplyAutoAdjust: () -> Unit,
    onOpenResultInEditor: () -> Unit,
    onExportResult: (ExportFormat, Int, Boolean, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var showExport by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "AI Magic Studio",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Powered by Firebase AI Logic & Gemini",
                    style = MaterialTheme.typography.labelMedium,
                    color = MagicPink
                )
            }
            OutlinedButton(
                onClick = onPickPhoto,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .height(44.dp)
                    .testTag("ai_pick_photo_button")
            ) {
                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Photo")
            }
        }

        // Preview / Comparison Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .aspectRatio(4f / 4.2f)
                .clip(RoundedCornerShape(24.dp))
                .background(if (darkTheme) Color(0xFF16102F) else Color(0xFFEDE8FC)),
            contentAlignment = Alignment.Center
        ) {
            val src = state.sourceBitmap
            val res = state.resultBitmap
            when (val ui = state.uiState) {
                is AiToolUiState.Loading -> {
                    val infinite = rememberInfiniteTransition(label = "ai_pulse")
                    val pulse by infinite.animateFloat(
                        initialValue = 0.45f,
                        targetValue = 0.95f,
                        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
                        label = "alpha"
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        CircularProgressIndicator(
                            color = MagicPink,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = ui.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.alpha(pulse)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Real cloud inference may take 15–45 seconds.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                is AiToolUiState.ImageResult -> {
                    if (src != null && res != null) {
                        BeforeAfterSlider(
                            beforeBitmap = src,
                            afterBitmap = res,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (res != null) {
                        Image(
                            bitmap = res.asImageBitmap(),
                            contentDescription = "AI edited photo result",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                else -> {
                    if (src != null) {
                        Image(
                            bitmap = src.asImageBitmap(),
                            contentDescription = "Selected photo for AI editing",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text("Pick a photo or sample below to start")
                    }
                }
            }
        }

        // Quick sample switcher
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(StickerCatalog.studioSamples) { sample ->
                FilterChip(
                    selected = state.sourceUri == sample.uriString,
                    onClick = { onSelectSample(sample.uriString) },
                    label = { Text(sample.title) }
                )
            }
        }

        // Transparent Error Banner (never mock!)
        if (state.uiState is AiToolUiState.Error) {
            Surface(
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("ai_error_banner")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = state.uiState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Auto-Grade JSON result card
        if (state.uiState is AiToolUiState.AutoAdjustResult) {
            val s = state.uiState.suggestion
            GlassCard(
                darkTheme = darkTheme,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Gemini Color Grade Ready",
                        style = MaterialTheme.typography.titleLarge,
                        color = MagicPink
                    )
                    Text(
                        text = s.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Preset: ${s.recommendedFilterId} • Contrast ${(s.contrast * 100).toInt()} • Warmth ${(s.temperature * 100).toInt()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    GradientActionButton(
                        text = "Apply Sliders in Editor",
                        onClick = onApplyAutoAdjust,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Result Actions
        if (state.uiState is AiToolUiState.ImageResult) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenResultInEditor,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Fine-Tune")
                }
                GradientActionButton(
                    text = "Export",
                    onClick = { showExport = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    icon = { Icon(Icons.Rounded.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp)) }
                )
            }
        }

        // AI Tool Selector
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Choose AI Tool",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(AiToolType.entries) { tool ->
                    val selected = state.selectedTool == tool
                    Surface(
                        onClick = { onSelectTool(tool) },
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) MagicViolet.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) MagicPink else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .width(126.dp)
                            .testTag("ai_tool_${tool.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = aiToolIcon(tool),
                                contentDescription = tool.title,
                                tint = if (selected) MagicPink else MagicViolet,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = tool.title,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Selected Tool Description + Optional Prompt
        GlassCard(
            darkTheme = darkTheme,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = state.selectedTool.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = state.selectedTool.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (state.selectedTool.needsPrompt) {
                    val quickSuggestions = when (state.selectedTool) {
                        AiToolType.REPLACE_BG -> BgReplacePresets
                        AiToolType.AI_EFFECTS -> AiEffectPresets
                        else -> emptyList()
                    }
                    if (quickSuggestions.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(quickSuggestions) { preset ->
                                Surface(
                                    onClick = { onPromptChange(preset) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MagicViolet.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = preset,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = state.promptText,
                        onValueChange = onPromptChange,
                        placeholder = { Text(state.selectedTool.promptHint) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_prompt_input"),
                        shape = RoundedCornerShape(14.dp),
                        maxLines = 3
                    )
                }

                GradientActionButton(
                    text = if (state.uiState is AiToolUiState.Loading) "Processing…" else "Run ${state.selectedTool.title}",
                    enabled = state.uiState !is AiToolUiState.Loading && state.sourceBitmap != null,
                    brush = BrandPrimaryGradient,
                    onClick = onRunTool,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_run_button"),
                    icon = {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                )
            }
        }
    }

    if (showExport) {
        ExportBottomSheet(
            darkTheme = darkTheme,
            isExporting = isExporting,
            onDismiss = { showExport = false },
            onExport = onExportResult
        )
    }
}

private fun aiToolIcon(tool: AiToolType): ImageVector = when (tool) {
    AiToolType.REMOVE_BG -> Icons.Rounded.LayersClear
    AiToolType.REPLACE_BG -> Icons.Rounded.Wallpaper
    AiToolType.OBJECT_REMOVE -> Icons.Rounded.AutoFixHigh
    AiToolType.AI_ENHANCE -> Icons.Rounded.AutoAwesome
    AiToolType.PORTRAIT_PRO -> Icons.Rounded.FaceRetouchingNatural
    AiToolType.AI_EFFECTS -> Icons.Rounded.Palette
    AiToolType.SMART_AUTO -> Icons.Rounded.AutoAwesome
}
