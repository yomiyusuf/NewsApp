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

package com.newsappnow.feature.sources

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import app.cash.turbine.test
import com.newsappnow.core.model.common.test.MainDispatcherRule
import com.newsappnow.core.model.common.Result
import com.newsappnow.core.model.common.test.TestData
import com.newsappnow.core.data.repository.SourcesRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SourcesViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val sourcesRepository = mockk<SourcesRepository>()
    private lateinit var viewModel: SourcesViewModel

    @Before
    fun setup() {
        every { sourcesRepository.getSelectedSourceIds() } returns flowOf(emptySet())
        coEvery { sourcesRepository.updateSelectedSources(any()) } returns Unit
        coEvery { sourcesRepository.refreshSources() } returns Result.Success(emptyList())
    }

    @Test
    fun `initial state should show loading`() = runTest {
        every { sourcesRepository.getAvailableSources() } returns flowOf(Result.Loading)

        viewModel = SourcesViewModel(sourcesRepository)

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.isLoading)
        }
    }

    @Test
    fun `when sources loaded successfully should show sources`() = runTest {
        val testSources = TestData.createSourceList(3)
        every { sourcesRepository.getAvailableSources() } returns flowOf(Result.Success(testSources))

        viewModel = SourcesViewModel(sourcesRepository)

        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.isLoading)
            assertEquals(testSources.size, state.sources.size)
            assertEquals(testSources[0].name, state.sources[0].name)
        }
    }

    @Test
    fun `when error occurs should show error message`() = runTest {
        val errorMessage = "Network error"
        every { sourcesRepository.getAvailableSources() } returns flowOf(Result.Error(Exception(errorMessage)))

        viewModel = SourcesViewModel(sourcesRepository)

        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.isLoading)
            assertEquals(errorMessage, state.errorMessage)
        }
    }

    @Test
    fun `should show selected sources correctly`() = runTest {
        val testSources = TestData.createSourceList(3)
        val selectedSourceIds = setOf("source-1", "source-3")
        
        every { sourcesRepository.getAvailableSources() } returns flowOf(Result.Success(testSources))
        every { sourcesRepository.getSelectedSourceIds() } returns flowOf(selectedSourceIds)

        viewModel = SourcesViewModel(sourcesRepository)

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(selectedSourceIds, state.selectedSourceIds)
        }
    }

    @Test
    fun `toggleSource should add source when not selected`() = runTest {
        val currentSelected = setOf("source-1")
        val sourceToAdd = "source-2"
        
        every { sourcesRepository.getAvailableSources() } returns flowOf(Result.Success(emptyList()))
        every { sourcesRepository.getSelectedSourceIds() } returns flowOf(currentSelected)

        viewModel = SourcesViewModel(sourcesRepository)

        viewModel.uiState.test {
            awaitItem() // Initial state
            
            viewModel.toggleSource(sourceToAdd)
            
            coVerify { sourcesRepository.updateSelectedSources(setOf("source-1", "source-2")) }
        }
    }

    @Test
    fun `toggleSource should remove source when already selected`() = runTest {
        val currentSelected = setOf("source-1", "source-2")
        val sourceToRemove = "source-1"
        
        every { sourcesRepository.getAvailableSources() } returns flowOf(Result.Success(emptyList()))
        every { sourcesRepository.getSelectedSourceIds() } returns flowOf(currentSelected)

        viewModel = SourcesViewModel(sourcesRepository)

        viewModel.uiState.test {
            awaitItem() // Initial state
            
            viewModel.toggleSource(sourceToRemove)
            
            coVerify { sourcesRepository.updateSelectedSources(setOf("source-2")) }
        }
    }

    @Test
    fun `refresh should call repository refresh`() = runTest {
        every { sourcesRepository.getAvailableSources() } returns flowOf(Result.Success(emptyList()))

        viewModel = SourcesViewModel(sourcesRepository)
        viewModel.refresh()

        coVerify { sourcesRepository.refreshSources() }
    }

    @Test
    fun `should handle empty source list`() = runTest {
        every { sourcesRepository.getAvailableSources() } returns flowOf(Result.Success(emptyList()))

        viewModel = SourcesViewModel(sourcesRepository)

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.sources.isEmpty())
            assertFalse(state.isLoading)
        }
    }
}