package com.example.data.repository

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.local.ProjectDao
import com.example.data.local.ProjectEntity
import com.example.data.model.ExportFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProjectRepository(
    private val context: Context,
    private val projectDao: ProjectDao
) {
    val allProjects: Flow<List<ProjectEntity>> = projectDao.observeAllProjects()
    val favorites: Flow<List<ProjectEntity>> = projectDao.observeFavorites()

    private val projectsDir: File
        get() = File(context.filesDir, "projects").apply { if (!exists()) mkdirs() }

    private val exportsCacheDir: File
        get() = File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }

    suspend fun saveBitmapToProjectStorage(bitmap: Bitmap, prefix: String): File =
        withContext(Dispatchers.IO) {
            val file = File(projectsDir, "${prefix}_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            file
        }

    suspend fun saveProject(
        title: String,
        type: String,
        originalPath: String,
        previewBitmap: Bitmap,
        filterName: String,
        existingId: Long? = null
    ): Long = withContext(Dispatchers.IO) {
        val previewFile = saveBitmapToProjectStorage(previewBitmap, "pm_preview")
        if (existingId != null && existingId > 0L) {
            projectDao.updatePreview(existingId, previewFile.absolutePath, filterName)
            existingId
        } else {
            projectDao.insertProject(
                ProjectEntity(
                    title = title,
                    type = type,
                    originalPath = originalPath,
                    previewPath = previewFile.absolutePath,
                    filterName = filterName
                )
            )
        }
    }

    suspend fun renameProject(id: Long, newTitle: String) {
        val clean = newTitle.trim()
        if (clean.isNotEmpty()) {
            projectDao.renameProject(id, clean)
        }
    }

    suspend fun toggleFavorite(id: Long, isFavorite: Boolean) {
        projectDao.setFavorite(id, isFavorite)
    }

    suspend fun deleteProject(project: ProjectEntity) = withContext(Dispatchers.IO) {
        projectDao.deleteById(project.id)
        try {
            if (project.previewPath.startsWith(projectsDir.absolutePath)) {
                File(project.previewPath).delete()
            }
        } catch (_: Exception) {
        }
    }

    suspend fun exportToGallery(
        bitmap: Bitmap,
        format: ExportFormat,
        quality: Int
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val fileName = "PhotoMagic_$stamp.${format.extension}"
            val compressFormat = if (format == ExportFormat.PNG) {
                Bitmap.CompressFormat.PNG
            } else {
                Bitmap.CompressFormat.JPEG
            }
            val safeQuality = quality.coerceIn(50, 100)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, format.mimeType)
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/PhotoMagic")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: throw IllegalStateException("Could not create MediaStore gallery entry.")
                resolver.openOutputStream(uri)?.use { out ->
                    if (!bitmap.compress(compressFormat, safeQuality, out)) {
                        throw IllegalStateException("Failed to encode image.")
                    }
                } ?: throw IllegalStateException("Could not open gallery output stream.")
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                uri
            } else {
                val picturesDir = File(
                    context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                    "PhotoMagic"
                ).apply { if (!exists()) mkdirs() }
                val file = File(picturesDir, fileName)
                FileOutputStream(file).use { out ->
                    bitmap.compress(compressFormat, safeQuality, out)
                }
                MediaScannerConnection.scanFile(
                    context,
                    arrayOf(file.absolutePath),
                    arrayOf(format.mimeType),
                    null
                )
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            }
        }
    }

    suspend fun createShareUri(
        bitmap: Bitmap,
        format: ExportFormat,
        quality: Int
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(exportsCacheDir, "share_${System.currentTimeMillis()}.${format.extension}")
            val compressFormat = if (format == ExportFormat.PNG) {
                Bitmap.CompressFormat.PNG
            } else {
                Bitmap.CompressFormat.JPEG
            }
            FileOutputStream(file).use { out ->
                bitmap.compress(compressFormat, quality.coerceIn(50, 100), out)
            }
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }
    }

    fun launchShareIntent(uri: Uri, mimeType: String, targetPackage: String? = null) {
        val baseIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (!targetPackage.isNullOrBlank()) {
                `package` = targetPackage
            }
        }
        val chooser = if (targetPackage != null && baseIntent.resolveActivity(context.packageManager) != null) {
            baseIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } else {
            Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = mimeType
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                },
                "Share with PhotoMagic"
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
