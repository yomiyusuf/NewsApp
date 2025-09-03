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

package com.newsappnow.feature.headlines

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import app.cash.turbine.test
import com.newsappnow.core.model.common.test.MainDispatcherRule
import com.newsappnow.core.model.common.Result
import com.newsappnow.core.model.common.test.TestData
import com.newsappnow.core.domain.usecase.GetHeadlinesUseCase
import com.newsappnow.core.domain.usecase.GetSavedArticlesUseCase
import com.newsappnow.core.domain.usecase.GetSelectedSourcesUseCase
import com.newsappnow.core.domain.usecase.RefreshHeadlinesUseCase
import com.newsappnow.core.domain.usecase.SaveArticleUseCase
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

class HeadlinesViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val getHeadlinesUseCase = mockk<GetHeadlinesUseCase>()
    private val getSelectedSourcesUseCase = mockk<GetSelectedSourcesUseCase>()
    private val getSavedArticlesUseCase = mockk<GetSavedArticlesUseCase>()
    private val refreshHeadlinesUseCase = mockk<RefreshHeadlinesUseCase>()
    private val saveArticleUseCase = mockk<SaveArticleUseCase>()
    private val unsaveArticleUseCase = mockk<UnsaveArticleUseCase>()

    private lateinit var viewModel: HeadlinesViewModel

    @Before
    fun setup() {
        every { getSavedArticlesUseCase() } returns flowOf(emptyList())
        coEvery { saveArticleUseCase(any()) } returns Unit
        coEvery { unsaveArticleUseCase(any()) } returns Unit
        coEvery { refreshHeadlinesUseCase(any()) } returns Result.Success(emptyList())
    }

    @Test
    fun `initial state should be Loading`() = runTest {
        every { getSelectedSourcesUseCase() } returns flowOf(setOf("source1"))
        every { getHeadlinesUseCase(any()) } returns flowOf(Result.Loading)

        viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(HeadlinesUiState.Loading, awaitItem())
        }
    }

    @Test
    fun `when no sources selected should show NoSourcesSelected state`() = runTest {
        every { getSelectedSourcesUseCase() } returns flowOf(emptySet())

        viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(HeadlinesUiState.NoSourcesSelected, awaitItem())
        }
    }

    @Test
    fun `when articles loaded successfully should show Content state`() = runTest {
        val testArticles = TestData.createArticleList(3)
        every { getSelectedSourcesUseCase() } returns flowOf(setOf("source1"))
        every { getHeadlinesUseCase(any()) } returns flowOf(Result.Success(testArticles))

        viewModel = createViewModel()

        viewModel.uiState.test {
            val state = awaitItem() as HeadlinesUiState.Content
            assertEquals(testArticles.size, state.articles.size)
            assertEquals(testArticles[0].title, state.articles[0].title)
        }
    }

    @Test
    fun `when error occurs should show Error state`() = runTest {
        val errorMessage = "Network error"
        every { getSelectedSourcesUseCase() } returns flowOf(setOf("source1"))
        every { getHeadlinesUseCase(any()) } returns flowOf(Result.Error(Exception(errorMessage)))

        viewModel = createViewModel()

        viewModel.uiState.test {
            val state = awaitItem() as HeadlinesUiState.Error
            assertEquals(errorMessage, state.message)
        }
    }

    @Test
    fun `when sources selected but no articles should show empty Content state`() = runTest {
        every { getSelectedSourcesUseCase() } returns flowOf(setOf("source1"))
        every { getHeadlinesUseCase(any()) } returns flowOf(Result.Success(emptyList()))

        viewModel = createViewModel()

        viewModel.uiState.test {
            val state = awaitItem() as HeadlinesUiState.Content
            assertTrue(state.articles.isEmpty())
        }
    }

    @Test
    fun `refresh should call refresh use case with selected sources`() = runTest {
        every { getSelectedSourcesUseCase() } returns flowOf(setOf("source1", "source2"))
        every { getHeadlinesUseCase(any()) } returns flowOf(Result.Success(emptyList()))

        viewModel = createViewModel()
        viewModel.refresh()

        coVerify { refreshHeadlinesUseCase(setOf("source1", "source2")) }
    }

    @Test
    fun `toggleSave should save article when not saved`() = runTest {
        val article = TestData.createArticle(isSaved = false)
        every { getSelectedSourcesUseCase() } returns flowOf(setOf("source1"))
        every { getHeadlinesUseCase(any()) } returns flowOf(Result.Success(emptyList()))

        viewModel = createViewModel()
        viewModel.toggleSave(article)

        coVerify { saveArticleUseCase(article) }
    }

    @Test
    fun `toggleSave should unsave article when saved`() = runTest {
        val article = TestData.createArticle(isSaved = true)
        every { getSelectedSourcesUseCase() } returns flowOf(setOf("source1"))
        every { getHeadlinesUseCase(any()) } returns flowOf(Result.Success(emptyList()))

        viewModel = createViewModel()
        viewModel.toggleSave(article)

        coVerify { unsaveArticleUseCase(article.url) }
    }

    @Test
    fun `articles should be marked as saved based on saved articles flow`() = runTest {
        val testArticle = TestData.createArticle(url = "https://example.com/1")
        val savedArticles = listOf(testArticle.copy(isSaved = true))
        
        every { getSelectedSourcesUseCase() } returns flowOf(setOf("source1"))
        every { getHeadlinesUseCase(any()) } returns flowOf(Result.Success(listOf(testArticle)))
        every { getSavedArticlesUseCase() } returns flowOf(savedArticles)

        viewModel = createViewModel()

        viewModel.uiState.test {
            val state = awaitItem() as HeadlinesUiState.Content
            assertTrue(state.articles[0].isSaved)
        }
    }

    private fun createViewModel() = HeadlinesViewModel(
        getHeadlinesUseCase = getHeadlinesUseCase,
        getSelectedSourcesUseCase = getSelectedSourcesUseCase,
        getSavedArticlesUseCase = getSavedArticlesUseCase,
        refreshHeadlinesUseCase = refreshHeadlinesUseCase,
        saveArticleUseCase = saveArticleUseCase,
        unsaveArticleUseCase = unsaveArticleUseCase
    )
}