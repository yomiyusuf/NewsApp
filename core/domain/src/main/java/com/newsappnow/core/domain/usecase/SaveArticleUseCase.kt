package com.newsappnow.core.domain.usecase

import com.newsappnow.core.data.repository.SavedRepository
import com.newsappnow.core.model.Article
import javax.inject.Inject

class SaveArticleUseCase @Inject constructor(
    private val savedRepository: SavedRepository
) {
    suspend operator fun invoke(article: Article) {
        savedRepository.saveArticle(article)
    }
}