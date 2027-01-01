package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.AiAutoAdjustSuggestion
import com.example.data.model.AiToolType
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiPhotoAi"
private const val PRIMARY_TEXT_TIMEOUT_MS = 25_000L
private const val FALLBACK_TEXT_TIMEOUT_MS = 35_000L
private const val IMAGE_EDIT_TIMEOUT_MS = 60_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class GeminiPhotoAiRepository {

    private val imageEditModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
            }
        )
    }

    private val autoAdjustSchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string(description = "1-2 short sentences describing what edits were made and why"),
            "recommendedFilterId" to Schema.string(
                description = "One of: original, cinematic, golden_hour, bw, warm, cool, retro, moody, soft_pink, dreamy, korean, aesthetic, hdr, film, portrait, teal_orange, velvet_rose, kodak_warm, fuji_mint, bw_noir"
            ),
            "brightness" to Schema.double(description = "Range -0.5 to 0.5"),
            "contrast" to Schema.double(description = "Range -0.5 to 0.5"),
            "saturation" to Schema.double(description = "Range -0.5 to 0.5"),
            "exposure" to Schema.double(description = "Range -0.4 to 0.4"),
            "sharpness" to Schema.double(description = "Range 0.0 to 0.6"),
            "temperature" to Schema.double(description = "Range -0.5 to 0.5"),
            "tint" to Schema.double(description = "Range -0.4 to 0.4"),
            "highlights" to Schema.double(description = "Range -0.5 to 0.5"),
            "shadows" to Schema.double(description = "Range -0.5 to 0.5"),
            "vignette" to Schema.double(description = "Range 0.0 to 0.5")
        )
    )

    private fun autoAdjustConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = autoAdjustSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryAnalysisModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = autoAdjustConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackAnalysisModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = autoAdjustConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runAnalysisWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TEXT_TIMEOUT_MS) { block(primaryAnalysisModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary analysis model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary analysis model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TEXT_TIMEOUT_MS) { block(fallbackAnalysisModel) }
    }

    suspend fun editPhotoWithAi(
        sourceBitmap: Bitmap,
        tool: AiToolType,
        userPrompt: String
    ): Bitmap {
        val instruction = buildInstruction(tool, userPrompt.trim())
        val response = withTimeout(IMAGE_EDIT_TIMEOUT_MS) {
            imageEditModel.generateContent(
                content {
                    image(sourceBitmap)
                    text(instruction)
                }
            )
        }
        val imagePart = response.candidates.firstOrNull()
            ?.content?.parts?.filterIsInstance<ImagePart>()
            ?.firstOrNull()
        return imagePart?.image
            ?: throw IllegalStateException("The AI model did not return an edited image. Please refine your prompt and try again.")
    }

    suspend fun analyzeAndSuggestAdjustments(
        sourceBitmap: Bitmap
    ): AiAutoAdjustSuggestion {
        val prompt = content {
            image(sourceBitmap)
            text(
                "You are a professional photo retoucher and colorist. Analyze this image's exposure, dynamic range, white balance, saturation, and mood. " +
                    "Return JSON with subtle, tasteful color-grading adjustments that make the photo look like a magazine editorial. Keep values balanced and natural."
            )
        }

        val rawJson = runAnalysisWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("The AI model returned an empty analysis.")
        }

        val json = JSONObject(rawJson)
        return AiAutoAdjustSuggestion(
            summary = json.optString("summary", "Balanced lighting, contrast, and color warmth."),
            recommendedFilterId = json.optString("recommendedFilterId", "original"),
            brightness = json.optDouble("brightness", 0.0).toFloat().coerceIn(-0.5f, 0.5f),
            contrast = json.optDouble("contrast", 0.0).toFloat().coerceIn(-0.5f, 0.5f),
            saturation = json.optDouble("saturation", 0.0).toFloat().coerceIn(-0.5f, 0.5f),
            exposure = json.optDouble("exposure", 0.0).toFloat().coerceIn(-0.4f, 0.4f),
            sharpness = json.optDouble("sharpness", 0.0).toFloat().coerceIn(0f, 0.6f),
            temperature = json.optDouble("temperature", 0.0).toFloat().coerceIn(-0.5f, 0.5f),
            tint = json.optDouble("tint", 0.0).toFloat().coerceIn(-0.4f, 0.4f),
            highlights = json.optDouble("highlights", 0.0).toFloat().coerceIn(-0.5f, 0.5f),
            shadows = json.optDouble("shadows", 0.0).toFloat().coerceIn(-0.5f, 0.5f),
            vignette = json.optDouble("vignette", 0.0).toFloat().coerceIn(0f, 0.5f)
        )
    }

    private fun buildInstruction(tool: AiToolType, prompt: String): String = when (tool) {
        AiToolType.REMOVE_BG ->
            "Keep the primary foreground subject intact with crisp clean hair and edge details. Completely remove the original background and place the subject on a pure solid seamless studio white background (#FFFFFF). Do not alter the subject's face, pose, or clothing."
        AiToolType.REPLACE_BG -> {
            val scene = prompt.ifBlank { "a soft luxury purple and rose pink bokeh photography studio" }
            "Keep the main foreground subject completely unchanged with natural edge blending and realistic rim lighting that matches the new environment. Replace the background entirely with: $scene."
        }
        AiToolType.OBJECT_REMOVE -> {
            val target = prompt.ifBlank { "the most distracting small background object" }
            "Seamlessly remove the following from this photo and reconstruct the hidden background realistically using surrounding textures and lighting: $target. Keep everything else identical."
        }
        AiToolType.AI_ENHANCE ->
            "Professionally enhance this photograph: improve clarity and sharpness, remove compression noise, balance exposure, recover shadow and highlight detail, and deliver rich natural editorial colors. Keep the exact composition and subject identity unchanged."
        AiToolType.PORTRAIT_PRO ->
            "Apply subtle high-end commercial portrait retouching: naturally smooth harsh blemishes while keeping real skin texture, gently brighten the eyes, balance warm natural skin tones, refine soft studio rim lighting, and give the background creamy natural lens bokeh."
        AiToolType.AI_EFFECTS -> {
            val style = prompt.ifBlank { "cinematic dreamy violet and golden-hour film photography" }
            "Keep the subject identity and composition recognizable, and artistically restyle the entire photograph in this aesthetic: $style. Produce a crisp, polished visual result."
        }
        AiToolType.SMART_AUTO ->
            "Balance exposure, contrast, white balance, and dynamic range for a natural magazine-quality photo."
    }
}
