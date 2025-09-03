package com.newsappnow.feature.headlines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newsappnow.core.model.common.Result
import com.newsappnow.core.domain.usecase.GetHeadlinesUseCase
import com.newsappnow.core.domain.usecase.GetSavedArticlesUseCase
import com.newsappnow.core.domain.usecase.GetSelectedSourcesUseCase
import com.newsappnow.core.domain.usecase.RefreshHeadlinesUseCase
import com.newsappnow.core.domain.usecase.SaveArticleUseCase
import com.newsappnow.core.domain.usecase.UnsaveArticleUseCase
import com.newsappnow.core.model.Article
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HeadlinesViewModel @Inject constructor(
    private val getHeadlinesUseCase: GetHeadlinesUseCase,
    private val getSelectedSourcesUseCase: GetSelectedSourcesUseCase,
    private val getSavedArticlesUseCase: GetSavedArticlesUseCase,
    private val refreshHeadlinesUseCase: RefreshHeadlinesUseCase,
    private val saveArticleUseCase: SaveArticleUseCase,
    private val unsaveArticleUseCase: UnsaveArticleUseCase
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HeadlinesUiState> = getSelectedSourcesUseCase()
        .flatMapLatest { sourceIds ->
            if (sourceIds.isEmpty()) {
                flowOf(Result.Success(emptyList<Article>()) to true)
            } else {
                getHeadlinesUseCase(sourceIds).combine(flowOf(false)) { result, _ ->
                    result to false
                }
            }
        }
        .combine(getSavedArticlesUseCase()) { (newsResult, noSourcesSelected), savedArticles ->
            createUiState(newsResult, savedArticles, noSourcesSelected)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = HeadlinesUiState.Loading
        )

    private fun createUiState(newsResult: Result<List<Article>>, savedArticles: List<Article>, noSourcesSelected: Boolean): HeadlinesUiState {
        val savedUrls = savedArticles.map { it.url }.toSet()
        
        return when (newsResult) {
            is Result.Loading -> HeadlinesUiState.Loading
            is Result.Error -> HeadlinesUiState.Error(
                newsResult.exception.message ?: "Unknown error occurred"
            )
            is Result.Success -> {
                if (noSourcesSelected) {
                    HeadlinesUiState.NoSourcesSelected
                } else {
                    val articles = newsResult.data
                    if (articles.isEmpty()) {
                        HeadlinesUiState.Content(emptyList())
                    } else {
                        val articlesWithSavedStatus = articles.map { article ->
                            article.copy(isSaved = article.url in savedUrls)
                        }
                        HeadlinesUiState.Content(articlesWithSavedStatus)
                    }
                }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            val sourceIds = getSelectedSourcesUseCase().first()
            refreshHeadlinesUseCase(sourceIds)
        }
    }

    fun toggleSave(article: Article) {
        viewModelScope.launch {
            if (article.isSaved) {
                unsaveArticleUseCase(article.url)
            } else {
                saveArticleUseCase(article)
            }
        }
    }
}