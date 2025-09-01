package com.newsappnow.core.domain.usecase

import com.newsappnow.core.data.repository.SourcesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSelectedSourcesUseCase @Inject constructor(
    private val sourcesRepository: SourcesRepository
) {
    operator fun invoke(): Flow<Set<String>> {
        return sourcesRepository.getSelectedSourceIds()
    }
}