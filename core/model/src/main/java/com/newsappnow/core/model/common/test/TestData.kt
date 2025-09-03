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

package com.newsappnow.core.model.common.test

import com.newsappnow.core.model.Article
import com.newsappnow.core.model.Source
import java.time.Instant

/**
 * Factory for creating test data objects
 */
object TestData {

    fun createArticle(
        url: String = "https://example.com/article1",
        title: String = "Test Article Title",
        description: String = "Test article description",
        author: String = "Test Author",
        sourceName: String = "Test Source",
        thumbnailUrl: String = "https://example.com/image.jpg",
        publishedAt: Instant = Instant.now(),
        isSaved: Boolean = false
    ) = Article(
        url = url,
        title = title,
        description = description,
        author = author,
        sourceName = sourceName,
        thumbnailUrl = thumbnailUrl,
        publishedAt = publishedAt,
        isSaved = isSaved
    )

    fun createSource(
        id: String = "test-source",
        name: String = "Test Source",
        description: String = "Test source description",
        url: String = "https://testsource.com",
        category: String = "technology",
        language: String = "en",
        country: String = "us"
    ) = Source(
        id = id,
        name = name,
        description = description,
        url = url,
        category = category,
        language = language,
        country = country
    )

    fun createArticleList(count: Int = 3): List<Article> {
        return (1..count).map { index ->
            createArticle(
                url = "https://example.com/article$index",
                title = "Test Article $index",
                author = "Author $index"
            )
        }
    }

    fun createSourceList(count: Int = 3): List<Source> {
        return (1..count).map { index ->
            createSource(
                id = "source-$index",
                name = "Source $index"
            )
        }
    }
}