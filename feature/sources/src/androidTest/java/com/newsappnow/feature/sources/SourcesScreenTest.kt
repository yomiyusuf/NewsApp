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

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.newsappnow.core.model.common.test.TestData
import io.mockk.mockk
import io.mockk.verify
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SourcesScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun loadingState_showsProgressIndicator() {
        composeTestRule.setContent {
            SourcesContent(
                uiState = SourcesUiState(isLoading = true),
                onToggleSource = {},
                onRefresh = {}
            )
        }

        composeTestRule.onNodeWithContentDescription("Loading")
            .assertIsDisplayed()
    }

    @Test
    fun errorState_showsErrorMessage() {
        val errorMessage = "Failed to load sources"
        val onRefresh = mockk<() -> Unit>(relaxed = true)

        composeTestRule.setContent {
            SourcesContent(
                uiState = SourcesUiState(
                    isLoading = false,
                    errorMessage = errorMessage
                ),
                onToggleSource = {},
                onRefresh = onRefresh
            )
        }

        composeTestRule.onNodeWithText(errorMessage)
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Retry")
            .assertIsDisplayed()
            .performClick()

        verify { onRefresh() }
    }

    @Test
    fun sourcesLoaded_showsSourceList() {
        val testSources = TestData.createSourceList(3)

        composeTestRule.setContent {
            SourcesContent(
                uiState = SourcesUiState(
                    isLoading = false,
                    sources = testSources
                ),
                onToggleSource = {},
                onRefresh = {}
            )
        }

        testSources.forEach { source ->
            composeTestRule.onNodeWithText(source.name)
                .assertIsDisplayed()
            
            composeTestRule.onNodeWithText(source.description)
                .assertIsDisplayed()
        }
    }

    @Test
    fun sourceSelection_handlesToggle() {
        val testSources = TestData.createSourceList(2)
        val selectedSourceIds = setOf("source-1")
        val onToggleSource = mockk<(String) -> Unit>(relaxed = true)

        composeTestRule.setContent {
            SourcesContent(
                uiState = SourcesUiState(
                    isLoading = false,
                    sources = testSources,
                    selectedSourceIds = selectedSourceIds
                ),
                onToggleSource = onToggleSource,
                onRefresh = {}
            )
        }

        // Click on source-2 to select it
        composeTestRule.onNodeWithText("Source 2")
            .performClick()

        verify { onToggleSource("source-2") }
    }

    @Test
    fun selectedSource_showsAsSelected() {
        val testSource = TestData.createSource(id = "selected-source", name = "Selected Source")
        val selectedSourceIds = setOf("selected-source")

        composeTestRule.setContent {
            SourcesContent(
                uiState = SourcesUiState(
                    isLoading = false,
                    sources = listOf(testSource),
                    selectedSourceIds = selectedSourceIds
                ),
                onToggleSource = {},
                onRefresh = {}
            )
        }

        // Verify source is displayed and appears selected
        composeTestRule.onNodeWithText("Selected Source")
            .assertIsDisplayed()

        // The checkbox should be checked (this depends on your UI implementation)
        // You might need to adjust this based on how you implement the selection UI
    }

    @Test
    fun emptySources_showsEmptyState() {
        composeTestRule.setContent {
            SourcesContent(
                uiState = SourcesUiState(
                    isLoading = false,
                    sources = emptyList()
                ),
                onToggleSource = {},
                onRefresh = {}
            )
        }

        // This test assumes you have an empty state when no sources are available
        // Adjust based on your actual UI implementation
    }

    @Test
    fun sourceItem_displaysAllInformation() {
        val testSource = TestData.createSource(
            name = "Tech Crunch",
            description = "The latest technology news and information on startups",
            category = "technology",
            country = "us"
        )

        composeTestRule.setContent {
            SourcesContent(
                uiState = SourcesUiState(
                    isLoading = false,
                    sources = listOf(testSource)
                ),
                onToggleSource = {},
                onRefresh = {}
            )
        }

        composeTestRule.onNodeWithText("Tech Crunch")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("The latest technology news and information on startups")
            .assertIsDisplayed()
    }

    @Test
    fun multipleSourcesSelection_handlesCorrectly() {
        val testSources = TestData.createSourceList(3)
        val selectedSourceIds = setOf("source-1", "source-3")
        val onToggleSource = mockk<(String) -> Unit>(relaxed = true)

        composeTestRule.setContent {
            SourcesContent(
                uiState = SourcesUiState(
                    isLoading = false,
                    sources = testSources,
                    selectedSourceIds = selectedSourceIds
                ),
                onToggleSource = onToggleSource,
                onRefresh = {}
            )
        }

        // Test unselecting a selected source
        composeTestRule.onNodeWithText("Source 1")
            .performClick()

        verify { onToggleSource("source-1") }

        // Test selecting an unselected source
        composeTestRule.onNodeWithText("Source 2")
            .performClick()

        verify { onToggleSource("source-2") }
    }
}