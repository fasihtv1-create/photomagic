package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.ExifInterface
import android.net.Uri
import androidx.core.content.res.ResourcesCompat
import com.example.data.catalog.FilterCatalog
import com.example.data.catalog.StickerCatalog
import com.example.data.model.CollageLayout
import com.example.data.model.CollageTile
import com.example.data.model.EditAdjustments
import com.example.data.model.FilterPreset
import com.example.data.model.StickerOverlay
import com.example.data.model.TextOverlay
import com.example.ui.theme.EditorFontChoice
import java.io.File
import java.io.FileInputStream
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

object ImageProcessor {

    fun loadBitmap(context: Context, sourceUri: String, maxDimension: Int): Bitmap? {
        return try {
            when {
                sourceUri.startsWith("res://") -> {
                    val sampleId = sourceUri.removePrefix("res://")
                    val sample = StickerCatalog.studioSamples.firstOrNull { it.id == sampleId }
                        ?: return null
                    decodeSampledResource(context, sample.drawableRes, maxDimension)
                }
                sourceUri.startsWith("file://") -> {
                    val file = File(Uri.parse(sourceUri).path ?: return null)
                    decodeSampledFile(file, maxDimension)
                }
                sourceUri.startsWith("/") -> {
                    decodeSampledFile(File(sourceUri), maxDimension)
                }
                else -> {
                    val uri = Uri.parse(sourceUri)
                    decodeSampledUri(context, uri, maxDimension)
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun decodeSampledResource(context: Context, resId: Int, maxDim: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(context.resources, resId, bounds)
        val opts = BitmapFactory.Options().apply {
            inSampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, maxDim)
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val raw = BitmapFactory.decodeResource(context.resources, resId, opts) ?: return null
        return scaleDownIfNeeded(raw, maxDim)
    }

    private fun decodeSampledFile(file: File, maxDim: Int): Bitmap? {
        if (!file.exists()) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        val opts = BitmapFactory.Options().apply {
            inSampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, maxDim)
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val raw = BitmapFactory.decodeFile(file.absolutePath, opts) ?: return null
        val orientation = try {
            FileInputStream(file).use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            }
        } catch (_: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }
        return scaleDownIfNeeded(applyExifOrientation(raw, orientation), maxDim)
    }

    private fun decodeSampledUri(context: Context, uri: Uri, maxDim: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        }
        val opts = BitmapFactory.Options().apply {
            inSampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, maxDim)
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val raw = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opts)
        } ?: return null
        val orientation = try {
            context.contentResolver.openInputStream(uri)?.use {
                ExifInterface(it).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL
        } catch (_: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }
        return scaleDownIfNeeded(applyExifOrientation(raw, orientation), maxDim)
    }

    private fun computeInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var sample = 1
        val largest = max(width, height)
        while (largest / sample > maxDim * 1.4f) {
            sample *= 2
        }
        return sample
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val largest = max(bitmap.width, bitmap.height)
        if (largest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        val w = max(1, (bitmap.width * ratio).roundToInt())
        val h = max(1, (bitmap.height * ratio).roundToInt())
        return Bitmap.createScaledBitmap(bitmap, w, h, true)
    }

    private fun applyExifOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    fun applyEdits(
        source: Bitmap,
        adjustments: EditAdjustments,
        includeGeometry: Boolean = true
    ): Bitmap {
        val preset = FilterCatalog.byId(adjustments.filterId)
        val fi = adjustments.filterIntensity.coerceIn(0f, 1f)

        var working = if (includeGeometry) {
            applyGeometry(source, adjustments)
        } else {
            source
        }

        val combinedBrightness = (adjustments.brightness + preset.brightness * fi).coerceIn(-1f, 1f)
        val combinedContrast = (adjustments.contrast + preset.contrast * fi).coerceIn(-1f, 1f)
        val combinedSaturation = (adjustments.saturation + preset.saturation * fi).coerceIn(-1f, 1f)
        val combinedTemp = (adjustments.temperature + preset.temperature * fi).coerceIn(-1f, 1f)
        val combinedTint = (adjustments.tint + preset.tint * fi).coerceIn(-1f, 1f)
        val combinedVignette = max(adjustments.vignette, preset.vignette * fi).coerceIn(0f, 1f)
        val combinedSepia = (preset.sepia * fi).coerceIn(0f, 1f)
        val combinedFade = (preset.fade * fi).coerceIn(0f, 1f)
        val combinedTintStrength = (preset.tintStrength * fi).coerceIn(0f, 1f)

        val out = Bitmap.createBitmap(working.width, working.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        val cm = ColorMatrix()

        // Exposure multiplier (EV stops)
        if (abs(adjustments.exposure) > 0.001f) {
            val evScale = 2f.pow(adjustments.exposure * 1.35f)
            cm.postConcat(
                ColorMatrix(
                    floatArrayOf(
                        evScale, 0f, 0f, 0f, 0f,
                        0f, evScale, 0f, 0f, 0f,
                        0f, 0f, evScale, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
        }

        // Saturation & B&W
        val sat = if (preset.grayscale && fi > 0f) {
            val bwTarget = (1f - fi).coerceIn(0f, 1f)
            bwTarget * (1f + combinedSaturation)
        } else {
            (1f + combinedSaturation).coerceAtLeast(0f)
        }
        val satMatrix = ColorMatrix().apply { setSaturation(sat) }
        cm.postConcat(satMatrix)

        // Sepia tone
        if (combinedSepia > 0.001f) {
            val s = combinedSepia
            val sepiaM = ColorMatrix(
                floatArrayOf(
                    1f - s + s * 0.393f, s * 0.769f, s * 0.189f, 0f, 0f,
                    s * 0.349f, 1f - s + s * 0.686f, s * 0.168f, 0f, 0f,
                    s * 0.272f, s * 0.534f, 1f - s + s * 0.131f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            cm.postConcat(sepiaM)
        }

        // Warmth (Temperature) & Tint (Green/Magenta)
        if (abs(combinedTemp) > 0.001f || abs(combinedTint) > 0.001f) {
            val rShift = combinedTemp * 36f + combinedTint * 14f
            val gShift = -combinedTint * 24f
            val bShift = -combinedTemp * 36f + combinedTint * 14f
            cm.postConcat(
                ColorMatrix(
                    floatArrayOf(
                        1f, 0f, 0f, 0f, rShift,
                        0f, 1f, 0f, 0f, gShift,
                        0f, 0f, 1f, 0f, bShift,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
        }

        // Contrast, Brightness & Matte Fade
        val contrastScale = (1f + combinedContrast * 0.9f).coerceIn(0.25f, 2.2f)
        val fadeLift = combinedFade * 28f
        val fadeCompress = 1f - combinedFade * 0.16f
        val finalScale = contrastScale * fadeCompress
        val translate = (-0.5f * finalScale + 0.5f) * 255f + combinedBrightness * 95f + fadeLift

        cm.postConcat(
            ColorMatrix(
                floatArrayOf(
                    finalScale, 0f, 0f, 0f, translate,
                    0f, finalScale, 0f, 0f, translate,
                    0f, 0f, finalScale, 0f, translate,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )

        paint.colorFilter = ColorMatrixColorFilter(cm)
        canvas.drawBitmap(working, 0f, 0f, paint)
        paint.colorFilter = null

        // Subtle color-wash tint overlay for signature aesthetic filters
        if (combinedTintStrength > 0.001f && preset.tintColorArgb != 0x00000000L) {
            val tintPaint = Paint().apply {
                color = preset.tintColorArgb.toInt()
                alpha = (combinedTintStrength * 255f).roundToInt().coerceIn(0, 120)
            }
            canvas.drawRect(0f, 0f, out.width.toFloat(), out.height.toFloat(), tintPaint)
        }

        working = out

        // Pixel-level Highlights / Shadows tone curve
        if (abs(adjustments.highlights) > 0.02f || abs(adjustments.shadows) > 0.02f) {
            working = applyHighlightsShadows(working, adjustments.highlights, adjustments.shadows)
        }

        // Fast stack blur
        if (adjustments.blur > 0.02f) {
            val radius = (adjustments.blur * 14f).roundToInt().coerceIn(1, 16)
            working = applyFastBlur(working, radius)
        }

        // 3x3 Unsharp-mask sharpness convolution
        if (adjustments.sharpness > 0.02f) {
            working = applySharpen(working, adjustments.sharpness)
        }

        // Smooth radial Vignette
        if (combinedVignette > 0.01f) {
            val c = Canvas(working)
            val w = working.width.toFloat()
            val h = working.height.toFloat()
            val rad = max(w, h) * 0.72f
            val alpha = (combinedVignette * 210f).roundToInt().coerceIn(0, 220)
            val vignettePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    w / 2f,
                    h / 2f,
                    rad,
                    intArrayOf(
                        Color.TRANSPARENT,
                        Color.argb((alpha * 0.25f).roundToInt(), 10, 6, 22),
                        Color.argb(alpha, 10, 6, 22)
                    ),
                    floatArrayOf(0.45f, 0.78f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            c.drawRect(0f, 0f, w, h, vignettePaint)
        }

        return working
    }

    fun applyFilterThumbnail(source: Bitmap, preset: FilterPreset): Bitmap {
        val adj = EditAdjustments(filterId = preset.id, filterIntensity = 1f)
        return applyEdits(source, adj, includeGeometry = false)
    }

    private fun applyGeometry(source: Bitmap, adjustments: EditAdjustments): Bitmap {
        var result = source
        val totalAngle = (adjustments.rotationSteps90 % 4) * 90f + adjustments.straightenDegrees
        val hasRotate = abs(totalAngle) > 0.01f
        val hasFlip = adjustments.flipHorizontal || adjustments.flipVertical

        if (hasRotate || hasFlip) {
            val matrix = Matrix()
            val sx = if (adjustments.flipHorizontal) -1f else 1f
            val sy = if (adjustments.flipVertical) -1f else 1f
            matrix.postScale(sx, sy, result.width / 2f, result.height / 2f)
            if (hasRotate) {
                matrix.postRotate(totalAngle, result.width / 2f, result.height / 2f)
            }
            result = Bitmap.createBitmap(result, 0, 0, result.width, result.height, matrix, true)
            // When straightening by small angles, zoom slightly to trim empty corner wedges
            if (abs(adjustments.straightenDegrees) > 0.5f) {
                val inset = (abs(adjustments.straightenDegrees) / 45f * 0.26f).coerceIn(0f, 0.28f)
                val cropW = max(1, (result.width * (1f - inset * 2f)).roundToInt())
                val cropH = max(1, (result.height * (1f - inset * 2f)).roundToInt())
                val x = (result.width - cropW) / 2
                val y = (result.height - cropH) / 2
                result = Bitmap.createBitmap(result, x, y, cropW, cropH)
            }
        }

        val targetRatio = adjustments.cropAspect.ratio
        if (targetRatio != null) {
            val srcW = result.width
            val srcH = result.height
            val currentRatio = srcW.toFloat() / srcH.toFloat()
            if (abs(currentRatio - targetRatio) > 0.01f) {
                val cropW: Int
                val cropH: Int
                if (currentRatio > targetRatio) {
                    cropH = srcH
                    cropW = max(1, (srcH * targetRatio).roundToInt())
                } else {
                    cropW = srcW
                    cropH = max(1, (srcW / targetRatio).roundToInt())
                }
                val x = max(0, (srcW - cropW) / 2)
                val y = max(0, (srcH - cropH) / 2)
                result = Bitmap.createBitmap(result, x, y, min(cropW, srcW - x), min(cropH, srcH - y))
            }
        }

        return result
    }

    private fun applyHighlightsShadows(bitmap: Bitmap, highlights: Float, shadows: Float): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
        val hAdj = highlights * 68f
        val sAdj = shadows * 68f
        for (i in pixels.indices) {
            val c = pixels[i]
            val a = c ushr 24
            var r = (c shr 16) and 0xFF
            var g = (c shr 8) and 0xFF
            var b = c and 0xFF
            val lum = (0.299f * r + 0.587f * g + 0.114f * b) / 255f
            val shadowMask = ((1f - lum) * (1f - lum))
            val highlightMask = (lum * lum)
            val delta = (shadowMask * sAdj + highlightMask * hAdj).roundToInt()
            if (delta != 0) {
                r = (r + delta).coerceIn(0, 255)
                g = (g + delta).coerceIn(0, 255)
                b = (b + delta).coerceIn(0, 255)
                pixels[i] = (a shl 24) or (r shl 16) or (g shl 8) or b
            }
        }
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(pixels, 0, w, 0, 0, w, h)
        return out
    }

    private fun applySharpen(bitmap: Bitmap, amount: Float): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w < 3 || h < 3) return bitmap
        val src = IntArray(w * h)
        val dst = IntArray(w * h)
        bitmap.getPixels(src, 0, w, 0, 0, w, h)
        src.copyInto(dst)
        val k = amount * 0.9f
        for (y in 1 until h - 1) {
            val row = y * w
            for (x in 1 until w - 1) {
                val idx = row + x
                val c = src[idx]
                val up = src[idx - w]
                val down = src[idx + w]
                val left = src[idx - 1]
                val right = src[idx + 1]

                val a = c ushr 24
                val cr = (c shr 16) and 0xFF
                val cg = (c shr 8) and 0xFF
                val cb = c and 0xFF

                val avgR = (((up shr 16) and 0xFF) + ((down shr 16) and 0xFF) +
                    ((left shr 16) and 0xFF) + ((right shr 16) and 0xFF)) * 0.25f
                val avgG = (((up shr 8) and 0xFF) + ((down shr 8) and 0xFF) +
                    ((left shr 8) and 0xFF) + ((right shr 8) and 0xFF)) * 0.25f
                val avgB = ((up and 0xFF) + (down and 0xFF) +
                    (left and 0xFF) + (right and 0xFF)) * 0.25f

                val nr = (cr + (cr - avgR) * k * 2.2f).roundToInt().coerceIn(0, 255)
                val ng = (cg + (cg - avgG) * k * 2.2f).roundToInt().coerceIn(0, 255)
                val nb = (cb + (cb - avgB) * k * 2.2f).roundToInt().coerceIn(0, 255)
                dst[idx] = (a shl 24) or (nr shl 16) or (ng shl 8) or nb
            }
        }
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(dst, 0, w, 0, 0, w, h)
        return out
    }

    private fun applyFastBlur(bitmap: Bitmap, radius: Int): Bitmap {
        // Downscale -> multi-pass box blur -> upscale smoothly for real-time performance
        val scaleFactor = if (radius >= 8) 4 else if (radius >= 4) 3 else 2
        val sw = max(4, bitmap.width / scaleFactor)
        val sh = max(4, bitmap.height / scaleFactor)
        val small = Bitmap.createScaledBitmap(bitmap, sw, sh, true)
        val r = max(1, radius / scaleFactor + 1)
        val blurred = boxBlur(small, r)
        return Bitmap.createScaledBitmap(blurred, bitmap.width, bitmap.height, true)
    }

    private fun boxBlur(bitmap: Bitmap, radius: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val src = IntArray(w * h)
        val tmp = IntArray(w * h)
        bitmap.getPixels(src, 0, w, 0, 0, w, h)
        val div = radius * 2 + 1
        // Horizontal pass
        for (y in 0 until h) {
            val row = y * w
            for (x in 0 until w) {
                var rSum = 0
                var gSum = 0
                var bSum = 0
                for (dx in -radius..radius) {
                    val px = (x + dx).coerceIn(0, w - 1)
                    val c = src[row + px]
                    rSum += (c shr 16) and 0xFF
                    gSum += (c shr 8) and 0xFF
                    bSum += c and 0xFF
                }
                tmp[row + x] = (0xFF shl 24) or ((rSum / div) shl 16) or ((gSum / div) shl 8) or (bSum / div)
            }
        }
        // Vertical pass
        for (x in 0 until w) {
            for (y in 0 until h) {
                var rSum = 0
                var gSum = 0
                var bSum = 0
                for (dy in -radius..radius) {
                    val py = (y + dy).coerceIn(0, h - 1)
                    val c = tmp[py * w + x]
                    rSum += (c shr 16) and 0xFF
                    gSum += (c shr 8) and 0xFF
                    bSum += c and 0xFF
                }
                src[y * w + x] = (0xFF shl 24) or ((rSum / div) shl 16) or ((gSum / div) shl 8) or (bSum / div)
            }
        }
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(src, 0, w, 0, 0, w, h)
        return out
    }

    fun renderOverlays(
        context: Context,
        baseBitmap: Bitmap,
        textOverlays: List<TextOverlay>,
        stickerOverlays: List<StickerOverlay>
    ): Bitmap {
        if (textOverlays.isEmpty() && stickerOverlays.isEmpty()) return baseBitmap
        val out = baseBitmap.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(out)
        val w = out.width.toFloat()
        val h = out.height.toFloat()
        val scaleBase = min(w, h) / 360f

        stickerOverlays.forEach { sticker ->
            canvas.save()
            val cx = sticker.xFraction * w
            val cy = sticker.yFraction * h
            canvas.translate(cx, cy)
            canvas.rotate(sticker.rotationDeg)
            val isBadge = sticker.glyph.all { it.isLetterOrDigit() } && sticker.glyph.length >= 2
            val fontSize = (if (isBadge) 20f else 46f) * scaleBase * sticker.scale
            if (isBadge) {
                val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    textSize = fontSize
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                }
                val bounds = Rect()
                badgePaint.getTextBounds(sticker.glyph, 0, sticker.glyph.length, bounds)
                val padH = 14f * scaleBase * sticker.scale
                val padV = 7f * scaleBase * sticker.scale
                val rect = RectF(
                    -bounds.width() / 2f - padH,
                    -bounds.height() / 2f - padV,
                    bounds.width() / 2f + padH,
                    bounds.height() / 2f + padV
                )
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        rect.left, rect.top, rect.right, rect.bottom,
                        0xFF8B5CF6.toInt(), 0xFFEC4899.toInt(),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRoundRect(rect, rect.height() / 2f, rect.height() / 2f, bgPaint)
                val textY = -(badgePaint.descent() + badgePaint.ascent()) / 2f
                canvas.drawText(sticker.glyph, 0f, textY, badgePaint)
            } else {
                val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = fontSize
                    textAlign = Paint.Align.CENTER
                }
                val textY = -(emojiPaint.descent() + emojiPaint.ascent()) / 2f
                canvas.drawText(sticker.glyph, 0f, textY, emojiPaint)
            }
            canvas.restore()
        }

        textOverlays.forEach { overlay ->
            canvas.save()
            val cx = overlay.xFraction * w
            val cy = overlay.yFraction * h
            canvas.translate(cx, cy)
            canvas.rotate(overlay.rotationDeg)
            val fontChoice = EditorFontChoice.fromId(overlay.fontId)
            val typeface = try {
                ResourcesCompat.getFont(context, fontChoice.resId) ?: Typeface.DEFAULT_BOLD
            } catch (_: Exception) {
                Typeface.DEFAULT_BOLD
            }
            val textSizePx = overlay.sizeSp * scaleBase * overlay.scale
            val lines = overlay.text.split("\n")
            val lineHeight = textSizePx * 1.18f
            val totalHeight = lineHeight * lines.size

            if (overlay.hasOutline) {
                val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    this.typeface = typeface
                    textSize = textSizePx
                    color = overlay.outlineColorArgb.toInt()
                    style = Paint.Style.STROKE
                    strokeWidth = max(2f, textSizePx * 0.14f)
                    strokeJoin = Paint.Join.ROUND
                    textAlign = Paint.Align.CENTER
                }
                lines.forEachIndexed { idx, line ->
                    val y = -totalHeight / 2f + lineHeight * (idx + 0.78f)
                    canvas.drawText(line, 0f, y, strokePaint)
                }
            }

            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.typeface = typeface
                textSize = textSizePx
                color = overlay.colorArgb.toInt()
                style = Paint.Style.FILL
                textAlign = Paint.Align.CENTER
                if (overlay.hasShadow) {
                    setShadowLayer(
                        textSizePx * 0.22f,
                        0f,
                        textSizePx * 0.08f,
                        Color.argb(180, 10, 6, 22)
                    )
                }
            }
            lines.forEachIndexed { idx, line ->
                val y = -totalHeight / 2f + lineHeight * (idx + 0.78f)
                canvas.drawText(line, 0f, y, fillPaint)
            }
            canvas.restore()
        }

        return out
    }

    fun renderCollage(
        context: Context,
        tiles: List<CollageTile>,
        layout: CollageLayout,
        borderPx: Float,
        cornerRadiusPx: Float,
        bgStartColor: Int,
        bgEndColor: Int,
        canvasSize: Int = 1200,
        tileBitmapsCache: Map<String, Bitmap> = emptyMap(),
        textOverlays: List<TextOverlay> = emptyList(),
        stickerOverlays: List<StickerOverlay> = emptyList()
    ): Bitmap {
        val out = Bitmap.createBitmap(canvasSize, canvasSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)

        // Background solid or gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, canvasSize.toFloat(), canvasSize.toFloat(),
                bgStartColor, bgEndColor, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, canvasSize.toFloat(), canvasSize.toFloat(), bgPaint)

        if (tiles.isEmpty()) return out

        val slots = computeCollageSlots(tiles.size, layout, canvasSize.toFloat(), borderPx)
        val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        tiles.forEachIndexed { idx, tile ->
            val rect = slots.getOrNull(idx) ?: return@forEachIndexed
            val bmp = tileBitmapsCache[tile.sourceUri]
                ?: loadBitmap(context, tile.sourceUri, 800)
                ?: return@forEachIndexed
            val path = Path().apply {
                addRoundRect(rect, cornerRadiusPx, cornerRadiusPx, Path.Direction.CW)
            }
            canvas.save()
            canvas.clipPath(path)
            drawCenterCropped(canvas, bmp, rect, tile.panX, tile.panY, tile.zoom, bitmapPaint)
            canvas.restore()
        }

        return renderOverlays(context, out, textOverlays, stickerOverlays)
    }

    fun computeCollageSlots(
        count: Int,
        layout: CollageLayout,
        size: Float,
        gap: Float
    ): List<RectF> {
        if (count <= 0) return emptyList()
        val inner = size - gap * 2f
        val start = gap
        val slots = mutableListOf<RectF>()

        when {
            count == 1 -> slots.add(RectF(start, start, start + inner, start + inner))
            count == 2 && layout == CollageLayout.SPLIT_H -> {
                val h = (inner - gap) / 2f
                slots.add(RectF(start, start, start + inner, start + h))
                slots.add(RectF(start, start + h + gap, start + inner, start + inner))
            }
            count == 2 -> {
                val w = (inner - gap) / 2f
                slots.add(RectF(start, start, start + w, start + inner))
                slots.add(RectF(start + w + gap, start, start + inner, start + inner))
            }
            count == 3 && layout == CollageLayout.TRIO_COLS -> {
                val w = (inner - gap * 2f) / 3f
                repeat(3) { i ->
                    val l = start + i * (w + gap)
                    slots.add(RectF(l, start, l + w, start + inner))
                }
            }
            count == 3 && layout != CollageLayout.FILMSTRIP -> {
                val topH = (inner - gap) * 0.54f
                val botH = inner - gap - topH
                val halfW = (inner - gap) / 2f
                slots.add(RectF(start, start, start + inner, start + topH))
                slots.add(RectF(start, start + topH + gap, start + halfW, start + topH + gap + botH))
                slots.add(RectF(start + halfW + gap, start + topH + gap, start + inner, start + topH + gap + botH))
            }
            count == 4 && layout == CollageLayout.MAGAZINE_4 -> {
                val leftW = (inner - gap) * 0.6f
                val rightW = inner - gap - leftW
                val cellH = (inner - gap * 2f) / 3f
                slots.add(RectF(start, start, start + leftW, start + inner))
                repeat(3) { i ->
                    val t = start + i * (cellH + gap)
                    slots.add(RectF(start + leftW + gap, t, start + inner, t + cellH))
                }
            }
            count == 5 && layout == CollageLayout.MOSAIC_5 -> {
                val topH = (inner - gap) * 0.52f
                val botH = inner - gap - topH
                val w2 = (inner - gap) / 2f
                val w3 = (inner - gap * 2f) / 3f
                repeat(2) { i ->
                    val l = start + i * (w2 + gap)
                    slots.add(RectF(l, start, l + w2, start + topH))
                }
                repeat(3) { i ->
                    val l = start + i * (w3 + gap)
                    slots.add(RectF(l, start + topH + gap, l + w3, start + topH + gap + botH))
                }
            }
            layout == CollageLayout.FILMSTRIP -> {
                val h = (inner - gap * (count - 1)) / count
                repeat(count) { i ->
                    val t = start + i * (h + gap)
                    slots.add(RectF(start, t, start + inner, t + h))
                }
            }
            layout == CollageLayout.FEATURE && count >= 3 -> {
                val topH = (inner - gap) * 0.55f
                val botH = inner - gap - topH
                val rest = count - 1
                val cols = ceil(sqrt(rest.toDouble())).toInt().coerceAtLeast(1)
                val rows = ceil(rest.toDouble() / cols).toInt().coerceAtLeast(1)
                val cw = (inner - gap * (cols - 1)) / cols
                val ch = (botH - gap * (rows - 1)) / rows
                slots.add(RectF(start, start, start + inner, start + topH))
                for (i in 0 until rest) {
                    val r = i / cols
                    val c = i % cols
                    val l = start + c * (cw + gap)
                    val t = start + topH + gap + r * (ch + gap)
                    slots.add(RectF(l, t, l + cw, t + ch))
                }
            }
            else -> {
                // Smart balanced dynamic grid for 2..12 photos
                val cols = when {
                    count <= 4 -> 2
                    count <= 9 -> 3
                    else -> 4
                }
                val rows = ceil(count.toDouble() / cols).toInt()
                val cellH = (inner - gap * (rows - 1)) / rows
                var placed = 0
                for (r in 0 until rows) {
                    val itemsInRow = if (r == rows - 1) count - placed else cols
                    val cellW = (inner - gap * (itemsInRow - 1)) / itemsInRow
                    val t = start + r * (cellH + gap)
                    for (c in 0 until itemsInRow) {
                        val l = start + c * (cellW + gap)
                        slots.add(RectF(l, t, l + cellW, t + cellH))
                        placed++
                    }
                }
            }
        }
        return slots
    }

    private fun drawCenterCropped(
        canvas: Canvas,
        bmp: Bitmap,
        dest: RectF,
        panX: Float,
        panY: Float,
        zoom: Float,
        paint: Paint
    ) {
        val bw = bmp.width.toFloat()
        val bh = bmp.height.toFloat()
        val dw = dest.width()
        val dh = dest.height()
        val baseScale = max(dw / bw, dh / bh)
        val finalScale = baseScale * zoom.coerceIn(1f, 3f)
        val drawW = bw * finalScale
        val drawH = bh * finalScale
        val maxOffsetX = max(0f, (drawW - dw) / 2f)
        val maxOffsetY = max(0f, (drawH - dh) / 2f)
        val left = dest.centerX() - drawW / 2f + (panX.coerceIn(-1f, 1f) * maxOffsetX)
        val top = dest.centerY() - drawH / 2f + (panY.coerceIn(-1f, 1f) * maxOffsetY)
        canvas.drawBitmap(bmp, null, RectF(left, top, left + drawW, top + drawH), paint)
    }
}
