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

package com.newsappnow.core.data.repository.impl

import com.newsappnow.core.model.common.IoDispatcher
import com.newsappnow.core.model.common.Result
import com.newsappnow.core.data.repository.SourcesRepository
import com.newsappnow.core.data.datastore.SourcesDataStore
import com.newsappnow.core.model.Source
import com.newsappnow.core.network.NewsApiService
import com.newsappnow.core.network.mapper.toDomain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SourcesRepositoryImpl @Inject constructor(
    private val newsApiService: NewsApiService,
    private val sourcesDataStore: SourcesDataStore,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : SourcesRepository {

    private var cachedSources: List<Source> = emptyList()

    override fun getSelectedSourceIds(): Flow<Set<String>> = sourcesDataStore.selectedSources

    override fun getAvailableSources(): Flow<Result<List<Source>>> = flow {
        emit(Result.Loading)
        
        // Return cached if available
        if (cachedSources.isNotEmpty()) {
            emit(Result.Success(cachedSources))
            return@flow
        }
        
        val result = refreshSources()
        emit(result)
    }.flowOn(ioDispatcher)

    override suspend fun updateSelectedSources(sourceIds: Set<String>) {
        sourcesDataStore.updateSelectedSources(sourceIds)
    }

    override suspend fun refreshSources(): Result<List<Source>> {
        return withContext(ioDispatcher) {
            try {
                val response = newsApiService.getSources(language = "en")
                
                if (response.status == "ok" && response.sources != null) {
                    val apiSources = response.sources!!
                    val sources = apiSources.map { it.toDomain() }
                    cachedSources = sources
                    Result.Success(sources)
                } else {
                    Result.Error(Exception(response.message ?: "Failed to fetch sources"))
                }
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
    }
}