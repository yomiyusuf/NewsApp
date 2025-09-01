/*
 * Copyright 2020 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.newsappnow.core.database.mapper

import com.newsappnow.core.database.entity.ArticleEntity
import com.newsappnow.core.model.Article
import java.time.Instant

/**
 * Maps between domain models and database entities
 */
fun Article.toEntity(): ArticleEntity = ArticleEntity(
    url = url,
    title = title,
    description = description,
    author = author,
    sourceName = sourceName,
    thumbnailUrl = thumbnailUrl,
    publishedAt = publishedAt.toEpochMilli()
)

fun ArticleEntity.toDomain(): Article = Article(
    url = url,
    title = title,
    description = description,
    author = author,
    sourceName = sourceName,
    thumbnailUrl = thumbnailUrl,
    publishedAt = Instant.ofEpochMilli(publishedAt),
    isSaved = true // Articles from database are always saved
)