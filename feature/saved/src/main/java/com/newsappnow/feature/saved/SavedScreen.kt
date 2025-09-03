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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.newsappnow.core.model.Article
import com.newsappnow.core.model.ui.ArticleCard
import com.newsappnow.core.model.ui.ArticlePreviewOverlay
import com.newsappnow.core.model.ui.EmptyState

@Composable
fun SavedScreen(
    onArticleClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SavedViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var previewArticle by remember { mutableStateOf<Article?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        SavedContent(
            uiState = uiState,
            onArticleClick = onArticleClick,
            onDeleteArticle = viewModel::deleteArticle,
            onPreviewStart = { article -> previewArticle = article },
            onPreviewEnd = { previewArticle = null },
            modifier = Modifier.fillMaxSize()
        )
        
        // Preview overlay
        ArticlePreviewOverlay(
            article = previewArticle
        )
    }
}

@Composable
private fun SavedContent(
    uiState: SavedUiState,
    onArticleClick: (String) -> Unit,
    onDeleteArticle: (Article) -> Unit,
    onPreviewStart: (Article) -> Unit,
    onPreviewEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (uiState) {
            is SavedUiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            
            is SavedUiState.Empty -> {
                EmptyState(
                    icon = Icons.Outlined.AccountBox,
                    title = "No saved articles",
                    description = "Bookmark articles to see them here"
                )
            }
            
            is SavedUiState.Content -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = uiState.articles,
                        key = { it.url }
                    ) { article ->
                        ArticleCard(
                            article = article,
                            onClick = { onArticleClick(article.url) },
                            onSaveToggle = { onDeleteArticle(article) },
                            onPreviewStart = { onPreviewStart(article) },
                            onPreviewEnd = onPreviewEnd,
                            modifier = Modifier.padding(
                                horizontal = 16.dp,
                                vertical = 8.dp
                            )
                        )
                    }
                }
            }
        }
    }
}