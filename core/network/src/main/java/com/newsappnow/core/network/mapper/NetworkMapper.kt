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

package com.newsappnow.core.network.mapper

import com.newsappnow.core.model.Article
import com.newsappnow.core.model.Source
import com.newsappnow.core.network.dto.ArticleDto
import com.newsappnow.core.network.dto.SourceDto
import java.time.Instant
import java.time.format.DateTimeParseException

/**
 * Maps network DTOs to domain models
 */
fun SourceDto.toDomain(): Source = Source(
    id = id,
    name = name,
    description = description,
    url = url,
    category = category,
    language = language,
    country = country
)

fun ArticleDto.toDomain(): Article = Article(
    url = url,
    title = title,
    description = description,
    author = author,
    sourceName = source.name,
    thumbnailUrl = urlToImage,
    publishedAt = parsePublishedAt(publishedAt),
    isSaved = false
)

private fun parsePublishedAt(publishedAt: String): Instant {
    return try {
        Instant.parse(publishedAt)
    } catch (e: DateTimeParseException) {
        // Fallback to current time if parsing fails
        Instant.now()
    }
}