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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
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
import com.newsappnow.core.model.ui.ErrorState

@Composable
fun HeadlinesScreen(
    onArticleClick: (String) -> Unit,
    onNavigateToSources: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HeadlinesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var previewArticle by remember { mutableStateOf<Article?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        HeadlinesContent(
            uiState = uiState,
            onArticleClick = onArticleClick,
            onNavigateToSources = onNavigateToSources,
            onSaveToggle = viewModel::toggleSave,
            onRefresh = viewModel::refresh,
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
fun HeadlinesContent(
    uiState: HeadlinesUiState,
    onArticleClick: (String) -> Unit,
    onNavigateToSources: () -> Unit,
    onSaveToggle: (Article) -> Unit,
    onRefresh: () -> Unit,
    onPreviewStart: (Article) -> Unit,
    onPreviewEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (uiState) {
            is HeadlinesUiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            
            is HeadlinesUiState.NoSourcesSelected -> {
                EmptyState(
                    icon = Icons.Filled.Info,
                    title = "No sources selected",
                    description = "Select news sources to see headlines here",
                    actionText = "Choose Sources",
                    onActionClick = onNavigateToSources
                )
            }
            
            is HeadlinesUiState.Content -> {
                if (uiState.articles.isEmpty()) {
                    EmptyState(
                        icon = Icons.Filled.Warning,
                        title = "No articles",
                        description = "No articles available from selected sources",
                        actionText = "Refresh",
                        onActionClick = onRefresh
                    )
                } else {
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
                                onSaveToggle = { onSaveToggle(article) },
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
            
            is HeadlinesUiState.Error -> {
                ErrorState(
                    message = uiState.message,
                    onRetry = onRefresh
                )
            }
        }
    }
}