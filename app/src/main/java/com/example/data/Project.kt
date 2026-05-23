package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class Project(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val type: String, // "CANVAS", "DOC", "SHEET"
    val data: String, // Stringified JSON representation of states
    val thumbnail: String, // Icon/Asset category identifier
    val updatedAt: Long = System.currentTimeMillis()
)
