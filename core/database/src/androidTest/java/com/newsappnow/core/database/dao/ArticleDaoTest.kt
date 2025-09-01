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

package com.newsappnow.core.database.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.newsappnow.core.database.NewsDatabase
import com.newsappnow.core.database.entity.ArticleEntity
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant

@RunWith(AndroidJUnit4::class)
class ArticleDaoTest {

    private lateinit var database: NewsDatabase
    private lateinit var articleDao: ArticleDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            NewsDatabase::class.java
        ).allowMainThreadQueries().build()
        
        articleDao = database.articleDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun insertArticle_and_getById() = runTest {
        val article = createTestArticle("https://example.com/1", "Test Article 1")
        
        articleDao.insertArticles(listOf(article))
        
        articleDao.getAllArticles().test {
            val articles = awaitItem()
            assertEquals(1, articles.size)
            assertEquals(article.url, articles[0].url)
            assertEquals(article.title, articles[0].title)
        }
    }

    @Test
    fun insertMultipleArticles() = runTest {
        val articles = listOf(
            createTestArticle("https://example.com/1", "Article 1"),
            createTestArticle("https://example.com/2", "Article 2"),
            createTestArticle("https://example.com/3", "Article 3")
        )
        
        articleDao.insertArticles(articles)
        
        articleDao.getAllArticles().test {
            val savedArticles = awaitItem()
            assertEquals(3, savedArticles.size)
        }
    }

    @Test
    fun getArticlesBySource() = runTest {
        val articles = listOf(
            createTestArticle("https://example.com/1", "Article 1", sourceName = "Source A"),
            createTestArticle("https://example.com/2", "Article 2", sourceName = "Source B"),
            createTestArticle("https://example.com/3", "Article 3", sourceName = "Source A")
        )
        
        articleDao.insertArticles(articles)
        
        articleDao.getArticlesBySource(listOf("Source A")).test {
            val sourceArticles = awaitItem()
            assertEquals(2, sourceArticles.size)
            assertTrue(sourceArticles.all { it.sourceName == "Source A" })
        }
    }

    @Test
    fun getSavedArticles() = runTest {
        val articles = listOf(
            createTestArticle("https://example.com/1", "Article 1", isSaved = true),
            createTestArticle("https://example.com/2", "Article 2", isSaved = false),
            createTestArticle("https://example.com/3", "Article 3", isSaved = true)
        )
        
        articleDao.insertArticles(articles)
        
        articleDao.getSavedArticles().test {
            val savedArticles = awaitItem()
            assertEquals(2, savedArticles.size)
            assertTrue(savedArticles.all { it.isSaved })
        }
    }

    @Test
    fun updateArticle() = runTest {
        val article = createTestArticle("https://example.com/1", "Original Title")
        articleDao.insertArticles(listOf(article))
        
        val updatedArticle = article.copy(title = "Updated Title", isSaved = true)
        articleDao.insertArticles(listOf(updatedArticle))
        
        articleDao.getAllArticles().test {
            val articles = awaitItem()
            assertEquals(1, articles.size)
            assertEquals("Updated Title", articles[0].title)
            assertTrue(articles[0].isSaved)
        }
    }

    @Test
    fun deleteArticle() = runTest {
        val article = createTestArticle("https://example.com/1", "Test Article")
        articleDao.insertArticles(listOf(article))
        
        articleDao.deleteArticle(article.url)
        
        articleDao.getAllArticles().test {
            val articles = awaitItem()
            assertTrue(articles.isEmpty())
        }
    }

    @Test
    fun insertArticle_duplicateUrl_shouldReplace() = runTest {
        val article1 = createTestArticle("https://example.com/1", "Title 1")
        val article2 = createTestArticle("https://example.com/1", "Title 2")
        
        articleDao.insertArticles(listOf(article1))
        articleDao.insertArticles(listOf(article2))
        
        articleDao.getAllArticles().test {
            val articles = awaitItem()
            assertEquals(1, articles.size)
            assertEquals("Title 2", articles[0].title)
        }
    }

    @Test
    fun getArticlesBySource_emptyList() = runTest {
        articleDao.getArticlesBySource(emptyList()).test {
            val articles = awaitItem()
            assertTrue(articles.isEmpty())
        }
    }

    @Test
    fun getSavedArticles_noneAreSaved() = runTest {
        val articles = listOf(
            createTestArticle("https://example.com/1", "Article 1", isSaved = false),
            createTestArticle("https://example.com/2", "Article 2", isSaved = false)
        )
        
        articleDao.insertArticles(articles)
        
        articleDao.getSavedArticles().test {
            val savedArticles = awaitItem()
            assertTrue(savedArticles.isEmpty())
        }
    }

    private fun createTestArticle(
        url: String,
        title: String,
        sourceName: String = "Test Source",
        isSaved: Boolean = false
    ) = ArticleEntity(
        url = url,
        title = title,
        description = "Test description",
        author = "Test Author",
        sourceName = sourceName,
        thumbnailUrl = "https://example.com/image.jpg",
        publishedAt = Instant.now().epochSecond,
        isSaved = isSaved
    )
}