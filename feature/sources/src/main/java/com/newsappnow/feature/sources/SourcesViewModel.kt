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

package com.newsappnow.feature.sources

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newsappnow.core.model.common.Result
import com.newsappnow.core.data.repository.SourcesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SourcesViewModel @Inject constructor(
    private val sourcesRepository: SourcesRepository
) : ViewModel() {

    val uiState: StateFlow<SourcesUiState> = combine(
        sourcesRepository.getAvailableSources(),
        sourcesRepository.getSelectedSourceIds()
    ) { sourcesResult, selectedIds ->
        when (sourcesResult) {
            is Result.Loading -> SourcesUiState(
                isLoading = true,
                selectedSourceIds = selectedIds
            )
            is Result.Error -> SourcesUiState(
                errorMessage = sourcesResult.exception.message ?: "Failed to load sources",
                selectedSourceIds = selectedIds
            )
            is Result.Success -> SourcesUiState(
                sources = sourcesResult.data,
                selectedSourceIds = selectedIds,
                isLoading = false
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SourcesUiState(isLoading = true)
    )

    fun toggleSource(sourceId: String) {
        viewModelScope.launch {
            val currentSelected = uiState.value.selectedSourceIds
            val newSelected = if (sourceId in currentSelected) {
                currentSelected - sourceId
            } else {
                currentSelected + sourceId
            }
            sourcesRepository.updateSelectedSources(newSelected)
        }
    }

    fun refresh() {
        viewModelScope.launch {
            sourcesRepository.refreshSources()
        }
    }
}