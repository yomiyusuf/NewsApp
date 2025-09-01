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

package com.newsappnow.feature.saved

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import app.cash.turbine.test
import com.newsappnow.core.common.MainDispatcherRule
import com.newsappnow.core.common.TestData
import com.newsappnow.core.domain.usecase.GetSavedArticlesUseCase
import com.newsappnow.core.domain.usecase.UnsaveArticleUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SavedViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val getSavedArticlesUseCase = mockk<GetSavedArticlesUseCase>()
    private val unsaveArticleUseCase = mockk<UnsaveArticleUseCase>()
    private lateinit var viewModel: SavedViewModel

    @Before
    fun setup() {
        coEvery { unsaveArticleUseCase(any()) } returns Unit
    }

    @Test
    fun `should emit saved articles from use case`() = runTest {
        val testArticles = TestData.createArticleList(3).map { it.copy(isSaved = true) }
        every { getSavedArticlesUseCase() } returns flowOf(testArticles)

        viewModel = SavedViewModel(getSavedArticlesUseCase, unsaveArticleUseCase)

        viewModel.savedArticles.test {
            val articles = awaitItem()
            assertEquals(testArticles.size, articles.size)
            assertTrue(articles.all { it.isSaved })
        }
    }

    @Test
    fun `should emit empty list when no saved articles`() = runTest {
        every { getSavedArticlesUseCase() } returns flowOf(emptyList())

        viewModel = SavedViewModel(getSavedArticlesUseCase, unsaveArticleUseCase)

        viewModel.savedArticles.test {
            val articles = awaitItem()
            assertTrue(articles.isEmpty())
        }
    }

    @Test
    fun `removeFromSaved should call unsave use case`() = runTest {
        val testArticle = TestData.createArticle(isSaved = true)
        every { getSavedArticlesUseCase() } returns flowOf(emptyList())

        viewModel = SavedViewModel(getSavedArticlesUseCase, unsaveArticleUseCase)
        viewModel.removeFromSaved(testArticle)

        coVerify { unsaveArticleUseCase(testArticle.url) }
    }

    @Test
    fun `should handle updates to saved articles flow`() = runTest {
        val initialArticles = TestData.createArticleList(2).map { it.copy(isSaved = true) }
        val updatedArticles = TestData.createArticleList(1).map { it.copy(isSaved = true) }
        
        every { getSavedArticlesUseCase() } returns flowOf(initialArticles, updatedArticles)

        viewModel = SavedViewModel(getSavedArticlesUseCase, unsaveArticleUseCase)

        viewModel.savedArticles.test {
            val first = awaitItem()
            assertEquals(2, first.size)
            
            val second = awaitItem()
            assertEquals(1, second.size)
        }
    }
}