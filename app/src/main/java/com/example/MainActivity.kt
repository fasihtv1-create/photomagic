package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ai.configureAppCheck
import com.example.data.catalog.StickerCatalog
import com.example.data.model.AppScreen
import com.example.ui.components.SplashOverlay
import com.example.ui.components.StudioBottomBar
import com.example.ui.screens.AiToolsScreen
import com.example.ui.screens.CollageScreen
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.BrandDarkBgGradient
import com.example.ui.theme.BrandLightBgGradient
import com.example.ui.theme.PhotoMagicTheme
import com.example.ui.viewmodel.PhotoMagicViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Step 1: Configure Firebase App Check with launch intent before any UI or ViewModels.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            val viewModel: PhotoMagicViewModel = viewModel()
            PhotoMagicRoot(viewModel = viewModel)
        }
    }
}

@Composable
private fun PhotoMagicRoot(viewModel: PhotoMagicViewModel) {
    val darkTheme by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val projects by viewModel.allProjects.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val editorState by viewModel.editorState.collectAsStateWithLifecycle()
    val collageState by viewModel.collageState.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val isExporting by viewModel.isExporting.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(1100L)
        showSplash = false
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Zero-permission Android Photo Pickers
    val editPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                viewModel.openPhotoInEditor(uri.toString(), title = "Photo Edit")
            }
        }
    )

    val aiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                viewModel.loadAiSource(uri.toString())
            }
        }
    )

    val collageMultiPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 12),
        onResult = { uris ->
            if (uris.isNotEmpty()) {
                viewModel.addCollagePhotos(uris.map { it.toString() })
            }
        }
    )

    val launchSingleEditPicker = {
        editPhotoPicker.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    PhotoMagicTheme(darkTheme = darkTheme) {
        val bgBrush = if (darkTheme) BrandDarkBgGradient else BrandLightBgGradient
        val showBottomBar = currentScreen != AppScreen.Editor

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgBrush)
        ) {
            Scaffold(
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (showBottomBar) {
                        StudioBottomBar(
                            currentScreen = currentScreen,
                            darkTheme = darkTheme,
                            onNavigate = { target ->
                                when (target) {
                                    AppScreen.Collage -> viewModel.openCollageMaker()
                                    AppScreen.AiTools -> viewModel.openAiTools()
                                    else -> viewModel.navigateTo(target)
                                }
                            }
                        )
                    }
                }
            ) { innerPadding ->
                val contentModifier = if (showBottomBar) {
                    Modifier.padding(innerPadding)
                } else {
                    Modifier
                }

                when (currentScreen) {
                    AppScreen.Home -> HomeScreen(
                        darkTheme = darkTheme,
                        projects = projects,
                        searchQuery = searchQuery,
                        onSearchChange = viewModel::updateSearchQuery,
                        onToggleTheme = viewModel::toggleTheme,
                        onPickPhotoForEdit = launchSingleEditPicker,
                        onOpenSample = { sample, filterId ->
                            viewModel.openPhotoInEditor(
                                sourceUri = sample.uriString,
                                title = sample.title,
                                initialFilterId = filterId
                            )
                        },
                        onOpenCollage = { viewModel.openCollageMaker() },
                        onOpenAiTools = { viewModel.openAiTools() },
                        onOpenGallery = { viewModel.navigateTo(AppScreen.Gallery) },
                        onOpenProject = { project ->
                            viewModel.openPhotoInEditor(
                                sourceUri = project.previewPath,
                                title = project.title,
                                existingProjectId = project.id
                            )
                        },
                        onToggleFavorite = viewModel::toggleFavorite,
                        modifier = contentModifier
                    )

                    AppScreen.Gallery -> GalleryScreen(
                        darkTheme = darkTheme,
                        projects = projects,
                        onBack = viewModel::navigateBack,
                        onImportPhoto = launchSingleEditPicker,
                        onOpenProject = { project ->
                            viewModel.openPhotoInEditor(
                                sourceUri = project.previewPath,
                                title = project.title,
                                existingProjectId = project.id
                            )
                        },
                        onToggleFavorite = viewModel::toggleFavorite,
                        onRenameProject = viewModel::renameProject,
                        onDeleteProject = viewModel::deleteProject,
                        modifier = contentModifier
                    )

                    AppScreen.Collage -> CollageScreen(
                        darkTheme = darkTheme,
                        state = collageState,
                        isExporting = isExporting,
                        onBack = viewModel::navigateBack,
                        onPickPhotos = {
                            collageMultiPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onAddSamplePhotos = {
                            val nextSample = StickerCatalog.studioSamples[
                                collageState.tiles.size % StickerCatalog.studioSamples.size
                            ]
                            viewModel.addCollagePhotos(listOf(nextSample.uriString))
                        },
                        onRemoveTile = viewModel::removeCollageTile,
                        onSelectTile = viewModel::selectCollageTile,
                        onZoomTile = viewModel::zoomCollageTile,
                        onPanTile = viewModel::panCollageTile,
                        onSelectLayout = viewModel::setCollageLayout,
                        onBorderChange = viewModel::setCollageBorder,
                        onCornerChange = viewModel::setCollageCornerRadius,
                        onSelectBackground = viewModel::setCollageBackground,
                        onAddText = viewModel::addCollageText,
                        onAddSticker = viewModel::addCollageSticker,
                        onClearOverlays = viewModel::clearCollageOverlays,
                        onExport = viewModel::exportCollage,
                        modifier = contentModifier
                    )

                    AppScreen.AiTools -> AiToolsScreen(
                        darkTheme = darkTheme,
                        state = aiState,
                        isExporting = isExporting,
                        onBack = viewModel::navigateBack,
                        onPickPhoto = {
                            aiPhotoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onSelectSample = viewModel::loadAiSource,
                        onSelectTool = viewModel::selectAiTool,
                        onPromptChange = viewModel::updateAiPrompt,
                        onRunTool = viewModel::runAiTool,
                        onApplyAutoAdjust = viewModel::applyAiAutoAdjustToEditor,
                        onOpenResultInEditor = viewModel::openAiResultInEditor,
                        onExportResult = viewModel::exportAiResult,
                        modifier = contentModifier
                    )

                    AppScreen.Editor -> EditorScreen(
                        darkTheme = darkTheme,
                        state = editorState,
                        isExporting = isExporting,
                        onBack = viewModel::navigateBack,
                        onUndo = viewModel::undo,
                        onRedo = viewModel::redo,
                        onReset = viewModel::resetEdits,
                        onSaveProject = viewModel::saveEditorProject,
                        onExport = viewModel::exportEditorPhoto,
                        onSelectTab = viewModel::selectEditorTab,
                        onSelectAdjustParam = viewModel::selectAdjustParam,
                        onSliderDragStart = viewModel::onSliderDragStart,
                        onSliderDragEnd = viewModel::onSliderDragEnd,
                        onUpdateAdjustParam = viewModel::updateAdjustParam,
                        onQuickAiAutoGrade = viewModel::runQuickAiAutoAdjustInEditor,
                        onSelectFilterCategory = viewModel::selectFilterCategory,
                        onApplyFilter = viewModel::applyFilter,
                        onUpdateFilterIntensity = viewModel::updateFilterIntensity,
                        onSetCropAspect = viewModel::setCropAspect,
                        onRotate90 = viewModel::rotate90,
                        onSetStraighten = viewModel::setStraighten,
                        onFlipH = viewModel::toggleFlipHorizontal,
                        onFlipV = viewModel::toggleFlipVertical,
                        onSetComparing = viewModel::setComparingOriginal,
                        onAddText = viewModel::addTextOverlay,
                        onSelectText = viewModel::selectTextOverlay,
                        onUpdateSelectedText = viewModel::updateSelectedText,
                        onMoveText = viewModel::moveTextOverlay,
                        onDeleteText = viewModel::deleteTextOverlay,
                        onAddSticker = viewModel::addStickerOverlay,
                        onSelectSticker = viewModel::selectStickerOverlay,
                        onMoveSticker = viewModel::moveStickerOverlay,
                        onScaleSticker = viewModel::scaleSelectedSticker,
                        onRotateSticker = viewModel::rotateSelectedSticker,
                        onDeleteSticker = viewModel::deleteStickerOverlay
                    )
                }
            }

            SplashOverlay(visible = showSplash)
        }
    }
}
