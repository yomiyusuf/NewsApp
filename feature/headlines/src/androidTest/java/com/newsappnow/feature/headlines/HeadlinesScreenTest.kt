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

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.newsappnow.core.model.common.test.TestData
import io.mockk.mockk
import io.mockk.verify
import io.mockk.MockKAnnotations
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HeadlinesScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun loadingState_showsProgressIndicator() {
        composeTestRule.setContent {
            HeadlinesContent(
                uiState = HeadlinesUiState.Loading,
                onArticleClick = {},
                onNavigateToSources = {},
                onSaveToggle = {},
                onRefresh = {},
                onPreviewStart = {},
                onPreviewEnd = {}
            )
        }

        composeTestRule.onNodeWithContentDescription("Loading")
            .assertIsDisplayed()
    }

    @Test
    fun noSourcesSelectedState_showsChooseSourcesButton() {
        val onNavigateToSources = mockk<() -> Unit>(relaxed = true)

        composeTestRule.setContent {
            HeadlinesContent(
                uiState = HeadlinesUiState.NoSourcesSelected,
                onArticleClick = {},
                onNavigateToSources = onNavigateToSources,
                onSaveToggle = {},
                onRefresh = {},
                onPreviewStart = {},
                onPreviewEnd = {}
            )
        }

        composeTestRule.onNodeWithText("No sources selected")
            .assertIsDisplayed()
            
        composeTestRule.onNodeWithText("Select news sources to see headlines here")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Choose Sources")
            .assertIsDisplayed()
            .performClick()

        verify { onNavigateToSources() }
    }

    @Test
    fun errorState_showsErrorMessage() {
        val errorMessage = "Network error occurred"
        val onRefresh = mockk<() -> Unit>(relaxed = true)

        composeTestRule.setContent {
            HeadlinesContent(
                uiState = HeadlinesUiState.Error(errorMessage),
                onArticleClick = {},
                onNavigateToSources = {},
                onSaveToggle = {},
                onRefresh = onRefresh,
                onPreviewStart = {},
                onPreviewEnd = {}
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
    fun contentState_withArticles_showsArticleList() {
        val testArticles = TestData.createArticleList(3)
        val onArticleClick = mockk<(String) -> Unit>(relaxed = true)

        composeTestRule.setContent {
            HeadlinesContent(
                uiState = HeadlinesUiState.Content(testArticles),
                onArticleClick = onArticleClick,
                onNavigateToSources = {},
                onSaveToggle = {},
                onRefresh = {},
                onPreviewStart = {},
                onPreviewEnd = {}
            )
        }

        // Check that articles are displayed
        testArticles.forEach { article ->
            composeTestRule.onNodeWithText(article.title)
                .assertIsDisplayed()
                
            article.description?.let { description ->
                composeTestRule.onNodeWithText(description)
                    .assertIsDisplayed()
            }
        }

        // Test article click
        composeTestRule.onNodeWithText(testArticles[0].title)
            .performClick()

        verify { onArticleClick(testArticles[0].url) }
    }

    @Test
    fun contentState_emptyArticles_showsEmptyState() {
        val onRefresh = mockk<() -> Unit>(relaxed = true)

        composeTestRule.setContent {
            HeadlinesContent(
                uiState = HeadlinesUiState.Content(emptyList()),
                onArticleClick = {},
                onNavigateToSources = {},
                onSaveToggle = {},
                onRefresh = onRefresh,
                onPreviewStart = {},
                onPreviewEnd = {}
            )
        }

        composeTestRule.onNodeWithText("No articles")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("No articles available from selected sources")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Refresh")
            .assertIsDisplayed()
            .performClick()

        verify { onRefresh() }
    }

    @Test
    fun articleItem_showsSaveButton() {
        val testArticle = TestData.createArticle(isSaved = false)
        val onSaveToggle = mockk<(com.newsappnow.core.model.Article) -> Unit>(relaxed = true)

        composeTestRule.setContent {
            HeadlinesContent(
                uiState = HeadlinesUiState.Content(listOf(testArticle)),
                onArticleClick = {},
                onNavigateToSources = {},
                onSaveToggle = onSaveToggle,
                onRefresh = {},
                onPreviewStart = {},
                onPreviewEnd = {}
            )
        }

        composeTestRule.onNodeWithContentDescription("Save article")
            .assertIsDisplayed()
            .performClick()

        verify { onSaveToggle(testArticle) }
    }

    @Test
    fun articleItem_savedArticle_showsUnsaveButton() {
        val testArticle = TestData.createArticle(isSaved = true)
        val onSaveToggle = mockk<(com.newsappnow.core.model.Article) -> Unit>(relaxed = true)

        composeTestRule.setContent {
            HeadlinesContent(
                uiState = HeadlinesUiState.Content(listOf(testArticle)),
                onArticleClick = {},
                onNavigateToSources = {},
                onSaveToggle = onSaveToggle,
                onRefresh = {},
                onPreviewStart = {},
                onPreviewEnd = {}
            )
        }

        composeTestRule.onNodeWithContentDescription("Remove from saved")
            .assertIsDisplayed()
            .performClick()

        verify { onSaveToggle(testArticle) }
    }

    @Test
    fun articleItem_showsAuthorAndSource() {
        val testArticle = TestData.createArticle(
            author = "John Doe",
            sourceName = "Tech News"
        )

        composeTestRule.setContent {
            HeadlinesContent(
                uiState = HeadlinesUiState.Content(listOf(testArticle)),
                onArticleClick = {},
                onNavigateToSources = {},
                onSaveToggle = {},
                onRefresh = {},
                onPreviewStart = {},
                onPreviewEnd = {}
            )
        }

        composeTestRule.onNodeWithText("John Doe")
            .assertIsDisplayed()
            
        composeTestRule.onNodeWithText("Tech News")
            .assertIsDisplayed()
    }
}