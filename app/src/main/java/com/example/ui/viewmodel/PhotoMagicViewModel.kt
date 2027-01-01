package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeminiPhotoAiRepository
import com.example.data.catalog.FilterCatalog
import com.example.data.local.PhotoMagicDatabase
import com.example.data.local.ProjectEntity
import com.example.data.local.ThemePreferences
import com.example.data.model.AdjustParam
import com.example.data.model.AiToolType
import com.example.data.model.AiToolUiState
import com.example.data.model.AppScreen
import com.example.data.model.AspectCropOption
import com.example.data.model.CollageLayout
import com.example.data.model.CollageTile
import com.example.data.model.EditAdjustments
import com.example.data.model.EditorSnapshot
import com.example.data.model.EditorTab
import com.example.data.model.ExportFormat
import com.example.data.model.StickerOverlay
import com.example.data.model.TextOverlay
import com.example.data.repository.ProjectRepository
import com.example.engine.ImageProcessor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "PhotoMagicVM"

data class EditorUiState(
    val projectId: Long? = null,
    val projectTitle: String = "Untitled Edit",
    val sourceUri: String? = null,
    val originalBitmap: Bitmap? = null,
    val previewBitmap: Bitmap? = null,
    val filterThumbBase: Bitmap? = null,
    val adjustments: EditAdjustments = EditAdjustments(),
    val textOverlays: List<TextOverlay> = emptyList(),
    val stickerOverlays: List<StickerOverlay> = emptyList(),
    val activeTab: EditorTab = EditorTab.ADJUST,
    val selectedAdjustParam: AdjustParam = AdjustParam.BRIGHTNESS,
    val selectedFilterCategory: String = "All",
    val selectedTextId: String? = null,
    val selectedStickerId: String? = null,
    val isComparingOriginal: Boolean = false,
    val isRendering: Boolean = false,
    val isLoadingImage: Boolean = false,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false
)

data class CollageUiState(
    val projectId: Long? = null,
    val title: String = "New Collage",
    val tiles: List<CollageTile> = emptyList(),
    val tileBitmaps: Map<String, Bitmap> = emptyMap(),
    val selectedTileId: String? = null,
    val layout: CollageLayout = CollageLayout.AUTO_GRID,
    val borderWidth: Float = 18f,
    val cornerRadius: Float = 24f,
    val bgStartColor: Long = 0xFF1A1436L,
    val bgEndColor: Long = 0xFF3B0764L,
    val textOverlays: List<TextOverlay> = emptyList(),
    val stickerOverlays: List<StickerOverlay> = emptyList(),
    val previewBitmap: Bitmap? = null,
    val isRendering: Boolean = false
)

data class AiScreenState(
    val sourceUri: String? = null,
    val sourceBitmap: Bitmap? = null,
    val selectedTool: AiToolType = AiToolType.AI_ENHANCE,
    val promptText: String = "",
    val uiState: AiToolUiState = AiToolUiState.Idle,
    val resultBitmap: Bitmap? = null
)

class PhotoMagicViewModel(application: Application) : AndroidViewModel(application) {

    private val database = PhotoMagicDatabase.getInstance(application)
    val repository = ProjectRepository(application, database.projectDao())
    private val themePreferences = ThemePreferences(application)
    private val aiRepository = GeminiPhotoAiRepository()

    val isDarkMode: StateFlow<Boolean> = themePreferences.isDarkMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val allProjects: StateFlow<List<ProjectEntity>> = repository.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteProjects: StateFlow<List<ProjectEntity>> = repository.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _backStack = MutableStateFlow<List<AppScreen>>(listOf(AppScreen.Home))
    val currentScreen: StateFlow<AppScreen> = _backStack
        .let { flow ->
            val derived = MutableStateFlow<AppScreen>(AppScreen.Home)
            viewModelScope.launch {
                flow.collect { stack -> derived.value = stack.lastOrNull() ?: AppScreen.Home }
            }
            derived.asStateFlow()
        }

    private val _editorState = MutableStateFlow(EditorUiState())
    val editorState: StateFlow<EditorUiState> = _editorState.asStateFlow()

    private val _collageState = MutableStateFlow(CollageUiState())
    val collageState: StateFlow<CollageUiState> = _collageState.asStateFlow()

    private val _aiState = MutableStateFlow(AiScreenState())
    val aiState: StateFlow<AiScreenState> = _aiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isExporting = MutableStateFlow(false)
    val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    private val undoStack = ArrayDeque<EditorSnapshot>()
    private val redoStack = ArrayDeque<EditorSnapshot>()
    private var renderJob: Job? = null
    private var collageRenderJob: Job? = null
    private var activeSnapshotPushed = false

    fun toggleTheme() {
        viewModelScope.launch {
            themePreferences.setDarkMode(!isDarkMode.value)
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun navigateTo(screen: AppScreen) {
        _backStack.update { stack ->
            if (stack.lastOrNull() == screen) stack
            else if (screen == AppScreen.Home) listOf(AppScreen.Home)
            else stack + screen
        }
    }

    fun navigateBack() {
        _backStack.update { stack ->
            if (stack.size > 1) stack.dropLast(1) else listOf(AppScreen.Home)
        }
    }

    fun emitMessage(message: String) {
        _snackbarMessages.tryEmit(message)
    }

    // ---- Editor Loading & History ----

    fun openPhotoInEditor(
        sourceUri: String,
        title: String = "Photo Edit",
        existingProjectId: Long? = null,
        initialFilterId: String = "original"
    ) {
        navigateTo(AppScreen.Editor)
        undoStack.clear()
        redoStack.clear()
        activeSnapshotPushed = false
        _editorState.value = EditorUiState(
            projectId = existingProjectId,
            projectTitle = title,
            sourceUri = sourceUri,
            isLoadingImage = true,
            adjustments = EditAdjustments(filterId = initialFilterId)
        )
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                ImageProcessor.loadBitmap(getApplication(), sourceUri, 1080)
            }
            if (loaded == null) {
                _editorState.update { it.copy(isLoadingImage = false) }
                emitMessage("Could not open that image. Please try another photo.")
                return@launch
            }
            val thumbBase = withContext(Dispatchers.Default) {
                val maxS = 140
                val scale = maxS.toFloat() / maxOf(loaded.width, loaded.height).toFloat()
                Bitmap.createScaledBitmap(
                    loaded,
                    (loaded.width * scale).toInt().coerceAtLeast(1),
                    (loaded.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            }
            val initialAdj = EditAdjustments(filterId = initialFilterId)
            val initialPreview = withContext(Dispatchers.Default) {
                ImageProcessor.applyEdits(loaded, initialAdj)
            }
            _editorState.update {
                it.copy(
                    originalBitmap = loaded,
                    previewBitmap = initialPreview,
                    filterThumbBase = thumbBase,
                    isLoadingImage = false,
                    canUndo = false,
                    canRedo = false
                )
            }
        }
    }

    private fun pushHistorySnapshot() {
        val st = _editorState.value
        val snap = EditorSnapshot(st.adjustments, st.textOverlays, st.stickerOverlays)
        if (undoStack.lastOrNull() != snap) {
            undoStack.addLast(snap)
            if (undoStack.size > 35) undoStack.removeFirst()
            redoStack.clear()
            syncHistoryFlags()
        }
    }

    private fun syncHistoryFlags() {
        _editorState.update {
            it.copy(canUndo = undoStack.isNotEmpty(), canRedo = redoStack.isNotEmpty())
        }
    }

    fun onSliderDragStart() {
        if (!activeSnapshotPushed) {
            pushHistorySnapshot()
            activeSnapshotPushed = true
        }
    }

    fun onSliderDragEnd() {
        activeSnapshotPushed = false
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        val cur = _editorState.value
        redoStack.addLast(EditorSnapshot(cur.adjustments, cur.textOverlays, cur.stickerOverlays))
        val prev = undoStack.removeLast()
        _editorState.update {
            it.copy(
                adjustments = prev.adjustments,
                textOverlays = prev.textOverlays,
                stickerOverlays = prev.stickerOverlays
            )
        }
        syncHistoryFlags()
        scheduleEditorRender()
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        val cur = _editorState.value
        undoStack.addLast(EditorSnapshot(cur.adjustments, cur.textOverlays, cur.stickerOverlays))
        val next = redoStack.removeLast()
        _editorState.update {
            it.copy(
                adjustments = next.adjustments,
                textOverlays = next.textOverlays,
                stickerOverlays = next.stickerOverlays
            )
        }
        syncHistoryFlags()
        scheduleEditorRender()
    }

    fun resetEdits() {
        pushHistorySnapshot()
        _editorState.update {
            it.copy(
                adjustments = EditAdjustments(),
                textOverlays = emptyList(),
                stickerOverlays = emptyList(),
                selectedTextId = null,
                selectedStickerId = null
            )
        }
        scheduleEditorRender()
    }

    fun selectEditorTab(tab: EditorTab) {
        if (tab == EditorTab.AI) {
            openAiToolsFromEditor()
            return
        }
        _editorState.update { it.copy(activeTab = tab) }
    }

    fun selectAdjustParam(param: AdjustParam) {
        _editorState.update { it.copy(selectedAdjustParam = param) }
    }

    fun updateAdjustParam(param: AdjustParam, value: Float) {
        _editorState.update { it.copy(adjustments = it.adjustments.withParam(param, value)) }
        scheduleEditorRender(debounceMs = 24L)
    }

    fun selectFilterCategory(category: String) {
        _editorState.update { it.copy(selectedFilterCategory = category) }
    }

    fun applyFilter(filterId: String) {
        pushHistorySnapshot()
        _editorState.update {
            it.copy(adjustments = it.adjustments.copy(filterId = filterId))
        }
        scheduleEditorRender()
    }

    fun updateFilterIntensity(intensity: Float) {
        _editorState.update {
            it.copy(adjustments = it.adjustments.copy(filterIntensity = intensity))
        }
        scheduleEditorRender(debounceMs = 24L)
    }

    fun setCropAspect(aspect: AspectCropOption) {
        pushHistorySnapshot()
        _editorState.update {
            it.copy(adjustments = it.adjustments.copy(cropAspect = aspect))
        }
        scheduleEditorRender()
    }

    fun rotate90(clockwise: Boolean = true) {
        pushHistorySnapshot()
        _editorState.update {
            val delta = if (clockwise) 1 else -1
            val next = (it.adjustments.rotationSteps90 + delta + 4) % 4
            it.copy(adjustments = it.adjustments.copy(rotationSteps90 = next))
        }
        scheduleEditorRender()
    }

    fun setStraighten(degrees: Float) {
        _editorState.update {
            it.copy(adjustments = it.adjustments.copy(straightenDegrees = degrees))
        }
        scheduleEditorRender(debounceMs = 24L)
    }

    fun toggleFlipHorizontal() {
        pushHistorySnapshot()
        _editorState.update {
            it.copy(adjustments = it.adjustments.copy(flipHorizontal = !it.adjustments.flipHorizontal))
        }
        scheduleEditorRender()
    }

    fun toggleFlipVertical() {
        pushHistorySnapshot()
        _editorState.update {
            it.copy(adjustments = it.adjustments.copy(flipVertical = !it.adjustments.flipVertical))
        }
        scheduleEditorRender()
    }

    fun setComparingOriginal(comparing: Boolean) {
        _editorState.update { it.copy(isComparingOriginal = comparing) }
    }

    private fun scheduleEditorRender(debounceMs: Long = 0L) {
        renderJob?.cancel()
        renderJob = viewModelScope.launch {
            if (debounceMs > 0L) delay(debounceMs)
            val st = _editorState.value
            val src = st.originalBitmap ?: return@launch
            val adj = st.adjustments
            _editorState.update { it.copy(isRendering = true) }
            val result = withContext(Dispatchers.Default) {
                ImageProcessor.applyEdits(src, adj)
            }
            _editorState.update { it.copy(previewBitmap = result, isRendering = false) }
        }
    }

    // ---- Text & Sticker Overlays (Editor) ----

    fun addTextOverlay(text: String) {
        if (text.isBlank()) return
        pushHistorySnapshot()
        val overlay = TextOverlay(text = text.trim())
        _editorState.update {
            it.copy(
                textOverlays = it.textOverlays + overlay,
                selectedTextId = overlay.id,
                selectedStickerId = null
            )
        }
    }

    fun selectTextOverlay(id: String?) {
        _editorState.update { it.copy(selectedTextId = id, selectedStickerId = if (id != null) null else it.selectedStickerId) }
    }

    fun updateSelectedText(transform: (TextOverlay) -> TextOverlay) {
        val targetId = _editorState.value.selectedTextId ?: return
        _editorState.update { state ->
            state.copy(
                textOverlays = state.textOverlays.map { if (it.id == targetId) transform(it) else it }
            )
        }
    }

    fun moveTextOverlay(id: String, dxFraction: Float, dyFraction: Float) {
        _editorState.update { state ->
            state.copy(
                textOverlays = state.textOverlays.map {
                    if (it.id == id) it.copy(
                        xFraction = (it.xFraction + dxFraction).coerceIn(0.05f, 0.95f),
                        yFraction = (it.yFraction + dyFraction).coerceIn(0.05f, 0.95f)
                    ) else it
                }
            )
        }
    }

    fun deleteTextOverlay(id: String) {
        pushHistorySnapshot()
        _editorState.update { state ->
            state.copy(
                textOverlays = state.textOverlays.filterNot { it.id == id },
                selectedTextId = if (state.selectedTextId == id) null else state.selectedTextId
            )
        }
    }

    fun addStickerOverlay(glyph: String) {
        pushHistorySnapshot()
        val sticker = StickerOverlay(glyph = glyph)
        _editorState.update {
            it.copy(
                stickerOverlays = it.stickerOverlays + sticker,
                selectedStickerId = sticker.id,
                selectedTextId = null
            )
        }
    }

    fun selectStickerOverlay(id: String?) {
        _editorState.update { it.copy(selectedStickerId = id, selectedTextId = if (id != null) null else it.selectedTextId) }
    }

    fun moveStickerOverlay(id: String, dxFraction: Float, dyFraction: Float) {
        _editorState.update { state ->
            state.copy(
                stickerOverlays = state.stickerOverlays.map {
                    if (it.id == id) it.copy(
                        xFraction = (it.xFraction + dxFraction).coerceIn(0.05f, 0.95f),
                        yFraction = (it.yFraction + dyFraction).coerceIn(0.05f, 0.95f)
                    ) else it
                }
            )
        }
    }

    fun scaleSelectedSticker(scaleDelta: Float) {
        val targetId = _editorState.value.selectedStickerId ?: return
        _editorState.update { state ->
            state.copy(
                stickerOverlays = state.stickerOverlays.map {
                    if (it.id == targetId) it.copy(scale = (it.scale + scaleDelta).coerceIn(0.4f, 3.0f)) else it
                }
            )
        }
    }

    fun rotateSelectedSticker(degDelta: Float) {
        val targetId = _editorState.value.selectedStickerId ?: return
        _editorState.update { state ->
            state.copy(
                stickerOverlays = state.stickerOverlays.map {
                    if (it.id == targetId) it.copy(rotationDeg = (it.rotationDeg + degDelta) % 360f) else it
                }
            )
        }
    }

    fun deleteStickerOverlay(id: String) {
        pushHistorySnapshot()
        _editorState.update { state ->
            state.copy(
                stickerOverlays = state.stickerOverlays.filterNot { it.id == id },
                selectedStickerId = if (state.selectedStickerId == id) null else state.selectedStickerId
            )
        }
    }

    private suspend fun renderFinalEditorBitmap(maxDimension: Int = 2048): Bitmap? {
        val st = _editorState.value
        val sourceUri = st.sourceUri ?: return null
        return withContext(Dispatchers.Default) {
            val hiRes = ImageProcessor.loadBitmap(getApplication(), sourceUri, maxDimension)
                ?: st.originalBitmap
                ?: return@withContext null
            val edited = ImageProcessor.applyEdits(hiRes, st.adjustments)
            ImageProcessor.renderOverlays(getApplication(), edited, st.textOverlays, st.stickerOverlays)
        }
    }

    fun saveEditorProject() {
        val st = _editorState.value
        val sourceUri = st.sourceUri ?: return
        viewModelScope.launch {
            _isExporting.value = true
            try {
                val finalBmp = renderFinalEditorBitmap(1280)
                if (finalBmp != null) {
                    val filterName = FilterCatalog.byId(st.adjustments.filterId).name
                    val id = repository.saveProject(
                        title = st.projectTitle,
                        type = "EDIT",
                        originalPath = sourceUri,
                        previewBitmap = finalBmp,
                        filterName = filterName,
                        existingId = st.projectId
                    )
                    _editorState.update { it.copy(projectId = id) }
                    emitMessage("Saved to PhotoMagic Projects")
                } else {
                    emitMessage("Unable to render project preview.")
                }
            } finally {
                _isExporting.value = false
            }
        }
    }

    fun exportEditorPhoto(format: ExportFormat, quality: Int, saveToGallery: Boolean, sharePackage: String? = null) {
        viewModelScope.launch {
            _isExporting.value = true
            try {
                val finalBmp = renderFinalEditorBitmap(2048)
                if (finalBmp == null) {
                    emitMessage("Could not render image for export.")
                    return@launch
                }
                if (saveToGallery) {
                    val res = repository.exportToGallery(finalBmp, format, quality)
                    res.onSuccess {
                        // Also keep a project snapshot in history
                        val st = _editorState.value
                        if (st.sourceUri != null) {
                            repository.saveProject(
                                title = st.projectTitle,
                                type = "EDIT",
                                originalPath = st.sourceUri,
                                previewBitmap = finalBmp,
                                filterName = FilterCatalog.byId(st.adjustments.filterId).name,
                                existingId = st.projectId
                            )
                        }
                        emitMessage("Exported high-quality ${format.label} to Gallery")
                    }.onFailure { err ->
                        emitMessage("Export failed: ${err.localizedMessage ?: "Unknown error"}")
                    }
                } else {
                    val res = repository.createShareUri(finalBmp, format, quality)
                    res.onSuccess { uri ->
                        repository.launchShareIntent(uri, format.mimeType, sharePackage)
                    }.onFailure { err ->
                        emitMessage("Share failed: ${err.localizedMessage ?: "Unknown error"}")
                    }
                }
            } finally {
                _isExporting.value = false
            }
        }
    }

    // ---- Collage Maker (2-12 photos) ----

    fun openCollageMaker(initialUris: List<String> = emptyList()) {
        navigateTo(AppScreen.Collage)
        if (initialUris.isNotEmpty()) {
            _collageState.update {
                it.copy(
                    tiles = initialUris.take(12).map { uri -> CollageTile(sourceUri = uri) },
                    selectedTileId = null
                )
            }
            loadCollageBitmapsAndRender()
        } else if (_collageState.value.tiles.isEmpty()) {
            val defaults = listOf(
                CollageTile(sourceUri = "res://sample_sunset"),
                CollageTile(sourceUri = "res://sample_portrait"),
                CollageTile(sourceUri = "res://sample_cafe")
            )
            _collageState.update { it.copy(tiles = defaults) }
            loadCollageBitmapsAndRender()
        }
    }

    fun addCollagePhotos(uris: List<String>) {
        if (uris.isEmpty()) return
        val current = _collageState.value.tiles
        val remaining = (12 - current.size).coerceAtLeast(0)
        if (remaining == 0) {
            emitMessage("Maximum 12 photos per collage.")
            return
        }
        val additions = uris.take(remaining).map { CollageTile(sourceUri = it) }
        _collageState.update { it.copy(tiles = it.tiles + additions) }
        loadCollageBitmapsAndRender()
    }

    fun removeCollageTile(id: String) {
        if (_collageState.value.tiles.size <= 2) {
            emitMessage("A collage needs at least 2 photos.")
            return
        }
        _collageState.update {
            it.copy(
                tiles = it.tiles.filterNot { t -> t.id == id },
                selectedTileId = if (it.selectedTileId == id) null else it.selectedTileId
            )
        }
        scheduleCollageRender()
    }

    fun selectCollageTile(id: String?) {
        _collageState.update { it.copy(selectedTileId = if (it.selectedTileId == id) null else id) }
    }

    fun panCollageTile(id: String, dx: Float, dy: Float) {
        _collageState.update { st ->
            st.copy(
                tiles = st.tiles.map {
                    if (it.id == id) it.copy(
                        panX = (it.panX + dx).coerceIn(-1f, 1f),
                        panY = (it.panY + dy).coerceIn(-1f, 1f)
                    ) else it
                }
            )
        }
        scheduleCollageRender(debounceMs = 16L)
    }

    fun zoomCollageTile(id: String, zoom: Float) {
        _collageState.update { st ->
            st.copy(
                tiles = st.tiles.map {
                    if (it.id == id) it.copy(zoom = zoom.coerceIn(1f, 3f)) else it
                }
            )
        }
        scheduleCollageRender(debounceMs = 16L)
    }

    fun setCollageLayout(layout: CollageLayout) {
        _collageState.update { it.copy(layout = layout) }
        scheduleCollageRender()
    }

    fun setCollageBorder(border: Float) {
        _collageState.update { it.copy(borderWidth = border) }
        scheduleCollageRender(debounceMs = 16L)
    }

    fun setCollageCornerRadius(radius: Float) {
        _collageState.update { it.copy(cornerRadius = radius) }
        scheduleCollageRender(debounceMs = 16L)
    }

    fun setCollageBackground(startColor: Long, endColor: Long) {
        _collageState.update { it.copy(bgStartColor = startColor, bgEndColor = endColor) }
        scheduleCollageRender()
    }

    fun addCollageText(text: String) {
        if (text.isBlank()) return
        _collageState.update {
            it.copy(textOverlays = it.textOverlays + TextOverlay(text = text.trim()))
        }
        scheduleCollageRender()
    }

    fun addCollageSticker(glyph: String) {
        _collageState.update {
            it.copy(stickerOverlays = it.stickerOverlays + StickerOverlay(glyph = glyph))
        }
        scheduleCollageRender()
    }

    fun clearCollageOverlays() {
        _collageState.update { it.copy(textOverlays = emptyList(), stickerOverlays = emptyList()) }
        scheduleCollageRender()
    }

    private fun loadCollageBitmapsAndRender() {
        viewModelScope.launch {
            val st = _collageState.value
            val updatedCache = st.tileBitmaps.toMutableMap()
            withContext(Dispatchers.IO) {
                st.tiles.forEach { tile ->
                    if (!updatedCache.containsKey(tile.sourceUri)) {
                        ImageProcessor.loadBitmap(getApplication(), tile.sourceUri, 640)?.let {
                            updatedCache[tile.sourceUri] = it
                        }
                    }
                }
            }
            _collageState.update { it.copy(tileBitmaps = updatedCache) }
            scheduleCollageRender()
        }
    }

    private fun scheduleCollageRender(debounceMs: Long = 0L) {
        collageRenderJob?.cancel()
        collageRenderJob = viewModelScope.launch {
            if (debounceMs > 0L) delay(debounceMs)
            val st = _collageState.value
            if (st.tiles.isEmpty()) return@launch
            _collageState.update { it.copy(isRendering = true) }
            val bmp = withContext(Dispatchers.Default) {
                ImageProcessor.renderCollage(
                    context = getApplication(),
                    tiles = st.tiles,
                    layout = st.layout,
                    borderPx = st.borderWidth,
                    cornerRadiusPx = st.cornerRadius,
                    bgStartColor = st.bgStartColor.toInt(),
                    bgEndColor = st.bgEndColor.toInt(),
                    canvasSize = 960,
                    tileBitmapsCache = st.tileBitmaps,
                    textOverlays = st.textOverlays,
                    stickerOverlays = st.stickerOverlays
                )
            }
            _collageState.update { it.copy(previewBitmap = bmp, isRendering = false) }
        }
    }

    fun exportCollage(format: ExportFormat, quality: Int, saveToGallery: Boolean, sharePackage: String? = null) {
        val st = _collageState.value
        if (st.tiles.size < 2) {
            emitMessage("Add at least 2 photos to export a collage.")
            return
        }
        viewModelScope.launch {
            _isExporting.value = true
            try {
                val hiRes = withContext(Dispatchers.Default) {
                    ImageProcessor.renderCollage(
                        context = getApplication(),
                        tiles = st.tiles,
                        layout = st.layout,
                        borderPx = st.borderWidth * 1.5f,
                        cornerRadiusPx = st.cornerRadius * 1.5f,
                        bgStartColor = st.bgStartColor.toInt(),
                        bgEndColor = st.bgEndColor.toInt(),
                        canvasSize = 1800,
                        tileBitmapsCache = emptyMap(),
                        textOverlays = st.textOverlays,
                        stickerOverlays = st.stickerOverlays
                    )
                }
                if (saveToGallery) {
                    repository.exportToGallery(hiRes, format, quality)
                        .onSuccess {
                            repository.saveProject(
                                title = "Collage (${st.tiles.size} photos)",
                                type = "COLLAGE",
                                originalPath = st.tiles.first().sourceUri,
                                previewBitmap = hiRes,
                                filterName = st.layout.label
                            )
                            emitMessage("Collage exported to Gallery!")
                        }
                        .onFailure { emitMessage("Collage export failed: ${it.localizedMessage}") }
                } else {
                    repository.createShareUri(hiRes, format, quality)
                        .onSuccess { uri -> repository.launchShareIntent(uri, format.mimeType, sharePackage) }
                        .onFailure { emitMessage("Share failed: ${it.localizedMessage}") }
                }
            } finally {
                _isExporting.value = false
            }
        }
    }

    // ---- AI Photo Tools (Genuine Firebase AI Logic) ----

    fun openAiTools(sourceUri: String? = null) {
        navigateTo(AppScreen.AiTools)
        val target = sourceUri ?: _aiState.value.sourceUri ?: "res://sample_portrait"
        loadAiSource(target)
    }

    fun openAiToolsFromEditor() {
        val currentPreview = _editorState.value.previewBitmap ?: _editorState.value.originalBitmap
        val currentUri = _editorState.value.sourceUri
        navigateTo(AppScreen.AiTools)
        if (currentPreview != null) {
            _aiState.update {
                it.copy(
                    sourceUri = currentUri,
                    sourceBitmap = currentPreview,
                    uiState = AiToolUiState.Idle,
                    resultBitmap = null
                )
            }
        } else if (currentUri != null) {
            loadAiSource(currentUri)
        }
    }

    fun loadAiSource(sourceUri: String) {
        viewModelScope.launch {
            val bmp = withContext(Dispatchers.IO) {
                ImageProcessor.loadBitmap(getApplication(), sourceUri, 1024)
            }
            if (bmp == null) {
                emitMessage("Could not load image for AI studio.")
                return@launch
            }
            _aiState.update {
                it.copy(
                    sourceUri = sourceUri,
                    sourceBitmap = bmp,
                    uiState = AiToolUiState.Idle,
                    resultBitmap = null
                )
            }
        }
    }

    fun selectAiTool(tool: AiToolType) {
        _aiState.update {
            it.copy(
                selectedTool = tool,
                uiState = AiToolUiState.Idle
            )
        }
    }

    fun updateAiPrompt(prompt: String) {
        _aiState.update { it.copy(promptText = prompt) }
    }

    fun runAiTool() {
        val st = _aiState.value
        val src = st.sourceBitmap
        if (src == null) {
            emitMessage("Please choose a photo first.")
            return
        }
        viewModelScope.launch {
            _aiState.update {
                it.copy(
                    uiState = AiToolUiState.Loading(
                        if (st.selectedTool == AiToolType.SMART_AUTO) {
                            "Analyzing lighting & color balance…"
                        } else {
                            "Generating ${st.selectedTool.title} with Gemini AI…"
                        }
                    ),
                    resultBitmap = null
                )
            }
            try {
                if (st.selectedTool == AiToolType.SMART_AUTO) {
                    val suggestion = aiRepository.analyzeAndSuggestAdjustments(src)
                    _aiState.update {
                        it.copy(uiState = AiToolUiState.AutoAdjustResult(suggestion))
                    }
                } else {
                    val edited = aiRepository.editPhotoWithAi(src, st.selectedTool, st.promptText)
                    val savedFile = repository.saveBitmapToProjectStorage(edited, "ai_${st.selectedTool.id}")
                    repository.saveProject(
                        title = "${st.selectedTool.title} Edit",
                        type = "AI",
                        originalPath = st.sourceUri ?: savedFile.absolutePath,
                        previewBitmap = edited,
                        filterName = st.selectedTool.title
                    )
                    _aiState.update {
                        it.copy(
                            resultBitmap = edited,
                            uiState = AiToolUiState.ImageResult(
                                resultPath = savedFile.absolutePath,
                                caption = "${st.selectedTool.title} complete"
                            )
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI tool timed out", e)
                _aiState.update {
                    it.copy(uiState = AiToolUiState.Error("AI request timed out. Please check your connection and try again."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI tool failed", e)
                _aiState.update {
                    it.copy(
                        uiState = AiToolUiState.Error(
                            e.localizedMessage ?: "AI processing failed. Verify network and Firebase AI Logic configuration."
                        )
                    )
                }
            }
        }
    }

    fun applyAiAutoAdjustToEditor() {
        val state = _aiState.value
        val result = state.uiState as? AiToolUiState.AutoAdjustResult ?: return
        val s = result.suggestion
        val srcUri = state.sourceUri ?: return
        val newAdj = EditAdjustments(
            brightness = s.brightness,
            contrast = s.contrast,
            saturation = s.saturation,
            exposure = s.exposure,
            sharpness = s.sharpness,
            temperature = s.temperature,
            tint = s.tint,
            highlights = s.highlights,
            shadows = s.shadows,
            vignette = s.vignette,
            filterId = s.recommendedFilterId,
            filterIntensity = 0.85f
        )
        openPhotoInEditor(srcUri, title = "AI Graded Edit", initialFilterId = s.recommendedFilterId)
        viewModelScope.launch {
            delay(180L)
            _editorState.update { it.copy(adjustments = newAdj) }
            scheduleEditorRender()
            emitMessage("Applied Gemini Auto-Grade sliders")
        }
    }

    fun runQuickAiAutoAdjustInEditor() {
        val src = _editorState.value.originalBitmap ?: return
        viewModelScope.launch {
            _editorState.update { it.copy(isRendering = true) }
            try {
                val s = aiRepository.analyzeAndSuggestAdjustments(src)
                pushHistorySnapshot()
                _editorState.update {
                    it.copy(
                        adjustments = it.adjustments.copy(
                            brightness = s.brightness,
                            contrast = s.contrast,
                            saturation = s.saturation,
                            exposure = s.exposure,
                            sharpness = s.sharpness,
                            temperature = s.temperature,
                            tint = s.tint,
                            highlights = s.highlights,
                            shadows = s.shadows,
                            vignette = s.vignette,
                            filterId = s.recommendedFilterId,
                            filterIntensity = 0.85f
                        )
                    )
                }
                scheduleEditorRender()
                emitMessage("AI Auto-Grade: ${s.summary}")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Quick AI auto adjust failed", e)
                _editorState.update { it.copy(isRendering = false) }
                emitMessage("AI Auto-Grade failed: ${e.localizedMessage ?: "Check connection"}")
            }
        }
    }

    fun openAiResultInEditor() {
        val state = _aiState.value
        val result = state.uiState as? AiToolUiState.ImageResult ?: return
        openPhotoInEditor(result.resultPath, title = "${state.selectedTool.title} Edit")
    }

    fun exportAiResult(format: ExportFormat, quality: Int, saveToGallery: Boolean, sharePackage: String? = null) {
        val bmp = _aiState.value.resultBitmap ?: return
        viewModelScope.launch {
            _isExporting.value = true
            try {
                if (saveToGallery) {
                    repository.exportToGallery(bmp, format, quality)
                        .onSuccess { emitMessage("AI image exported to Gallery!") }
                        .onFailure { emitMessage("Export failed: ${it.localizedMessage}") }
                } else {
                    repository.createShareUri(bmp, format, quality)
                        .onSuccess { uri -> repository.launchShareIntent(uri, format.mimeType, sharePackage) }
                        .onFailure { emitMessage("Share failed: ${it.localizedMessage}") }
                }
            } finally {
                _isExporting.value = false
            }
        }
    }

    // ---- Gallery Management ----

    fun renameProject(id: Long, newTitle: String) {
        viewModelScope.launch {
            repository.renameProject(id, newTitle)
            emitMessage("Project renamed")
        }
    }

    fun toggleFavorite(project: ProjectEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(project.id, !project.isFavorite)
        }
    }

    fun deleteProject(project: ProjectEntity) {
        viewModelScope.launch {
            repository.deleteProject(project)
            emitMessage("Project deleted")
        }
    }
}
