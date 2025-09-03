package com.newsappnow.core.domain.usecase

import com.newsappnow.core.model.common.Result
import com.newsappnow.core.data.repository.NewsRepository
import com.newsappnow.core.model.Article
import javax.inject.Inject

class RefreshHeadlinesUseCase @Inject constructor(
    private val newsRepository: NewsRepository
) {
    suspend operator fun invoke(sourceIds: Set<String>): Result<List<Article>> {
        return newsRepository.refreshHeadlines(sourceIds)
    }
}