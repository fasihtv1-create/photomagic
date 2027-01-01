package com.example.data.model

import androidx.compose.ui.graphics.Color
import java.util.UUID

sealed interface AppScreen {
    data object Home : AppScreen
    data object Gallery : AppScreen
    data object Editor : AppScreen
    data object Collage : AppScreen
    data object AiTools : AppScreen
}

enum class EditorTab(val label: String) {
    ADJUST("Adjust"),
    FILTERS("Filters"),
    CROP("Crop"),
    TEXT("Text"),
    STICKERS("Stickers"),
    AI("AI")
}

enum class AdjustParam(
    val label: String,
    val min: Float,
    val max: Float,
    val defaultValue: Float
) {
    BRIGHTNESS("Brightness", -1f, 1f, 0f),
    CONTRAST("Contrast", -1f, 1f, 0f),
    SATURATION("Saturation", -1f, 1f, 0f),
    EXPOSURE("Exposure", -1f, 1f, 0f),
    SHARPNESS("Sharpness", 0f, 1f, 0f),
    TEMPERATURE("Warmth", -1f, 1f, 0f),
    TINT("Tint", -1f, 1f, 0f),
    HIGHLIGHTS("Highlights", -1f, 1f, 0f),
    SHADOWS("Shadows", -1f, 1f, 0f),
    BLUR("Blur", 0f, 1f, 0f),
    VIGNETTE("Vignette", 0f, 1f, 0f)
}

enum class AspectCropOption(val label: String, val ratio: Float?) {
    ORIGINAL("Free", null),
    SQUARE("1:1", 1f),
    PORTRAIT_4_5("4:5", 4f / 5f),
    STORY_9_16("9:16", 9f / 16f),
    LANDSCAPE_16_9("16:9", 16f / 9f),
    CLASSIC_4_3("4:3", 4f / 3f),
    PHOTO_3_2("3:2", 3f / 2f)
}

data class EditAdjustments(
    val brightness: Float = 0f,
    val contrast: Float = 0f,
    val saturation: Float = 0f,
    val exposure: Float = 0f,
    val sharpness: Float = 0f,
    val temperature: Float = 0f,
    val tint: Float = 0f,
    val highlights: Float = 0f,
    val shadows: Float = 0f,
    val blur: Float = 0f,
    val vignette: Float = 0f,
    val filterId: String = "original",
    val filterIntensity: Float = 1f,
    val rotationSteps90: Int = 0,
    val straightenDegrees: Float = 0f,
    val flipHorizontal: Boolean = false,
    val flipVertical: Boolean = false,
    val cropAspect: AspectCropOption = AspectCropOption.ORIGINAL
) {
    fun valueFor(param: AdjustParam): Float = when (param) {
        AdjustParam.BRIGHTNESS -> brightness
        AdjustParam.CONTRAST -> contrast
        AdjustParam.SATURATION -> saturation
        AdjustParam.EXPOSURE -> exposure
        AdjustParam.SHARPNESS -> sharpness
        AdjustParam.TEMPERATURE -> temperature
        AdjustParam.TINT -> tint
        AdjustParam.HIGHLIGHTS -> highlights
        AdjustParam.SHADOWS -> shadows
        AdjustParam.BLUR -> blur
        AdjustParam.VIGNETTE -> vignette
    }

    fun withParam(param: AdjustParam, value: Float): EditAdjustments = when (param) {
        AdjustParam.BRIGHTNESS -> copy(brightness = value)
        AdjustParam.CONTRAST -> copy(contrast = value)
        AdjustParam.SATURATION -> copy(saturation = value)
        AdjustParam.EXPOSURE -> copy(exposure = value)
        AdjustParam.SHARPNESS -> copy(sharpness = value)
        AdjustParam.TEMPERATURE -> copy(temperature = value)
        AdjustParam.TINT -> copy(tint = value)
        AdjustParam.HIGHLIGHTS -> copy(highlights = value)
        AdjustParam.SHADOWS -> copy(shadows = value)
        AdjustParam.BLUR -> copy(blur = value)
        AdjustParam.VIGNETTE -> copy(vignette = value)
    }

    val isModified: Boolean
        get() = this != EditAdjustments()
}

data class TextOverlay(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val fontId: String = "jakarta",
    val colorArgb: Long = 0xFFFFFFFFL,
    val outlineColorArgb: Long = 0xFF1A1030L,
    val hasOutline: Boolean = false,
    val hasShadow: Boolean = true,
    val sizeSp: Float = 28f,
    val xFraction: Float = 0.5f,
    val yFraction: Float = 0.5f,
    val rotationDeg: Float = 0f,
    val scale: Float = 1f
)

data class StickerOverlay(
    val id: String = UUID.randomUUID().toString(),
    val glyph: String,
    val xFraction: Float = 0.5f,
    val yFraction: Float = 0.4f,
    val scale: Float = 1f,
    val rotationDeg: Float = 0f
)

data class EditorSnapshot(
    val adjustments: EditAdjustments,
    val textOverlays: List<TextOverlay>,
    val stickerOverlays: List<StickerOverlay>
)

data class FilterPreset(
    val id: String,
    val name: String,
    val category: String,
    val brightness: Float = 0f,
    val contrast: Float = 0f,
    val saturation: Float = 0f,
    val temperature: Float = 0f,
    val tint: Float = 0f,
    val vignette: Float = 0f,
    val grayscale: Boolean = false,
    val sepia: Float = 0f,
    val tintColorArgb: Long = 0x00000000L,
    val tintStrength: Float = 0f,
    val fade: Float = 0f,
    val accentHex: Long = 0xFF8B5CF6L
)

enum class ExportFormat(val label: String, val extension: String, val mimeType: String) {
    JPEG("JPG", "jpg", "image/jpeg"),
    PNG("PNG", "png", "image/png")
}

enum class CollageLayout(val id: String, val label: String, val minPhotos: Int, val maxPhotos: Int) {
    SPLIT_V("split_v", "Side", 2, 2),
    SPLIT_H("split_h", "Stack", 2, 2),
    TRIO_TOP("trio_top", "1+2", 3, 3),
    TRIO_COLS("trio_cols", "3 Cols", 3, 3),
    GRID_2X2("grid_2x2", "2×2", 4, 4),
    MAGAZINE_4("mag_4", "Hero", 4, 4),
    MOSAIC_5("mosaic_5", "2+3", 5, 5),
    GRID_3X2("grid_3x2", "3×2", 6, 6),
    GALLERY_9("grid_3x3", "3×3", 7, 9),
    AUTO_GRID("auto_grid", "Grid", 2, 12),
    FILMSTRIP("film", "Film", 2, 12),
    FEATURE("feature", "Focus", 3, 12)
}

data class CollageTile(
    val id: String = UUID.randomUUID().toString(),
    val sourceUri: String,
    val panX: Float = 0f,
    val panY: Float = 0f,
    val zoom: Float = 1f
)

enum class AiToolType(
    val id: String,
    val title: String,
    val subtitle: String,
    val needsPrompt: Boolean = false,
    val promptHint: String = ""
) {
    REMOVE_BG(
        id = "remove_bg",
        title = "BG Remove",
        subtitle = "Clean isolated subject cutout on crisp studio white"
    ),
    REPLACE_BG(
        id = "replace_bg",
        title = "BG Replace",
        subtitle = "Swap the background with a brand-new scene",
        needsPrompt = true,
        promptHint = "e.g. Golden sunset beach with soft palm shadows"
    ),
    OBJECT_REMOVE(
        id = "object_remove",
        title = "Erase Object",
        subtitle = "Seamlessly remove unwanted items or distractions",
        needsPrompt = true,
        promptHint = "e.g. Person on the left, trash can, power lines"
    ),
    AI_ENHANCE(
        id = "ai_enhance",
        title = "AI Enhance",
        subtitle = "Boost clarity, lighting, dynamic range & color"
    ),
    PORTRAIT_PRO(
        id = "portrait_pro",
        title = "Portrait Pro",
        subtitle = "Soft skin polish, crisp eyes & studio rim bokeh"
    ),
    AI_EFFECTS(
        id = "ai_effects",
        title = "AI Effects",
        subtitle = "Transform style into cinema, anime, film, or art",
        needsPrompt = true,
        promptHint = "e.g. Studio Ghibli painterly golden twilight"
    ),
    SMART_AUTO(
        id = "smart_auto",
        title = "Auto Grade",
        subtitle = "Gemini analyzes lighting & suggests exact slider edits"
    )
}

data class AiAutoAdjustSuggestion(
    val summary: String,
    val recommendedFilterId: String,
    val brightness: Float,
    val contrast: Float,
    val saturation: Float,
    val exposure: Float,
    val sharpness: Float,
    val temperature: Float,
    val tint: Float,
    val highlights: Float,
    val shadows: Float,
    val vignette: Float
)

sealed interface AiToolUiState {
    data object Idle : AiToolUiState
    data class Loading(val label: String) : AiToolUiState
    data class ImageResult(val resultPath: String, val caption: String) : AiToolUiState
    data class AutoAdjustResult(val suggestion: AiAutoAdjustSuggestion) : AiToolUiState
    data class Error(val message: String) : AiToolUiState
}

data class StudioSample(
    val id: String,
    val title: String,
    val category: String,
    val drawableRes: Int
) {
    val uriString: String get() = "res://$id"
}

val EditorColorPalette = listOf(
    Color(0xFFFFFFFF),
    Color(0xFF110D26),
    Color(0xFFEC4899),
    Color(0xFF8B5CF6),
    Color(0xFFD946EF),
    Color(0xFFFBBF24),
    Color(0xFF38BDF8),
    Color(0xFF34D399),
    Color(0xFFFB7185),
    Color(0xFFF97316),
    Color(0xFFA3E635),
    Color(0xFFDDD6FE),
    Color(0xFFFCE7F3),
    Color(0xFF64748B)
)
