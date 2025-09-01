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

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newsappnow.core.common.Result
import com.newsappnow.core.data.repository.NewsRepository
import com.newsappnow.core.data.repository.SavedRepository
import com.newsappnow.core.data.repository.SourcesRepository
import com.newsappnow.core.model.Article
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HeadlinesViewModel @Inject constructor(
    private val newsRepository: NewsRepository,
    private val sourcesRepository: SourcesRepository,
    private val savedRepository: SavedRepository
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HeadlinesUiState> = sourcesRepository.getSelectedSourceIds()
        .flatMapLatest { sourceIds ->
            if (sourceIds.isEmpty()) {
                kotlinx.coroutines.flow.flowOf(Result.Success(emptyList<Article>()))
            } else {
                newsRepository.getHeadlines(sourceIds)
            }
        }
        .combine(savedRepository.getSavedArticles()) { newsResult, savedArticles ->
            val savedUrls = savedArticles.map { it.url }.toSet()
            
            when (newsResult) {
                is Result.Loading -> HeadlinesUiState.Loading
                is Result.Error -> HeadlinesUiState.Error(
                    newsResult.exception.message ?: "Unknown error occurred"
                )
                is Result.Success -> {
                    val articles = newsResult.data
                    if (articles.isEmpty()) {
                        // Check if no sources selected vs no articles from sources
                        sourcesRepository.getSelectedSourceIds().value.let { sourceIds ->
                            if (sourceIds.isEmpty()) {
                                HeadlinesUiState.NoSourcesSelected
                            } else {
                                HeadlinesUiState.Content(emptyList())
                            }
                        }
                    } else {
                        // Mark articles as saved if they exist in saved articles
                        val articlesWithSavedStatus = articles.map { article ->
                            article.copy(isSaved = article.url in savedUrls)
                        }
                        HeadlinesUiState.Content(articlesWithSavedStatus)
                    }
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = HeadlinesUiState.Loading
        )

    fun refresh() {
        viewModelScope.launch {
            val sourceIds = sourcesRepository.getSelectedSourceIds().value
            newsRepository.refreshHeadlines(sourceIds)
        }
    }

    fun toggleSave(article: Article) {
        viewModelScope.launch {
            if (article.isSaved) {
                savedRepository.unsaveArticle(article.url)
            } else {
                savedRepository.saveArticle(article)
            }
        }
    }
}