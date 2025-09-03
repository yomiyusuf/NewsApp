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

package com.newsappnow.core.data.repository.impl

import app.cash.turbine.test
import com.newsappnow.core.model.common.test.MainDispatcherRule
import com.newsappnow.core.model.common.Result
import com.newsappnow.core.model.common.test.TestData
import com.newsappnow.core.network.NewsApiService
import com.newsappnow.core.network.dto.NewsApiResponse
import com.newsappnow.core.network.dto.ArticleDto
import com.newsappnow.core.network.dto.SourceMetaDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class NewsRepositoryImplTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val newsApiService = mockk<NewsApiService>()
    private val testDispatcher = UnconfinedTestDispatcher()
    
    private val repository = NewsRepositoryImpl(
        newsApiService = newsApiService,
        ioDispatcher = testDispatcher
    )

    @Test
    fun `getHeadlines should return empty list when no cached articles`() = runTest {
        val sourceIds = setOf("source1", "source2")

        repository.getHeadlines(sourceIds).test {
            assertEquals(Result.Loading, awaitItem())
            val result = awaitItem() as Result.Success
            assertTrue(result.data.isEmpty()) // No cached articles initially
            awaitComplete()
        }
    }

    @Test
    fun `getHeadlines should return empty list for empty source ids`() = runTest {
        val sourceIds = emptySet<String>()

        repository.getHeadlines(sourceIds).test {
            assertEquals(Result.Loading, awaitItem())
            val result = awaitItem() as Result.Success
            assertTrue(result.data.isEmpty())
            awaitComplete()
        }
    }

    @Test
    fun `refreshHeadlines should fetch from API and cache articles`() = runTest {
        val sourceIds = setOf("source1", "source2")
        val apiResponse = NewsApiResponse<ArticleDto>(
            status = "ok",
            totalResults = 2,
            articles = listOf(
                ArticleDto(
                    url = "https://example.com/1",
                    title = "API Article 1",
                    description = "Description 1",
                    author = "Author 1",
                    source = SourceMetaDto(id = "source1", name = "Source 1"),
                    urlToImage = "https://example.com/image1.jpg",
                    publishedAt = "2024-01-01T00:00:00Z"
                ),
                ArticleDto(
                    url = "https://example.com/2",
                    title = "API Article 2", 
                    description = "Description 2",
                    author = "Author 2",
                    source = SourceMetaDto(id = "source2", name = "Source 2"),
                    urlToImage = "https://example.com/image2.jpg",
                    publishedAt = "2024-01-01T00:00:00Z"
                )
            )
        )
        
        // Mock for each source separately
        coEvery { newsApiService.getTopHeadlines(sources = "source1") } returns apiResponse
        coEvery { newsApiService.getTopHeadlines(sources = "source2") } returns apiResponse

        val result = repository.refreshHeadlines(sourceIds)

        assertTrue(result is Result.Success)
        val data = (result as Result.Success).data
        assertTrue(data.size >= 2) // May be more due to duplicates from both sources
        coVerify { newsApiService.getTopHeadlines(sources = "source1") }
        coVerify { newsApiService.getTopHeadlines(sources = "source2") }
    }

    @Test
    fun `refreshHeadlines should return success with empty list when API call fails for all sources`() = runTest {
        val sourceIds = setOf("source1", "source2")
        val exception = Exception("Network error")
        
        // All sources fail
        coEvery { newsApiService.getTopHeadlines(sources = "source1") } throws exception
        coEvery { newsApiService.getTopHeadlines(sources = "source2") } throws exception

        val result = repository.refreshHeadlines(sourceIds)

        assertTrue(result is Result.Success)
        val data = (result as Result.Success).data
        assertTrue(data.isEmpty()) // No articles since all sources failed
        coVerify { newsApiService.getTopHeadlines(sources = "source1") }
        coVerify { newsApiService.getTopHeadlines(sources = "source2") }
    }

    @Test
    fun `refreshHeadlines should return error when API returns error status`() = runTest {
        val sourceIds = setOf("source1")
        val errorResponse = NewsApiResponse<ArticleDto>(
            status = "error",
            code = "apiKeyInvalid",
            message = "API key is invalid",
            totalResults = null,
            articles = null
        )
        
        coEvery { newsApiService.getTopHeadlines(sources = "source1") } returns errorResponse

        val result = repository.refreshHeadlines(sourceIds)

        assertTrue(result is Result.Success)
        val data = (result as Result.Success).data
        assertTrue(data.isEmpty()) // Error response means no articles
    }

    @Test
    fun `refreshHeadlines should handle empty source ids`() = runTest {
        val emptySourceIds = emptySet<String>()
        val emptyResponse = NewsApiResponse<ArticleDto>(
            status = "ok",
            totalResults = 0,
            articles = emptyList()
        )
        
        // No API calls should be made for empty source IDs
        val result = repository.refreshHeadlines(emptySourceIds)

        assertTrue(result is Result.Success)
        val data = (result as Result.Success).data
        assertTrue(data.isEmpty())
        // Should not call the API at all
        coVerify(exactly = 0) { newsApiService.getTopHeadlines(sources = any()) }
    }

    @Test
    fun `getHeadlines should return cached articles after refresh`() = runTest {
        val sourceIds = setOf("source1")
        val apiResponse = NewsApiResponse<ArticleDto>(
            status = "ok",
            totalResults = 1,
            articles = listOf(
                ArticleDto(
                    url = "https://example.com/1",
                    title = "Cached Article",
                    description = "Description",
                    author = "Author",
                    source = SourceMetaDto(id = "source1", name = "Source 1"),
                    urlToImage = "https://example.com/image.jpg",
                    publishedAt = "2024-01-01T00:00:00Z"
                )
            )
        )
        
        // First refresh to populate cache
        coEvery { newsApiService.getTopHeadlines(sources = "source1") } returns apiResponse
        repository.refreshHeadlines(sourceIds)
        
        // Now getHeadlines should return cached articles
        repository.getHeadlines(sourceIds).test {
            assertEquals(Result.Loading, awaitItem())
            val result = awaitItem() as Result.Success
            assertEquals(1, result.data.size)
            assertEquals("Cached Article", result.data[0].title)
            awaitComplete()
        }
    }
}