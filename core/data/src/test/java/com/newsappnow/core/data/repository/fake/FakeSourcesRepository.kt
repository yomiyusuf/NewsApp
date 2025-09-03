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
import com.newsappnow.core.data.repository.SourcesRepository
import com.newsappnow.core.model.Source
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

class FakeSourcesRepository : SourcesRepository {
    
    private var shouldReturnError = false
    private var sources = emptyList<Source>()
    private val selectedSourceIds = MutableStateFlow<Set<String>>(emptySet())
    
    fun setShouldReturnError(value: Boolean) {
        shouldReturnError = value
    }
    
    fun setSources(newSources: List<Source>) {
        sources = newSources
    }

    override fun getSelectedSourceIds(): Flow<Set<String>> = selectedSourceIds

    override fun getAvailableSources(): Flow<Result<List<Source>>> {
        return if (shouldReturnError) {
            flowOf(Result.Error(Exception("Network error")))
        } else {
            flowOf(Result.Success(sources))
        }
    }

    override suspend fun updateSelectedSources(sourceIds: Set<String>) {
        selectedSourceIds.value = sourceIds
    }

    override suspend fun refreshSources(): Result<List<Source>> {
        return if (shouldReturnError) {
            Result.Error(Exception("Network error"))
        } else {
            Result.Success(sources)
        }
    }
}