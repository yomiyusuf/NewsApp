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

package com.newsappnow.core.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SourcesDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private val selectedSourceIds = stringSetPreferencesKey("selected_source_ids")

    val selectedSources: Flow<Set<String>> = dataStore.data.map { preferences ->
        preferences[selectedSourceIds] ?: emptySet()
    }

    suspend fun updateSelectedSources(sourceIds: Set<String>) {
        dataStore.edit { preferences ->
            preferences[selectedSourceIds] = sourceIds
        }
    }

    suspend fun addSource(sourceId: String) {
        dataStore.edit { preferences ->
            val current = preferences[selectedSourceIds] ?: emptySet()
            preferences[selectedSourceIds] = current + sourceId
        }
    }

    suspend fun removeSource(sourceId: String) {
        dataStore.edit { preferences ->
            val current = preferences[selectedSourceIds] ?: emptySet()
            preferences[selectedSourceIds] = current - sourceId
        }
    }
}