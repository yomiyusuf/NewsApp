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

import com.newsappnow.core.data.repository.SavedRepository
import com.newsappnow.core.model.Article
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeSavedRepository : SavedRepository {
    
    private val savedArticles = MutableStateFlow<List<Article>>(emptyList())
    
    fun setSavedArticles(articles: List<Article>) {
        savedArticles.value = articles
    }

    override fun getSavedArticles(): Flow<List<Article>> = savedArticles

    override suspend fun saveArticle(article: Article) {
        val currentList = savedArticles.value.toMutableList()
        val existingIndex = currentList.indexOfFirst { it.url == article.url }
        
        if (existingIndex >= 0) {
            currentList[existingIndex] = article.copy(isSaved = true)
        } else {
            currentList.add(article.copy(isSaved = true))
        }
        
        savedArticles.value = currentList
    }

    override suspend fun unsaveArticle(articleUrl: String) {
        val currentList = savedArticles.value.toMutableList()
        currentList.removeAll { it.url == articleUrl }
        savedArticles.value = currentList
    }

    override fun isArticleSaved(url: String): Flow<Boolean> {
        return savedArticles.map { articles -> articles.any { it.url == url } }
    }
    
    override suspend fun deleteAllSaved() {
        savedArticles.value = emptyList()
    }
}