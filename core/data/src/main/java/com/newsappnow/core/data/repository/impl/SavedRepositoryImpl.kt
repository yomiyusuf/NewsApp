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
import com.newsappnow.core.data.repository.SavedRepository
import com.newsappnow.core.database.dao.ArticleDao
import com.newsappnow.core.database.mapper.toDomain
import com.newsappnow.core.database.mapper.toEntity
import com.newsappnow.core.model.Article
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SavedRepositoryImpl @Inject constructor(
    private val articleDao: ArticleDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : SavedRepository {

    override fun getSavedArticles(): Flow<List<Article>> = 
        articleDao.getAllSaved()
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(ioDispatcher)

    override fun isArticleSaved(url: String): Flow<Boolean> = 
        articleDao.exists(url).flowOn(ioDispatcher)

    override suspend fun saveArticle(article: Article) {
        withContext(ioDispatcher) {
            articleDao.insertOrReplace(article.toEntity())
        }
    }

    override suspend fun unsaveArticle(url: String) {
        withContext(ioDispatcher) {
            articleDao.deleteByUrl(url)
        }
    }

    override suspend fun deleteAllSaved() {
        withContext(ioDispatcher) {
            articleDao.deleteAll()
        }
    }
}