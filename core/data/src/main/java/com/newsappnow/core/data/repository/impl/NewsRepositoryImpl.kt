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
import com.newsappnow.core.data.repository.NewsRepository
import com.newsappnow.core.model.Article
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
class NewsRepositoryImpl @Inject constructor(
    private val newsApiService: NewsApiService,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : NewsRepository {

    private var cachedArticles: List<Article> = emptyList()
    private var lastSourceIds: Set<String> = emptySet()

    override fun getHeadlines(sourceIds: Set<String>): Flow<Result<List<Article>>> = flow {
        emit(Result.Loading)
        
        if (sourceIds.isEmpty()) {
            emit(Result.Success(emptyList()))
            return@flow
        }

        // Return cached data if same sources
        if (sourceIds == lastSourceIds && cachedArticles.isNotEmpty()) {
            emit(Result.Success(cachedArticles))
            return@flow
        }

        val result = refreshHeadlines(sourceIds)
        emit(result)
    }.flowOn(ioDispatcher)

    override suspend fun refreshHeadlines(sourceIds: Set<String>): Result<List<Article>> {
        return withContext(ioDispatcher) {
            try {
                if (sourceIds.isEmpty()) {
                    return@withContext Result.Success(emptyList())
                }

                val allArticles = mutableListOf<Article>()
                
                // Fetch from each source (NewsAPI limitation: one source at a time for top-headlines)
                for (sourceId in sourceIds.take(5)) { // Limit to 5 sources for API efficiency
                    try {
                        val response = newsApiService.getTopHeadlines(sources = sourceId)
                        if (response.status == "ok" && response.articles != null) {
                            val articles = response.articles!!
                            allArticles.addAll(articles.map { it.toDomain() })
                        }
                    } catch (e: Exception) {
                        // Continue with other sources if one fails
                        continue
                    }
                }

                // Sort by published date descending
                val sortedArticles = allArticles.sortedByDescending { it.publishedAt }
                
                // Cache results
                cachedArticles = sortedArticles
                lastSourceIds = sourceIds
                
                Result.Success(sortedArticles)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
    }
}