package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val rating: Float,
    val downloads: String,
    val size: String,
    val description: String,
    val tagline: String,
    val safetyScore: Int,
    val pigeonMessage: String,
    val status: String, // IDLE, DOWNLOADING, SCANNING, EXTRACTING, INSTALLED
    val downloadProgress: Float,
    val localDownloadCount: Int = 0,
    val arcadeHighScore: Int = 0,
    val isFavorite: Boolean = false
)

@Entity(tableName = "security_logs")
data class SecurityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val gameId: String,
    val gameTitle: String,
    val timestamp: Long,
    val checkName: String,
    val isSafe: Boolean,
    val detail: String
)
