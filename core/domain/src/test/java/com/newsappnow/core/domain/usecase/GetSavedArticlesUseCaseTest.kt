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
import com.newsappnow.core.model.common.test.TestData
import com.newsappnow.core.data.repository.SavedRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class GetSavedArticlesUseCaseTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val savedRepository = mockk<SavedRepository>()
    private val useCase = GetSavedArticlesUseCase(savedRepository)

    @Test
    fun `should return saved articles from repository`() = runTest {
        val savedArticles = TestData.createArticleList(3).map { it.copy(isSaved = true) }
        every { savedRepository.getSavedArticles() } returns flowOf(savedArticles)

        useCase().test {
            val articles = awaitItem()
            assertEquals(savedArticles.size, articles.size)
            assertTrue(articles.all { it.isSaved })
            awaitComplete()
        }

        verify { savedRepository.getSavedArticles() }
    }

    @Test
    fun `should return empty list when no saved articles`() = runTest {
        every { savedRepository.getSavedArticles() } returns flowOf(emptyList())

        useCase().test {
            val articles = awaitItem()
            assertTrue(articles.isEmpty())
            awaitComplete()
        }

        verify { savedRepository.getSavedArticles() }
    }

    @Test
    fun `should handle multiple emissions from repository`() = runTest {
        val initialArticles = TestData.createArticleList(2).map { it.copy(isSaved = true) }
        val updatedArticles = TestData.createArticleList(1).map { it.copy(isSaved = true) }
        
        every { savedRepository.getSavedArticles() } returns flowOf(initialArticles, updatedArticles)

        useCase().test {
            val first = awaitItem()
            assertEquals(2, first.size)
            
            val second = awaitItem()
            assertEquals(1, second.size)
            
            awaitComplete()
        }

        verify { savedRepository.getSavedArticles() }
    }
}