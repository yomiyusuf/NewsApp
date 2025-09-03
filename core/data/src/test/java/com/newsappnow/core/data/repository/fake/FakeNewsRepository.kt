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

package com.newsappnow.core.data.repository.fake

import com.newsappnow.core.model.common.Result
// TestData will be imported from common test module
import com.newsappnow.core.data.repository.NewsRepository
import com.newsappnow.core.model.Article
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

class FakeNewsRepository : NewsRepository {
    
    private var shouldReturnError = false
    private var articles = emptyList<Article>()
    
    fun setShouldReturnError(value: Boolean) {
        shouldReturnError = value
    }
    
    fun setArticles(newArticles: List<Article>) {
        articles = newArticles
    }

    override fun getHeadlines(sourceIds: Set<String>): Flow<Result<List<Article>>> {
        return if (shouldReturnError) {
            flowOf(Result.Error(Exception("Network error")))
        } else {
            flowOf(Result.Success(articles))
        }
    }

    override suspend fun refreshHeadlines(sourceIds: Set<String>): Result<List<Article>> {
        return if (shouldReturnError) {
            Result.Error(Exception("Network error"))
        } else {
            Result.Success(articles)
        }
    }
}