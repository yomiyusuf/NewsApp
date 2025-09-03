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
import com.newsappnow.core.model.common.test.MainDispatcherRule
import com.newsappnow.core.model.common.test.TestData
import com.newsappnow.core.data.repository.SavedRepository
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

    private val savedRepository = mockk<SavedRepository>()
    private lateinit var viewModel: SavedViewModel

    @Before
    fun setup() {
        coEvery { savedRepository.unsaveArticle(any()) } returns Unit
        coEvery { savedRepository.deleteAllSaved() } returns Unit
    }

    @Test
    fun `should emit saved articles from repository`() = runTest {
        val testArticles = TestData.createArticleList(3).map { it.copy(isSaved = true) }
        every { savedRepository.getSavedArticles() } returns flowOf(testArticles)

        viewModel = SavedViewModel(savedRepository)

        viewModel.uiState.test {
            val state = awaitItem() as SavedUiState.Content
            assertEquals(testArticles.size, state.articles.size)
            assertTrue(state.articles.all { it.isSaved })
        }
    }

    @Test
    fun `should emit empty state when no saved articles`() = runTest {
        every { savedRepository.getSavedArticles() } returns flowOf(emptyList())

        viewModel = SavedViewModel(savedRepository)

        viewModel.uiState.test {
            assertEquals(SavedUiState.Empty, awaitItem())
        }
    }

    @Test
    fun `deleteArticle should call repository unsaveArticle`() = runTest {
        val testArticle = TestData.createArticle(isSaved = true)
        every { savedRepository.getSavedArticles() } returns flowOf(emptyList())

        viewModel = SavedViewModel(savedRepository)
        viewModel.deleteArticle(testArticle)

        coVerify { savedRepository.unsaveArticle(testArticle.url) }
    }

    @Test
    fun `should handle updates to saved articles flow`() = runTest {
        val initialArticles = TestData.createArticleList(2).map { it.copy(isSaved = true) }
        
        every { savedRepository.getSavedArticles() } returns flowOf(initialArticles)

        viewModel = SavedViewModel(savedRepository)

        viewModel.uiState.test {
            val state = awaitItem() as SavedUiState.Content
            assertEquals(2, state.articles.size)
            assertTrue(state.articles.all { it.isSaved })
        }
    }

    @Test
    fun `deleteAll should call repository deleteAllSaved`() = runTest {
        every { savedRepository.getSavedArticles() } returns flowOf(emptyList())

        viewModel = SavedViewModel(savedRepository)
        viewModel.deleteAll()

        coVerify { savedRepository.deleteAllSaved() }
    }
}