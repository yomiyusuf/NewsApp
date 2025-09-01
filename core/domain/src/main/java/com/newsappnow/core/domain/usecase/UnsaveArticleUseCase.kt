package com.newsappnow.core.domain.usecase

import com.newsappnow.core.data.repository.SavedRepository
import javax.inject.Inject

class UnsaveArticleUseCase @Inject constructor(
    private val savedRepository: SavedRepository
) {
    suspend operator fun invoke(url: String) {
        savedRepository.unsaveArticle(url)
    }
}