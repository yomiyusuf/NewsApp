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

package com.newsappnow.core.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.newsappnow.core.data.repository.NewsRepository
import com.newsappnow.core.data.repository.SavedRepository
import com.newsappnow.core.data.repository.SourcesRepository
import com.newsappnow.core.data.repository.impl.NewsRepositoryImpl
import com.newsappnow.core.data.repository.impl.SavedRepositoryImpl
import com.newsappnow.core.data.repository.impl.SourcesRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "news_preferences")

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    
    @Binds
    abstract fun bindNewsRepository(
        newsRepositoryImpl: NewsRepositoryImpl
    ): NewsRepository
    
    @Binds
    abstract fun bindSourcesRepository(
        sourcesRepositoryImpl: SourcesRepositoryImpl
    ): SourcesRepository
    
    @Binds
    abstract fun bindSavedRepository(
        savedRepositoryImpl: SavedRepositoryImpl
    ): SavedRepository
    
    companion object {
        @Provides
        @Singleton
        fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
            context.dataStore
    }
}