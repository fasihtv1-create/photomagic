package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val type: String, // "EDIT", "COLLAGE", "AI"
    val originalPath: String,
    val previewPath: String,
    val filterName: String = "Original",
    val isFavorite: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
