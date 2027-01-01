package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.catalog.FilterCatalog
import com.example.data.catalog.StickerCatalog
import com.example.data.local.ProjectEntity
import com.example.data.model.StudioSample
import com.example.ui.components.GlassCard
import com.example.ui.components.PhotoMagicLogo
import com.example.ui.theme.BrandCyanVioletGradient
import com.example.ui.theme.BrandPrimaryGradient
import com.example.ui.theme.BrandSunsetGradient
import com.example.ui.theme.MagicPink
import com.example.ui.theme.MagicViolet
import java.io.File

@Composable
fun HomeScreen(
    darkTheme: Boolean,
    projects: List<ProjectEntity>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onToggleTheme: () -> Unit,
    onPickPhotoForEdit: () -> Unit,
    onOpenSample: (StudioSample, String) -> Unit,
    onOpenCollage: () -> Unit,
    onOpenAiTools: () -> Unit,
    onOpenGallery: () -> Unit,
    onOpenProject: (ProjectEntity) -> Unit,
    onToggleFavorite: (ProjectEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val q = searchQuery.trim().lowercase()
    val filteredProjects = remember(projects, q) {
        if (q.isEmpty()) projects
        else projects.filter {
            it.title.lowercase().contains(q) ||
                it.filterName.lowercase().contains(q) ||
                it.type.lowercase().contains(q)
        }
    }
    val matchingFilters = remember(q) {
        if (q.isEmpty()) FilterCatalog.presets.take(8)
        else FilterCatalog.presets.filter {
            it.name.lowercase().contains(q) || it.category.lowercase().contains(q)
        }.take(10)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Top Branding Bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 12.dp, top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PhotoMagicLogo(size = 42.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "PhotoMagic",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Pro AI Photo Studio",
                                style = MaterialTheme.typography.labelMedium,
                                color = MagicPink
                            )
                        }
                    }
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("theme_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Toggle light and dark theme",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            "Search projects, 34+ filters, or tools…",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = MagicViolet)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MagicViolet,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = if (darkTheme) Color(0x801E173E) else Color.White,
                        unfocusedContainerColor = if (darkTheme) Color(0x661A1436) else Color(0xE6FFFFFF)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .testTag("home_search_input")
                )
            }

            // Hero Glass Banner
            if (q.isEmpty()) {
                item {
                    HeroStudioBanner(
                        onEditPhoto = onPickPhotoForEdit,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }

            // 3 Primary Studio Action Cards
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StudioToolTile(
                            title = "Edit Photo",
                            subtitle = "34 filters & pro tools",
                            icon = Icons.Rounded.AutoFixHigh,
                            brush = BrandPrimaryGradient,
                            onClick = onPickPhotoForEdit,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_edit_photo_button")
                        )
                        StudioToolTile(
                            title = "Collage Maker",
                            subtitle = "2–12 photo grids",
                            icon = Icons.Rounded.GridView,
                            brush = BrandCyanVioletGradient,
                            onClick = onOpenCollage,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_collage_button")
                        )
                    }
                    Surface(
                        onClick = onOpenAiTools,
                        shape = RoundedCornerShape(22.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(78.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(BrandSunsetGradient)
                            .testTag("home_ai_tools_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x38FFFFFF)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = "AI Photo Tools",
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Text(
                                        text = "BG Remove • Object Erase • Enhance • Portraits",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFF5F3FF)
                                    )
                                }
                            }
                            Surface(
                                color = Color(0x38FFFFFF),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    "GEMINI",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Quick Filter Looks row
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (q.isEmpty()) "Signature Filter Looks" else "Matching Filters",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    if (matchingFilters.isEmpty()) {
                        Text(
                            text = "No filters match \"$searchQuery\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(matchingFilters, key = { it.id }) { preset ->
                                Surface(
                                    onClick = {
                                        onOpenSample(StickerCatalog.studioSamples.first(), preset.id)
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color(preset.accentHex).copy(alpha = 0.22f),
                                    border = BorderStroke(1.dp, Color(preset.accentHex).copy(alpha = 0.55f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(Color(preset.accentHex))
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = preset.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Try with Studio Samples (instant editing without leaving preview)
            if (q.isEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Try with Studio Samples",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(StickerCatalog.studioSamples, key = { it.id }) { sample ->
                                SamplePhotoCard(
                                    sample = sample,
                                    darkTheme = darkTheme,
                                    onClick = { onOpenSample(sample, "original") }
                                )
                            }
                        }
                    }
                }
            }

            // Recent Projects & Saved Photos
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (q.isEmpty()) "Recent Projects" else "Matching Projects",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(
                        onClick = onOpenGallery,
                        modifier = Modifier.testTag("home_see_all_gallery")
                    ) {
                        Text("See all", color = MagicPink)
                    }
                }
            }

            if (filteredProjects.isEmpty()) {
                item {
                    GlassCard(
                        darkTheme = darkTheme,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .clickable(onClick = onPickPhotoForEdit)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(BrandPrimaryGradient),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.PhotoCamera,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = if (q.isEmpty()) "Your studio awaits" else "No matching projects",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = if (q.isEmpty()) {
                                        "Import a photo from storage or tap a sample above to start."
                                    } else {
                                        "Try searching a different project name or filter."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(filteredProjects.take(10), key = { it.id }) { project ->
                            RecentProjectCard(
                                project = project,
                                darkTheme = darkTheme,
                                onClick = { onOpenProject(project) },
                                onToggleFavorite = { onToggleFavorite(project) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroStudioBanner(
    onEditPhoto: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_studio)
    } else null

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onEditPhoto)
            .testTag("hero_banner_card")
    ) {
        AsyncImage(
            model = R.drawable.img_hero_studio,
            contentDescription = "PhotoMagic prism light artwork banner",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xD90A0716), Color(0x88160E30), Color(0x330A0716))
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(20.dp)
        ) {
            Surface(
                color = Color(0x44FFFFFF),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    "STUDIO EDITION",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Turn every shot\ninto pure magic",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Tap to import a photo & edit live",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFDDD6FE)
            )
        }
    }
}

@Composable
private fun StudioToolTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    brush: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        modifier = modifier
            .height(126.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(brush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x33FFFFFF)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFF3E8FF),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SamplePhotoCard(
    sample: StudioSample,
    darkTheme: Boolean,
    onClick: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(sample.drawableRes)
    } else null

    GlassCard(
        darkTheme = darkTheme,
        cornerRadius = 18.dp,
        onClick = onClick,
        modifier = Modifier
            .width(142.dp)
            .testTag("sample_card_${sample.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
        ) {
            AsyncImage(
                model = sample.drawableRes,
                contentDescription = sample.title,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                color = Color(0xAA0A0716),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Text(
                    text = sample.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }
        }
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = sample.title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RecentProjectCard(
    project: ProjectEntity,
    darkTheme: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    GlassCard(
        darkTheme = darkTheme,
        cornerRadius = 18.dp,
        onClick = onClick,
        modifier = Modifier
            .width(154.dp)
            .testTag("project_card_${project.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(142.dp)
        ) {
            AsyncImage(
                model = File(project.previewPath),
                contentDescription = project.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                color = Color(0xBB8B5CF6),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Text(
                    text = project.type,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Icon(
                    imageVector = if (project.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Toggle favorite",
                    tint = if (project.isFavorite) MagicPink else Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = project.title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = project.filterName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
