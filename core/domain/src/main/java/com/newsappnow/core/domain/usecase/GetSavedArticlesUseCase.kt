package com.newsappnow.core.domain.usecase

import com.newsappnow.core.data.repository.SavedRepository
import com.newsappnow.core.model.Article
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSavedArticlesUseCase @Inject constructor(
    private val savedRepository: SavedRepository
) {
    operator fun invoke(): Flow<List<Article>> {
        return savedRepository.getSavedArticles()
    }
}