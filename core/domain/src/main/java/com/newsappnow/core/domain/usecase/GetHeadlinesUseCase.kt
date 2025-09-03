package com.newsappnow.core.domain.usecase

import com.newsappnow.core.model.common.Result
import com.newsappnow.core.data.repository.NewsRepository
import com.newsappnow.core.model.Article
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetHeadlinesUseCase @Inject constructor(
    private val newsRepository: NewsRepository
) {
    operator fun invoke(sourceIds: Set<String>): Flow<Result<List<Article>>> {
        return newsRepository.getHeadlines(sourceIds)
    }
}