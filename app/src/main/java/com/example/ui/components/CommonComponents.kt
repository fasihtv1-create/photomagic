package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppScreen
import com.example.data.model.ExportFormat
import com.example.ui.theme.BrandPrimaryGradient
import com.example.ui.theme.GlassDarkFill
import com.example.ui.theme.GlassDarkStroke
import com.example.ui.theme.GlassLightFill
import com.example.ui.theme.GlassLightStroke
import com.example.ui.theme.MagicPink
import com.example.ui.theme.MagicViolet
import com.example.ui.theme.ObsidianDeep
import kotlin.math.roundToInt

@Composable
fun GlassCard(
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val fill = if (darkTheme) GlassDarkFill else GlassLightFill
    val stroke = if (darkTheme) GlassDarkStroke else GlassLightStroke
    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Surface(
        modifier = modifier
            .clip(shape)
            .then(clickMod),
        shape = shape,
        color = fill,
        border = BorderStroke(1.dp, stroke),
        tonalElevation = if (darkTheme) 2.dp else 4.dp
    ) {
        Column(content = content)
    }
}

@Composable
fun PhotoMagicLogo(
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.ic_photomagic_fg)
    } else null
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(ObsidianDeep)
            .border(1.dp, BrandPrimaryGradient, RoundedCornerShape(size * 0.28f)),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = R.drawable.ic_photomagic_fg,
            contentDescription = "PhotoMagic logo",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun GradientActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    brush: Brush = BrandPrimaryGradient,
    enabled: Boolean = true,
    icon: (@Composable () -> Unit)? = null
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(shape)
            .background(if (enabled) brush else Brush.linearGradient(listOf(Color.Gray, Color.DarkGray)))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                icon()
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }
    }
}

@Composable
fun SplashOverlay(visible: Boolean) {
    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(420))
    ) {
        val infinite = rememberInfiniteTransition(label = "splash")
        val pulse by infinite.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.04f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0A0716), Color(0xFF170D33), Color(0xFF280D36))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PhotoMagicLogo(
                    size = 96.dp,
                    modifier = Modifier.scale(pulse)
                )
                Spacer(Modifier.height(20.dp))
                Text(
                    text = "PhotoMagic",
                    style = MaterialTheme.typography.displayLarge.copy(brush = BrandPrimaryGradient)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Professional AI Photo Studio",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFB7AED6)
                )
            }
        }
    }
}

@Composable
fun StudioBottomBar(
    currentScreen: AppScreen,
    darkTheme: Boolean,
    onNavigate: (AppScreen) -> Unit
) {
    val containerColor = if (darkTheme) Color(0xE6140E2A) else Color(0xF0FFFFFF)
    NavigationBar(
        containerColor = containerColor,
        tonalElevation = 8.dp
    ) {
        val items = listOf(
            Triple(AppScreen.Home, "Studio", Icons.Rounded.Dashboard),
            Triple(AppScreen.Collage, "Collage", Icons.Rounded.GridView),
            Triple(AppScreen.AiTools, "AI Magic", Icons.Rounded.AutoAwesome),
            Triple(AppScreen.Gallery, "Gallery", Icons.Rounded.Collections)
        )
        items.forEach { (screen, label, icon) ->
            val selected = currentScreen == screen
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(screen) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = if (darkTheme) Color(0xFFF5D0FE) else MagicViolet,
                    indicatorColor = MagicViolet,
                    unselectedIconColor = if (darkTheme) Color(0xFF9C91C4) else Color(0xFF6B5D93),
                    unselectedTextColor = if (darkTheme) Color(0xFF9C91C4) else Color(0xFF6B5D93)
                ),
                modifier = Modifier.testTag("nav_${label.lowercase().replace(" ", "_")}")
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportBottomSheet(
    darkTheme: Boolean,
    isExporting: Boolean,
    onDismiss: () -> Unit,
    onExport: (format: ExportFormat, quality: Int, saveToGallery: Boolean, sharePackage: String?) -> Unit
) {
    var format by remember { mutableStateOf(ExportFormat.JPEG) }
    var quality by remember { mutableFloatStateOf(95f) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = if (darkTheme) Color(0xFF1A1436) else Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "Export & Share",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Original photos stay safely untouched.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(20.dp))

            Text("File Format", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ExportFormat.entries.forEach { option ->
                    FilterChip(
                        selected = format == option,
                        onClick = { format = option },
                        label = {
                            Text(
                                if (option == ExportFormat.JPEG) "JPG (Compact)" else "PNG (Lossless)"
                            )
                        },
                        modifier = Modifier.testTag("export_format_${option.extension}")
                    )
                }
            }

            if (format == ExportFormat.JPEG) {
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Image Quality", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${quality.roundToInt()}%",
                        style = MaterialTheme.typography.titleMedium,
                        color = MagicPink
                    )
                }
                Slider(
                    value = quality,
                    onValueChange = { quality = it },
                    valueRange = 60f..100f,
                    colors = SliderDefaults.colors(
                        thumbColor = MagicPink,
                        activeTrackColor = MagicViolet
                    ),
                    modifier = Modifier.testTag("export_quality_slider")
                )
            }

            Spacer(Modifier.height(20.dp))
            if (isExporting) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MagicPink)
                    Spacer(Modifier.width(12.dp))
                    Text("Rendering high-quality image…")
                }
            } else {
                GradientActionButton(
                    text = "Save to Gallery",
                    onClick = {
                        onExport(format, quality.roundToInt(), true, null)
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_to_gallery_button"),
                    icon = { Icon(Icons.Rounded.Download, contentDescription = null, tint = Color.White) }
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onExport(format, quality.roundToInt(), false, "com.whatsapp")
                            onDismiss()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("share_whatsapp_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("WhatsApp")
                    }
                    OutlinedButton(
                        onClick = {
                            onExport(format, quality.roundToInt(), false, "com.instagram.android")
                            onDismiss()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("share_instagram_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Instagram")
                    }
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        onExport(format, quality.roundToInt(), false, null)
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("share_more_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("More Apps")
                }
            }
        }
    }
}

@Composable
fun RenameProjectDialog(
    currentTitle: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember(currentTitle) { mutableStateOf(currentTitle) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rename Project") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                label = { Text("Project name") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("rename_project_input")
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(text.trim()) },
                enabled = text.isNotBlank(),
                modifier = Modifier.testTag("rename_confirm_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun BeforeAfterSlider(
    beforeBitmap: Bitmap,
    afterBitmap: Bitmap,
    modifier: Modifier = Modifier
) {
    var split by remember { mutableFloatStateOf(0.5f) }
    var widthPx by remember { mutableIntStateOf(1) }
    val smoothSplit by animateFloatAsState(
        targetValue = split,
        animationSpec = spring(stiffness = 600f),
        label = "split"
    )

    Box(
        modifier = modifier
            .onSizeChanged { widthPx = it.width.coerceAtLeast(1) }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, dragAmount ->
                    change.consume()
                    split = (split + dragAmount / widthPx.toFloat()).coerceIn(0.05f, 0.95f)
                }
            }
    ) {
        Image(
            bitmap = beforeBitmap.asImageBitmap(),
            contentDescription = "Original before image",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
        Image(
            bitmap = afterBitmap.asImageBitmap(),
            contentDescription = "Edited after image",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    clipRect(left = size.width * smoothSplit) {
                        this@drawWithContent.drawContent()
                    }
                }
        )
        // Divider line & handle
        Box(
            modifier = Modifier
                .offset { IntOffset((widthPx * smoothSplit).roundToInt() - 2, 0) }
                .fillMaxHeight()
                .width(3.dp)
                .background(Color.White)
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset { IntOffset((widthPx * smoothSplit).roundToInt() - 24, 0) }
                .size(48.dp)
                .clip(CircleShape)
                .background(Color(0xDD1A1436))
                .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("↔", color = Color.White, style = MaterialTheme.typography.titleMedium)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = Color(0xAA0A0716),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    "BEFORE",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Surface(
                color = Color(0xCC8B5CF6),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    "AFTER",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
