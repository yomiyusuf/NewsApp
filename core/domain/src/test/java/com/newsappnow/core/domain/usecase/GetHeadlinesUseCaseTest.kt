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

package com.newsappnow.core.domain.usecase

import app.cash.turbine.test
import com.newsappnow.core.model.common.test.MainDispatcherRule
import com.newsappnow.core.model.common.Result
import com.newsappnow.core.model.common.test.TestData
import com.newsappnow.core.data.repository.NewsRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class GetHeadlinesUseCaseTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val newsRepository = mockk<NewsRepository>()
    private val useCase = GetHeadlinesUseCase(newsRepository)

    @Test
    fun `should return success result when repository returns success`() = runTest {
        val sourceIds = setOf("source1", "source2")
        val testArticles = TestData.createArticleList(3)
        
        every { newsRepository.getHeadlines(sourceIds) } returns flowOf(Result.Success(testArticles))

        useCase(sourceIds).test {
            val result = awaitItem() as Result.Success
            assertEquals(testArticles, result.data)
            awaitComplete()
        }

        verify { newsRepository.getHeadlines(sourceIds) }
    }

    @Test
    fun `should return error result when repository returns error`() = runTest {
        val sourceIds = setOf("source1")
        val exception = Exception("Network error")
        
        every { newsRepository.getHeadlines(sourceIds) } returns flowOf(Result.Error(exception))

        useCase(sourceIds).test {
            val result = awaitItem() as Result.Error
            assertEquals(exception, result.exception)
            awaitComplete()
        }

        verify { newsRepository.getHeadlines(sourceIds) }
    }

    @Test
    fun `should return loading result when repository returns loading`() = runTest {
        val sourceIds = setOf("source1")
        
        every { newsRepository.getHeadlines(sourceIds) } returns flowOf(Result.Loading)

        useCase(sourceIds).test {
            val result = awaitItem()
            assertTrue(result is Result.Loading)
            awaitComplete()
        }

        verify { newsRepository.getHeadlines(sourceIds) }
    }

    @Test
    fun `should handle empty source ids`() = runTest {
        val emptySourceIds = emptySet<String>()
        
        every { newsRepository.getHeadlines(emptySourceIds) } returns flowOf(Result.Success(emptyList()))

        useCase(emptySourceIds).test {
            val result = awaitItem() as Result.Success
            assertTrue(result.data.isEmpty())
            awaitComplete()
        }

        verify { newsRepository.getHeadlines(emptySourceIds) }
    }

    @Test
    fun `should pass through multiple emissions from repository`() = runTest {
        val sourceIds = setOf("source1")
        val articles1 = TestData.createArticleList(2)
        val articles2 = TestData.createArticleList(3)
        
        every { newsRepository.getHeadlines(sourceIds) } returns flowOf(
            Result.Loading,
            Result.Success(articles1),
            Result.Success(articles2)
        )

        useCase(sourceIds).test {
            assertTrue(awaitItem() is Result.Loading)
            
            val result1 = awaitItem() as Result.Success
            assertEquals(articles1, result1.data)
            
            val result2 = awaitItem() as Result.Success
            assertEquals(articles2, result2.data)
            
            awaitComplete()
        }
    }
}