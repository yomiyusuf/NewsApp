package com.newsappnow.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_articles")
data class ArticleEntity(
    @PrimaryKey
    val url: String,
    val title: String,
    val description: String?,
    val author: String?,
    @ColumnInfo(name = "source_name")
    val sourceName: String,
    @ColumnInfo(name = "thumbnail_url")
    val thumbnailUrl: String?,
    @ColumnInfo(name = "published_at")
    val publishedAt: Long
)